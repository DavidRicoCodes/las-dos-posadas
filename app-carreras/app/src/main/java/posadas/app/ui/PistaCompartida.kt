package posadas.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.iconoAncho
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Tipo

/**
 * Lote 44 · «Una pista, dos insignias». La postal de los dos hilos que se anudan bajo una sola visita.
 * La entrada ya está en el álbum (la pone el motor): Atrás o «Guardar en el álbum» solo cierran.
 */
@Composable
fun PaginaPistaCompartida(d: DatosCompartida, cerrar: () -> Unit, irA: (Pestana) -> Unit) {
    BackHandler(onBack = cerrar)
    val h = d.huesped
    Column(
        Modifier.fillMaxSize().background(Bandeja).clickable(remember { MutableInteractionSource() }, indication = null) {}
            .statusBarsPadding().navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(Cristina))
        Column(Modifier.weight(1f).fillMaxWidth().background(Papel).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp)) {
            Etiqueta("CORRESPONDENCIA")
            Spacer(Modifier.height(8.dp))
            Text("Una pista, dos insignias", Modifier.semantics { heading() }, style = Tipo.titulo)
            Spacer(Modifier.height(14.dp))
            Text("Una postal de ${h.nombre}", Modifier.fillMaxWidth(), style = Tipo.carta, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            BoxWithConstraints(
                Modifier.fillMaxWidth().aspectRatio(1.5f)
                    .semantics { contentDescription = "Postal de ${h.nombre}: las dos casas, la hoja de Mei y la estrella de Cristina, unidas por un hilo." },
            ) {
                val w = maxWidth
                Canvas(Modifier.fillMaxSize()) { iconoAncho("postal-pista-compartida", size.width) }
                // Hueco liso de Astra: x 78–215, y 28–174 sobre 300 × 200. El ilustre de pie, centrado.
                val alto = w * (128f / 300f)
                Chibi(
                    h.especie, h.pelaje, h.cara, h.semilla,
                    Modifier.offset(w * (146.5f / 300f) - alto * .44f, w * (36f / 300f)), alto = alto, animar = false, aspecto = h.aspecto,
                )
            }
            Spacer(Modifier.height(14.dp))
            Text("«$FRASE_COMPARTIDA»", Modifier.fillMaxWidth(), style = Tipo.carta, textAlign = TextAlign.Center)
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(1.5.dp).background(Bandeja))
            Spacer(Modifier.height(14.dp))
            Text(d.donde, Modifier.fillMaxWidth(), style = Tipo.texto, textAlign = TextAlign.Center)
        }
        Column(Modifier.fillMaxWidth().background(Papel).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (d.enMiPosada) BotonHoja("Ver a ${h.nombre} en la posada", { irA(Pestana.Posada) }, Modifier.fillMaxWidth())
            BotonHoja("Guardar en el álbum", cerrar, Modifier.fillMaxWidth(), cara = if (d.enMiPosada) Papel else posadas.app.ui.tema.Melocoton)
        }
    }
}
