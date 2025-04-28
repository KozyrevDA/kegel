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
import kegel_multi.composeapp.generated.resources.age_range_18_30
import kegel_multi.composeapp.generated.resources.age_range_31_55
import kegel_multi.composeapp.generated.resources.age_range_over_55
import kegel_multi.composeapp.generated.resources.choose_age
import org.jetbrains.compose.resources.stringResource
import ui.components.WhiteBlueButton
import utils.extensions.tdp

@Composable
fun Page1(onNextPage: () -> Unit) {
    var selected by remember { mutableStateOf<Int?>(null) }

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(Res.string.choose_age),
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
            text = stringResource(Res.string.age_range_18_30),
            isSelected = selected == 1,
            onClick = {
                if (selected == null) {
                    selected = 1
                    onNextPage()
                }
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.age_range_31_55),
            isSelected = selected == 2,
            onClick = {
                if (selected == null) {
                    selected = 2
                    onNextPage()
                }
            }
        )

        WhiteBlueButton(
            text = stringResource(Res.string.age_range_over_55),
            isSelected = selected == 3,
            onClick = {
                if (selected == null) {
                    selected = 3
                    onNextPage()
                }
            }
        )
    }
}