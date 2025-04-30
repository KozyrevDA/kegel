package ui.screens.onboarding.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.later
import kegel_multi.composeapp.generated.resources.notification_need_desc
import kegel_multi.composeapp.generated.resources.notification_need_title
import kegel_multi.composeapp.generated.resources.onb_notifications
import kegel_multi.composeapp.generated.resources.turn_on_notifications
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import ui.theme.BrightBlue
import utils.extensions.tdp

@Composable
fun Page7(onNextPage: (result: Int) -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            Image(
                painter = painterResource(Res.drawable.onb_notifications),
                contentDescription = null
            )

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.notification_need_title),
                fontSize = 20.tdp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.notification_need_desc),
                fontSize = 16.tdp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(
                modifier = Modifier.size(320.dp, 55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightBlue,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                onClick = { onNextPage(1) }
            ) {
                Text(
                    text = stringResource(Res.string.turn_on_notifications),
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                modifier = Modifier.size(320.dp, 55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.Black
                ),
                onClick = { onNextPage(0) }
            ) {
                Text(
                    text = stringResource(Res.string.later),
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}