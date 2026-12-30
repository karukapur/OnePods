package app.onepods.companion.presentation.screens

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.onepods.companion.R
import app.onepods.companion.presentation.components.ListItemOrientation
import app.onepods.companion.presentation.components.StyledList
import app.onepods.companion.presentation.components.StyledListItem
import app.onepods.companion.presentation.components.StyledListScope
import app.onepods.companion.services.AirPodsService

private fun Context.openSettings(vararg targets: Intent) {
    val info = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
    for (target in targets.toList() + info) {
        try {
            startActivity(target)
            return
        } catch (_: ActivityNotFoundException) {
            continue
        } catch (_: SecurityException) {
            continue
        }
    }
    Toast.makeText(this, R.string.background_settings_unavailable, Toast.LENGTH_LONG).show()
}

internal fun notificationDescription(enabled: Boolean, importance: Int?) = when {
    !enabled -> R.string.ongoing_blocked
    importance == null -> R.string.ongoing_missing
    importance == NotificationManager.IMPORTANCE_NONE -> R.string.ongoing_hidden
    else -> R.string.ongoing_enabled
}

@Composable
internal fun StyledListScope.OngoingNotificationItem() {
    val context = LocalContext.current
    val manager = context.getSystemService(NotificationManager::class.java)
    fun readStatus() = notificationDescription(
        manager.areNotificationsEnabled(),
        manager.getNotificationChannel(AirPodsService.BACKGROUND_CHANNEL)?.importance
    )
    var status by remember(context) { mutableIntStateOf(readStatus()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { status = readStatus() }
    StyledListItem(
        name = stringResource(R.string.ongoing_notification),
        description = stringResource(status),
        orientation = ListItemOrientation.Vertical,
        onClick = {
            val app = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            val channel = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .putExtra(Settings.EXTRA_CHANNEL_ID, AirPodsService.BACKGROUND_CHANNEL)
            if (status == R.string.ongoing_blocked || status == R.string.ongoing_missing) {
                context.openSettings(app)
            } else {
                context.openSettings(channel, app)
            }
        }
    )
}

internal fun backgroundAdvice(manufacturer: String) = when (manufacturer.lowercase()) {
    "xiaomi", "redmi", "poco" -> R.string.background_xiaomi
    "samsung" -> R.string.background_samsung
    "vivo", "iqoo" -> R.string.background_vivo
    "oneplus" -> R.string.background_oneplus
    else -> null
}

@Composable
internal fun BackgroundActivitySettings() {
    val context = LocalContext.current
    fun restricted() = context.getSystemService(ActivityManager::class.java).isBackgroundRestricted
    fun exempt() = context.getSystemService(PowerManager::class.java)
        .isIgnoringBatteryOptimizations(context.packageName)
    var limited by remember(context) { mutableStateOf(restricted()) }
    var ignored by remember(context) { mutableStateOf(exempt()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        limited = restricted()
        ignored = exempt()
    }
    val guidance = backgroundAdvice(Build.MANUFACTURER)
    val advice = stringResource(R.string.background_advice)
    StyledList(
        title = stringResource(R.string.background_activity),
        description = if (guidance == null) advice else "$advice\n\n${stringResource(guidance)}"
    ) {
        StyledListItem(
            name = stringResource(R.string.background_app_info),
            description = stringResource(if (limited) R.string.background_restricted else R.string.background_allowed),
            orientation = ListItemOrientation.Vertical,
            onClick = { context.openSettings() }
        )
        StyledListItem(
            name = stringResource(R.string.background_battery_settings),
            description = stringResource(if (ignored) R.string.battery_exempt else R.string.battery_optimized),
            orientation = ListItemOrientation.Vertical,
            onClick = { context.openSettings(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        )
    }
}
