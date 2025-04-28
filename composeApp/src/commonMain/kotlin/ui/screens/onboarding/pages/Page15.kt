package ui.screens.onboarding.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.frequency_daily
import kegel_multi.composeapp.generated.resources.frequency_monthly
import kegel_multi.composeapp.generated.resources.frequency_never
import kegel_multi.composeapp.generated.resources.frequency_several_per_week
import kegel_multi.composeapp.generated.resources.often_watch_porn
import org.jetbrains.compose.resources.stringResource
import ui.components.WhiteBlueButton
import utils.extensions.tdp

@Composable
fun Page15(onNextPage: () -> Unit) {
    var selected by remember { mutableStateOf<Int?>(null) }

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(Res.string.often_watch_porn),
        fontSize = 24.tdp,
        fontWeight = FontWeight.Medium,
        color = Color.Black,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(40.dp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        WhiteBlueButton(
            text = stringResource(Res.string.frequency_daily),
            isSelected = selected == 1,
            textSize = 16.tdp,
            onClick = {
                if (selected == null) {
                    selected = 1
                    onNextPage()
                }
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.frequency_several_per_week),
            isSelected = selected == 2,
            textSize = 16.tdp,
            onClick = {
                if (selected == null) {
                    selected = 2
                    onNextPage()
                }
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.frequency_monthly),
            isSelected = selected == 3,
            textSize = 16.tdp,
            onClick = {
                if (selected == null) {
                    selected = 3
                    onNextPage()
                }
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.frequency_never),
            isSelected = selected == 4,
            textSize = 16.tdp,
            onClick = {
                if (selected == null) {
                    selected = 4
                    onNextPage()
                }
            }
        )
    }
}