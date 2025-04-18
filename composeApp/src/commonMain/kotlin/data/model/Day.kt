package data.model

data class Day(val id: Int, val progress: Int, val close: Boolean)

enum class DaysLineItemType {
    CLOSE, CURRENT, FUTURE
}