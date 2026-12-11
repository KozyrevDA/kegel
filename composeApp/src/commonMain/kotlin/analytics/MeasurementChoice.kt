package analytics

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kegel_multi.composeapp.generated.resources.Res
import kegel_multi.composeapp.generated.resources.measurement_choice
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MeasurementChoice(onEnabled: () -> Unit = {}) {
    val read = Funnel.consent ?: return
    var enabled by remember { mutableStateOf(read()) }
    Row(
        Modifier.fillMaxWidth().toggleable(enabled, role = Role.Checkbox) {
            enabled = it
            Funnel.changeConsent(it)
            if (it) onEnabled()
        }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = enabled, onCheckedChange = null)
        Text(stringResource(Res.string.measurement_choice), Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
