package posadas.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.pintar
import posadas.app.ui.comp.BloqueInfo
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import java.util.Locale

private val ES = Locale.forLanguageTag("es-ES")
private val NUMEROS = listOf("ninguna", "una", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez")

/** «Dos salidas, dos visitas». */
internal fun subtituloRegreso(salidas: Int, visitas: Int): String {
    fun n(x: Int, fem: Boolean = true) = NUMEROS.getOrNull(x)?.let { if (!fem && x == 1) "un" else it } ?: "$x"
    val s = "${n(salidas)} ${if (salidas == 1) "salida" else "salidas"}".replaceFirstChar { it.uppercase() }
    return if (visitas == 0) s else "$s, ${n(visitas)} ${if (visitas == 1) "visita" else "visitas"}"
}

private fun km(x: Double) = "%.1f".format(ES, x) + " km"

/**
 * Lote 43 · página de regreso. Se abre sobre la pestaña; Atrás cierra sin tocar el progreso. Cuerpo con
 * desplazamiento y acciones fijas abajo. Sin animación obligatoria.
 */
@Composable
fun PaginaRegreso(d: DatosRegreso, cerrar: () -> Unit, irA: (Pestana) -> Unit) {
    BackHandler(onBack = cerrar)
    val ctx = LocalContext.current
    val sinRed = remember {
        val cm = ctx.getSystemService(android.net.ConnectivityManager::class.java)
        cm?.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET) != true
    }
    val validas = d.filas.filter { it.descartada == null }
    val visitas = validas.count { it.huesped != null }
    val hoy = java.time.LocalDate.now(posadas.juego.Dias.ZONA).format(java.time.format.DateTimeFormatter.ofPattern("d 'de' MMMM", ES)).uppercase(ES)
    val espera = validas.firstOrNull { it.esperando }?.huesped
    Column(
        Modifier.fillMaxSize().background(Bandeja).clickable(remember { MutableInteractionSource() }, indication = null) {}
            .statusBarsPadding().navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(6.dp).background(Mei))
        Column(Modifier.weight(1f).fillMaxWidth().background(Papel).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp)) {
            Etiqueta("TU POSADA   /   $hoy")
            Spacer(Modifier.height(10.dp))
            Text("Mientras estabas fuera", Modifier.fillMaxWidth().semantics { heading() }, style = Tipo.titulo, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(subtituloRegreso(validas.size, visitas), Modifier.fillMaxWidth(), style = Tipo.carta, textAlign = TextAlign.Center)
            Cabecera(validas.mapNotNull { it.huesped }.take(2))
            if (d.cordonKm > 0) {
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 49.dp).background(Mei, RoundedCornerShape(15.dp)).border(2.2.dp, Linea, RoundedCornerShape(15.dp)).padding(10.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Tu cordón ha crecido ${km(d.cordonKm)}", style = Tipo.boton, textAlign = TextAlign.Center) }
                Spacer(Modifier.height(6.dp))
            }
            d.filas.forEachIndexed { i, f ->
                Fila(f, i)
                if (i < d.filas.lastIndex) Box(Modifier.fillMaxWidth().height(1.5.dp).background(Bandeja))
            }
            if (d.compartida && sinRed) {
                Spacer(Modifier.height(12.dp))
                BloqueInfo(
                    (if (validas.size == 2) "Las dos salidas están guardadas." else if (validas.size > 2) "Las ${validas.size} salidas están guardadas." else "La salida está guardada.") +
                        " Falta sincronizar con la posada de ${d.otra}.",
                )
            }
        }
        Column(Modifier.fillMaxWidth().background(Papel).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (espera != null) BotonHoja("Ver a ${espera.nombre}", { irA(Pestana.Posada) }, Modifier.fillMaxWidth())
            else BotonHoja("Volver a la posada", { irA(Pestana.Posada) }, Modifier.fillMaxWidth())
            BotonHoja(
                if (d.filas.size == 2) "Ver las dos salidas" else "Ver las ${d.filas.size} salidas",
                { irA(Pestana.Carreras) }, Modifier.fillMaxWidth(), cara = Papel,
            )
        }
    }
}

/** Cabecera ilustrada: los dos primeros que han llegado y la maleta común entre ellos. */
@Composable
private fun Cabecera(hu: List<posadas.app.ui.posada.HuespedUi>) {
    Box(Modifier.fillMaxWidth().height(118.dp).clearAndSetSemantics {}, contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.fillMaxWidth(.8f).height(14.dp)) {
            drawOval(Miel.copy(alpha = .45f), Offset(0f, size.height * .2f), androidx.compose.ui.geometry.Size(size.width, size.height * .8f))
        }
        Row(Modifier.padding(bottom = 6.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            hu.getOrNull(0)?.let { Chibi(it.especie, it.pelaje, it.cara, it.semilla, aspecto = it.aspecto, alto = 84.dp, animar = false) }
            posadas.app.ui.arte.MUNDO["maleta"]?.let { mm ->
                Canvas(Modifier.padding(bottom = 4.dp).size(width = 40.dp, height = 32.dp)) {
                    scale(size.width / mm.w, size.height / mm.h, pivot = Offset.Zero) { pintar(mm.d, 1.65f) }
                }
            }
            hu.getOrNull(1)?.let { Chibi(it.especie, it.pelaje, it.cara, it.semilla, aspecto = it.aspecto, alto = 84.dp, animar = false) }
        }
    }
}

@Composable
private fun Fila(f: FilaRegreso, i: Int) {
    val quien = f.huesped
    val lectura = listOfNotNull(f.dia, km(f.km), quien?.nombre, f.donde ?: f.descartada?.let { "No ha contado: $it" }).joinToString(". ")
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp).clearAndSetSemantics { contentDescription = lectura }, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(56.dp).background(if (i % 2 == 0) Miel.copy(alpha = .45f) else Cristina, CircleShape), contentAlignment = Alignment.BottomCenter) {
            quien?.let { Chibi(it.especie, it.pelaje, it.cara, it.semilla, aspecto = it.aspecto, alto = 48.dp, animar = false) }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Etiqueta(f.dia, Modifier.weight(1f))
                Text(km(f.km), style = Tipo.numero)
            }
            when {
                f.descartada != null -> { Text("No ha contado", style = Tipo.boton.copy(color = TextoSuave)); Text(f.descartada, style = Tipo.texto.copy(color = TextoSuave)) }
                quien != null -> { Text(quien.nombre, style = Tipo.titulo.copy(fontSize = Tipo.boton.fontSize * 1.15f)); f.donde?.let { Text(it, style = Tipo.texto) } }
                else -> Text("Sin visita esta vez.", style = Tipo.texto.copy(color = TextoSuave))
            }
        }
    }
}
