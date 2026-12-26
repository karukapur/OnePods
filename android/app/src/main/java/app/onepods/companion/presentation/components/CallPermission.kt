package app.onepods.companion.presentation.components


import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import app.onepods.companion.services.ServiceManager

/** Only request call access in response to enabling the corresponding feature. */
@Composable
internal fun rememberCallToggle(
    answerCalls: Boolean = false,
    save: (Boolean) -> Unit
): (Boolean) -> Unit {
    val context = LocalContext.current
    val permissions = if (answerCalls) {
        arrayOf(Manifest.permission.READ_PHONE_STATE, Manifest.permission.ANSWER_PHONE_CALLS)
    } else {
        arrayOf(Manifest.permission.READ_PHONE_STATE)
    }
    fun hasAccess() = permissions.all {
        context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
    }
    fun enable() {
        ServiceManager.getService()?.registerCallListenerIfAllowed()
        save(true)
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (hasAccess()) enable()
    }
    return { checked ->
        when {
            !checked -> save(false)
            hasAccess() -> enable()
            else -> request.launch(permissions)
        }
    }
}
