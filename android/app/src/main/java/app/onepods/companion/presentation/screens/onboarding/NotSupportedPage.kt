package app.onepods.companion.presentation.screens.onboarding

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.onepods.companion.R
import app.onepods.companion.presentation.components.AppInfoCard
import app.onepods.companion.presentation.components.DeviceInfoCard

@Composable
internal fun NotSupportedPage(back: () -> Unit, next: () -> Unit) {
    SetupPage(stringResource(R.string.not_supported), back,
        stringResource(R.string.bypass_compatibility_check), next) {
        Text(stringResource(R.string.not_compatible_update))
        Text(stringResource(R.string.not_compatitble_description))
        DeviceInfoCard()
        AppInfoCard()
    }
}
