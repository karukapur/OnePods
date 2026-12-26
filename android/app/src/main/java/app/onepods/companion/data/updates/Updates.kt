package app.onepods.companion.data.updates


import androidx.compose.runtime.Composable
import app.onepods.companion.R
import app.onepods.companion.presentation.screens.AirPodsSettingsScreenPreviewMaterial

val updates = listOf(
        UpdateItem(
            titleRes = R.string.app_name,
            descriptionRes = R.string.update_m3e_description,
            demoComposeable = @Composable {
                AirPodsSettingsScreenPreviewMaterial()
            }
        ),
    )
