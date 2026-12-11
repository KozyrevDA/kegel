package ui.screens.plan

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import ui.theme.Coral
import ui.theme.Graphite
import ui.theme.White

private val topics = listOf(
    Res.string.learn_find to Res.string.learn_find_text,
    Res.string.learn_rest to Res.string.learn_rest_text,
    Res.string.learn_pain to Res.string.learn_pain_text
)

@Composable
internal fun TrainingGuideCard() {
    var open by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    val links = LocalUriHandler.current
    Card(colors = CardDefaults.cardColors(containerColor = Graphite, contentColor = White)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            TextButton(onClick = { open = !open }) {
                Text(stringResource(Res.string.learn_title), color = Coral, style = MaterialTheme.typography.titleMedium)
            }
            if (open) {
                topics.forEachIndexed { index, (question, answer) ->
                    TextButton(onClick = { selected = if (selected == index) -1 else index }) {
                        Text(stringResource(question), color = White)
                    }
                    if (selected == index) {
                        Text(stringResource(answer), modifier = Modifier.padding(horizontal = 12.dp))
                    }
                }
                TextButton(onClick = {
                    links.openUri("https://www.mskcc.org/cancer-care/patient-education/pelvic-floor-muscle-kegel-exercises-males")
                }) {
                    Text(stringResource(Res.string.learn_source), color = Coral)
                }
            }
        }
    }
}
