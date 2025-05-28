package ui.screens.map

import androidx.lifecycle.ViewModel
import data.model.Day
import data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MapViewModel(private val appRepository: AppRepository) : ViewModel() {
    private val _days = MutableStateFlow(appRepository.getDaysList())
    val days = _days.asStateFlow()

    fun update() {
        updateDaysList()
        openNextDay()
        generationNewDays()
    }

    private fun updateDaysList() {
        _days.value = appRepository.getDaysList()
    }

    private fun openNextDay() {
        val lastCompletedDay = _days.value.lastOrNull { it.state == Day.State.COMPLETED } ?: return
        val firstCloseDay = _days.value.firstOrNull { it.state == Day.State.CLOSE } ?: return

        if (lastCompletedDay.number + 1 == firstCloseDay.number) {
            appRepository.upsert(firstCloseDay.copy(state = Day.State.OPEN))
            updateDaysList()
        }
    }

    private fun generationNewDays() {
        if (_days.value.lastOrNull()?.state == Day.State.OPEN) {
            appRepository.generationNewDays()
            updateDaysList()
        }
    }
}