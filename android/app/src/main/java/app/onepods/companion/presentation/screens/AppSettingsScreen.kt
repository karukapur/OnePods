/*
    LibrePods - AirPods liberated from Apple’s ecosystem
    Copyright (C) 2025 LibrePods contributors

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

package app.onepods.companion.presentation.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import app.onepods.companion.presentation.components.rememberCallToggle
import app.onepods.companion.presentation.screens.onboarding.openAlertSettings
import android.content.Intent
import androidx.activity.compose.LocalActivity
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import app.onepods.companion.presentation.theme.onePodsFamily
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import app.onepods.companion.BuildConfig
import app.onepods.companion.R
import app.onepods.companion.presentation.components.AppInfoCard
import app.onepods.companion.presentation.components.DeviceInfoCard
import app.onepods.companion.presentation.components.StyledBottomSheet
import app.onepods.companion.presentation.components.StyledIconButton
import app.onepods.companion.presentation.components.StyledInputField
import app.onepods.companion.presentation.components.StyledList
import app.onepods.companion.presentation.components.StyledListItem
import app.onepods.companion.presentation.components.StyledSlider
import app.onepods.companion.presentation.components.StyledToggle
import app.onepods.companion.presentation.theme.DesignSystem
import app.onepods.companion.presentation.theme.LocalDesignSystem
import app.onepods.companion.presentation.theme.MaterialTypography
import app.onepods.companion.presentation.viewmodel.AppSettingsViewModel
import app.onepods.companion.utils.XposedState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSettingsScreen(
    viewModel: AppSettingsViewModel = viewModel(),
    previewNotch: () -> Unit,
    navigateToTroubleshooting: () -> Unit,
    navigateToOpenSourceLicenses: () -> Unit,
    navigateToReleaseNotesScreen: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val state by viewModel.uiState.collectAsState()

    val backdrop = rememberLayerBackdrop()

    val contactBottomSheet = remember { mutableStateOf(false) }
    val subjectState = remember { TextFieldState() }
    val descriptionState = remember { TextFieldState() }
    val subjectFocusRequester = remember { FocusRequester() }
    val descriptionFocusRequester = remember { FocusRequester() }

    val m3eEnabled = LocalDesignSystem.current == DesignSystem.Material
    val topPadding = if (m3eEnabled) app.onepods.companion.presentation.components.LocalGlassInset.current + 12.dp else WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 84.dp
    val bottomPadding = if (m3eEnabled) 0.dp else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .layerBackdrop(backdrop)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(topPadding))

        StyledList(title = stringResource(R.string.popup_animations)) {
            OngoingNotificationItem()
            if (state.connectionSuccessful || Build.VERSION.SDK_INT >= 36) {
                StyledToggle(
                    label = stringResource(R.string.show_island_popup),
                    description = stringResource(R.string.show_island_popup_description),
                    checked = state.showIslandPopup,
                    onCheckedChange = viewModel::setShowIslandPopup,
                )
                if (BuildConfig.DEBUG && state.connectionSuccessful) StyledListItem(
                    name = stringResource(R.string.preview_notch_alert),
                    description = stringResource(R.string.preview_notch_detail),
                    orientation = app.onepods.companion.presentation.components.ListItemOrientation.Vertical,
                    onClick = previewNotch
                )
                if (state.showIslandPopup) {
                    val activity = LocalActivity.current
                    if (Build.VERSION.SDK_INT >= 36) {
                        StyledListItem(name = stringResource(R.string.live_alert_preferences), onClick = {
                            context.openAlertSettings(promotion = true)
                        })
                    }
                    if (BuildConfig.DEBUG && state.connectionSuccessful) StyledListItem(name = stringResource(R.string.preview_system_alert), onClick = {
                        activity?.moveTaskToBack(true)
                        app.onepods.companion.services.ServiceManager.getService()?.showConnectionAlert()
                    })
                }
            }
            if (state.connectionSuccessful) {
                StyledToggle(
                    label = stringResource(R.string.show_bottom_sheet_popup),
                    description = stringResource(R.string.show_bottom_sheet_popup_description),
                    checked = state.showBottomSheetPopup,
                    onCheckedChange = viewModel::setShowBottomSheetPopup,
                )
            }
        }
        if (state.connectionSuccessful) {
            Spacer(modifier = Modifier.height(8.dp))
            StyledToggle(
                title = stringResource(R.string.widget),
                label = stringResource(R.string.show_phone_battery_in_widget),
                description = stringResource(R.string.show_phone_battery_in_widget_description),
                checked = state.showPhoneBatteryInWidget,
                onCheckedChange = viewModel::setShowPhoneBatteryInWidget,
            )

            Spacer(modifier = Modifier.height(16.dp))

            StyledList(title = stringResource(R.string.conversation_awareness)) {
                StyledToggle(
                    label = stringResource(R.string.conversation_awareness_pause_music),
                    description = stringResource(R.string.conversation_awareness_pause_music_description),
                    checked = state.conversationAwarenessPauseMusicEnabled,
                    onCheckedChange = viewModel::setConversationAwarenessPauseMusicEnabled,
                )

                StyledToggle(
                    label = stringResource(R.string.relative_conversation_awareness_volume),
                    description = stringResource(R.string.relative_conversation_awareness_volume_description),
                    checked = state.relativeConversationAwarenessVolumeEnabled,
                    onCheckedChange = viewModel::setRelativeConversationAwarenessVolumeEnabled,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StyledSlider(
                label = stringResource(R.string.conversation_awareness_volume),
                value = state.conversationAwarenessVolume,
                valueRange = 10f..85f,
                snapPoints = listOf(44f),
                startLabel = "10%",
                endLabel = "85%",
                onValueChange = viewModel::setConversationAwarenessVolume,
                independent = true,
            )

            Spacer(modifier = Modifier.height(16.dp))
            if (context.checkSelfPermission("android.permission.BLUETOOTH_PRIVILEGED") == PackageManager.PERMISSION_GRANTED) {
                StyledToggle(
                    title = stringResource(R.string.ear_detection),
                    label = stringResource(R.string.disconnect_when_not_wearing),
                    description = stringResource(R.string.disconnect_when_not_wearing_description),
                    checked = state.disconnectWhenNotWearing,
                    onCheckedChange = viewModel::setDisconnectWhenNotWearing,
                )
            }

            Text(
                text = stringResource(R.string.automatic_switching),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            StyledList(title = stringResource(R.string.takeover_airpods_state)) {
                StyledToggle(
                    label = stringResource(R.string.takeover_disconnected),
                    description = stringResource(R.string.takeover_disconnected_desc),
                    checked = state.takeoverWhenDisconnected,
                    onCheckedChange = viewModel::setTakeoverWhenDisconnected,
                )
                StyledToggle(
                    label = stringResource(R.string.takeover_idle),
                    description = stringResource(R.string.takeover_idle_desc),
                    checked = state.takeoverWhenIdle,
                    onCheckedChange = viewModel::setTakeoverWhenIdle,
                )
                StyledToggle(
                    label = stringResource(R.string.takeover_music),
                    description = stringResource(R.string.takeover_music_desc),
                    checked = state.takeoverWhenMusic,
                    onCheckedChange = viewModel::setTakeoverWhenMusic,
                )

                StyledToggle(
                    label = stringResource(R.string.takeover_call),
                    description = stringResource(R.string.takeover_call_desc),
                    checked = state.takeoverWhenCall,
                    onCheckedChange = viewModel::setTakeoverWhenCall,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StyledList(title = stringResource(R.string.takeover_phone_state)) {
                StyledToggle(
                    label = stringResource(R.string.takeover_ringing_call),
                    description = stringResource(R.string.takeover_ringing_call_desc),
                    checked = state.takeoverWhenRingingCall,
                    onCheckedChange = rememberCallToggle(save = viewModel::setTakeoverWhenRingingCall),
                )
                StyledToggle(
                    label = stringResource(R.string.takeover_media_start),
                    description = stringResource(R.string.takeover_media_start_desc),
                    checked = state.takeoverWhenMediaStart,
                    onCheckedChange = viewModel::setTakeoverWhenMediaStart,
                )
            }

            if (BuildConfig.DEBUG) {
                StyledToggle(
                    title = stringResource(R.string.advanced_options),
                    label = stringResource(R.string.use_alternate_head_tracking_packets),
                    description = stringResource(R.string.use_alternate_head_tracking_packets_description),
                    checked = state.useAlternateHeadTrackingPackets,
                    onCheckedChange = viewModel::setUseAlternateHeadTrackingPackets,
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.customizations_unavailable),
                    style = MaterialTypography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                )
            }
        }

        if (XposedState.isAvailable && XposedState.bluetoothScopeEnabled) {
            val restartBluetoothText = stringResource(R.string.found_offset_restart_bluetooth)
            StyledToggle(
                label = stringResource(R.string.act_as_an_apple_device) + " (${
                    stringResource(
                        R.string.requires_xposed
                    )
                })",
                description = stringResource(R.string.act_as_an_apple_device_description),
                checked = state.vendorIdHook,
                onCheckedChange = { enabled ->
                    Toast.makeText(context, restartBluetoothText, Toast.LENGTH_SHORT).show()
                    viewModel.setVendorIdHook(enabled)
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        StyledList {
            StyledListItem(
                name = stringResource(R.string.troubleshooting),
                onClick = navigateToTroubleshooting,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        StyledList(title = stringResource(R.string.contact)) {
            StyledListItem(
                name = stringResource(R.string.share_issue),
                onClick = { contactBottomSheet.value = true },
            )

            StyledListItem(
                name = stringResource(R.string.github_issues),
                onClick = {
                    val url = "https://github.com/karukapur/OnePods/issues/new?template=bug.md"
                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                    context.startActivity(intent)
                },
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        if (BuildConfig.DEBUG) {
            DeviceInfoCard()
            Spacer(modifier = Modifier.height(16.dp))
        }
        AppInfoCard(navigateToReleaseNotesScreen)

        Spacer(modifier = Modifier.height(16.dp))

        StyledListItem(
            name = stringResource(R.string.open_source_licenses),
            onClick = navigateToOpenSourceLicenses,
        )

        Spacer(modifier = Modifier.height(bottomPadding))

    }

    StyledBottomSheet(
        visible = contactBottomSheet.value,
        onDismiss = { contactBottomSheet.value = false },
        backdrop = backdrop
    ) { innerBackdrop, progress ->
        val animatedPadding = lerp(16.dp, 2.dp, progress)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = animatedPadding)
                .padding(bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StyledIconButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    backdrop = innerBackdrop,
                    onClick = { contactBottomSheet.value = false }
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.describe_your_issue),
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = onePodsFamily,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (isSystemInDarkTheme()) Color.White else Color.Black
                    )
                )
                StyledIconButton(
                    icon = Icons.AutoMirrored.Default.Send,
                    contentDescription = "Send",
                    backdrop = innerBackdrop,
                    surfaceColor = if (isSystemInDarkTheme()) Color(0xFF0091FF) else Color(0xFF0088FF),
                    iconTint = if (subjectState.text.isNotEmpty() && descriptionState.text.isNotEmpty()) Color.White else Color.Gray,
                    enabled = subjectState.text.isNotEmpty() && descriptionState.text.isNotEmpty(),
                    onClick = {
                        contactBottomSheet.value = false
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "OnePods: ${subjectState.text}")
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${descriptionState.text}" +
                                    "\n\n----------" +
                                    "\nPhone details:" +
                                    "\nMANUFACTURER: ${Build.MANUFACTURER}" +
                                    "\nMODEL: ${Build.MODEL} (${Build.PRODUCT})" +
                                    "\nDISPLAY_VERSION: ${Build.DISPLAY}" +
                                    "\nID: ${Build.ID} (SDK ${Build.VERSION.SDK_INT})" +
                                    "\nXposed enabled/active: ${XposedState.isAvailable}/${XposedState.bluetoothScopeEnabled}" +
                                    "\n\nApp details:" +
                                    "\nVERSION: ${BuildConfig.VERSION_NAME}" +
                                    "\nVERSION_CODE: ${BuildConfig.VERSION_CODE}" +
                                    "\nBUILD_TYPE: ${BuildConfig.BUILD_TYPE}"
                            )
                        }
                        context.startActivity(Intent.createChooser(intent, null))
                        subjectState.clearText()
                        descriptionState.clearText()
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            StyledInputField(
                inputState = subjectState,
                focusRequester = subjectFocusRequester,
                placeholder = stringResource(R.string.subject),
                forceApple = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            StyledInputField(
                inputState = descriptionState,
                focusRequester = descriptionFocusRequester,
                placeholder = stringResource(R.string.describe_your_issue),
                singleLine = false,
                forceApple = true
            )
        }
    }
}
