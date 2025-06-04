package data.local.entity

import data.model.DayProgress
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DayProgressEntity(
    val id: String,
    @SerialName("day_of_month") val dayOfMonth: Int,
    @SerialName("month_number") val monthNumber: Int,
    val year: Int,
    val state: String,
)

fun DayProgressEntity.toModel() = DayProgress(
    id = id,
    dayOfMonth = dayOfMonth,
    monthNumber = monthNumber,
    year = year,
    state = DayProgress.State.valueOf(state)
)