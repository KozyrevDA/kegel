package ui.screens.training

import Platform
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import data.model.Day
import data.model.DayProgress
import data.model.TrainingState
import data.repository.AppRepository
import getNotificationsPlatform
import getPlatform
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val ONE_SECOND = 1_000L

class TrainingViewModel(
    private val appRepository: AppRepository,
    id: String,
) : ViewModel() {
    private var trainingJob: Job? = null
    private val _trainingState = MutableStateFlow(TrainingState.default())
    private val _day = MutableStateFlow(appRepository.getDay(id))
    private val _dayProgress = MutableStateFlow(appRepository.getDayProgressCurrent())
    val trainingState = _trainingState.asStateFlow()
    val day = _day.asStateFlow()

    init {
        if (_day.value.passTrainings.contains(trainingState.value.trainingCurrent)) {
            _trainingState.value = _trainingState.value.run {
                copy(
                    state = TrainingState.State.COMPLETE,
                    prevState = TrainingState.State.REST,
                    trainingCurrent = trainingCurrent,
                    repeatsCurrent = repeatsMax,
                    timeCurrentMillis = 0L,
                )
            }
        }
    }

    fun onClickTrainingTimer() {
        when (_trainingState.value.state) {
            TrainingState.State.START -> initTraining()
            TrainingState.State.WORK -> _trainingState.value = _trainingState.value.run {
                copy(
                    state = TrainingState.State.PAUSE,
                    prevState = TrainingState.State.WORK
                )
            }

            TrainingState.State.PAUSE -> _trainingState.value = _trainingState.value.run {
                copy(
                    state = prevState ?: TrainingState.State.WORK,
                    prevState = TrainingState.State.PAUSE
                )
            }

            TrainingState.State.REST -> _trainingState.value = _trainingState.value.run {
                copy(
                    state = TrainingState.State.PAUSE,
                    prevState = TrainingState.State.REST
                )
            }

            TrainingState.State.COMPLETE -> _trainingState.value = _trainingState.value.run {
                val trainingCurrentUpd = trainingCurrent + 1
                if (trainingCurrentUpd > trainingMax) {
                    dayComplete()
                    copy()
                } else if (_day.value.passTrainings.contains(trainingCurrentUpd)) {
                    copy(
                        state = TrainingState.State.COMPLETE,
                        prevState = TrainingState.State.REST,
                        trainingCurrent = trainingCurrentUpd,
                        repeatsCurrent = repeatsMax,
                        timeCurrentMillis = 0L,
                    )
                } else {
                    copy(
                        state = TrainingState.State.START,
                        prevState = null,
                        trainingCurrent = trainingCurrentUpd,
                        repeatsCurrent = 0,
                        timeCurrentMillis = 0L
                    )
                }
            }

            else -> {}
        }
    }

    fun onClickPrevButton() {
        if (_trainingState.value.trainingCurrent <= 1) return
        trainingJob?.cancel()
        _trainingState.value = _trainingState.value.run {
            val trainingCurrentUpd = trainingCurrent - 1
            if (trainingCurrentUpd < 1) return
            if (state == TrainingState.State.COMPLETE && trainingCurrent == trainingMax) {
                copy(
                    state = TrainingState.State.START,
                    prevState = null,
                    trainingCurrent = trainingCurrent,
                    repeatsCurrent = 0,
                    timeCurrentMillis = 0L,
                    timeTotalCurrentMillis = ((trainingTimeMaxMillis + restTimeMaxMillis) * repeatsMax)
                )
            } else if (_day.value.passTrainings.contains(trainingCurrentUpd)) {
                copy(
                    state = TrainingState.State.COMPLETE,
                    prevState = TrainingState.State.REST,
                    trainingCurrent = trainingCurrentUpd,
                    repeatsCurrent = repeatsMax,
                    timeCurrentMillis = 0L,
                    timeTotalCurrentMillis = ((trainingTimeMaxMillis + restTimeMaxMillis) * repeatsMax) * (trainingMax - trainingCurrentUpd + 1)
                )
            } else {
                copy(
                    state = TrainingState.State.START,
                    prevState = null,
                    trainingCurrent = trainingCurrentUpd,
                    repeatsCurrent = 0,
                    timeCurrentMillis = 0L,
                    timeTotalCurrentMillis = ((trainingTimeMaxMillis + restTimeMaxMillis) * repeatsMax) * (trainingMax - trainingCurrentUpd + 1)
                )
            }
        }
    }

    fun onClickPauseButton() {
        _trainingState.value = when (_trainingState.value.state) {
            TrainingState.State.WORK -> _trainingState.value.run {
                copy(
                    state = TrainingState.State.PAUSE,
                    prevState = TrainingState.State.WORK
                )
            }

            TrainingState.State.PAUSE -> _trainingState.value.run {
                copy(
                    state = prevState ?: TrainingState.State.WORK,
                    prevState = TrainingState.State.PAUSE
                )
            }

            TrainingState.State.REST -> _trainingState.value.run {
                copy(
                    state = TrainingState.State.PAUSE,
                    prevState = TrainingState.State.REST
                )
            }

            else -> return
        }
    }

    fun onClickNextButton() {
        trainingJob?.cancel()
        _trainingState.value = _trainingState.value.run {
            val trainingCurrentUpd = trainingCurrent + 1
            if (trainingCurrentUpd > trainingMax) {
                copy(
                    state = TrainingState.State.COMPLETE,
                    prevState = TrainingState.State.REST,
                    repeatsCurrent = repeatsMax,
                    timeCurrentMillis = 0L,
                    timeTotalCurrentMillis = 0L
                )
            } else if (_day.value.passTrainings.contains(trainingCurrentUpd)) {
                copy(
                    state = TrainingState.State.COMPLETE,
                    prevState = TrainingState.State.REST,
                    trainingCurrent = trainingCurrentUpd,
                    repeatsCurrent = repeatsMax,
                    timeCurrentMillis = 0L,
                    timeTotalCurrentMillis = ((trainingTimeMaxMillis + restTimeMaxMillis) * repeatsMax) * (trainingMax - trainingCurrent)
                )
            } else {
                copy(
                    state = TrainingState.State.START,
                    prevState = null,
                    trainingCurrent = trainingCurrentUpd,
                    repeatsCurrent = 0,
                    timeCurrentMillis = 0L,
                    timeTotalCurrentMillis = ((trainingTimeMaxMillis + restTimeMaxMillis) * repeatsMax) * (trainingMax - trainingCurrent)
                )
            }
        }
    }

    private fun initTraining() {
        analytics.Funnel.track(analytics.Event.FIRST_USE)
        trainingJob?.cancel()

        trainingJob = viewModelScope.launch {
            _trainingState.value = _trainingState.value.run {
                copy(
                    timeCurrentMillis = trainingTimeMaxMillis,
                    repeatsCurrent = 1,
                    state = TrainingState.State.WORK,
                    prevState = TrainingState.State.START
                )
            }

            while (_trainingState.value.state != TrainingState.State.CANCEL) {
                delay(ONE_SECOND)
                _trainingState.value = _trainingState.value.run {
                    if (state == TrainingState.State.PAUSE) return@run this

                    val timeMillisUpd = timeCurrentMillis - ONE_SECOND
                    if (timeMillisUpd >= 0L) {
                        copy(
                            timeCurrentMillis = timeCurrentMillis - ONE_SECOND,
                            timeTotalCurrentMillis = timeTotalCurrentMillis - ONE_SECOND
                        )
                    } else {
                        when (state) {
                            TrainingState.State.WORK -> {
                                copy(
                                    timeCurrentMillis = restTimeMaxMillis,
                                    state = TrainingState.State.REST,
                                    prevState = TrainingState.State.WORK
                                )
                            }

                            TrainingState.State.REST -> {
                                val repeatsCurrentUpd = repeatsCurrent + 1
                                if (repeatsCurrentUpd <= repeatsMax) {
                                    copy(
                                        timeCurrentMillis = trainingTimeMaxMillis,
                                        repeatsCurrent = repeatsCurrentUpd,
                                        state = TrainingState.State.WORK,
                                        prevState = TrainingState.State.REST
                                    )
                                } else {
                                    trainingComplete(passTraining = trainingCurrent)
                                    dayProgressComplete()
                                    cancelTodayNotificationIOS()
                                    copy(
                                        state = TrainingState.State.COMPLETE,
                                        prevState = TrainingState.State.REST
                                    )
                                }
                            }

                            else -> copy()
                        }
                    }
                }
            }
        }
    }

    private fun trainingComplete(passTraining: Int, autoCompleted: Boolean = false) {
        val trainingMax = _trainingState.value.trainingMax

        _day.value = _day.value.run {
            val passTrainingsUpd = passTrainings.toMutableList()
            if (!passTrainingsUpd.contains(passTraining)) {
                passTrainingsUpd.add(passTraining)
            }

            copy(
                passTrainings = passTrainingsUpd,
                progress = ((passTrainingsUpd.size.toFloat() / trainingMax) * 100).toInt(),
                state = if (autoCompleted && (1..trainingMax).all { it in passTrainings }) {
                    Day.State.COMPLETED
                } else {
                    state
                },
            )
        }
        appRepository.upsert(_day.value)
    }

    private fun dayComplete() {
        if (!(1.._trainingState.value.trainingMax).all { it in _day.value.passTrainings }) return
        analytics.Funnel.track(analytics.Event.FIRST_COMPLETE)
        _day.value = _day.value.run {
            copy(
                state = Day.State.COMPLETED,
                progress = 100
            )
        }
        appRepository.upsert(_day.value)
    }

    private fun dayProgressComplete() {
        val dayProgressUpd = _dayProgress.value.run {
            val completedDaysIdsUpd = completedDaysIds.toMutableList()
            if (!completedDaysIdsUpd.contains(_day.value.id)) {
                completedDaysIdsUpd.add(_day.value.id)
            }
            copy(
                state = DayProgress.State.COMPLETED,
                completedDaysIds = completedDaysIdsUpd
            )
        }
        appRepository.upsert(dayProgressUpd)
    }

    private fun cancelTodayNotificationIOS() {
        if (getPlatform().name == Platform.Name.IOS) {
            getNotificationsPlatform().cancelTodayNotificationIOS()
        }
    }
}