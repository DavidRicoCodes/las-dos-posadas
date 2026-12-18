package posadas.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.scale
import posadas.app.ui.arte.pintar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.icono
import posadas.app.ui.arte.iconoAncho
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.Hoja
import posadas.app.ui.posada.Cara
import posadas.app.ui.posada.Mapeo
import posadas.app.ui.tema.Tipo
import posadas.juego.Carta
import posadas.juego.EstadoPosada
import posadas.juego.Postal
import posadas.juego.TipoPostal
import kotlin.math.abs

/** Lo que se abre desde el álbum. */
sealed interface Recuerdo {
    val dia: Int
    data class DePostal(val postal: Postal) : Recuerdo { override val dia get() = postal.dia }
    data class DeCarta(val carta: Carta) : Recuerdo { override val dia get() = carta.dia }
}

private fun prefijo(t: TipoPostal) = when (t) {
    TipoPostal.DE_PASO -> "paso"; TipoPostal.SIGUE_VIAJE -> "sigue"; TipoPostal.DOS_CORAZONES -> "dos"; TipoPostal.REGALO -> "regalo"; TipoPostal.TULA -> "tula"; TipoPostal.INSIGNIA -> "insignia"; TipoPostal.PISTA_COMPARTIDA -> "compartida"
}

/** Marco del lote 10 para cada tipo de postal. */
internal fun marcoPostal(t: TipoPostal) = when (t) {
    TipoPostal.DE_PASO -> "postal-de_paso"; TipoPostal.SIGUE_VIAJE -> "postal-sigue_viaje"
    TipoPostal.DOS_CORAZONES -> "postal-dos_corazones"; TipoPostal.REGALO -> "postal-regalo"; TipoPostal.TULA -> "postal-de_paso"; TipoPostal.INSIGNIA -> "postal-segunda_insignia"
    TipoPostal.PISTA_COMPARTIDA -> "postal-pista-compartida"
}

/** Elige siempre la misma frase para el mismo recuerdo (no cambia al reabrirlo). */
private fun elegir(prefijo: String, semilla: Int): String? {
    val claves = TEXTOS.keys.filter { it.startsWith(prefijo) }.sorted()
    return if (claves.isEmpty()) null else TEXTOS[claves[abs(semilla) % claves.size]]
}

/** Lote 44: la frase común de la visita que encontrasteis las dos. */
internal const val FRASE_COMPARTIDA = "Las dos me habéis encontrado sin saberlo. ¡Y yo con una sola maleta para dos puertas!"

internal fun textoPostal(po: Postal): String = if (po.tipo == TipoPostal.PISTA_COMPARTIDA) FRASE_COMPARTIDA else
    elegir("postal_${prefijo(po.tipo)}_", ((po.huesped ?: po.especie) + po.dia).hashCode()) ?: "Una postal de recuerdo de esta visita."

/** La carta de su especie (la de 3 o la de 5) o la del ilustre (1 a 5), con un cierre de cuarto. Sin texto propio, una genérica. */
internal fun textoCarta(c: Carta): String {
    val clave = if (c.ilustre != null) "carta_${c.ilustre}_0${c.numero}" else "carta_${c.especie}_${c.numero}"
    val cuerpo = TEXTOS[clave] ?: TEXTOS["carta_${c.especie}_3"] ?: "Ya sé volver a esta puerta con los ojos cerrados. Gracias por hacerme sitio."
    val cierre = elegir("cierre_", (c.huesped + c.dia).hashCode())
    return listOfNotNull(cuerpo, cierre).joinToString("\n\n")
}

/** Postal o carta abierta: la postal en su marco con el huésped dentro; la carta, en su papel pautado. */
@Composable
fun HojaRecuerdo(e: EstadoPosada, r: Recuerdo, cerrar: () -> Unit) {
    Hoja(cerrar) {
        when (r) {
            is Recuerdo.DePostal -> {
                val po = r.postal
                val quien = po.nombre ?: Avisos.especie(po.especie)
                val pelaje = po.huesped?.let { e.huesped(it)?.pelaje } ?: 0
                Text("Postal de $quien", style = Tipo.titulo)
                Etiqueta("Del ${fechaCorta(po.dia)}")
                Spacer(Modifier.height(12.dp))
                BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1.5f).semantics { contentDescription = "Postal de $quien" }) {
                    val w = maxWidth
                    Canvas(Modifier.fillMaxSize()) { iconoAncho(marcoPostal(po.tipo), size.width) }
                    // El hueco del retrato que pide Astra: x 78–215, y 28–174 sobre 300 × 200.
                    val alto = w * (118f / 300f)
                    if (po.tipo == TipoPostal.TULA) {
                        // Tula no es huésped de cuarto: sale su dibujo del lazo (lote 08), despierta.
                        Canvas(Modifier.offset(w * (78f / 300f), w * (60f / 300f)).size(w * (137f / 300f), w * (82f / 300f))) {
                            posadas.app.ui.arte.FIGURAS["tula-despierta"]?.let { scale(size.width / 80f, size.width / 80f, pivot = androidx.compose.ui.geometry.Offset.Zero) { pintar(it, 1.65f) } }
                        }
                    } else Chibi(
                        Mapeo.especie(po.especie), pelaje, Cara.Encantado, (po.huesped ?: po.especie).hashCode(),
                        Modifier.offset(w * (146f / 300f) - alto * .44f, w * (40f / 300f)), alto = alto, animar = false,
                        aspecto = po.huesped?.let { e.huesped(it) }?.let { Mapeo.aspecto(it) } ?: posadas.app.ui.posada.AspectoUi(),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("«${textoPostal(po)}»", style = Tipo.carta, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
            is Recuerdo.DeCarta -> {
                val c = r.carta
                Text("Carta de ${c.nombre}", style = Tipo.titulo)
                val numeros = listOf("uno", "dos", "tres", "cuatro", "cinco")
                Etiqueta("Del ${fechaCorta(c.dia)} · " + if (c.ilustre != null) "carta ${c.numero} de 5" else "${if (c.numero == 1) "con 1 corazón" else "con ${c.numero} corazones"}")
                Spacer(Modifier.height(12.dp))
                PapelDeCarta(textoCarta(c) + "\n\n" + c.nombre)
            }
        }
    }
}

/** El papel de carta del lote 10 (320 × 440, pauta de 24) con el texto apoyado en sus renglones. */
@Composable
private fun PapelDeCarta(texto: String) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        val w = maxWidth
        val k = w / 320f
        val paso: Dp = k * 24f
        Box(Modifier.fillMaxWidth().aspectRatio(320f / 440f)) {
            Canvas(Modifier.fillMaxSize()) { iconoAncho("papel-carta", size.width) }
            val estilo = Tipo.carta.copy(lineHeight = with(LocalDensity.current) { paso.toSp() })
            Text(
                texto, style = estilo,
                modifier = Modifier.padding(start = k * 30f, end = k * 26f, top = k * 46f),
            )
        }
    }
}

/** Miniatura para las filas del álbum. */
@Composable
internal fun MiniRecuerdo(r: Recuerdo, tam: Dp = 32.dp) {
    Canvas(Modifier.size(tam)) {
        icono(when (r) { is Recuerdo.DePostal -> marcoPostal(r.postal.tipo); is Recuerdo.DeCarta -> "papel-carta" }, size.minDimension)
    }
}
