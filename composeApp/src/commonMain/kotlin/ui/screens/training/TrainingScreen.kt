package ui.screens.training

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult.ActionPerformed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import data.model.Day
import data.model.TrainingState
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.completed
import kegel_multi.composeapp.generated.resources.completed_all
import kegel_multi.composeapp.generated.resources.compression_hold
import kegel_multi.composeapp.generated.resources.confirm_next_exercise
import kegel_multi.composeapp.generated.resources.diagram_breathing
import kegel_multi.composeapp.generated.resources.exercise_1
import kegel_multi.composeapp.generated.resources.exercise_2
import kegel_multi.composeapp.generated.resources.exercise_3
import kegel_multi.composeapp.generated.resources.exercise_complete
import kegel_multi.composeapp.generated.resources.exercise_time
import kegel_multi.composeapp.generated.resources.finish
import kegel_multi.composeapp.generated.resources.forward
import kegel_multi.composeapp.generated.resources.ic_back_bottom
import kegel_multi.composeapp.generated.resources.ic_back_top
import kegel_multi.composeapp.generated.resources.ic_next
import kegel_multi.composeapp.generated.resources.ic_pause
import kegel_multi.composeapp.generated.resources.ic_play
import kegel_multi.composeapp.generated.resources.pulsing_compression
import kegel_multi.composeapp.generated.resources.repetitions
import kegel_multi.composeapp.generated.resources.rest
import kegel_multi.composeapp.generated.resources.seconds
import kegel_multi.composeapp.generated.resources.start
import kegel_multi.composeapp.generated.resources.stop
import kegel_multi.composeapp.generated.resources.time_remaining
import kegel_multi.composeapp.generated.resources.yes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ui.components.Lottie
import ui.navigation.AppNavigationActions
import ui.theme.DarkGray
import ui.theme.DeepPurple
import ui.theme.LightGrayBackground
import ui.theme.MediumGray
import ui.theme.MediumLavender
import ui.theme.NeonGreen
import ui.theme.SoftLavender
import ui.theme.White
import utils.extensions.tdp
import utils.text.ResponsiveText

