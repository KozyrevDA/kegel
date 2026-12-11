package ui.screens.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Brush
import kegel_multi.composeapp.generated.resources.completed
import kegel_multi.composeapp.generated.resources.start
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import data.model.Day
import data.model.DayProgress
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.complete_previous_day
import kegel_multi.composeapp.generated.resources.day
import kegel_multi.composeapp.generated.resources.days_in_a_row
import kegel_multi.composeapp.generated.resources.duration
import kegel_multi.composeapp.generated.resources.freeze_day_question
import kegel_multi.composeapp.generated.resources.ic_current_day
import kegel_multi.composeapp.generated.resources.ic_day_close
import kegel_multi.composeapp.generated.resources.ic_flame_keggle
import kegel_multi.composeapp.generated.resources.ic_power_keggle
import kegel_multi.composeapp.generated.resources.ic_timer_keggle
import kegel_multi.composeapp.generated.resources.strength
import kegel_multi.composeapp.generated.resources.yes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import ui.navigation.AppNavigationActions
import ui.theme.DividerGray
import ui.theme.EmeraldGreen
import ui.theme.LightPeriwinkle
import ui.theme.MangoOrange
import ui.theme.NeonGreen
import ui.theme.PaleBlue
import ui.theme.ScarletRed
import ui.theme.SoftCream
import ui.theme.SoftPeach
import ui.theme.White
import utils.extensions.tdp

@Composable
fun MapScreen(
    navigationActions: AppNavigationActions,
    snackbarHostState: SnackbarHostState,
    viewModel: MapViewModel = koinViewModel(),
) {
    val coroutineScope = rememberCoroutineScope()
    val messageHintCloseDaySnackbar = stringResource(Res.string.complete_previous_day)
    val messageHintFrozenSnackbar = stringResource(Res.string.freeze_day_question)
    val messageYesSnackbar = stringResource(Res.string.yes)
    val daysState by viewModel.days.collectAsState(Dispatchers.Main)
    val daysProgressWeekState by viewModel.daysProgressWeek.collectAsState(Dispatchers.Main)
    val dayInRowCountState by viewModel.dayInRowCount.collectAsState(Dispatchers.Main)
    val strengthState by viewModel.strength.collectAsState(Dispatchers.Main)
    val durationState by viewModel.duration.collectAsState(Dispatchers.Main)

    LaunchedEffect(Unit) {
        viewModel.update()
    }

    MapScreenContent(
        days = daysState,
        daysProgressWeek = daysProgressWeekState,
        dayInRowCount = dayInRowCountState,
        strength = strengthState,
        duration = durationState,
        onClick = { day ->
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.isNeedSub(day) { result ->
                if (result) {
                    navigationActions.navigateToSubscriptionScreen()
                } else {
                    navigationActions.navigateToTrainingScreen(day.id)
                }
            }
        },
        onClickCloseDay = {
            snackbarHostState.currentSnackbarData?.dismiss()
            coroutineScope.launch {
                if (snackbarHostState.currentSnackbarData == null) {
                    snackbarHostState.showSnackbar(message = messageHintCloseDaySnackbar)
                }
            }
        },
        onClickFrozen = { dayProgress ->
            coroutineScope.launch {
                if (snackbarHostState.currentSnackbarData == null) {
                    val result = snackbarHostState.showSnackbar(
                        message = messageHintFrozenSnackbar,
                        actionLabel = messageYesSnackbar,
                        withDismissAction = true,
                        duration = SnackbarDuration.Short
                    )

                    if (result == ActionPerformed) {
                        viewModel.onClickFrozen(dayProgress)
                    }
                }
            }
        }
    )
}

@Composable
private fun MapScreenContent(
    days: List<Day>,
    daysProgressWeek: List<DayProgress>,
    dayInRowCount: Int,
    strength: Int,
    duration: Long,
    onClick: (Day) -> Unit,
    onClickCloseDay: () -> Unit,
    onClickFrozen: (DayProgress) -> Unit,
    modifier: Modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp),
) {
    val durationMinutes = if (duration == 0L) {
        duration
    } else {
        duration / 60_000F
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardMap(
                modifier = Modifier.weight(1f).height(104.dp),
                value = dayInRowCount.toString(),
                text = stringResource(Res.string.days_in_a_row),
                color = SoftCream,
                icon = vectorResource(Res.drawable.ic_flame_keggle)
            )
            CardMap(
                modifier = Modifier.weight(1f).height(104.dp),
                value = strength.toString(),
                text = stringResource(Res.string.strength),
                color = LightPeriwinkle,
                icon = vectorResource(Res.drawable.ic_power_keggle)
            )
            CardMap(
                modifier = Modifier.weight(1f).height(104.dp),
                value = durationMinutes.toString(),
                text = stringResource(Res.string.duration),
                color = PaleBlue,
                icon = vectorResource(Res.drawable.ic_timer_keggle)
            )
        }
        DaysLine(
            daysProgressWeek = daysProgressWeek,
            onClickFrozen = onClickFrozen
        )

        DaysMap(
            week = daysProgressWeek,
            days = days,
            onClick = onClick,
            onClickCloseDay = onClickCloseDay
        )
    }
}

