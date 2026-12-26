package app.onepods.companion.presentation.screens.onboarding


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.onepods.companion.R
import app.onepods.companion.presentation.components.AppInfoCard
import app.onepods.companion.presentation.components.DeviceInfoCard
import app.onepods.companion.presentation.components.StyledListItem

@Composable
fun NotSupportedPage(
    bypassCompatibilityCheck: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(42.dp)
            )
            .clip(RoundedCornerShape(42.dp))
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier)
            Text(
                text = stringResource(R.string.not_compatible_update),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.not_compatitble_description),
                style = MaterialTheme.typography.bodyMedium,
            )
            DeviceInfoCard()
            AppInfoCard()
            StyledListItem(
                name = stringResource(R.string.bypass_compatibility_check),
                onClick = bypassCompatibilityCheck
            )
            Spacer(modifier = Modifier)
        }
    }
}