@Composable
fun TrainingScreen(
    navigationActions: AppNavigationActions,
    snackbarHostState: SnackbarHostState,
    id: String,
    viewModel: TrainingViewModel = koinViewModel(parameters = { parametersOf(id) }),
) {
    val coroutineScope = rememberCoroutineScope()
    val messageConfirmSnackbar = stringResource(Res.string.confirm_next_exercise)
    val messageYesSnackbar = stringResource(Res.string.yes)
    val trainingState by viewModel.trainingState.collectAsState(Dispatchers.Main)
    val dayState by viewModel.day.collectAsState(Dispatchers.Main)

    TrainingScreenContent(
        trainingName = if (
            trainingState.state == TrainingState.State.COMPLETE &&
            trainingState.trainingCurrent == trainingState.trainingMax
        ) {
            stringResource(Res.string.completed_all)
        } else {
            when (trainingState.trainingCurrent) {
                1 -> stringResource(Res.string.exercise_1).plus(stringResource(Res.string.compression_hold))
                2 -> stringResource(Res.string.exercise_2).plus(stringResource(Res.string.pulsing_compression))
                3 -> stringResource(Res.string.exercise_3).plus(stringResource(Res.string.diagram_breathing))
                else -> stringResource(Res.string.completed_all)
            }
        },
        time = " ${trainingState.timeCurrentMillis / 1000L} " + stringResource(Res.string.seconds),
        repeats = "${trainingState.repeatsCurrent}/${trainingState.repeatsMax}",
        lottie = when (trainingState.trainingCurrent) {
            1 -> "keg_v1"
            2 -> "keg_v2"
            3 -> "keg_v3"
            else -> "keg_v1"
        },
        trainingState = trainingState,
        day = dayState,
        onClickTrainingTimer = {
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.onClickTrainingTimer()
            if (trainingState.state == TrainingState.State.COMPLETE &&
                trainingState.trainingCurrent == trainingState.trainingMax
            ) {
                navigationActions.back()
            }
        },
        onClickPrevButton = {
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.onClickPrevButton()
        },
        onClickPauseButton = {
            snackbarHostState.currentSnackbarData?.dismiss()
            viewModel.onClickPauseButton()
        },
        onClickNextButton = {
            if (trainingState.trainingCurrent == trainingState.trainingMax &&
                trainingState.state != TrainingState.State.COMPLETE
            ) {
                coroutineScope.launch {
                    if (snackbarHostState.currentSnackbarData == null) {
                        val result = snackbarHostState.showSnackbar(
                            message = messageConfirmSnackbar,
                            actionLabel = messageYesSnackbar,
                            duration = SnackbarDuration.Short
                        )
                        if (result == ActionPerformed) {
                            viewModel.onClickNextButton()
                        }
                    }
                }
            } else {
                viewModel.onClickNextButton()
            }
        }
    )
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun TrainingScreenContent(
    trainingName: String,
    time: String,
    repeats: String,
    lottie: String?,
    trainingState: TrainingState,
    day: Day,
    onClickTrainingTimer: () -> Unit,
    onClickPrevButton: () -> Unit,
    onClickPauseButton: () -> Unit,
    onClickNextButton: () -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val coroutineScope = rememberCoroutineScope()
        val scrollState = rememberScrollState()
        val density = LocalDensity.current
        val maxHeight = maxHeight
        var spacedBy by remember { mutableStateOf(maxHeight * .05F) }
        var paddingTop by remember { mutableStateOf(0.dp) }
        var bytesLottie by remember { mutableStateOf(ByteArray(0)) }
        var titleTextSize by remember { mutableStateOf(0.sp) }
        var plugVisibility by remember { mutableStateOf(true) }

        LaunchedEffect(scrollState.maxValue) {
            spacedBy = if (scrollState.maxValue > 0) {
                spacedBy * .84F
            } else {
                spacedBy
            }
        }

        LaunchedEffect(lottie) {
            lottie?.let { bytesLottie = Res.readBytes("files/$it.json") }
        }

        if (!ui.theme.storeStyle) {
            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .align(Alignment.TopCenter)
                    .onGloballyPositioned { coord ->
                        with(density) { paddingTop = coord.size.height.toDp() }
                    },
                imageVector = vectorResource(Res.drawable.ic_back_top),
                contentScale = ContentScale.FillBounds,
                contentDescription = null
            )

            Image(
                modifier = Modifier
                    .size(width = maxHeight * .14F, height = maxHeight * .25F)
                    .align(Alignment.BottomStart),
                imageVector = vectorResource(Res.drawable.ic_back_bottom),
                contentDescription = null
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingTop + maxHeight * .02F)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacedBy)
        ) {
            TopProgress(
                trainingState = trainingState,
                day = day
            )

            ResponsiveText(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                text = trainingName,
                style = TextStyle(fontWeight = FontWeight.SemiBold),
                targetTextSizeHeight = (maxHeight * .05F).value.toDouble().tdp,
                color = ui.theme.Ink,
                fontSize = { titleTextSize = it },
                drawContent = {
                    coroutineScope.launch {
                        delay(500L)
                        plugVisibility = !it
                    }
                }
            )

            Lottie(
                modifier = Modifier
                    .size(143.dp, 182.dp),
                lottieFile = bytesLottie.decodeToString(),
                iterationCount = Int.MAX_VALUE
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (
                    trainingState.state == TrainingState.State.COMPLETE &&
                    trainingState.prevState == TrainingState.State.REST
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp),
                        text = stringResource(Res.string.exercise_complete),
                        fontSize = titleTextSize,
                        fontWeight = FontWeight.SemiBold,
                        color = ui.theme.Ink,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            modifier = Modifier.run {
                                val isCurrentStateRest =
                                    trainingState.state == TrainingState.State.REST
                                val isCurrentStatePauseAfterRest = trainingState.run {
                                    state == TrainingState.State.PAUSE && prevState == TrainingState.State.REST
                                }
                                val isComplete = trainingState.state == TrainingState.State.COMPLETE
                                if (isCurrentStateRest || isCurrentStatePauseAfterRest || isComplete) {
                                    fillMaxWidth(.51F)
                                } else {
                                    fillMaxWidth(.67F)
                                }
                            },
                            text = when (trainingState.state) {
                                TrainingState.State.WORK -> stringResource(Res.string.exercise_time)
                                TrainingState.State.REST -> stringResource(Res.string.rest)
                                else -> when (trainingState.prevState) {
                                    TrainingState.State.WORK -> stringResource(Res.string.exercise_time)
                                    TrainingState.State.REST -> stringResource(Res.string.rest)
                                    else -> stringResource(Res.string.exercise_time)
                                }
                            },
                            fontSize = titleTextSize,
                            fontWeight = FontWeight.SemiBold,
                            color = ui.theme.Ink,
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = time,
                            fontSize = titleTextSize,
                            fontWeight = FontWeight.SemiBold,
                            color = ui.theme.Ink
                        )
                    }
                }

                Text(
                    text = stringResource(Res.string.repetitions) + repeats,
                    fontSize = titleTextSize,
                    fontWeight = FontWeight.SemiBold,
                    color = ui.theme.Ink
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacedBy)
            ) {
                TrainingTimer(
                    modifier = Modifier.size(if (ui.theme.storeStyle) (maxHeight * .28F).coerceIn(168.dp, 268.dp) else maxHeight * .23F),
                    trainingState = trainingState,
                    onClick = onClickTrainingTimer
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(50.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrevButton(onClick = onClickPrevButton)
                    PauseButton(
                        trainingState = trainingState,
                        onClick = onClickPauseButton
                    )
                    NextButton(onClick = onClickNextButton)
                }
            }
        }

        if (plugVisibility) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun TopProgress(
    trainingState: TrainingState,
    day: Day,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp),
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(Res.string.completed),
            fontSize = 14.tdp,
            color = DarkGray,
            fontWeight = FontWeight.SemiBold
        )

        MultiColorProgressBar(
            trainingState = trainingState,
            day = day
        )

        Text(
            text = getTimerText(trainingState.timeTotalCurrentMillis),
            fontSize = 14.tdp,
            color = DarkGray,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MultiColorProgressBar(
    trainingState: TrainingState,
    day: Day,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 5.dp)
        .height(32.dp),
) {
    val backgroundColor = LightGrayBackground
    val gradientColors = listOf(SoftLavender, DeepPurple)
    val shape = RoundedCornerShape(50)

    Box(
        modifier
            .clip(shape)
            .background(backgroundColor)
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(MediumLavender, DeepPurple))
                ),
                shape = shape
            )
    ) {
        val isCompleteAllTrainings = (1..trainingState.trainingMax).all { it in day.passTrainings }
        val progress = if (isCompleteAllTrainings) {
            1F
        } else {
            day.passTrainings.size.toFloat() / trainingState.trainingMax
        }
        val animatedProgress by animateFloatAsState(
            targetValue = progress,
            animationSpec = tween(durationMillis = 500, easing = LinearEasing),
            label = "MultiColorProgressBar"
        )
        val animatedTextColor by animateColorAsState(
            targetValue = if (animatedProgress > 0.6F) White else DeepPurple,
            animationSpec = tween(durationMillis = 500),
            label = "TextColorAnimation"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction = animatedProgress)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.verticalGradient(gradientColors),
                        shape = shape
                    )
            )

            Text(
                text = if (isCompleteAllTrainings) {
                    "100%"
                } else {
                    "${day.passTrainings.size}/${trainingState.trainingMax}"
                },
                modifier = Modifier.align(Alignment.Center),
                color = animatedTextColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.tdp
            )
        }
    }
}

