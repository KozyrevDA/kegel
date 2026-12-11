package ui.screens.onboarding.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.following_habits_have
import kegel_multi.composeapp.generated.resources.habit_alcohol
import kegel_multi.composeapp.generated.resources.habit_fast_food
import kegel_multi.composeapp.generated.resources.habit_none
import kegel_multi.composeapp.generated.resources.habit_screen_time
import kegel_multi.composeapp.generated.resources.habit_smoking
import kegel_multi.composeapp.generated.resources.habit_sugar
import org.jetbrains.compose.resources.stringResource
import ui.components.ContinueButton
import ui.components.WhiteBlueButton
import utils.extensions.tdp

@Composable
fun Page12(
    followingHabitsHave: Int?,
    onNextPage: (result: Int) -> Unit,
) {
    val density = LocalDensity.current
    var paddingBottom by remember { mutableStateOf(0.dp) }
    val scrollState = rememberScrollState()
    var selected by remember { mutableStateOf(followingHabitsHave) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingBottom + 1.dp)
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.following_habits_have),
                fontSize = 24.tdp,
                fontWeight = FontWeight.Medium,
                color = ui.theme.Ink,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                WhiteBlueButton(
                    text = stringResource(Res.string.habit_none),
                    isSelected = selected == 1,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 1) null else 1 }
                )

                WhiteBlueButton(
                    text = stringResource(Res.string.habit_smoking),
                    isSelected = selected == 2,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 2) null else 2 }
                )

                WhiteBlueButton(
                    text = stringResource(Res.string.habit_alcohol),
                    isSelected = selected == 3,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 3) null else 3 }
                )

                WhiteBlueButton(
                    text = stringResource(Res.string.habit_sugar),
                    isSelected = selected == 4,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 4) null else 4 }
                )

                WhiteBlueButton(
                    text = stringResource(Res.string.habit_fast_food),
                    isSelected = selected == 5,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 5) null else 5 }
                )

                WhiteBlueButton(
                    text = stringResource(Res.string.habit_screen_time),
                    isSelected = selected == 6,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 6) null else 6 }
                )

                Spacer(modifier = Modifier.height(52.dp))
            }
        }

        ContinueButton(
            modifier = Modifier
                .padding(12.dp)
                .size(320.dp, 55.dp)
                .align(Alignment.BottomCenter)
                .onGloballyPositioned { coord ->
                    paddingBottom = with(density) {
                        coord.size.height.toDp() + 12.dp
                    }
                },
            isActive = selected != null && selected != 1,
            onClick = { selected?.let { onNextPage(it) } }
        )
    }
}