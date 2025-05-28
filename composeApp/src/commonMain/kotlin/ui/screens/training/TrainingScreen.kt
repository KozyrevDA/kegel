package ui.screens.training

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.completed
import kegel_multi.composeapp.generated.resources.exercise_time
import kegel_multi.composeapp.generated.resources.ic_back_bottom
import kegel_multi.composeapp.generated.resources.ic_back_top
import kegel_multi.composeapp.generated.resources.ic_next
import kegel_multi.composeapp.generated.resources.ic_pause
import kegel_multi.composeapp.generated.resources.repetitions
import kegel_multi.composeapp.generated.resources.seconds_30
import kegel_multi.composeapp.generated.resources.start
import kegel_multi.composeapp.generated.resources.stop
import kegel_multi.composeapp.generated.resources.time_remaining
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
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
import kotlin.random.Random

@Composable
fun TrainingScreen(
    navigationActions: AppNavigationActions,
    viewModel: TrainingViewModel = koinViewModel(),
) {
    TrainingScreenContent(
        trainingName = "Упражнение 1: Сжатие и удержание",
        time = stringResource(Res.string.seconds_30),
        repeats = "0/3",
        lottie = "keg_v1"
    )
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun TrainingScreenContent(
    trainingName: String,
    time: String,
    repeats: String,
    lottie: String?,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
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

        LaunchedEffect(Unit) {
            lottie?.let { bytesLottie = Res.readBytes("files/$it.json") }
        }

        LaunchedEffect(Unit) {
            delay(900)
            plugVisibility = false
        }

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingTop + maxHeight * .02F)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacedBy)
        ) {
            TopProgress(progress = Random.nextInt(101))

            ResponsiveText(
                modifier = Modifier.fillMaxWidth(),
                text = trainingName,
                style = TextStyle(fontWeight = FontWeight.SemiBold),
                targetTextSizeHeight = (maxHeight * .05F).value.toDouble().tdp,
                color = Color.Black,
                fontSize = { titleTextSize = it }
            )

            Lottie(
                modifier = Modifier
                    .size(113.dp, 152.dp),
                lottieFile = bytesLottie.decodeToString(),
                iterationCount = Int.MAX_VALUE
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.exercise_time) + time,
                    fontSize = titleTextSize,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Text(
                    text = stringResource(Res.string.repetitions) + repeats,
                    fontSize = titleTextSize,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacedBy)
            ) {
                TrainingTimer(
                    modifier = Modifier.size(maxHeight * .23F),
                    progress = Random.nextInt(101), isEnabled = true
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(50.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrevButton()
                    PauseButton(isEnabled = false)
                    NextButton()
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
    progress: Int,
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

        MultiColorProgressBar(progress = progress)

        Text(
            text = stringResource(Res.string.time_remaining),
            fontSize = 14.tdp,
            color = Color.DarkGray,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MultiColorProgressBar(
    progress: Int,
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
        val animatedProgress by animateFloatAsState(
            targetValue = progress / 100F,
            animationSpec = tween(durationMillis = 500),
            label = "MultiColorProgressBar"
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
                text = "$progress%",
                modifier = Modifier.align(Alignment.Center),
                color = White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.tdp
            )
        }
    }
}

@Composable
private fun TrainingTimer(
    progress: Int,
    isEnabled: Boolean,
    modifier: Modifier = Modifier.size(190.dp),
) {
    BoxWithConstraints(modifier = modifier.clip(CircleShape)) {
        val maxHeight = maxHeight

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .padding(maxHeight * .1F)
                .run {
                    if (isEnabled) {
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
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isEnabled) {
                    stringResource(Res.string.stop)
                } else {
                    stringResource(Res.string.start)
                },
                fontSize = (maxHeight * .154F).value.toDouble().tdp,
                color = White,
                fontWeight = FontWeight.SemiBold
            )
        }

        CircularProgressIndicator(
            modifier = Modifier.fillMaxSize(),
            progress = { progress / 100F },
            strokeWidth = maxHeight * .1F,
            trackColor = if (isEnabled) {
                NeonGreen.copy(alpha = .4F)
            } else {
                MediumLavender.copy(alpha = .4F)
            },
            color = MediumGray.copy(alpha = .4F),
            strokeCap = StrokeCap.Butt,
            gapSize = 0.dp
        )
    }
}

@Composable
private fun NextButton(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier,
        imageVector = vectorResource(Res.drawable.ic_next),
        contentDescription = null
    )
}

@Composable
private fun PrevButton(modifier: Modifier = Modifier.rotate(180F)) {
    Image(
        modifier = modifier,
        imageVector = vectorResource(Res.drawable.ic_next),
        contentDescription = null
    )
}

@Composable
private fun PauseButton(
    isEnabled: Boolean,
    modifier: Modifier = Modifier.size(66.dp),
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .run {
                if (isEnabled) {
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
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            imageVector = vectorResource(Res.drawable.ic_pause),
            contentDescription = null
        )
    }
}