@Composable
private fun CardMap(
    value: String,
    text: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier.size(110.dp, 100.dp),
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color = color)
    ) {
        Image(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 8.dp),
            imageVector = icon,
            contentDescription = null
        )

        Text(
            modifier = Modifier.align(Alignment.Center),
            text = value,
            fontSize = 28.tdp,
            fontWeight = FontWeight.Bold
        )

        Text(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp),
            text = text,
            fontSize = 13.tdp
        )
    }
}

@Composable
private fun DaysLine(
    daysProgressWeek: List<DayProgress>,
    onClickFrozen: (DayProgress) -> Unit,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(60.dp),
) {
    val shape = RoundedCornerShape(15.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(color = SoftPeach, shape = shape)
            .border(border = BorderStroke(1.dp, DividerGray), shape = shape),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        daysProgressWeek.forEach { dayProgress ->
            DaysLineItem(
                dayProgress = dayProgress,
                onClickFrozen = onClickFrozen
            )
        }
    }
}

@Composable
private fun DaysLineItem(
    dayProgress: DayProgress,
    onClickFrozen: (DayProgress) -> Unit,
    modifier: Modifier = Modifier.size(38.dp),
) {
    when (dayProgress.state) {
        DayProgress.State.NONE -> {
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .background(
                        color = Color.Transparent,
                        shape = CircleShape
                    )
                    .run {
                        if (dayProgress.type == DayProgress.Type.CURRENT) {
                            border(
                                border = BorderStroke(1.dp, MangoOrange),
                                shape = CircleShape
                            ).clickable { onClickFrozen(dayProgress) }
                        } else this
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayProgress.dayOfMonth.toString(),
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.SemiBold,
                    color = MangoOrange
                )
            }
        }

        DayProgress.State.SKIPPED -> {
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .run {
                        if (dayProgress.type == DayProgress.Type.PAST) {
                            background(
                                color = ScarletRed,
                                shape = CircleShape
                            )
                        } else {
                            background(
                                color = Color.Transparent,
                                shape = CircleShape
                            )
                        }
                    }
                    .run {
                        if (dayProgress.type == DayProgress.Type.CURRENT) {
                            background(
                                color = Color.Transparent,
                                shape = CircleShape
                            ).border(
                                border = BorderStroke(1.dp, MangoOrange),
                                shape = CircleShape
                            ).clickable { onClickFrozen(dayProgress) }
                        } else this
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayProgress.dayOfMonth.toString(),
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (dayProgress.type == DayProgress.Type.PAST) White else MangoOrange
                )
            }
        }

        DayProgress.State.FROZEN -> {
            Box(
                modifier = Modifier.size(38.dp, 52.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    imageVector = vectorResource(Res.drawable.ic_current_day),
                    contentDescription = null
                )

                Text(
                    modifier = Modifier.padding(top = 8.dp),
                    text = dayProgress.dayOfMonth.toString(),
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.SemiBold,
                    color = White
                )
            }
        }

        DayProgress.State.COMPLETED -> {
            Box(
                modifier = modifier
                    .clip(CircleShape)
                    .run {
                        if (dayProgress.type == DayProgress.Type.CURRENT) {
                            border(
                                border = BorderStroke(1.dp, MangoOrange),
                                shape = CircleShape
                            ).clickable { onClickFrozen(dayProgress) }
                        } else {
                            background(
                                color = NeonGreen,
                                shape = CircleShape
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dayProgress.dayOfMonth.toString(),
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (dayProgress.type == DayProgress.Type.PAST) White else MangoOrange
                )
            }
        }
    }
}

