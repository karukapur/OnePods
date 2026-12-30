package app.onepods.companion.presentation.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.onepods.companion.R
import app.onepods.companion.presentation.components.BatteryShell
import app.onepods.companion.presentation.components.glassEdge

@Composable
internal fun PrivacyPolicyPage(back: () -> Unit, next: () -> Unit) {
    SetupPage(stringResource(R.string.privacy_policy), back, stringResource(R.string.i_agree), next) {
        BatteryShell(Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Lock, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.setup_private), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.setup_no_tracking), textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium)
        }
        val shape = RoundedCornerShape(20.dp)
        Surface(Modifier.fillMaxWidth().glassEdge(shape, .31f), shape = shape) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                PolicySection(R.string.setup_data, R.string.setup_data_detail)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PolicySection(R.string.setup_access, R.string.setup_access_detail)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PolicySection(R.string.setup_reports, R.string.setup_reports_detail)
            }
        }
        Text(stringResource(R.string.setup_updated), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PolicySection(title: Int, detail: Int) {
    Column(Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Text(stringResource(detail), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
