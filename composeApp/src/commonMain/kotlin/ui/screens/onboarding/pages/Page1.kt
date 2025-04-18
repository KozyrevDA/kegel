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
import ui.components.WhiteBlueButton
import utils.extensions.tdp

@Composable
fun Page1(onNextPage: () -> Unit) {
    var selected by remember { mutableStateOf("") }

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = "Выберите возрастной\nдиапазон",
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
            text = "18-30",
            isSelected = selected == "18-30",
            onClick = {
                if (selected != "") return@WhiteBlueButton
                selected = "18-30"
                onNextPage()
            }
        )

        WhiteBlueButton(
            text = "31-55",
            isSelected = selected == "31-55",
            onClick = {
                if (selected != "") return@WhiteBlueButton
                selected = "31-55"
                onNextPage()
            }
        )

        WhiteBlueButton(
            text = "55+",
            isSelected = selected == "55+",
            onClick = {
                if (selected != "") return@WhiteBlueButton
                selected = "55+"
                onNextPage()
            }
        )
    }
}