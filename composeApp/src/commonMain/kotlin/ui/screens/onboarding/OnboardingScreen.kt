package ui.screens.onboarding

import BackHandlerNavigation
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import data.model.OnboardingData
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.ic_back_arrow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import ui.navigation.AppNavigationActions
import ui.screens.onboarding.pages.Page0
import ui.screens.onboarding.pages.Page1
import ui.screens.onboarding.pages.Page10
import ui.screens.onboarding.pages.Page11
import ui.screens.onboarding.pages.Page12
import ui.screens.onboarding.pages.Page13
import ui.screens.onboarding.pages.Page14
import ui.screens.onboarding.pages.Page15
import ui.screens.onboarding.pages.Page16
import ui.screens.onboarding.pages.Page17
import ui.screens.onboarding.pages.Page18
import ui.screens.onboarding.pages.Page19
import ui.screens.onboarding.pages.Page2
import ui.screens.onboarding.pages.Page3
import ui.screens.onboarding.pages.Page4
import ui.screens.onboarding.pages.Page5
import ui.screens.onboarding.pages.Page6
import ui.screens.onboarding.pages.Page7
import ui.screens.onboarding.pages.Page8
import ui.screens.onboarding.pages.Page9
import ui.theme.DeepIndigo
import ui.theme.PurpleAccent
import utils.extensions.tdp

@Composable
fun OnboardingScreen(
    navigationActions: AppNavigationActions,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val coroutineScope = rememberCoroutineScope()
    val onboardingDataState by viewModel.onboardingData.collectAsState(Dispatchers.Main)

    LaunchedEffect(onboardingDataState.currentPage) {
        if (onboardingDataState.currentPage >= 20) {
            viewModel.saveOnboardingData()
            navigationActions.navigateToCreatePlanScreen(popUpTo = true)
        }
    }

    BackHandlerNavigation {
        if (onboardingDataState.currentPage == 0) {
            navigationActions.back()
        } else {
            viewModel.updateOnboardingData(
                onboardingDataState.copy(currentPage = onboardingDataState.currentPage - 1)
            )
        }
    }

    OnboardingScreenContent(
        currentPage = if (onboardingDataState.currentPage < 20) {
            onboardingDataState.currentPage
        } else {
            onboardingDataState.maxPages
        },
        maxPages = onboardingDataState.maxPages,
        onboardingData = onboardingDataState,
        onPrevPage = {
            viewModel.updateOnboardingData(
                onboardingDataState.copy(currentPage = onboardingDataState.currentPage - 1)
            )
        },
        onNextPage = {
            coroutineScope.launch {
                delay(500L)
                viewModel.updateOnboardingData(it.copy(currentPage = it.currentPage + 1))
            }
        }
    )
}

@Composable
private fun OnboardingScreenContent(
    currentPage: Int,
    maxPages: Int,
    onboardingData: OnboardingData,
    onPrevPage: () -> Unit,
    onNextPage: (OnboardingData) -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (currentPage > 0) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProgressBar(progress = currentPage.toFloat() / maxPages.toFloat())

                Text(
                    modifier = Modifier.align(Alignment.End),
                    text = "$currentPage/$maxPages",
                    fontSize = 16.tdp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .align(Alignment.Start)
                    .clickable(onClick = onPrevPage),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    imageVector = vectorResource(Res.drawable.ic_back_arrow),
                    contentDescription = null
                )
            }
        }

        when (currentPage) {
            0 -> Page0(
                goal = onboardingData.goal,
                onNextPage = { onNextPage(onboardingData.copy(goal = it)) }
            )

            1 -> Page1(
                age = onboardingData.age,
                onNextPage = { onNextPage(onboardingData.copy(age = it)) }
            )

            2 -> Page2(
                bodyType = onboardingData.bodyType,
                onNextPage = { onNextPage(onboardingData.copy(bodyType = it)) }
            )

            3 -> Page3(onNextPage = { onNextPage(onboardingData) })

            4 -> Page4(
                haveYouHeard = onboardingData.haveYouHeard,
                onNextPage = { onNextPage(onboardingData.copy(haveYouHeard = it)) }
            )

            5 -> Page5(
                questionErection = onboardingData.questionErection,
                onNextPage = { onNextPage(onboardingData.copy(questionErection = it)) }
            )

            6 -> Page6(
                usedErectionPills = onboardingData.usedErectionPills,
                onNextPage = { onNextPage(onboardingData.copy(usedErectionPills = it)) }
            )

            7 -> Page7(onNextPage = { onNextPage(onboardingData.copy(onbNotifications = it)) })

            8 -> Page8(
                prematureEjaculation = onboardingData.prematureEjaculation,
                onNextPage = { onNextPage(onboardingData.copy(prematureEjaculation = it)) }
            )

            9 -> Page9(
                rateYourSexDrive = onboardingData.rateYourSexDrive,
                onNextPage = { onNextPage(onboardingData.copy(rateYourSexDrive = it)) }
            )

            10 -> Page10(
                ratePleasureOrgasm = onboardingData.ratePleasureOrgasm,
                onNextPage = { onNextPage(onboardingData.copy(ratePleasureOrgasm = it)) }
            )

            11 -> Page11(
                rateYourSleep = onboardingData.rateYourSleep,
                onNextPage = { onNextPage(onboardingData.copy(rateYourSleep = it)) }
            )

            12 -> Page12(
                followingHabitsHave = onboardingData.followingHabitsHave,
                onNextPage = { onNextPage(onboardingData.copy(followingHabitsHave = it)) })

            13 -> Page13(
                rateLevelStress = onboardingData.rateLevelStress,
                onNextPage = { onNextPage(onboardingData.copy(rateLevelStress = it)) }
            )

            14 -> Page14(
                takeAntidepressants = onboardingData.takeAntidepressants,
                onNextPage = { onNextPage(onboardingData.copy(takeAntidepressants = it)) }
            )

            15 -> Page15(
                oftenWatchPorn = onboardingData.oftenWatchPorn,
                onNextPage = { onNextPage(onboardingData.copy(oftenWatchPorn = it)) }
            )

            16 -> Page16(
                questionFrequentUrination = onboardingData.questionFrequentUrination,
                onNextPage = { onNextPage(onboardingData.copy(questionFrequentUrination = it)) }
            )

            17 -> Page17(
                questionIncontinence = onboardingData.questionIncontinence,
                onNextPage = { onNextPage(onboardingData.copy(questionIncontinence = it)) }
            )

            18 -> Page18(
                questionDigestiveIssues = onboardingData.questionDigestiveIssues,
                onNextPage = { onNextPage(onboardingData.copy(questionDigestiveIssues = it)) }
            )

            19 -> Page19(
                questionConstipation = onboardingData.questionConstipation,
                onNextPage = { onNextPage(onboardingData.copy(questionConstipation = it)) }
            )
        }
    }
}

@Composable
private fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    val shape = RoundedCornerShape(50)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600),
        label = "top_progress_animation"
    )

    Box(modifier = modifier.height(8.dp)) {
        Box(
            modifier = modifier
                .fillMaxHeight()
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(listOf(PurpleAccent, DeepIndigo)),
                    shape = shape
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(1.dp)
                .background(
                    color = MaterialTheme.colorScheme.background,
                    shape = shape
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(PurpleAccent, DeepIndigo)))
        )
    }
}