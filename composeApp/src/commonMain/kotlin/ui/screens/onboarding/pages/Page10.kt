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
import kegel_multi.composeapp.generated.resources.rate_pleasure_orgasm
import kegel_multi.composeapp.generated.resources.satisfaction_dissatisfied
import kegel_multi.composeapp.generated.resources.satisfaction_fully_satisfied
import kegel_multi.composeapp.generated.resources.satisfaction_moderately_satisfied
import org.jetbrains.compose.resources.stringResource
import ui.components.WhiteBlueButton
import utils.extensions.tdp

@Composable
fun Page10(onNextPage: () -> Unit) {
    var selected by remember { mutableStateOf<Int?>(null) }

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(Res.string.rate_pleasure_orgasm),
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
            text = stringResource(Res.string.satisfaction_dissatisfied),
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
            text = stringResource(Res.string.satisfaction_moderately_satisfied),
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
            text = stringResource(Res.string.satisfaction_fully_satisfied),
            isSelected = selected == 3,
            textSize = 16.tdp,
            onClick = {
                if (selected == null) {
                    selected = 3
                    onNextPage()
                }
            }
        )
    }
}