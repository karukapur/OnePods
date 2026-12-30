package app.onepods.companion.presentation.screens.onboarding

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.onepods.companion.R
import app.onepods.companion.presentation.components.BatteryShell
import app.onepods.companion.presentation.components.GlassAction
import app.onepods.companion.utils.XposedState
import app.onepods.companion.utils.bypassDeviceCheck
import app.onepods.companion.utils.isSupported

internal enum class SetupStep { Welcome, Privacy, Compatibility, Permissions, LiveAlerts }

internal fun setupSteps(supported: Boolean, sdk: Int) = SetupStep.entries.filter {
    (!supported || it != SetupStep.Compatibility) && (sdk >= 36 || it != SetupStep.LiveAlerts)
}

@Composable
fun OnboardingScreen(onOnboardingComplete: () -> Unit) {
    val prefs = LocalContext.current.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val steps = remember { setupSteps(isSupported(prefs) || XposedState.bluetoothScopeEnabled, android.os.Build.VERSION.SDK_INT) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    val back = { page = (page - 1).coerceAtLeast(0) }
    BackHandler(enabled = page > 0, onBack = back)

    Crossfade(steps[page.coerceAtMost(steps.lastIndex)], Modifier.fillMaxSize().safeDrawingPadding(),
        animationSpec = tween(200), label = "Setup") { step ->
        val next = {
            // Ignore repeated taps on a page that is fading out.
            if (steps.getOrNull(page) == step) page++
        }
        val finish = {
            if (steps.getOrNull(page) == step) {
                if (SetupStep.Compatibility in steps) bypassDeviceCheck(prefs)
                onOnboardingComplete()
            }
        }
        when (step) {
            SetupStep.Welcome -> SetupPage(null, back, stringResource(R.string.setup_start), next) {
                BatteryShell(Modifier.fillMaxWidth()) {
                    Image(painterResource(R.drawable.airpods_pro_2_buds), null, Modifier.size(124.dp))
                }
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.semantics { heading() })
                Text(stringResource(R.string.app_description), textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SetupStep.Privacy -> PrivacyPolicyPage(back, next)
            SetupStep.Compatibility -> NotSupportedPage(back, next)
            SetupStep.Permissions -> PermissionsPage(back, SetupStep.LiveAlerts in steps) {
                if (SetupStep.LiveAlerts in steps) next() else finish()
            }
            SetupStep.LiveAlerts -> LiveAlertsPage(back, finish)
        }
    }
}

@Composable
internal fun SetupPage(
    title: String?,
    back: () -> Unit,
    action: String,
    onAction: () -> Unit,
    secondary: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        if (title != null) {
            Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                GlassAction(back) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.setup_back),
                        Modifier.size(22.dp))
                }
                Text(title, Modifier.padding(horizontal = 10.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp))
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp,
                if (title == null) Alignment.CenterVertically else Alignment.Top),
            content = content
        )
        secondary?.invoke()
        Button(onAction, Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth().heightIn(min = 54.dp)) {
            Text(action, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
    }
}
