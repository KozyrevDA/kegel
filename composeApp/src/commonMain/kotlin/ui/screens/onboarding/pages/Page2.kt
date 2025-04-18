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
import kegel_multi.composeapp.generated.resources.onb_notifications
import org.jetbrains.compose.resources.painterResource
import ui.theme.BrightBlue
import utils.extensions.tdp

@Composable
fun Page2(onNextPage: () -> Unit) {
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
                text = "Непрерывность имеет большое\n" +
                        "значение в упражнениях Кегеля.\n" +
                        "Поэтому вы можете включить\n" +
                        "уведомления, чтобы получать\n" +
                        "напоминания.",
                fontSize = 20.tdp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "Пользователи, которые разрешают\n" +
                        "уведомления, более успешны в достижении\n" +
                        "своих целей.",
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
                onClick = onNextPage
            ) {
                Text(
                    text = "Включить уведомления",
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
                onClick = onNextPage
            ) {
                Text(
                    text = "Позже",
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}