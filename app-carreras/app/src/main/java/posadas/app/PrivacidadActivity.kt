package posadas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import posadas.app.ui.arte.granoDePapel
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.Panel
import posadas.app.ui.tema.CieloAlto
import posadas.app.ui.tema.CieloBajo
import posadas.app.ui.tema.Tipo

/** Para qué usa la posada los datos de salud (Health Connect pide esta pantalla). */
class PrivacidadActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            Column(
                Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(CieloAlto, CieloBajo))).granoDePapel()
                    .systemBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Qué hace la posada con tus carreras", style = Tipo.titulo)
                Panel(Modifier.fillMaxWidth()) {
                    Text(
                        "Lee de Health Connect tus sesiones de correr (cuándo empiezan y cuánto duran) y su distancia, desde el 6 de enero de 2027. " +
                            "Con eso abre habitaciones y trae huéspedes.\n\n" +
                            "Con tu permiso, la ficha completa puede incluir pulso, velocidad, pasos, cadencia, desnivel y potencia " +
                            "de cada salida si están disponibles. Puedes retirar el permiso en Health Connect.\n\n" +
                            "Nunca lee las calorías ni la ruta. No escribe en Health Connect.\n\n" +
                            "Si conectas tu posada con la de la otra, para el juego se comparten los km que llevas en total y los días que has salido. " +
                            "Cada salida incluye su hora de inicio. En Carreras → «Mis datos» eliges qué más compartir. Al principio compartes distancia y tiempo. Con ambos se puede calcular el ritmo. " +
                            "El pulso y los parciales se comparten si los activas. Los parciales pueden incluir tiempos, distancias y velocidades, así que solo viajan si también compartes la distancia y el tiempo. Los pasos, la cadencia, el desnivel, la potencia y el modelo de reloj se quedan en tu móvil.",
                        style = Tipo.texto,
                    )
                }
                BotonGordito("Entendido", { finish() }, Modifier.fillMaxWidth())
            }
        }
    }
}