@Composable
private fun DaysMap(
    week: List<DayProgress>,
    days: List<Day>,
    onClick: (Day) -> Unit,
    onClickCloseDay: () -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    val lastOpenDayNumber = days.lastOrNull { it.state == Day.State.OPEN }?.number ?: 0
    val lazyListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (lastOpenDayNumber - 2).coerceAtLeast(0)
    )
    if (ui.theme.storeStyle) {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "weekly-plan") {
                val nextDay = days.firstOrNull { it.state == Day.State.OPEN }
                ui.screens.plan.WeeklyPlanCard(week, onWorkout = nextDay?.let { { onClick(it) } })
            }
            item(key = "training-guide") { ui.screens.plan.TrainingGuideCard() }
            itemsIndexed(days, key = { _, day -> day.id }) { _, day ->
                WorkoutCard(day, onClick, onClickCloseDay)
            }
        }
        return
    }

    val dayOffsets = remember(days.size) { List(days.size) { (-30..30).random().dp } }

    LaunchedEffect(Unit) {
        if ((0..4).all { it != lastOpenDayNumber }) {
            lazyListState.scrollToItem(lastOpenDayNumber - 2)
        }
    }

    LazyColumn(
        modifier = modifier,
        state = lazyListState,
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        itemsIndexed(days) { index, day ->
            val dayOffsetX = dayOffsets[index]

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .offset(x = dayOffsetX, y = 2.dp)
                        .background(
                            color = Color.Black.copy(alpha = .01F),
                            shape = CircleShape
                        )
                        .shadow(
                            elevation = if (day.state == Day.State.CLOSE) 2.dp else 6.dp,
                            shape = CircleShape
                        )
                )

                DayCircle(
                    day = day,
                    dayOffsetX = dayOffsetX,
                    onClick = onClick,
                    onClickCloseDay = onClickCloseDay
                )
            }
        }
    }
}

@Composable
private fun DayCircle(
    modifier: Modifier = Modifier.size(100.dp),
    day: Day,
    dayOffsetX: Dp,
    onClick: (Day) -> Unit,
    onClickCloseDay: () -> Unit,
) {
    val shape = CircleShape

    Box(
        modifier = modifier
            .offset(x = dayOffsetX)
            .clip(shape = shape)
            .run {
                when (day.state) {
                    Day.State.CLOSE -> clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClickCloseDay
                    )

                    Day.State.OPEN -> clickable { onClick(day) }
                    Day.State.COMPLETED -> this
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (day.state == Day.State.CLOSE) {
            Image(
                modifier = Modifier.fillMaxSize(),
                imageVector = vectorResource(Res.drawable.ic_day_close),
                contentDescription = null
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
                    .clip(shape)
                    .background(color = NeonGreen, shape = shape),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${day.progress}%",
                    fontSize = 23.tdp,
                    color = White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(Res.string.day).plus(" ${day.number}"),
                    fontSize = 15.tdp,
                    color = White
                )
            }

            CircularProgressIndicator(
                modifier = Modifier.fillMaxSize(),
                progress = { day.progress / 100F },
                strokeWidth = 5.dp,
                trackColor = Color.Transparent,
                color = EmeraldGreen,
                strokeCap = StrokeCap.Butt,
                gapSize = 0.dp
            )
        }
    }
}
@Composable
private fun WorkoutCard(day: Day, onClick: (Day) -> Unit, onLocked: () -> Unit) {
    val open = day.state == Day.State.OPEN
    val locked = day.state == Day.State.CLOSE
    val shape = RoundedCornerShape(22.dp)
    val progress = day.progress.coerceIn(0, 100)
    Row(
        modifier = Modifier.fillMaxWidth().clip(shape)
            .background(Brush.horizontalGradient(listOf(
                if (open) Color(0xFF402328) else ui.theme.Graphite, Color(0xFF191B21)
            )))
            .border(1.dp, if (open) ui.theme.Ember else DividerGray, shape)
            .clickable(enabled = open || locked) { if (locked) onLocked() else onClick(day) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                modifier = Modifier.fillMaxSize(), progress = { progress / 100f },
                strokeWidth = 4.dp, trackColor = Color(0xFF444751),
                color = ui.theme.Coral, strokeCap = StrokeCap.Round
            )
            if (locked) {
                Image(vectorResource(Res.drawable.ic_day_close), null, Modifier.size(36.dp))
            } else {
                Text("$progress%", fontSize = 14.tdp, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.day) + " " + day.number,
                color = if (locked) ui.theme.Mist else White,
                fontSize = 21.tdp, fontWeight = FontWeight.Bold)
            if (open) {
                Text(stringResource(Res.string.start),
                    modifier = Modifier.background(ui.theme.Ember, RoundedCornerShape(50))
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.tdp)
            } else if (!locked) {
                Text(stringResource(Res.string.completed), color = ui.theme.Mist)
            }
        }
    }
}
