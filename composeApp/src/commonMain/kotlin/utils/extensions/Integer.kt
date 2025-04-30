package utils.extensions

fun Int.toBoolean() = if (this == 0) {
    false
} else if (this == 1) {
    true
} else {
    null
}