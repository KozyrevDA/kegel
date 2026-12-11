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
import kegel_multi.composeapp.generated.resources.frequent_urination_desc
import kegel_multi.composeapp.generated.resources.ic_warn
import kegel_multi.composeapp.generated.resources.no
import kegel_multi.composeapp.generated.resources.question_frequent_urination
import kegel_multi.composeapp.generated.resources.yes
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import ui.components.WhiteBlueButton
import utils.extensions.tdp
import utils.extensions.toBoolean

@Composable
fun Page16(
    questionFrequentUrination: Int?,
    onNextPage: (result: Int) -> Unit,
) {
    var selected by remember { mutableStateOf(questionFrequentUrination?.toBoolean()) }

    Text(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(Res.string.question_frequent_urination),
        fontSize = 20.tdp,
        fontWeight = FontWeight.Medium,
        color = ui.theme.Ink,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        WhiteBlueButton(
            modifier = Modifier
                .weight(1F)
                .fillMaxHeight(),
            text = stringResource(Res.string.no),
            isSelected = selected == false,
            textSize = 16.tdp,
            onClick = {
                selected = false
                onNextPage(0)
            }
        )

        WhiteBlueButton(
            modifier = Modifier
                .weight(1F)
                .fillMaxHeight(),
            text = stringResource(Res.string.yes),
            isSelected = selected == true,
            textSize = 16.tdp,
            onClick = {
                selected = true
                onNextPage(1)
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
            text = stringResource(Res.string.frequent_urination_desc),
            fontSize = 15.tdp,
            fontWeight = FontWeight.Normal,
            color = ui.theme.Ink
        )
    }
}