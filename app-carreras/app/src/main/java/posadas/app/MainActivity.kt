package posadas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import posadas.app.ui.App
import posadas.app.ui.arte.granoDePapel
import posadas.app.ui.tema.CieloAlto
import posadas.app.ui.tema.CieloBajo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        posadas.app.trabajo.CarrerasWorker.crearCanal(this)
        posadas.app.trabajo.CarrerasWorker.programar(this)
        setContent {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(CieloAlto, CieloBajo))).granoDePapel().systemBarsPadding()) {
                App()
            }
        }
    }
}
