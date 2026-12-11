package ui.screens.onboarding.pages

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.app_icon
import kegel_multi.composeapp.generated.resources.enter
import kegel_multi.composeapp.generated.resources.go
import kegel_multi.composeapp.generated.resources.goal_harder_erections
import kegel_multi.composeapp.generated.resources.goal_longer_sex
import kegel_multi.composeapp.generated.resources.goal_stronger_orgasms
import kegel_multi.composeapp.generated.resources.have_account
import kegel_multi.composeapp.generated.resources.health_line
import kegel_multi.composeapp.generated.resources.kegel_recommender
import kegel_multi.composeapp.generated.resources.mayo_clinic
import kegel_multi.composeapp.generated.resources.men_health
import kegel_multi.composeapp.generated.resources.nhs
import kegel_multi.composeapp.generated.resources.start_with_u_goal
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import ui.components.WhiteBlueButton
import ui.theme.BrightBlue
import utils.extensions.tdp

@Composable
fun Page0(
    goal: Int?,
    onNextPage: (result: Int) -> Unit,
) {
    var selected by remember { mutableStateOf(goal) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                modifier = Modifier.padding(top = 12.dp).size(76.dp).clip(RoundedCornerShape(20.dp)),
                painter = painterResource(Res.drawable.app_icon),
                contentDescription = null
            )

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.kegel_recommender),
                fontSize = 18.tdp,
                fontWeight = FontWeight.Medium,
                color = ui.theme.Ink,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LogoClinic(painter = painterResource(Res.drawable.nhs))
                LogoClinic(painter = painterResource(Res.drawable.men_health))
                LogoClinic(painter = painterResource(Res.drawable.mayo_clinic))
                LogoClinic(painter = painterResource(Res.drawable.health_line))
            }

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.start_with_u_goal),
                fontSize = 20.tdp,
                fontWeight = FontWeight.Medium,
                color = ui.theme.Ink,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WhiteBlueButton(
                    text = stringResource(Res.string.goal_stronger_orgasms),
                    isSelected = selected == 1,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 1) null else 1 }
                )

                WhiteBlueButton(
                    text = stringResource(Res.string.goal_longer_sex),
                    isSelected = selected == 2,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 2) null else 2 }
                )

                WhiteBlueButton(
                    text = stringResource(Res.string.goal_harder_erections),
                    isSelected = selected == 3,
                    textSize = 16.tdp,
                    onClick = { selected = if (selected == 3) null else 3 }
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(top = 20.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            analytics.MeasurementChoice { analytics.Funnel.step(0) }
            Button(
                modifier = Modifier.size(320.dp, 55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrightBlue,
                    contentColor = Color.White
                ),
                enabled = selected != null,
                onClick = { selected?.let { onNextPage(it) } }
            ) {
                Text(
                    text = stringResource(Res.string.go),
                    fontSize = 20.tdp,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(Res.string.have_account),
                    fontSize = 14.tdp,
                    fontWeight = FontWeight.Medium,
                    color = ui.theme.Ink,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = buildAnnotatedString {
                        append(stringResource(Res.string.enter))
                        withLink(LinkAnnotation.Url("")) {
                            append("")
                        }
                    },
                    fontSize = 14.tdp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.tertiary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RowScope.LogoClinic(painter: Painter) {
    Image(
        painter = painter,
        contentDescription = null,
        modifier = Modifier
            .weight(1F)
            .height(52.dp)
            .background(Color.White, RoundedCornerShape(10.dp)).padding(4.dp)
    )
}