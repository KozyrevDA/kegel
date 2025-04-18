package ui.screens.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import ui.screens.onboarding.pages.Page1
import ui.screens.onboarding.pages.Page2
import ui.screens.onboarding.pages.Page3
import ui.theme.DeepIndigo
import ui.theme.PurpleAccent
import utils.extensions.tdp

@Composable
fun OnboardingScreen(navigationActions: AppNavigationActions) {
    val coroutineScope = rememberCoroutineScope()
    val maxPages = 18
    var currentPage by remember { mutableStateOf(1) }

    OnboardingScreenContent(
        currentPage = currentPage,
        maxPages = maxPages,
        onNextPage = {
            coroutineScope.launch {
                delay(1000L)
                currentPage++
            }
        }
    )
}

@Composable
private fun OnboardingScreenContent(
    currentPage: Int,
    maxPages: Int,
    onNextPage: () -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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

        Image(
            modifier = Modifier.align(Alignment.Start),
            imageVector = vectorResource(Res.drawable.ic_back_arrow),
            contentDescription = null
        )

        when (currentPage) {
            1 -> Page1(onNextPage = onNextPage)
            2 -> Page2(onNextPage = onNextPage)
            3 -> Page3(onNextPage = onNextPage)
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