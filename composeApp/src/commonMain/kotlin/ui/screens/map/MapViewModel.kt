package ui.screens.map

import Platform
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import data.model.Day
import data.model.DayProgress
import data.remote.config.RemoteConfig
import data.repository.AppRepository
import getNotificationsPlatform
import getPlatform
import getRuStoreProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import utils.week.MidnightManager

class MapViewModel(
    private val appRepository: AppRepository,
    private val midnightManager: MidnightManager,
    private val remoteConfig: RemoteConfig,
) : ViewModel() {
    private val _days = MutableStateFlow(appRepository.getDaysList())
    private val _daysProgressWeek = MutableStateFlow(appRepository.getDaysProgressCurrentWeek())
    private val _dayInRowCount = MutableStateFlow(appRepository.calcDayInRow())
    private val _strength = MutableStateFlow(appRepository.calcStrength())
    private val _duration = MutableStateFlow(appRepository.calcDurationMillis())
    private val _isSub = MutableStateFlow(false)
    val days = _days.asStateFlow()
    val daysProgressWeek = _daysProgressWeek.asStateFlow()
    val dayInRowCount = _dayInRowCount.asStateFlow()
    val strength = _strength.asStateFlow()
    val duration = _duration.asStateFlow()

    init {
        midnightManager.startMidnightObserver(viewModelScope) {
            updateDaysProgressList()
        }
    }

    override fun onCleared() {
        super.onCleared()
        midnightManager.stopMidnightObserver()
    }

    fun update() {
        collectSubscriprion()
        updateDaysList()
        openNextDay()
        generateNewDays()
        updateDayInRowCount()
        updateStrength()
        updateDuration()
        updateDaysProgressList()
    }

    fun onClickFrozen(dayProgress: DayProgress) {
        appRepository.upsert(dayProgress.copy(state = DayProgress.State.FROZEN))
        updateDaysProgressList()
        cancelTodayNotificationIOS()
    }

    fun isNeedSub(day: Day, onResult: (Boolean) -> Unit) {
        if (_isSub.value) {
            onResult(false)
            return
        }

        val subscriptionAfterDay = remoteConfig.getSubscriptionAfterDay() ?: run {
            onResult(false)
            return
        }
        onResult(day.number > subscriptionAfterDay)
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

    private fun generateNewDays() {
        if (_days.value.lastOrNull()?.state == Day.State.OPEN) {
            appRepository.generateNewDays()
            updateDaysList()
        }
    }

    private fun updateDayInRowCount() {
        _dayInRowCount.value = appRepository.calcDayInRow()
    }

    private fun updateStrength() {
        _strength.value = appRepository.calcStrength()
    }

    private fun updateDuration() {
        _duration.value = appRepository.calcDurationMillis()
    }

    private fun updateDaysProgressList() {
        _daysProgressWeek.value = appRepository.getDaysProgressCurrentWeek()
    }

    private fun cancelTodayNotificationIOS() {
        if (getPlatform().name == Platform.Name.IOS) {
            getNotificationsPlatform().cancelTodayNotificationIOS()
        }
    }

    private fun collectSubscriprion() {
        viewModelScope.launch {
            getRuStoreProvider()?.subFlow?.collect { isSub ->
                _isSub.value = isSub
            }
        }
    }
}