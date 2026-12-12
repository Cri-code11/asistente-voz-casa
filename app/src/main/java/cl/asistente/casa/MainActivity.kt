package cl.asistente.casa

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.asistente.casa.ui.PantallaPrincipal
import cl.asistente.casa.ui.theme.TemaAsistente

class MainActivity : ComponentActivity() {

    private val viewModel: AsistenteViewModel by viewModels()
    private var tienePermiso by mutableStateOf(false)

    private val pedirMicrofono =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            tienePermiso = concedido
            if (concedido) viewModel.alternarEscucha()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Modo panel: la pantalla no se apaga mientras la app está abierta.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        tienePermiso = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        setContent {
            TemaAsistente {
                val ui by viewModel.ui.collectAsStateWithLifecycle()
                PantallaPrincipal(
                    ui = ui,
                    tienePermiso = tienePermiso,
                    alTocarMicrofono = {
                        if (tienePermiso) {
                            viewModel.alternarEscucha()
                        } else {
                            pedirMicrofono.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                )
            }
        }
    }
}
