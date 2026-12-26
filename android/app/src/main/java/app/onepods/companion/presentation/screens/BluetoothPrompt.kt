package app.onepods.companion.presentation.screens

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.onepods.companion.R
import app.onepods.companion.data.BluetoothStatus
import app.onepods.companion.presentation.MaterialIcons
import app.onepods.companion.presentation.components.BatteryShell

@Composable
internal fun BluetoothPrompt(
    status: BluetoothStatus,
    modifier: Modifier = Modifier,
    turnOn: () -> Unit = {},
    waiting: Boolean = false,
    requestAccess: (() -> Unit)? = null,
    troubleshoot: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val title = when (status) {
        BluetoothStatus.Off -> R.string.bt_off_title
        BluetoothStatus.TurningOn -> R.string.bt_starting
        BluetoothStatus.TurningOff -> R.string.bt_stopping
        BluetoothStatus.Unpaired -> R.string.bt_pair_title
        BluetoothStatus.PermissionRequired -> R.string.bt_permission_title
        BluetoothStatus.Unavailable -> R.string.bt_unavailable
        BluetoothStatus.Ready -> return
    }
    val detail = when (status) {
        BluetoothStatus.Off -> R.string.bt_off_body
        BluetoothStatus.Unpaired -> R.string.bt_pair_body
        BluetoothStatus.PermissionRequired -> R.string.bt_permission_body
        else -> null
    }
    val action = when (status) {
        BluetoothStatus.Off -> R.string.bt_enable
        BluetoothStatus.Unpaired -> R.string.bt_settings
        BluetoothStatus.PermissionRequired -> if (requestAccess != null) R.string.bt_allow else R.string.bt_app_settings
        else -> null
    }
    val transitioning = status == BluetoothStatus.TurningOn || status == BluetoothStatus.TurningOff
    val compact = LocalConfiguration.current.screenHeightDp < 500
    val card: @Composable (Modifier) -> Unit = { cardModifier ->
        BatteryShell(cardModifier.semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        }) {
            if (transitioning) {
                CircularProgressIndicator(Modifier.size(36.dp))
            } else if (status == BluetoothStatus.Unpaired) {
                Icon(MaterialIcons.bluetooth_searching, null, Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Icon(painterResource(R.drawable.ic_bluetooth_off), null, Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(14.dp))
            Text(stringResource(title), fontSize = 21.sp, lineHeight = 26.sp,
                textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface)
            if (detail != null) {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(detail), Modifier.padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    val primary: @Composable () -> Unit = {
        if (action != null) {
            Button(enabled = !waiting, modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xff0063ce), contentColor = Color.White),
                onClick = {
                    when (status) {
                        BluetoothStatus.Off -> turnOn()
                        BluetoothStatus.Unpaired -> context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                        BluetoothStatus.PermissionRequired -> requestAccess?.invoke()
                            ?: context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")))
                        else -> Unit
                    }
                }) {
                Text(stringResource(action), textAlign = TextAlign.Center)
            }
        }
    }
    val help: @Composable () -> Unit = {
        if (troubleshoot != null) {
            OutlinedButton(onClick = troubleshoot) { Text(stringResource(R.string.troubleshooting)) }
        }
    }
    if (compact) {
        Row(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            card(Modifier.weight(1.25f))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                primary()
                help()
            }
        }
    } else {
        Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            card(Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
            primary()
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(24.dp))
            help()
        }
    }
}

// Keep the launcher registered even if STATE_ON arrives before the activity result.
@Composable
internal fun BluetoothDashboard(
    status: BluetoothStatus,
    modifier: Modifier,
    enableResult: (Boolean) -> Unit,
    troubleshoot: () -> Unit
) {
    val context = LocalContext.current
    var waiting by rememberSaveable { mutableStateOf(false) }
    val enable = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        waiting = false
        enableResult(it.resultCode == Activity.RESULT_OK)
    }
    if (status == BluetoothStatus.Ready) return
    BluetoothPrompt(status, modifier, waiting = waiting, troubleshoot = troubleshoot, turnOn = {
        if (!waiting) {
            waiting = true
            try {
                enable.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            } catch (_: ActivityNotFoundException) {
                waiting = false
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            } catch (_: SecurityException) {
                waiting = false
                enableResult(false)
            }
        }
    })
}
