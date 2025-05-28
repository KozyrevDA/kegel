package data.local.entity

import data.model.Day
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DayEntity(
    val id: String,
    val number: Int,
    @SerialName("pass_trainings") val passTrainings: List<Int>,
    val progress: Int,
    val state: String,
)

fun DayEntity.toModel() = Day(
    id = id,
    number = number,
    passTrainings = passTrainings,
    progress = progress,
    state = Day.State.valueOf(state)
)