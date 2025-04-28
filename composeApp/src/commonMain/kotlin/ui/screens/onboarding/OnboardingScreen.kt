package ui.screens.onboarding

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.ic_back_arrow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.vectorResource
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
fun OnboardingScreen(navigationActions: AppNavigationActions) {
    val coroutineScope = rememberCoroutineScope()
    val maxPages = 19
    var currentPage by remember { mutableStateOf(0) }

    LaunchedEffect(currentPage) {
        if (currentPage >= 20) {
            navigationActions.navigateToCreatePlanScreen(popUpTo = true)
        }
    }

    OnboardingScreenContent(
        currentPage = currentPage,
        maxPages = maxPages,
        onPrevPage = { currentPage-- },
        onNextPage = {
            coroutineScope.launch {
                delay(500L)
                currentPage++
            }
        }
    )
}

@Composable
private fun OnboardingScreenContent(
    currentPage: Int,
    maxPages: Int,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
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
            0 -> Page0(onNextPage = onNextPage)
            1 -> Page1(onNextPage = onNextPage)
            2 -> Page2(onNextPage = onNextPage)
            3 -> Page3(onNextPage = onNextPage)
            4 -> Page4(onNextPage = onNextPage)
            5 -> Page5(onNextPage = onNextPage)
            6 -> Page6(onNextPage = onNextPage)
            7 -> Page7(onNextPage = onNextPage)
            8 -> Page8(onNextPage = onNextPage)
            9 -> Page9(onNextPage = onNextPage)
            10 -> Page10(onNextPage = onNextPage)
            11 -> Page11(onNextPage = onNextPage)
            12 -> Page12(onNextPage = onNextPage)
            13 -> Page13(onNextPage = onNextPage)
            14 -> Page14(onNextPage = onNextPage)
            15 -> Page15(onNextPage = onNextPage)
            16 -> Page16(onNextPage = onNextPage)
            17 -> Page17(onNextPage = onNextPage)
            18 -> Page18(onNextPage = onNextPage)
            19 -> Page19(onNextPage = onNextPage)
        }
    }
}

@Composable
private fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    val shape = RoundedCornerShape(50)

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
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(PurpleAccent, DeepIndigo)))
        )
    }
}