package ui.screens.plan

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.ic_check_kegle
import kegel_multi.composeapp.generated.resources.kegel_plan_analyzing
import kegel_multi.composeapp.generated.resources.kegel_plan_choosing_exercises
import kegel_multi.composeapp.generated.resources.kegel_plan_creating
import kegel_multi.composeapp.generated.resources.kegel_plan_done
import kegel_multi.composeapp.generated.resources.kegel_plan_scheduling
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import ui.navigation.AppNavigationActions
import ui.theme.CloudyLilac
import ui.theme.DeepIndigo
import ui.theme.PurpleAccent
import utils.extensions.tdp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CreatePlanScreen(
    navigationActions: AppNavigationActions,
    viewModel: CreatePlanViewModel = koinViewModel(),
) {
    if (ui.theme.storeStyle) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            WeeklyPlanCard(onContinue = {
                analytics.Funnel.track(analytics.Event.PLAN)
                navigationActions.navigateToSubscriptionScreen(popUpTo = true)
            })
        }
        return
    }
    CreatePlanScreenContent(
        onNextPage = {
            analytics.Funnel.track(analytics.Event.PLAN)
            navigationActions.navigateToSubscriptionScreen(popUpTo = true)
        }
    )
}

@Composable
private fun CreatePlanScreenContent(
    onNextPage: () -> Unit,
    modifier: Modifier = Modifier
        .fillMaxSize()
        .padding(top = 20.dp)
        .padding(horizontal = 16.dp),
) {
    var progress by remember { mutableIntStateOf(0) }
    var delay by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (progress < 100) {
            delay = Random.nextInt(500, if (Random.nextFloat() >= .9F) 2000 else 800)
            val randomProgress = Random.nextInt(4, 21)
            if (progress + randomProgress < 100) {
                progress += randomProgress
                delay(delay.toLong())
            } else {
                progress = 100
            }
        }

        if (progress >= 100) {
            delay(2000L)
            onNextPage()
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.kegel_plan_creating),
            fontSize = 20.tdp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(50.dp))

        Box(
            modifier = Modifier.size(198.dp),
            contentAlignment = Alignment.Center
        ) {
            val totalDots = 16
            val animatedProgress = remember { Animatable(0F) }

            LaunchedEffect(progress) {
                val durationMillis = if (progress < 100) 800 else 0

                animatedProgress.animateTo(
                    targetValue = progress / 100F,
                    animationSpec = tween(durationMillis = durationMillis)
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val radius = size.minDimension / 2.2F
                val visibleDots = (totalDots * animatedProgress.value).toInt()

                for (i in 0 until totalDots) {
                    val angle = (2 * PI / totalDots) * i - PI / 2
                    val x = center.x + radius * cos(angle).toFloat()
                    val y = center.y + radius * sin(angle).toFloat()

                    if (i < visibleDots) {
                        drawCircle(
                            brush = Brush.horizontalGradient(listOf(PurpleAccent, DeepIndigo)),
                            radius = size.width * .05F,
                            center = Offset(x, y)
                        )
                    }
                }
            }

            Text(
                text = "$progress%",
                fontSize = 36.tdp,
                fontWeight = FontWeight.Medium,
                color = DeepIndigo
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        PlanStepsPanel(progress)
    }
}

@Composable
private fun PlanStepsPanel(
    progress: Int,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 26.dp),
) {
    Column(modifier = modifier) {
        PlanStepRow(
            text = stringResource(Res.string.kegel_plan_analyzing),
            isDone = progress >= 25
        )
        PlanStepRow(
            text = stringResource(Res.string.kegel_plan_choosing_exercises),
            isDone = progress >= 50
        )
        PlanStepRow(
            text = stringResource(Res.string.kegel_plan_scheduling),
            isDone = progress >= 75
        )
        PlanStepRow(
            text = stringResource(Res.string.kegel_plan_done),
            isDone = progress >= 100
        )
    }
}

@Composable
private fun PlanStepRow(
    text: String,
    isDone: Boolean,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    Row(
        modifier = modifier.padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(shape = CircleShape)
                .background(color = CloudyLilac, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Image(
                    imageVector = vectorResource(Res.drawable.ic_check_kegle),
                    contentDescription = null
                )
            }
        }

        Spacer(modifier = Modifier.width(15.dp))

        Text(
            text = text,
            fontSize = 20.tdp,
            fontWeight = FontWeight.Medium
        )
    }
}