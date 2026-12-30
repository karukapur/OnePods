package app.onepods.companion.presentation.screens.onboarding

import android.Manifest
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.onepods.companion.R
import app.onepods.companion.bluetooth.AACPManager.Companion.ControlCommandIdentifiers.LISTENING_MODE
import app.onepods.companion.data.*
import app.onepods.companion.presentation.overlays.NotchPreview
import app.onepods.companion.presentation.viewmodel.AirPodsUiState
import dev.chrisbanes.haze.rememberHazeState

internal enum class AlertAction { Request, Notifications, Promotion, Enable, Finish }

internal fun alertAction(notifications: Boolean, denied: Boolean, promoted: Boolean, enabled: Boolean) = when {
    !notifications -> if (denied) AlertAction.Notifications else AlertAction.Request
    !promoted -> AlertAction.Promotion
    !enabled -> AlertAction.Enable
    else -> AlertAction.Finish
}

@Composable
internal fun LiveAlertsPage(back: () -> Unit, finish: () -> Unit) {
    if (Build.VERSION.SDK_INT < 36) return
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val manager = context.getSystemService(NotificationManager::class.java)
    var denied by rememberSaveable { mutableStateOf(false) }
    fun currentAction() = alertAction(manager.areNotificationsEnabled(), denied,
        manager.canPostPromotedNotifications(), prefs.getBoolean("show_island_popup", true))
    var action by remember { mutableStateOf(currentAction()) }
    LifecycleResumeEffect(context) {
        action = currentAction()
        onPauseOrDispose { }
    }
    fun enable() {
        action = currentAction()
        if (action == AlertAction.Enable) {
            prefs.edit { putBoolean("show_island_popup", true) }
            action = currentAction()
        }
        if (action == AlertAction.Promotion || action == AlertAction.Notifications) {
            context.openAlertSettings(action == AlertAction.Promotion)
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        denied = !granted
        if (granted) enable() else action = currentAction()
    }
    val ready = action == AlertAction.Finish
    SetupPage(
        stringResource(R.string.setup_alert_title), back,
        stringResource(if (ready) R.string.setup_finish else R.string.setup_alert_enable),
        onAction = {
            when (action) {
                AlertAction.Finish -> finish()
                AlertAction.Request -> permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                else -> enable()
            }
        },
        secondary = {
            if (!ready) TextButton(onClick = finish, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.setup_alert_skip)) }
        }
    ) {
        Text(stringResource(R.string.setup_alert_body), textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        AlertDemo()
        Text(stringResource(R.string.setup_sample), style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val message = when (action) {
            AlertAction.Finish -> R.string.setup_alert_ready
            AlertAction.Notifications -> R.string.setup_alert_denied
            AlertAction.Promotion -> R.string.setup_alert_settings
            else -> null
        }
        if (message != null) Text(stringResource(message), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium)
    }
}

internal fun Context.openAlertSettings(promotion: Boolean) {
    val actions = buildList {
        if (promotion && Build.VERSION.SDK_INT >= 36) add(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS)
        add(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        add(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    }
    for (action in actions) {
        val intent = Intent(action).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        if (action == Settings.ACTION_APPLICATION_DETAILS_SETTINGS) intent.data = "package:$packageName".toUri()
        try {
            startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // Some devices only provide the general notification screen.
        } catch (_: SecurityException) {
            // Try the next public settings screen.
        }
    }
}

@Composable
private fun AlertDemo() {
    var mode by rememberSaveable { mutableStateOf(NoiseControlMode.ADAPTIVE) }
    val sample = remember(mode) {
        AirPodsUiState(
            deviceName = "AirPods Pro",
            isLocallyConnected = true,
            capabilities = setOf(Capability.LISTENING_MODE),
            controlStates = mapOf(LISTENING_MODE to byteArrayOf((mode.ordinal + 1).toByte())),
            battery = listOf(
                Battery(BatteryComponent.LEFT, 96, BatteryStatus.NOT_CHARGING),
                Battery(BatteryComponent.RIGHT, 92, BatteryStatus.NOT_CHARGING),
                Battery(BatteryComponent.CASE, 78, BatteryStatus.NOT_CHARGING)
            )
        )
    }
    val height = 196.dp + 82.dp * (LocalDensity.current.fontScale - 1f).coerceAtLeast(0f)
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(30.dp))
        .background(Brush.linearGradient(listOf(Color(0xff162235), Color(0xff476687), Color(0xff162435))))) {
        NotchPreview(sample, rememberHazeState(), request = { mode = it; true },
            dismiss = {}, inlineDemo = true)
    }
}