@Composable
private fun TrainingTimer(
    trainingState: TrainingState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.size(190.dp),
) {
    val progress = when (trainingState.state) {
        TrainingState.State.START,
        TrainingState.State.WORK,
        -> trainingState.timeCurrentMillis.toFloat() / trainingState.trainingTimeMaxMillis

        TrainingState.State.REST -> trainingState.timeCurrentMillis.toFloat() / trainingState.restTimeMaxMillis
        else -> when (trainingState.prevState) {
            TrainingState.State.WORK -> trainingState.timeCurrentMillis.toFloat() / trainingState.trainingTimeMaxMillis
            TrainingState.State.REST -> trainingState.timeCurrentMillis.toFloat() / trainingState.restTimeMaxMillis
            else -> 0F
        }
    }
    val animatedProgress by animateFloatAsState(
        targetValue = if (progress.isFinite()) (1F - progress).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "TrainingTimer"
    )

    BoxWithConstraints(modifier = modifier.clip(CircleShape)) {
        val maxHeight = maxHeight

        if (ui.theme.storeStyle) {
            val running = trainingState.state == TrainingState.State.WORK ||
                trainingState.state == TrainingState.State.REST
            val action = when (trainingState.state) {
                TrainingState.State.START, TrainingState.State.PAUSE -> Res.string.start
                TrainingState.State.COMPLETE -> if (trainingState.trainingCurrent == trainingState.trainingMax)
                    Res.string.finish else Res.string.forward
                else -> Res.string.stop
            }
            Box(
                Modifier.fillMaxSize().background(Brush.radialGradient(
                    0f to ui.theme.Graphite, .52f to ui.theme.Graphite,
                    .56f to Color(0xFF411D23), .82f to Color(0xFFA02222),
                    1f to ui.theme.Ember
                )).clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.fillMaxSize(.59f),
                    progress = { animatedProgress }, color = White,
                    strokeWidth = 2.dp, trackColor = White.copy(alpha = .18f),
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (running) {
                        Text((trainingState.timeCurrentMillis / 1000L).toString(),
                            color = White, fontSize = (maxHeight.value * .16f).sp,
                            fontWeight = FontWeight.Bold)
                    }
                    Text(stringResource(action), color = White,
                        fontSize = (maxHeight.value * (if (running) .062f else .08f)).sp,
                        fontWeight = FontWeight.SemiBold)
                }
            }
            return@BoxWithConstraints
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(maxHeight * .1F)
                .clip(CircleShape)
                .run {
                    if (
                        trainingState.state == TrainingState.State.START ||
                        trainingState.state == TrainingState.State.PAUSE
                    ) {
                        background(
                            brush = Brush.verticalGradient(listOf(MediumLavender, DeepPurple)),
                            shape = CircleShape
                        )
                    } else {
                        background(
                            color = NeonGreen,
                            shape = CircleShape
                        )
                    }
                }
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            ResponsiveText(
                modifier = Modifier.fillMaxWidth(),
                text = when (trainingState.state) {
                    TrainingState.State.START, TrainingState.State.PAUSE -> stringResource(Res.string.start)
                    TrainingState.State.COMPLETE -> {
                        if (trainingState.trainingCurrent == trainingState.trainingMax) {
                            stringResource(Res.string.finish)
                        } else {
                            stringResource(Res.string.forward)
                        }
                    }

                    else -> stringResource(Res.string.stop)
                },
                style = TextStyle(
                    fontSize = (maxHeight * .154F).value.toDouble().tdp,
                    color = White,
                    fontWeight = FontWeight.SemiBold,
                )
            )
        }

        CircularProgressIndicator(
            modifier = Modifier.fillMaxSize(),
            progress = { animatedProgress },
            strokeWidth = maxHeight * .1F,
            trackColor = when (trainingState.state) {
                TrainingState.State.START, TrainingState.State.PAUSE -> MediumLavender.copy(alpha = .4F)
                else -> NeonGreen.copy(alpha = .4F)
            },
            color = MediumGray.copy(alpha = .4F),
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp
        )
    }
}

