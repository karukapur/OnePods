package app.onepods.companion.presentation.screens.onboarding

import android.Manifest.permission
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.onepods.companion.R
import app.onepods.companion.presentation.MaterialIcons
import app.onepods.companion.presentation.components.glassEdge
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

internal enum class AccessAction { Request, Settings, Granted }

internal fun accessAction(granted: Boolean, denied: Boolean, rationale: Boolean) = when {
    granted -> AccessAction.Granted
    denied && !rationale -> AccessAction.Settings
    else -> AccessAction.Request
}

private data class Access(val action: AccessAction, val request: () -> Unit)

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun rememberAccess(vararg permissions: String): Access {
    val context = LocalContext.current
    var denied by rememberSaveable { mutableStateOf(false) }
    val state = rememberMultiplePermissionsState(permissions.toList()) { results ->
        denied = results.values.any { !it }
    }
    val action = accessAction(state.allPermissionsGranted, denied, state.shouldShowRationale)
    return Access(action) {
        when (action) {
            AccessAction.Request -> state.launchMultiplePermissionRequest()
            AccessAction.Settings -> context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                "package:${context.packageName}".toUri()))
            AccessAction.Granted -> Unit
        }
    }
}

@Composable
internal fun PermissionsPage(back: () -> Unit, hasNext: Boolean, finish: () -> Unit) {
    val context = LocalContext.current
    val nearby = rememberAccess(permission.BLUETOOTH_CONNECT, permission.BLUETOOTH_SCAN,
        permission.BLUETOOTH_ADVERTISE)
    val notifications = rememberAccess(permission.POST_NOTIFICATIONS)
    val calls = rememberAccess(permission.READ_PHONE_STATE, permission.ANSWER_PHONE_CALLS)
    var overlays by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleResumeEffect(context) {
        overlays = Settings.canDrawOverlays(context)
        onPauseOrDispose { }
    }
    val overlay = Access(if (overlays) AccessAction.Granted else AccessAction.Settings) {
        try {
            context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                "package:${context.packageName}".toUri()))
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
    val label = when (nearby.action) {
        AccessAction.Granted -> if (hasNext) R.string.setup_continue else R.string.setup_finish
        AccessAction.Settings -> R.string.bt_app_settings
        AccessAction.Request -> R.string.setup_allow_nearby
    }
    SetupPage(stringResource(R.string.permissions), back, stringResource(label),
        if (nearby.action == AccessAction.Granted) finish else nearby.request) {
        AccessGroup(R.string.setup_required) {
            AccessRow(MaterialIcons.bluetooth, R.string.setup_nearby,
                if (nearby.action == AccessAction.Settings) R.string.setup_denied else R.string.setup_nearby_detail, nearby)
        }
        AccessGroup(R.string.setup_optional) {
            AccessRow(MaterialIcons.notifications, R.string.setup_notifications, R.string.setup_notifications_detail, notifications)
            HorizontalDivider(Modifier.padding(start = 60.dp), color = MaterialTheme.colorScheme.outlineVariant)
            AccessRow(MaterialIcons.call, R.string.setup_phone, R.string.setup_phone_detail, calls)
            HorizontalDivider(Modifier.padding(start = 60.dp), color = MaterialTheme.colorScheme.outlineVariant)
            AccessRow(MaterialIcons.stack, R.string.setup_overlay, R.string.setup_overlay_detail, overlay)
        }
        Text(stringResource(R.string.setup_later), Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AccessGroup(label: Int, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(label), Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() },
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Surface(Modifier.fillMaxWidth().glassEdge(shape, .31f), shape = shape) {
            Column(content = content)
        }
    }
}

@Composable
private fun AccessRow(icon: ImageVector, title: Int, detail: Int, access: Access) {
    val colors = MaterialTheme.colorScheme
    val granted = access.action == AccessAction.Granted
    val status = stringResource(if (granted) R.string.setup_allowed else R.string.setup_not_allowed)
    val onClickLabel = stringResource(if (access.action == AccessAction.Settings)
        R.string.bt_app_settings else R.string.bt_allow)
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { stateDescription = status }
        .then(if (granted) Modifier else Modifier.clickable(role = Role.Button,
            onClickLabel = onClickLabel, onClick = access.request))
        .padding(horizontal = 14.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(36.dp).background(colors.primary.copy(alpha = .12f), CircleShape),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(21.dp), tint = colors.primary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(detail), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        Icon(if (granted) Icons.Filled.Check else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            null, Modifier.size(22.dp), tint = if (granted) colors.primary else colors.onSurfaceVariant)
    }
}
