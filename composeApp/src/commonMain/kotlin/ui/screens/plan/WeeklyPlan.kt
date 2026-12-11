package ui.screens.plan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import data.model.DayProgress
import getSharedPreferences
import kegel_multi.composeapp.generated.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import ui.theme.Coral
import ui.theme.Graphite
import ui.theme.White

private enum class Habit(val key: String, val label: org.jetbrains.compose.resources.StringResource) {
    WALK("walk", Res.string.plan_walk),
    BREAK("break", Res.string.plan_break),
    BEDTIME("bedtime", Res.string.plan_bedtime)
}

@Composable
internal fun WeeklyPlanCard(week: List<DayProgress> = emptyList(), onContinue: (() -> Unit)? = null, onWorkout: (() -> Unit)? = null) {
    val prefs = remember { getSharedPreferences() }
    var goal by remember { mutableIntStateOf(prefs.getInt("weekly_training_goal").takeIf { it in 1..7 } ?: 3) }
    var habit by remember { mutableStateOf(Habit.entries.find { it.key == prefs.getString("weekly_habit") } ?: Habit.WALK) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val today = week.firstOrNull { it.type == DayProgress.Type.CURRENT }
    fun date(day: DayProgress) = LocalDate(day.year, day.monthNumber, day.dayOfMonth).toString()
    val dates = week.map(::date)
    val todayKey = today?.let(::date)
    val logKey = "weekly_habit_days_" + habit.key
    var checks by remember(logKey, dates) {
        mutableStateOf(prefs.getString(logKey).orEmpty().split(',').filter { it in dates }.toSet())
    }

    Card(colors = CardDefaults.cardColors(containerColor = Graphite, contentColor = White)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.weekly_plan_title), style = MaterialTheme.typography.titleLarge)
            if (onContinue == null) {
                val completed = week.count { it.completedDaysIds.isNotEmpty() }
                Text(stringResource(Res.string.plan_week_progress, completed, goal))
                LinearProgressIndicator(progress = { (completed.toFloat() / goal).coerceAtMost(1f) },
                    modifier = Modifier.fillMaxWidth(), color = Coral)
            } else {
                Text(stringResource(Res.string.plan_goal_label, goal))
            }
            Text(stringResource(Res.string.plan_habit_label, stringResource(habit.label)))
            if (onContinue == null && todayKey != null) {
                Text(stringResource(Res.string.plan_habit_count, checks.size))
                OutlinedButton(onClick = {
                    checks = if (todayKey in checks) checks - todayKey else checks + todayKey
                    prefs.putString(logKey, checks.sorted().joinToString(","))
                }) {
                    Text(stringResource(if (todayKey in checks) Res.string.plan_undo_check else Res.string.plan_check), color = Coral)
                }
            }
            TextButton(onClick = { settings = true }) { Text(stringResource(Res.string.plan_edit), color = Coral) }
            if (onWorkout != null) {
                Button(onClick = onWorkout, modifier = Modifier.fillMaxWidth()) { Text(stringResource(Res.string.plan_next_workout)) }
            }
            if (onContinue != null) {
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text(stringResource(Res.string.continue_str)) }
            }
        }
    }

    if (settings) {
        var draftGoal by rememberSaveable { mutableIntStateOf(goal) }
        var draftHabit by rememberSaveable { mutableStateOf(habit.key) }
        AlertDialog(onDismissRequest = { settings = false },
            title = { Text(stringResource(Res.string.weekly_plan_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(Res.string.plan_goal_label, draftGoal))
                    Slider(value = draftGoal.toFloat(), onValueChange = { draftGoal = kotlin.math.round(it).toInt() },
                        valueRange = 1f..7f, steps = 5)
                    Habit.entries.forEach { option ->
                        FilterChip(selected = draftHabit == option.key, onClick = { draftHabit = option.key },
                            label = { Text(stringResource(option.label)) })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    goal = draftGoal
                    habit = Habit.entries.first { it.key == draftHabit }
                    prefs.putInt("weekly_training_goal", goal)
                    prefs.putString("weekly_habit", habit.key)
                    settings = false
                }) { Text(stringResource(Res.string.plan_save)) }
            },
            dismissButton = { TextButton(onClick = { settings = false }) { Text(stringResource(Res.string.plan_cancel)) } }
        )
    }
}