@Composable
private fun NextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            imageVector = vectorResource(Res.drawable.ic_next),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(ui.theme.Ink),
            contentDescription = null
        )
    }
}

@Composable
private fun PrevButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier.rotate(180F),
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            imageVector = vectorResource(Res.drawable.ic_next),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(ui.theme.Ink),
            contentDescription = null
        )
    }
}

@Composable
private fun PauseButton(
    trainingState: TrainingState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.size(66.dp),
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .run {
                if (ui.theme.storeStyle) {
                    background(ui.theme.Graphite, CircleShape)
                } else if (trainingState.state == TrainingState.State.WORK) {
                    background(
                        color = NeonGreen,
                        shape = CircleShape
                    )
                } else {
                    background(
                        brush = Brush.verticalGradient(listOf(MediumLavender, DeepPurple)),
                        shape = CircleShape
                    )
                }
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            imageVector = when (trainingState.state) {
                TrainingState.State.WORK, TrainingState.State.REST -> vectorResource(Res.drawable.ic_pause)
                else -> vectorResource(Res.drawable.ic_play)
            },
            contentDescription = null
        )
    }
}

@Composable
private fun getTimerText(timeMillis: Long): String {
    val totalSeconds = timeMillis / 1000
    val minutes = (totalSeconds / 60).toInt()
    val seconds = (totalSeconds % 60).toInt()
    val secondsStr = if (seconds < 10) "0$seconds" else "$seconds"
    return pluralStringResource(
        resource = Res.plurals.time_remaining,
        quantity = minutes,
        formatArgs = arrayOf<Any>(minutes, secondsStr)
    )
}