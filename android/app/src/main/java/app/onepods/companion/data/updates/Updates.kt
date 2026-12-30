package app.onepods.companion.data.updates

import androidx.compose.runtime.Composable
import app.onepods.companion.R
import app.onepods.companion.presentation.screens.AirPodsSettingsScreenPreviewMaterial
import app.onepods.companion.presentation.screens.EqualizerScreenPreviewApple
import app.onepods.companion.presentation.screens.EqualizerScreenPreviewMaterial
import app.onepods.companion.presentation.theme.DesignSystem
import app.onepods.companion.presentation.theme.LocalDesignSystem

val updates = listOf(
        UpdateItem(
            titleRes = R.string.material3e,
            descriptionRes = R.string.update_m3e_description,
            demoComposeable = @Composable {
                AirPodsSettingsScreenPreviewMaterial()
            }
        ),
        UpdateItem(
            titleRes = R.string.equalizer,
            descriptionRes = R.string.update_equalizer_description,
            demoComposeable = @Composable {
                when (LocalDesignSystem.current) {
                    DesignSystem.Apple -> {
                        EqualizerScreenPreviewApple()
                    }
                    DesignSystem.Material -> {
                        EqualizerScreenPreviewMaterial()
                    }
                }
            }
        ),
    )
