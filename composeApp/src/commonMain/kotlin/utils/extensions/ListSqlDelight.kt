package utils.extensions

fun List<Int>.toStingSet(): String {
    return toString()
}

fun String.toListInt(): List<Int> {
    val result = ArrayList<Int>()
    val split = replace("[", "").replace("]", "").replace(" ", "").split(",")
    for (n in split) {
        runCatching { result.add(n.toInt()) }
    }
    return result
}