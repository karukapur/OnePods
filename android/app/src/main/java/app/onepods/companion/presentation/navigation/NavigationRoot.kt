package app.onepods.companion.presentation.navigation
import androidx.compose.ui.unit.dp

import android.content.Intent
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import app.onepods.companion.presentation.overlays.NotchPreview
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.util.Consumer
import com.kyant.backdrop.backdrops.LayerBackdrop
import app.onepods.companion.R
import app.onepods.companion.presentation.MaterialIcons
import app.onepods.companion.presentation.components.StyledIconButton
import app.onepods.companion.presentation.components.StyledScaffold
import app.onepods.companion.presentation.theme.DesignSystem
import app.onepods.companion.presentation.theme.LocalDesignSystem
import app.onepods.companion.presentation.viewmodel.AirPodsViewModel

internal const val ACTION_OPEN_DASHBOARD = "app.onepods.companion.OPEN_DASHBOARD"

@Composable
fun NavigationRoot(
    showReleaseNotes: Boolean = false,
    updatesShown: () -> Unit = {},
    showOnboarding: Boolean = false,
    onboardingComplete: () -> Unit = {},
    airPodsViewModel: AirPodsViewModel
) {
    val backStack = remember {
        mutableStateListOf(
            when {
                showOnboarding -> Screen.Onboarding
                showReleaseNotes -> Screen.ReleaseNotes
                else -> Screen.AirPodsSettings
            }
        )
    }

    var preview by remember { mutableStateOf(false) }
    fun openDashboard() {
        preview = false
        val dashboard = backStack.indexOf(Screen.AirPodsSettings)
        if (dashboard >= 0) backStack.removeRange(dashboard + 1, backStack.size)
    }

    // A cold launch already starts on the dashboard. A warm launch may be in a submenu.
    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity) {
        val listener = Consumer<Intent> { intent ->
            if (intent.action == ACTION_OPEN_DASHBOARD) openDashboard()
        }
        activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }
    val haze = rememberHazeState()
    Box(Modifier.fillMaxSize()) {
        Box(if (preview) Modifier.hazeSource(haze) else Modifier) {
            AppNavGraph(
                showReleaseNotes = showReleaseNotes,
                updatesShown = updatesShown,
                showOnboarding = showOnboarding,
                onboardingComplete = onboardingComplete,
                backStack = backStack,
                airPodsViewModel = airPodsViewModel,
                previewNotch = { preview = true },
            )
        }
        if (preview) {
            NotchPreview(
                state = airPodsViewModel.uiState.collectAsState().value,
                haze = haze,
                request = airPodsViewModel::requestAlertMode,
                dismiss = { preview = false },
                openDashboard = ::openDashboard,
            )
        }
    }
}

@Composable
internal fun ScreenScaffold(
    currentScreen: Screen,
    backStack: SnapshotStateList<Screen>,
    airPodsViewModel: AirPodsViewModel,
    content: @Composable () -> Unit,
) {
    val state by airPodsViewModel.uiState.collectAsState()

    val m3eEnabled = LocalDesignSystem.current == DesignSystem.Material

    val title = when (currentScreen) {
        Screen.Onboarding -> ""
        Screen.AirPodsSettings -> if (state.isLocallyConnected) state.deviceName else stringResource(R.string.app_name)
        Screen.Accessibility -> stringResource(R.string.accessibility)
        Screen.AdaptiveStrength -> stringResource(R.string.customize_adaptive_audio)
        Screen.AppSettings -> stringResource(R.string.settings)
        Screen.Equalizer -> stringResource(R.string.equalizer)
        Screen.HeadTracking -> stringResource(R.string.head_tracking)
        Screen.HearingAid -> stringResource(R.string.hearing_aid)
        Screen.HearingAidAdjustments -> stringResource(R.string.adjustments)
        Screen.HearingProtection -> stringResource(R.string.hearing_protection)
        is Screen.LongPress -> currentScreen.bud
        Screen.OpenSourceLicenses -> stringResource(R.string.open_source_licenses)
        Screen.Rename -> stringResource(R.string.name)
        Screen.TransparencyCustomization -> stringResource(R.string.customize_transparency_mode)
        Screen.Troubleshooting -> stringResource(R.string.troubleshooting)
        Screen.UpdateHearingTest -> stringResource(R.string.update_hearing_test)
        Screen.VersionInfo -> stringResource(R.string.version)
        is Screen.CallControl -> currentScreen.action
        Screen.MicrophoneSettings -> stringResource(R.string.microphone_mode)
        Screen.ReleaseNotes -> ""
    }

    val actionButtons = when (currentScreen) {
        Screen.AirPodsSettings -> listOf<@Composable (backdrop: LayerBackdrop) -> Unit>(
                { scaffoldBackdrop ->
                    if (m3eEnabled) {
                        app.onepods.companion.presentation.components.GlassAction(
                            onClick = { backStack.add(Screen.AppSettings) }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "settings",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        StyledIconButton(
                            onClick = { backStack.add(Screen.AppSettings) },
                            icon = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            backdrop = scaffoldBackdrop
                        )
                    }
                }
            )
        Screen.HeadTracking -> listOf<@Composable (backdrop: LayerBackdrop) -> Unit>(
            { scaffoldBackdrop ->
                if (m3eEnabled) {
                    FilledTonalIconToggleButton(
                        checked = state.headTrackingActive,
                        onCheckedChange = { if (it) airPodsViewModel.startHeadTracking() else airPodsViewModel.stopHeadTracking() },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp),
                        shape = androidx.compose.foundation.shape.CircleShape
                    ) {
                        Icon(
                            imageVector = if (state.headTrackingActive) MaterialIcons.pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    StyledIconButton(
                        onClick = {
                            if (!state.headTrackingActive) {
                                airPodsViewModel.startHeadTracking()
                                Log.d("HeadTrackingScreen", "Head tracking started")
                            } else {
                                airPodsViewModel.stopHeadTracking()
                                Log.d("HeadTrackingScreen", "Head tracking stopped")
                            }
                        },
                        icon = if (state.headTrackingActive) MaterialIcons.pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.headTrackingActive) "Pause" else "Play",
                        backdrop = scaffoldBackdrop
                    )
                }
            }
        )
        else -> listOf()
    }

    val connectedDashboard = currentScreen == Screen.AirPodsSettings && state.isLocallyConnected
    StyledScaffold(
        visible = currentScreen.showTopBar,
        floating = connectedDashboard || currentScreen == Screen.AppSettings,
        overArtwork = connectedDashboard,
        title = title,
        showBackButton = currentScreen != backStack.first(),
        onNavigateBack = {
            if (backStack.size > 1 && backStack.last() == currentScreen) {
                backStack.removeAt(backStack.lastIndex)
            }
        },
        actionButtons = actionButtons,
        content = content,
    )
}
