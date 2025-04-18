package ui.screens.onboarding.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import kegel_multi.composeapp.generated.resources.ic_warn
import org.jetbrains.compose.resources.vectorResource
import ui.components.WhiteBlueButton
import utils.extensions.tdp

@Composable
fun Page3(onNextPage: () -> Unit) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = "Вы когда-нибудь слышали о\n" +
                "тренировки мышц Кегеля или\n" +
                "мышц тазового дна?",
        fontSize = 20.tdp,
        fontWeight = FontWeight.Medium,
        color = Color.Black,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        var selected by remember { mutableStateOf("") }

        WhiteBlueButton(
            modifier = Modifier
                .weight(1F)
                .fillMaxHeight(),
            text = "Нет",
            isSelected = selected == "Нет",
            onClick = {
                if (selected != "") return@WhiteBlueButton
                selected = "Нет"
                onNextPage()
            }
        )

        WhiteBlueButton(
            modifier = Modifier
                .weight(1F)
                .fillMaxHeight(),
            text = "Да",
            isSelected = selected == "Да",
            onClick = {
                if (selected != "") return@WhiteBlueButton
                selected = "Да"
                onNextPage()
            }
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            imageVector = vectorResource(Res.drawable.ic_warn),
            contentDescription = null
        )

        Text(
            text = "Мышцы тазового дна (ТД) - это мышцы,\n" +
                    "которые удерживают ваши репродуктивные\n" +
                    "органы, кишечник и мочевой пузырь.\n" +
                    "Они начинаются от основания пениса и\n" +
                    "поднимаются к копчику. Эти упражнения\n" +
                    "используются для укрепления группы мышц\n" +
                    "(ТД).",
            fontSize = 15.tdp,
            fontWeight = FontWeight.Normal,
            color = Color.Black
        )
    }
}