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

@file:OptIn(ExperimentalEncodingApi::class)

package app.onepods.companion.presentation.screens

// import app.onepods.companion.utils.RadareOffsetFinder
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import app.onepods.companion.data.BluetoothStatus
import androidx.activity.compose.LocalActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import android.annotation.SuppressLint
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import dev.chrisbanes.haze.rememberHazeState
import dev.chrisbanes.haze.hazeSource
import app.onepods.companion.presentation.components.BatteryShell
import app.onepods.companion.presentation.components.LocalGlassInset
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.highlight.Highlight
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import app.onepods.companion.R
import app.onepods.companion.bluetooth.AACPManager
import app.onepods.companion.bluetooth.ATTHandles
import app.onepods.companion.data.AirPodsPro3
import app.onepods.companion.data.Capability
import app.onepods.companion.presentation.MaterialIcons
import app.onepods.companion.presentation.components.AboutCard
import app.onepods.companion.presentation.components.AudioSettings
import app.onepods.companion.presentation.components.BatteryView
import app.onepods.companion.presentation.components.CallControlSettings
import app.onepods.companion.presentation.components.ConnectionSettings
import app.onepods.companion.presentation.components.HearingHealthSettings
import app.onepods.companion.presentation.components.MaterialButtonStyle
import app.onepods.companion.presentation.components.NoiseControlSettings
import app.onepods.companion.presentation.components.PressAndHoldSettings
import app.onepods.companion.presentation.components.StyledButton
import app.onepods.companion.presentation.components.StyledListItem
import app.onepods.companion.presentation.components.StyledToggle
import app.onepods.companion.presentation.theme.DesignSystem
import app.onepods.companion.presentation.theme.OnePodsTheme
import app.onepods.companion.presentation.theme.LocalDesignSystem
import app.onepods.companion.presentation.viewmodel.AirPodsUiState
import app.onepods.companion.presentation.viewmodel.AirPodsViewModel
import app.onepods.companion.presentation.viewmodel.demoState
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.math.min

