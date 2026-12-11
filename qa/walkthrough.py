"""Walk the debug build on a dedicated Android emulator with fresh app data."""
import re
import sqlite3
import tempfile
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.kegel.men.exercises"


def adb(*args):
    return subprocess.check_output(["adb", *args], text=True, timeout=60)


def shell(*args):
    return adb("shell", *args)


def launch():
    shell("am", "start", "-W", "-n", PACKAGE + "/.MainActivity")
    time.sleep(2)


def screen():
    for _ in range(4):
        try:
            dump = adb("exec-out", "uiautomator", "dump", "/dev/tty")
            xml = dump[dump.index("<?xml"):dump.rindex("</hierarchy>") + 12]
            return list(ET.fromstring(xml).iter("node"))
        except (ValueError, ET.ParseError):
            time.sleep(.5)
    raise RuntimeError("Unable to read displayed screen")


def labels(nodes):
    return [n.get("text") or n.get("content-desc") for n in nodes
            if n.get("text") or n.get("content-desc")]


def click(node):
    x, y, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
    shell("input", "tap", str((x + right) // 2), str((y + bottom) // 2))
    time.sleep(.65)


def find(nodes, text):
    return next((n for n in nodes if text.casefold() in
                 ((n.get("text") or "").casefold(), (n.get("content-desc") or "").casefold())), None)


def scroll_down(nodes):
    choices = [n for n in nodes if n.get("scrollable") == "true" and n.get("package")==PACKAGE]
    if not choices:
        choices = [n for n in nodes if n.get("package")==PACKAGE]
    x, y, r, b = map(int, re.findall(r"\d+", choices[0].get("bounds")))
    shell("input", "swipe", str((x+r)//2), str(y+(b-y)*8//10),
          str((x+r)//2), str(y+(b-y)*4//10), "550")
    time.sleep(.5)


def tap(text, scroll=False):
    for _ in range(6 if scroll else 2):
        nodes = screen()
        n = find(nodes, text)
        if n is not None:
            click(n)
            return
        if scroll:
            scroll_down(nodes)
    raise AssertionError((text, labels(nodes)))


def expect(text):
    for _ in range(3):
        current = labels(screen())
        if text in current:
            print("PASS", text)
            return
    raise AssertionError((text, current))


def restart():
    shell("am", "force-stop", PACKAGE)
    launch()


def exercise_controls():
    rows = {}
    for n in screen():
        if n.get("package") != PACKAGE or n.get("clickable") != "true":
            continue
        x, y, _, bottom = map(int, re.findall(r"\d+", n.get("bounds")))
        rows.setdefault((y + bottom) // 2, []).append((x, n))
    matches = [r for _, r in sorted(rows.items(), reverse=True) if len(r) == 3]
    if not matches:
        raise AssertionError(("workout controls", {k: len(v) for k,v in rows.items()}))
    return [n for _, n in sorted(matches[0], key=lambda v: v[0])]


apk, = Path("composeApp/build/outputs/apk/debug").glob("*.apk")
adb("install", str(apk))
shell("wm", "size", "1080x2400")
shell("wm", "density", "320")
shell("svc", "power", "stayon", "true")
launch()
options = ["Have more intense orgasms", "18–30", "18-30", "Normal", "No", "Later",
           "Medium", "Moderately satisfied", "None", "Never"]
previous = None
for _ in range(42):
    nodes = screen()
    texts = labels(nodes)
    if "My weekly plan" in texts:
        break
    page = next((t for t in texts if re.fullmatch(r"\d+/19", t)), "intro")
    choices = (options if page != previous else []) + ["Continue", "Start"]
    button = next((n for t in choices if (n := find(nodes, t)) is not None), None)
    if button is None:
        for _ in range(5):
            scroll_down(nodes)
            nodes = screen()
            button = next((n for t in choices if (n := find(nodes, t)) is not None), None)
            if button is not None:
                break
        if button is None:
            raise AssertionError((page, labels(nodes)))
    if page == "intro" and (button.get("text") or "").casefold() == "start":
        assert not any(t.casefold() in {"sign in", "log in", "enter", "already have an account?"} for t in labels(nodes))
        print("PASS onboarding starts without an account prompt")
    print("Onboarding", page)
    click(button)
    previous = page
expect("My weekly plan")
tap("Customize plan")
tap("Keep my bedtime")
tap("Cancel")
expect("My habit: Go for a walk")
tap("Continue")
tap("Back to workout plan", scroll=True)
expect("Training days: 0 of 3")
tap("Check in for today")
restart()
expect("Check-ins this week: 1")
tap("Undo today’s check-in")
expect("Check-ins this week: 0")
restart()
tap("Open current workout", scroll=True)
scroll_down(screen())
prev, pause, nxt = exercise_controls()
click(nxt)
click(prev)
click(nxt)
click(nxt)
click(nxt)
tap("Yes")
tap("Finish")
expect("Training days: 0 of 3")
def day_progress():
    with tempfile.TemporaryDirectory() as temp:
        path = Path(temp) / "progress.db"
        with path.open("wb") as target:
            subprocess.run(["adb","exec-out","run-as",PACKAGE,"cat","databases/AppDatabase.db"],stdout=target,check=True)
        with sqlite3.connect(path) as db:
            return db.execute("SELECT progress,state FROM days WHERE number=1").fetchone()

assert day_progress()[0] == 0, day_progress()
print("PASS skipped day remains at 0%")
tap("Open current workout")
tap("Start")
expect("STOP")
click(pause)
expect("START")
click(pause)
deadline = time.monotonic() + 620
while time.monotonic() < deadline:
    texts = labels(screen())
    if "FINISH" in texts:
        tap("Finish")
        break
    if any(t.casefold() == "forward" for t in texts):
        print("Completed exercise")
        tap("Forward")
        tap("Start")
    time.sleep(3)
else:
    raise AssertionError("Workout did not finish")
expect("Training days: 1 of 3")
restart()
expect("Training days: 1 of 3")
assert day_progress()[0] == 100, day_progress()
print("PASS day 1 persisted at 100%; map:",labels(screen()))
tap("Before your workout", scroll=True)
for question, beginning in [("How can I find my pelvic floor muscles?", "Imagine holding"),
                            ("What should I do between contractions?", "Gently release"),
                            ("What if an exercise hurts?", "Stop the session")]:
    tap(question, scroll=True)
    assert any(t.startswith(beginning) for t in labels(screen()))
    print("PASS", question)

restart()
print("Map after completion:", labels(screen()))
