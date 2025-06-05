package utils.extensions

fun List<Int>.toStingSet(): String {
    return toString()
}

fun List<String>.toStringSet(): String {
    return joinToString(prefix = "[", postfix = "]", separator = ",")
}

fun String.toListInt(): List<Int> {
    val result = ArrayList<Int>()
    val split = replace("[", "").replace("]", "").replace(" ", "").split(",")
    for (n in split) {
        runCatching { result.add(n.toInt()) }
    }
    return result
}

fun String.toListString(): List<String> {
    return this
        .removePrefix("[")
        .removeSuffix("]")
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}