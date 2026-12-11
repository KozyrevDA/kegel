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
import kegel_multi.composeapp.generated.resources.level_high
import kegel_multi.composeapp.generated.resources.level_low
import kegel_multi.composeapp.generated.resources.level_medium
import kegel_multi.composeapp.generated.resources.level_very_high
import kegel_multi.composeapp.generated.resources.rate_your_sex_drive
import org.jetbrains.compose.resources.stringResource
import ui.components.WhiteBlueButton
import utils.extensions.tdp

@Composable
fun Page9(
    rateYourSexDrive: Int?,
    onNextPage: (result: Int) -> Unit,
) {
    var selected by remember { mutableStateOf(rateYourSexDrive) }

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(Res.string.rate_your_sex_drive),
        fontSize = 24.tdp,
        fontWeight = FontWeight.Medium,
        color = ui.theme.Ink,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(40.dp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        WhiteBlueButton(
            text = stringResource(Res.string.level_low),
            isSelected = selected == 1,
            textSize = 16.tdp,
            onClick = {
                selected = 1
                onNextPage(1)
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.level_medium),
            isSelected = selected == 2,
            textSize = 16.tdp,
            onClick = {
                selected = 2
                onNextPage(2)
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.level_high),
            isSelected = selected == 3,
            textSize = 16.tdp,
            onClick = {
                selected = 3
                onNextPage(3)
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.level_very_high),
            isSelected = selected == 4,
            textSize = 16.tdp,
            onClick = {
                selected = 4
                onNextPage(4)
            }
        )
    }
}