@Composable
fun AirPodsSettingsRoute(
    viewModel: AirPodsViewModel,
    navigateToRename: () -> Unit,
    navigateToHearingProtection: () -> Unit,
    navigateToHearingAid: () -> Unit,
    navigateToLeftLongPress: () -> Unit,
    navigateToRightLongPress: () -> Unit,
    navigateToAdaptiveStrength: () -> Unit,
    navigateToEqualizer: () -> Unit,
    navigateToHeadTracking: () -> Unit,
    navigateToAccessibility: () -> Unit,
    navigateToVersion: () -> Unit,
    navigateToTroubleshooting: () -> Unit,
    navigateToCallControlScreen: (action: String) -> Unit,
    navigateToMicrophoneSettings: () -> Unit
) {
    val owner = LocalActivity.current as? LifecycleOwner
    DisposableEffect(owner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshBluetooth()
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    val state by viewModel.uiState.collectAsState()

    val m3eEnabled = LocalDesignSystem.current == DesignSystem.Material
    val topPadding = if (m3eEnabled) LocalGlassInset.current + 8.dp else WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 84.dp
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp

    Box (
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        AirPodsSettingsScreen(
            state = state,

            topPadding = topPadding,
            bottomPadding = bottomPadding,

            setControlCommandInt = viewModel::setControlCommandInt,
            setControlCommandBoolean = viewModel::setControlCommandBoolean,
//        setControlCommandValue = viewModel::setControlCommandValue,
            setControlCommandByte = viewModel::setControlCommandByte,

            setATTCharacteristicValue = viewModel::setATTCharacteristicValue,

            onAutomaticEarDetectionChanged = viewModel::setAutomaticEarDetectionEnabled,
            onAutomaticConnectionChanged = viewModel::setAutomaticConnectionEnabled,
            setDynamicEndOfCharge = viewModel::setDynamicEndOfCharge,
            setOffListeningMode = viewModel::setOffListeningMode,
            disconnect = viewModel::disconnect,

            navigateToRename = navigateToRename,
            navigateToHearingProtection = navigateToHearingProtection,
            navigateToHearingAid = navigateToHearingAid,
            navigateToLeftLongPress = navigateToLeftLongPress,
            navigateToRightLongPress = navigateToRightLongPress,
            navigateToAdaptiveStrength = navigateToAdaptiveStrength,
            navigateToEqualizer = navigateToEqualizer,
            navigateToHeadTracking = navigateToHeadTracking,
            navigateToAccessibility = navigateToAccessibility,
            navigateToVersion = navigateToVersion,
            navigateToTroubleshooting = navigateToTroubleshooting,
            navigateToCallControlScreen = navigateToCallControlScreen,
            navigateToMicrophoneSettings = navigateToMicrophoneSettings,

            activateDemoMode = viewModel::activateDemoMode,
            reconnectAfterReverse = viewModel::reconnectAfterReverse,
            enableResult = viewModel::bluetoothEnableResult,
            reconnectFromSavedMac = viewModel::reconnectFromSavedMac
        )
    }
}

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@SuppressLint("MissingPermission", "UnspecifiedRegisterReceiverFlag")
@Composable
fun AirPodsSettingsScreen(
        state: AirPodsUiState,

        topPadding: Dp = 16.dp,
        bottomPadding: Dp = 16.dp,

        setControlCommandInt: (AACPManager.Companion.ControlCommandIdentifiers, Int) -> Unit,
        setControlCommandBoolean: (AACPManager.Companion.ControlCommandIdentifiers, Boolean) -> Unit,
//        setControlCommandValue: (AACPManager.Companion.ControlCommandIdentifiers, ByteArray) -> Unit,
        setControlCommandByte: (AACPManager.Companion.ControlCommandIdentifiers, Byte) -> Unit,
        setATTCharacteristicValue: (ATTHandles, ByteArray) -> Unit,

        onAutomaticEarDetectionChanged: (Boolean) -> Unit,
        onAutomaticConnectionChanged: (Boolean) -> Unit,
        setDynamicEndOfCharge: (Boolean) -> Unit,
        setOffListeningMode: (Boolean) -> Unit,
        disconnect: () -> Unit,

        navigateToRename: () -> Unit,
        navigateToHearingProtection: () -> Unit,
        navigateToHearingAid: () -> Unit,
        navigateToLeftLongPress: () -> Unit,
        navigateToRightLongPress: () -> Unit,
        navigateToAdaptiveStrength: () -> Unit,
        navigateToEqualizer: () -> Unit,
        navigateToHeadTracking: () -> Unit,
        navigateToAccessibility: () -> Unit,
        navigateToVersion: () -> Unit,
        navigateToTroubleshooting: () -> Unit,
        navigateToCallControlScreen: (action: String) -> Unit,
        navigateToMicrophoneSettings: () -> Unit,

        activateDemoMode: () -> Unit,
        reconnectFromSavedMac: () -> Unit,
        enableResult: (Boolean) -> Unit = {},
        reconnectAfterReverse: () -> Unit = {},
) {
    val sharedPreferences = LocalContext.current.getSharedPreferences("settings", MODE_PRIVATE)
    var deviceName by remember {
        mutableStateOf(
            TextFieldValue(
                sharedPreferences.getString("name", state.deviceName).toString()
            )
        )
    }

    val nameChangeListener = remember {
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "name") {
                deviceName =
                    TextFieldValue(sharedPreferences.getString("name", "AirPods Pro").toString())
            }
        }
    }

    DisposableEffect(Unit) {
        sharedPreferences.registerOnSharedPreferenceChangeListener(nameChangeListener)
        onDispose {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(nameChangeListener)
        }
    }

    BluetoothDashboard(
        status = if (state.isLocallyConnected) BluetoothStatus.Ready else state.bluetoothStatus,
        modifier = Modifier.padding(top = topPadding, bottom = bottomPadding)
            .pointerInput(Unit) { detectTapGestures(onLongPress = { activateDemoMode() }) },
        enableResult = enableResult,
        troubleshoot = navigateToTroubleshooting
    )
    if (!state.isLocallyConnected && state.bluetoothStatus != BluetoothStatus.Ready) return

    if (state.isLocallyConnected) {
        val capabilities = state.capabilities

        val blurAllowed = app.onepods.companion.presentation.components.LocalGlassBlur.current
        val dock = rememberHazeState(blurEnabled = blurAllowed)
        val density = LocalDensity.current
        var dockHeight by remember { mutableStateOf(0.dp) }
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().then(if (blurAllowed) Modifier.hazeSource(dock) else Modifier)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 16.dp)
            ) {
                item(key = "top_padding") { Spacer(modifier = Modifier.height(topPadding)) }
                item(key = "battery") {
                    BatteryView(
                        batteryList = state.battery,
                        leftRes = state.instance?.model?.leftBudsRes ?: R.drawable.airpods_pro_2_left,
                        rightRes = state.instance?.model?.rightBudsRes ?: R.drawable.airpods_pro_2_right,
                        caseRes = state.instance?.model?.caseRes ?: R.drawable.airpods_pro_2_case
                    )
                }
                item(key = "spacer_battery") {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (state.reconnectAvailable) {
                    item(key = "reconnect_audio") {
                        StyledListItem(
                            name = stringResource(R.string.reconnect_audio),
                            onClick = reconnectAfterReverse,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                item(key = "name") {
                    StyledListItem(
                        name = stringResource(R.string.name),
                        description = deviceName.text,
                        onClick = navigateToRename,
                    )
                }

                val hasHearingAidCapability =
                    state.instance?.model?.capabilities?.contains(Capability.HEARING_AID) == true
                val hasPPECapability =
                    state.instance?.model?.capabilities?.contains(Capability.PPE) == true

                if (hasHearingAidCapability || hasPPECapability) {
                    if (hasPPECapability || state.vendorIdHook) {
                        item(key = "spacer_hearing_health") {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                    item(key = "hearing_health") {
                        HearingHealthSettings(
                            hasPPECapability = hasPPECapability,
                            hasHearingAidCapability = hasHearingAidCapability,
                            vendorIdHook = state.vendorIdHook,
                            navigateToHearingProtection = navigateToHearingProtection,
                            navigateToHearingAid = navigateToHearingAid
                        )
                    }
                }

                if (capabilities.contains(Capability.STEM_CONFIG)) {
                    item(key = "spacer_press_hold") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    item(key = "press_hold") {
                        PressAndHoldSettings(
                            leftAction = state.leftAction,
                            rightAction = state.rightAction,
                            navigateToLeftLongPress = navigateToLeftLongPress,
                            navigateToRightLongPress = navigateToRightLongPress
                        )
                    }
                }

                item(key = "spacer_call") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item(key = "call_control") {
                    val bytes =
                        state.controlStates[AACPManager.Companion.ControlCommandIdentifiers.CALL_MANAGEMENT_CONFIG]?.take(
                            2
                        )?.toByteArray() ?: byteArrayOf(0x00, 0x00)
                    val flipped = try {
                        bytes[1] == 0x02.toByte()
                    } catch (_: Exception) {
                        false
                    }
                    CallControlSettings(
                        flipped = flipped,
                        navigateToCallControlScreen = navigateToCallControlScreen
                    )
                }

                item(key = "spacer_audio") { Spacer(modifier = Modifier.height(16.dp)) }
                item(key = "audio") {
                    val model = state.instance?.model ?: AirPodsPro3()
                    val adaptiveVolumeCapability =
                        model.capabilities.contains(Capability.ADAPTIVE_VOLUME)
                    val conversationAwarenessCapability =
                        model.capabilities.contains(Capability.CONVERSATION_AWARENESS)
                    val loudSoundReductionCapability =
                        model.capabilities.contains(Capability.LOUD_SOUND_REDUCTION)
                    val adaptiveAudioCapability =
                        model.capabilities.contains(Capability.ADAPTIVE_AUDIO)

                    val adaptiveVolumeChecked =
                        state.controlStates[AACPManager.Companion.ControlCommandIdentifiers.ADAPTIVE_VOLUME_CONFIG]?.getOrNull(
                            0
                        ) == 0x01.toByte()
                    val conversationAwarenessChecked =
                        state.controlStates[AACPManager.Companion.ControlCommandIdentifiers.CONVERSATION_DETECT_CONFIG]?.getOrNull(
                            0
                        ) == 0x01.toByte()

                    AudioSettings(
                        adaptiveVolumeCapability = adaptiveVolumeCapability,
                        conversationAwarenessCapability = conversationAwarenessCapability,
                        loudSoundReductionCapability = loudSoundReductionCapability,
                        adaptiveAudioCapability = adaptiveAudioCapability,
                        customEqCapability = true,
                        adaptiveVolumeChecked = adaptiveVolumeChecked,
                        onAdaptiveVolumeCheckedChange = { checked ->
                            setControlCommandBoolean(
                                AACPManager.Companion.ControlCommandIdentifiers.ADAPTIVE_VOLUME_CONFIG,
                                checked
                            )
                        },
                        conversationAwarenessChecked = conversationAwarenessChecked,
                        onConversationAwarenessCheckedChange = { checked ->
                            setControlCommandBoolean(
                                AACPManager.Companion.ControlCommandIdentifiers.CONVERSATION_DETECT_CONFIG,
                                checked
                            )
                        },
                        loudSoundReductionChecked = state.loudSoundReductionEnabled,
                        onLoudSoundReductionCheckedChange = { checked ->
                            setATTCharacteristicValue(
                                ATTHandles.LOUD_SOUND_REDUCTION,
                                byteArrayOf(if (checked) 0x01.toByte() else 0x00.toByte())
                            )
                        },
                        navigateToAdaptiveStrength = navigateToAdaptiveStrength,
                        navigateToEqualizer = navigateToEqualizer,
                        vendorIdHook = state.vendorIdHook,
                    )
                }

                item(key = "spacer_connection") { Spacer(modifier = Modifier.height(16.dp)) }
                item(key = "connection") {
                    ConnectionSettings(
                        automaticEarDetectionEnabled = state.automaticEarDetectionEnabled,
                        onAutomaticEarDetectionChanged = onAutomaticEarDetectionChanged,
                        automaticConnectionEnabled = state.automaticConnectionEnabled,
                        onAutomaticConnectionChanged = onAutomaticConnectionChanged
                    )
                }

                item(key = "spacer_microphone") { Spacer(modifier = Modifier.height(16.dp)) }
                item(key = "microphone") {
                    val id = AACPManager.Companion.ControlCommandIdentifiers.MIC_MODE

                    val selectedModeText = when (state.controlStates[id]?.getOrNull(0) ?: 0x00.toByte()) {
                        0x00.toByte() -> stringResource(R.string.microphone_automatic)
                        0x01.toByte() -> stringResource(R.string.microphone_always_right)
                        0x02.toByte() -> stringResource(R.string.microphone_always_left)
                        else -> stringResource(R.string.microphone_automatic)
                    }

                    StyledListItem(
                        name = stringResource(R.string.microphone_mode),
                        description = selectedModeText,
                        onClick = navigateToMicrophoneSettings
                    )
                }

                if (capabilities.contains(Capability.SLEEP_DETECTION)) {
                    item(key = "spacer_sleep") { Spacer(modifier = Modifier.height(16.dp)) }
                    item(key = "sleep_detection") {
                        val id = AACPManager.Companion.ControlCommandIdentifiers.SLEEP_DETECTION_CONFIG
                        StyledToggle(
                            label = stringResource(R.string.sleep_detection),
                            checked = state.controlStates[id]?.getOrNull(0) == 0x01.toByte(),
                            onCheckedChange = { setControlCommandBoolean(id, it) },
                        )
                    }
                }

                if (capabilities.contains(Capability.HEAD_GESTURES)) {
                    item(key = "spacer_head_tracking") { Spacer(modifier = Modifier.height(16.dp)) }
                    item(key = "head_tracking") {
                        StyledListItem(
                            name = stringResource(R.string.head_gestures),
                            description = if (state.headGesturesEnabled) stringResource(R.string.on) else stringResource(R.string.off),
                            onClick = navigateToHeadTracking
                        )
                    }
                }

                item(key = "spacer_dynamic_end_of_charge") { Spacer(modifier = Modifier.height(16.dp)) }
                item(key = "dynamic_end_of_charge") {
                    StyledToggle(
                        label = stringResource(R.string.optimized_charging),
                        description = stringResource(R.string.optimized_charging_description),
                        checked = state.dynamicEndOfCharge,
                        onCheckedChange = setDynamicEndOfCharge
                    )
                }

                item(key = "spacer_accessibility") { Spacer(modifier = Modifier.height(16.dp)) }
                item(key = "accessibility") {
                    StyledListItem(
                        name = stringResource(R.string.accessibility), onClick = navigateToAccessibility
                    )
                }

                if (capabilities.contains(Capability.LOUD_SOUND_REDUCTION)) {
                    item(key = "spacer_off_listening") { Spacer(modifier = Modifier.height(16.dp)) }
                    item(key = "off_listening") {
                        val id = AACPManager.Companion.ControlCommandIdentifiers.ALLOW_OFF_OPTION
                        StyledToggle(
                            label = stringResource(R.string.off_listening_mode),
                            description = stringResource(R.string.off_listening_mode_description),
                            checked = state.controlStates[id]?.getOrNull(0) == 0x01.toByte(),
                            onCheckedChange = setOffListeningMode
                        )
                    }
                }

                item(key = "spacer_about") { Spacer(modifier = Modifier.height(32.dp)) }
                item(key = "about") {
                    AboutCard(
                        modelName = state.modelName,
                        actualModel = state.actualModel,
                        serialNumbers = state.serialNumbers,
                        version = state.version3,
                        navigateToVersion = navigateToVersion
                    )
                }

                item(key = "spacer_disconnect") { Spacer(modifier = Modifier.height(28.dp)) }
                item(key = "disconnect_button") {
                    StyledButton(
                        onClick = disconnect,
                        backdrop = rememberLayerBackdrop(),
                        isInteractive = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.disconnect),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

//                item(key = "spacer_debug") { Spacer(modifier = Modifier.height(16.dp)) }
//                item(key = "debug") { StyledListItem("debug", "Debug", navController) }

                item(key = "bottom_padding") { Spacer(modifier = Modifier.height(bottomPadding + dockHeight)) }
            }
            if (capabilities.contains(Capability.LISTENING_MODE)) {
                Box(Modifier.align(Alignment.BottomCenter).onSizeChanged {
                    dockHeight = with(density) { it.height.toDp() }
                }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    NoiseControlSettings(
                        showOffListeningMode = state.offListeningMode,
                        noiseControlModeValue = state.controlStates[AACPManager.Companion.ControlCommandIdentifiers.LISTENING_MODE]?.firstOrNull()?.toInt() ?: 0,
                        haze = dock.takeIf { blurAllowed },
                        onNoiseControlModeChanged = {
                            setControlCommandInt(AACPManager.Companion.ControlCommandIdentifiers.LISTENING_MODE, it)
                        }
                    )
                }
            }
        }
    } else {
        val backdrop = rememberLayerBackdrop()
        Box(
            modifier = Modifier
                .drawBackdrop(
                    backdrop = rememberLayerBackdrop(),
                    exportedBackdrop = backdrop,
                    shape = { RoundedCornerShape(0.dp) },
                    highlight = {
                        Highlight.Ambient.copy(alpha = 0f)
                    },
                    effects = {}
                )
                .fillMaxSize()
                .padding(start = 8.dp, end = 8.dp, bottom = bottomPadding),
            contentAlignment = Alignment.Center
        ) {
            val tapCount = remember { mutableIntStateOf(0) }
            val lastTapTime = remember { mutableLongStateOf(0L) }

            val reconnecting = state.reconnecting
            when (LocalDesignSystem.current) {
                DesignSystem.Material -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = topPadding)
                            .verticalScroll(rememberScrollState())
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = {
                                        activateDemoMode()
                                    }
                                )
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.weight(1f))
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 32.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onTap = {
                                            val now = System.currentTimeMillis()

                                            if (now - lastTapTime.longValue > 400) {
                                                tapCount.intValue = 0
                                            }

                                            tapCount.intValue++
                                            lastTapTime.longValue = now

                                            if (tapCount.intValue >= 5) {
                                                tapCount.intValue = 0
                                                activateDemoMode()
                                            }
                                        }
                                    )
                                },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BatteryShell(Modifier.fillMaxWidth().clickable(enabled = !reconnecting) {
                                reconnectFromSavedMac()
                            }) {
                                Icon(
                                    imageVector = if (reconnecting) MaterialIcons.bluetooth_searching else MaterialIcons.headset_off,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(deviceName.text, color = MaterialTheme.colorScheme.onSurface, fontSize = 21.sp)
                                if (reconnecting) {
                                    Spacer(Modifier.height(12.dp))
                                    androidx.compose.material3.LinearProgressIndicator()
                                }
                            }
                            Spacer(Modifier.height(40.dp))

                            Text(
                                text = if (reconnecting) stringResource(R.string.bt_connecting) else stringResource(R.string.tap_to_reconnect),
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(Modifier.weight(1f))
                        OutlinedButton(
                            onClick = navigateToTroubleshooting,
                            modifier = Modifier
                                .padding(24.dp)
                        ) {
                            Text(
                                stringResource(
                                    R.string.troubleshooting
                                ),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }

                DesignSystem.Apple -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(top = topPadding).verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.weight(1f))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onTap = {
                                            val now = System.currentTimeMillis()

                                            if (now - lastTapTime.longValue > 400) {
                                                tapCount.intValue = 0
                                            }

                                            tapCount.intValue++
                                            lastTapTime.longValue = now

                                            if (tapCount.intValue >= 5) {
                                                tapCount.intValue = 0
                                                activateDemoMode()
                                            }
                                        })
                                }) {
                            Text(
                                text = stringResource(R.string.airpods_not_connected),
                                style = MaterialTheme.typography.displaySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(24.dp))
                            Text(
                                text = stringResource(R.string.airpods_not_connected_description),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        StyledButton(
                            onClick = reconnectFromSavedMac,
                            backdrop = backdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .widthIn(max = 200.dp),
                            enabled = !reconnecting
                        ) {
                            Text(
                                text = stringResource(if (reconnecting) R.string.bt_connecting else R.string.reconnect_to_last_device),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        StyledButton(
                            onClick = navigateToTroubleshooting,
                            backdrop = backdrop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .widthIn(max = 200.dp),
                            materialButtonStyle = MaterialButtonStyle.Outlined,
                        ) {
                            Text(
                                text = stringResource(R.string.troubleshooting),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Apple")
@Composable
fun AirPodsSettingsScreenPreviewApple() {
    OnePodsTheme(
        m3eEnabled = false
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            AirPodsSettingsScreen(
                state = demoState,

                setControlCommandInt = { _, _ -> },
                setControlCommandBoolean = { _, _ -> },
                setControlCommandByte = { _, _ -> },
                setATTCharacteristicValue = { _, _ -> },

                onAutomaticEarDetectionChanged = {},
                onAutomaticConnectionChanged = {},
                setDynamicEndOfCharge = {},
                setOffListeningMode = {},
                disconnect = {},

                navigateToRename = {},
                navigateToHearingProtection = {},
                navigateToHearingAid = {},
                navigateToLeftLongPress = {},
                navigateToRightLongPress = {},
                navigateToAdaptiveStrength = {},
                navigateToEqualizer = {},
                navigateToHeadTracking = {},
                navigateToAccessibility = {},
                navigateToVersion = {},
                navigateToTroubleshooting = {},
                navigateToCallControlScreen = {},
                navigateToMicrophoneSettings = {},

                activateDemoMode = {},
                reconnectFromSavedMac = {}
            )
        }
    }
}

@Preview(name = "Material")
@Composable
fun AirPodsSettingsScreenPreviewMaterial() {
    OnePodsTheme(
        m3eEnabled = true
    ) {
        Box (
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            AirPodsSettingsScreen(
                state = demoState,

                setControlCommandInt = { _, _ -> },
                setControlCommandBoolean = { _, _ -> },
                setControlCommandByte = { _, _ -> },
                setATTCharacteristicValue = { _, _ -> },

                onAutomaticEarDetectionChanged = {},
                onAutomaticConnectionChanged = {},
                setDynamicEndOfCharge = {},
                setOffListeningMode = {},
                disconnect = {},

                navigateToRename = {},
                navigateToHearingProtection = {},
                navigateToHearingAid = {},
                navigateToLeftLongPress = {},
                navigateToRightLongPress = {},
                navigateToAdaptiveStrength = {},
                navigateToEqualizer = {},
                navigateToHeadTracking = {},
                navigateToAccessibility = {},
                navigateToVersion = {},
                navigateToTroubleshooting = {},
                navigateToCallControlScreen = {},
                navigateToMicrophoneSettings = {},

                activateDemoMode = {},
                reconnectFromSavedMac = {}
            )
        }
    }
}
