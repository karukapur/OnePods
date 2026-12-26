package app.onepods.companion

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import dev.chrisbanes.haze.rememberHazeState
import app.onepods.companion.data.ControlCommandRepository
import app.onepods.companion.presentation.overlays.NotchPreview
import app.onepods.companion.presentation.theme.OnePodsTheme
import app.onepods.companion.presentation.viewmodel.AirPodsViewModel
import app.onepods.companion.services.ServiceManager

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
class NotchActivity : ComponentActivity() {
    private val model by viewModels<AirPodsViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val service = ServiceManager.getService() ?: return finish()
        service.dismissConnectionAlert()
        if (!model.isReady) {
            model.init(service, ControlCommandRepository(service.aacpManager),
                getSharedPreferences("settings", MODE_PRIVATE), applicationContext, alertOnly = true)
        }
        if (!model.uiState.value.isLocallyConnected) return finish()
        enableEdgeToEdge()
        setContent {
            OnePodsTheme {
                NotchPreview(
                    state = model.uiState.collectAsState().value,
                    haze = rememberHazeState(),
                    request = model::requestAlertMode,
                    dismiss = ::finish,
                    openDashboard = {
                        startActivity(Intent(this, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                        finish()
                    },
                    startExpanded = true,
                    restorePill = {
                        if (model.uiState.value.isLocallyConnected) service.showConnectionAlert()
                    },
                )
            }
        }
    }
}
