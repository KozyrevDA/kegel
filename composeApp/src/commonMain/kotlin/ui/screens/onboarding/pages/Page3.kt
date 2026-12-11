package ui.screens.onboarding.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.develop_science
import kegel_multi.composeapp.generated.resources.many_men
import kegel_multi.composeapp.generated.resources.more_five_million_part1
import kegel_multi.composeapp.generated.resources.more_five_million_part2
import kegel_multi.composeapp.generated.resources.more_five_million_part3
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import ui.components.ContinueButton
import utils.extensions.tdp

@Composable
fun Page3(onNextPage: () -> Unit) {
    val density = LocalDensity.current
    var paddingBottom by remember { mutableStateOf(0.dp) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = paddingBottom + 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = buildAnnotatedString {
                    append(stringResource(Res.string.more_five_million_part1))
                    withStyle(style = SpanStyle(background = MaterialTheme.colorScheme.secondary)) {
                        append(stringResource(Res.string.more_five_million_part2))
                    }
                    append(stringResource(Res.string.more_five_million_part3))
                },
                fontSize = 24.tdp,
                fontWeight = FontWeight.Medium,
                color = ui.theme.Ink,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.develop_science),
                fontSize = 18.tdp,
                fontWeight = FontWeight.Medium,
                color = ui.theme.Ink,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            Image(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1F),
                painter = painterResource(Res.drawable.many_men),
                contentScale = ContentScale.Fit,
                contentDescription = null
            )
        }

        ContinueButton(
            modifier = Modifier
                .padding(12.dp)
                .size(320.dp, 55.dp)
                .align(Alignment.BottomCenter)
                .onGloballyPositioned { coord ->
                    paddingBottom = with(density) { coord.size.height.toDp() + 12.dp }
                },
            onClick = onNextPage
        )
    }
}