package posadas.app.ui

import posadas.app.ui.arte.celebra
import androidx.compose.ui.graphics.drawscope.translate
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.foundation.layout.offset
import posadas.app.ui.arte.pintar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import posadas.app.datos.Partida
import posadas.app.ui.arte.Chibi
import posadas.app.ui.comp.Corazones
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.Panel
import posadas.app.ui.posada.HuespedUi
import posadas.app.ui.posada.Mapeo
import posadas.app.ui.posada.Cara
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Moneda
import posadas.app.ui.tema.MonedaCanto
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.Destino
import posadas.juego.Evento
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Un momento que merece parar el juego un segundo. Solo lo bueno: nada de culpa. */
data class Momento(
    val titulo: String,
    val texto: String?,
    val monedas: Long? = null,
    val corazones: Int? = null,
    val huesped: HuespedUi? = null,
    /** C5: la bota recién crecida (de quién es y su etapa). */
    val bota: Pair<Boolean, Int>? = null,
    /** Qué salta de la tarjeta: monedas, corazones o los dos. */
    val chispas: Chispas = Chispas.Monedas,
    /** Para que dos momentos iguales seguidos se celebren los dos. */
    val id: Long = System.nanoTime(),
    /** Si lo hay, no es una tarjeta: es el ritual de la carrera o la llegada a la puerta. */
    val ritual: DatosRitual? = null,
    val llegada: DatosLlegada? = null,
    /** Lote 32: el ilustre cruza con su maleta hacia el costurero (guion de 400 + 600 + 600 ms). */
    val mudanza: Boolean = false,
    /** Lote 43: varias salidas juntas → una página de regreso, no una tarjeta. */
    val regreso: DatosRegreso? = null,
    /** Lote 44: la misma pista cumplida en las dos posadas. */
    val compartida: DatosCompartida? = null,
)

data class DatosCompartida(val huesped: HuespedUi, val donde: String, val enMiPosada: Boolean)

/** Lote 43 · «Mientras estabas fuera». Una fila por carrera, ordenadas por fecha local. */
data class DatosRegreso(val filas: List<FilaRegreso>, val cordonKm: Double, val otra: String, val compartida: Boolean)

data class FilaRegreso(
    val runId: String,
    val dia: String,
    val km: Double,
    val huesped: HuespedUi?,
    /** Dónde está ahora (o qué dejó, si siguió su viaje). */
    val donde: String?,
    /** Si la carrera no contó: el motivo, y queda fuera del recuento de visitas. */
    val descartada: String? = null,
    /** Sigue esperando en el banco, el sillón o la butaca: «Ver a …» tiene sentido. */
    val esperando: Boolean = false,
)

enum class Chispas { Monedas, Corazones, Ambas }

object Momentos {
    /** Los momentos del lote, por importancia (como mucho tres, para no agobiar). */
    fun todos(ev: List<Evento>, p: Partida?): List<Momento> {
        val r = mutableListOf<Momento>()
        var resto = ev
        tusCarrera(ev, p)?.let { (ritual, extra, usados) -> r += ritual; r += extra; resto = resto.filterNot { it in usados } }
        repeat(3) {
            val m = de(resto, p) ?: return r
            r += m
            resto = resto.filterNot { usado(it, m) }
        }
        return r
    }

    /**
     * Tras una carrera tuya (GDD 1.4): el ritual, luego «¡Otra habitación!» si la abrió (los
     * cordones avanzan antes de la llamada) y luego la llegada a la puerta.
     */
    private fun tusCarrera(ev: List<Evento>, p: Partida?): Triple<Momento, List<Momento>, List<Evento>>? {
        if (p == null) return null
        val propias = ev.filterIsInstance<Evento.CarreraContada>().filter { !it.runId.startsWith("otra-") }
        // Auditoría 3.6: varias carreras juntas (p. ej., al volver a abrir la app) → una sola página de regreso.
        if (propias.size > 1) return regreso(ev, p, propias)
        val contada = propias.singleOrNull() ?: return null
        val g = p.carreras.firstOrNull { it.carrera.id == contada.runId } ?: return null
        val car = g.carrera
        val hora = java.time.Instant.ofEpochMilli(car.inicio).atZone(posadas.juego.Dias.ZONA).hour
        val ritual = Momento(
            "Tu carrera", null,
            ritual = DatosRitual(
                car.km, car.tiempoMovS, cuandoDelDia(hora), contada.kmContados * 0.25,
                posadas.app.datos.Otra.nombre(p.soyMei), otraEsMei = !p.soyMei,
            ),
        )
        val usados = mutableListOf<Evento>()
        val extra = mutableListOf<Momento>()
        ev.filterIsInstance<Evento.HabitacionAbierta>().firstOrNull()?.let { h ->
            de(listOf(h), p)?.let { extra += it; usados += h }
        }
        llegadaDe(ev, contada)?.let { ll ->
            val e = p.posada
            val hu = Mapeo.huesped(e, e.huesped(ll.huesped.id) ?: ll.huesped, false).copy(cara = Cara.Contento)
            val n = ll.huesped.nombre
            val ella = Avisos.femenina(n)
            val texto = if (ll.huesped.ilustre != null) when (ll.destino) {
                Destino.SILLON -> "$n ha venido a conocerte. Espera en tu sillón y tendrá el próximo cuarto."
                else -> "$n es una visita ilustre. Te contará su historia en cinco cartas."
            } else when (ll.destino) {
                Destino.BANCO -> "$n ha oído tus pasos. Te espera en el banco."
                Destino.DE_PASO -> "$n viene de paso: dormirá en la butaca del recibidor."
                Destino.SIGUE -> "$n te deja una postal en el mostrador y sigue su viaje."
                Destino.ESPERA -> "$n no tiene sitio, pero se sienta en el banco largo a esperar."
                Destino.SILLON -> "$n espera en tu sillón a que se abra un cuarto."
            }
            extra += Momento("¡Llaman a la puerta!", texto, llegada = DatosLlegada(hu, texto, p.soyMei))
            usados += ll
        }
        return Triple(ritual, extra, usados)
    }

    /**
     * La llegada que trajo ESTA carrera (auditoría 3.6): la que va justo detrás de su «contada», no la primera
     * del lote (que puede ser alguien que pasó del banco largo a un cuarto al hacerse de día).
     */
    internal fun llegadaDe(ev: List<Evento>, contada: Evento.CarreraContada): Evento.Llegada? {
        if (!contada.traeHuesped) return null
        val i = ev.indexOf(contada)
        val tramo = ev.drop(i + 1).takeWhile { it !is Evento.CarreraContada }.filterIsInstance<Evento.Llegada>()
        return tramo.firstOrNull { it.huesped.id == "g-${contada.runId}" } ?: tramo.firstOrNull { it.huesped.ilustre != null }
            ?: tramo.lastOrNull()
    }

    /** «Mientras estabas fuera» (lote 43): cada salida con su fecha, sus km y quién llegó; dónde está ahora. */
    private fun regreso(ev: List<Evento>, p: Partida, propias: List<Evento.CarreraContada>): Triple<Momento, List<Momento>, List<Evento>> {
        val e = p.posada
        val llegadas = mutableListOf<Evento>()
        val es = java.util.Locale.forLanguageTag("es-ES")
        val fmt = java.time.format.DateTimeFormatter.ofPattern("EEEE d", es)
        fun dia(id: String): Pair<Long, String> {
            val ini = p.carreras.firstOrNull { it.carrera.id == id }?.carrera?.inicio ?: 0L
            val t = java.time.Instant.ofEpochMilli(ini).atZone(posadas.juego.Dias.ZONA)
            return ini to t.format(fmt).replaceFirstChar { it.uppercase() }
        }
        val filas = propias.map { c ->
            val ll = llegadaDe(ev, c)?.also { llegadas += it }
            val h = ll?.huesped
            val ahora = h?.let { e.huesped(it.id) }
            val hab = h?.let { x -> e.habitaciones.firstOrNull { it.huesped == x.id } }
            val esperando = h != null && hab == null && (e.banco.any { it.id == h.id } || e.sillon?.id == h.id || e.dePaso?.huesped?.id == h.id)
            val donde = when {
                h == null -> null
                hab != null -> "Ya está en la habitación ${hab.id.drop(1)}."
                e.sillon?.id == h.id -> "Espera en tu sillón a que se abra un cuarto."
                e.dePaso?.huesped?.id == h.id -> "Duerme en la butaca del recibidor."
                e.banco.any { it.id == h.id } -> "Te espera en el banco."
                ll.destino == Destino.SIGUE -> "Te dejó una postal al salir."
                else -> "Ya ha seguido su viaje."
            }
            val hu = h?.let { Mapeo.huesped(e, ahora ?: it, false).copy(cara = Cara.Contento) }
            val (orden, d) = dia(c.runId)
            orden to FilaRegreso(c.runId, d, p.carreras.firstOrNull { it.carrera.id == c.runId }?.carrera?.km ?: 0.0, hu, donde, esperando = esperando)
        } + ev.filterIsInstance<Evento.CarreraDescartada>().filter { !it.runId.startsWith("otra-") }.map { d ->
            val (orden, dd) = dia(d.runId)
            orden to FilaRegreso(d.runId, dd, p.carreras.firstOrNull { it.carrera.id == d.runId }?.carrera?.km ?: 0.0, null, null, descartada = d.motivo)
        }
        val datos = DatosRegreso(
            filas.sortedBy { it.first }.map { it.second },
            propias.sumOf { it.kmContados },
            posadas.app.datos.Otra.nombre(p.soyMei),
            p.nube.conectada,
        )
        return Triple(Momento("Mientras estabas fuera", null, regreso = datos), emptyList(), llegadas)
    }

    private fun usado(e: Evento, m: Momento): Boolean = when (m.titulo) {
        "Una pista, dos insignias" -> e is Evento.IlustreCompartido
        "¡Otra habitación!" -> e is Evento.HabitacionAbierta
        "¡Deseo cumplido!" -> e is Evento.DeseoCumplido
        "¡Llaman a la puerta!" -> e is Evento.Llegada
        "Tarro recogido" -> e is Evento.Recogido
        "Se va con una sonrisa" -> e is Evento.DePasoSeVa
        "¡Tu posada ha crecido!" -> e is Evento.EtapaNueva
        "Carta de Melchora" -> e is Evento.PostalNueva
        "Un regalo para la posada" -> e is Evento.RegaloDeCorazones
        else -> e is Evento.Corazones
    }

    /** Del lote de eventos, el momento más importante (o ninguno si no hay nada que celebrar). */
    fun de(ev: List<Evento>, p: Partida?): Momento? {
        val e = p?.posada ?: return null
        fun hu(id: String, cara: Cara = Cara.Encantado) = e.huesped(id)?.let { Mapeo.huesped(e, it, false).copy(cara = cara) }
        // Lote 44: va primero; nadie llegó antes que nadie y no se premia dos veces.
        ev.filterIsInstance<Evento.IlustreCompartido>().firstOrNull()?.let { c ->
            val il = posadas.juego.Contenido.ILUSTRE[c.ilustre]
            val retrato = e.huesped(c.ilustre)?.let { Mapeo.huesped(e, it, false).copy(cara = Cara.Encantado) }
                ?: HuespedUi(c.ilustre, c.nombre, Mapeo.especie(il?.especie ?: "zorro"), 0, Cara.Encantado, 5, null)
            val lugar = when {
                !c.seQueda -> null
                e.habitaciones.any { it.huesped == c.ilustre } -> "en la habitación ${e.habitaciones.first { it.huesped == c.ilustre }.id.drop(1)}"
                e.sillon?.ilustre == c.ilustre -> "en tu sillón, hasta que se abra un cuarto"
                c.ilustre in e.album.mudados -> "en el costurero del jardín"
                else -> null
            }
            val ella = posadas.app.datos.Otra.nombre(p.soyMei)
            val donde = if (c.seQueda) "${c.nombre} se aloja en tu posada" + (lugar?.let { ", $it" } ?: "") + ". Ambas tenéis su insignia."
            else "${c.nombre} se aloja en la posada de $ella. Ambas tenéis su insignia." + (c.habitacion?.let { " Tu habitación ${it.drop(1)} queda libre para quien llegue." } ?: "")
            return Momento("Una pista, dos insignias", donde, compartida = DatosCompartida(retrato, donde, c.seQueda))
        }
        ev.filterIsInstance<Evento.EtapaNueva>().firstOrNull()?.let {
            val n = it.etapa.coerceIn(1, 5)
            return Momento(
                "¡Tu posada ha crecido!",
                "Se acabaron las obras. " + posadas.app.ui.posada.Progreso.TRAE[n - 1],
                bota = p.soyMei to n, chispas = Chispas.Ambas,
            )
        }
        ev.filterIsInstance<Evento.Mudanza>().firstOrNull()?.let { m ->
            val il = posadas.juego.Contenido.ILUSTRE[m.ilustre]
            val adios = Avisos.DESPEDIDA[m.ilustre]?.let { "«$it» " } ?: ""
            return Momento(
                "Una llave para ${m.nombre}",
                adios + "Ya vive en el costurero del jardín, y la habitación ${m.habitacion.drop(1)} queda libre para quien llegue.",
                huesped = il?.let { HuespedUi(m.ilustre, m.nombre, Mapeo.especie(it.especie), 0, Cara.Encantado, 5, null) },
                chispas = Chispas.Corazones, mudanza = true,
            )
        }
        ev.filterIsInstance<Evento.TulaDespierta>().firstOrNull()?.let {
            // GDD 3.8: nunca reproche por los días sin salir; solo la alegría de verla despierta.
            val n = posadas.juego.despertaresDeTula(e)
            return Momento(
                if (it.siesta) "La siesta de Tula" else "Tula se ha despertado contigo",
                (if (it.siesta) "Agosto la ha dormido en el lazo y tu salida la ha despertado. " else "Se ha estirado, ha bostezado y ha bajado corriendo a la puerta. ") +
                    "Te deja una postal, y quien llegue hoy trae un pelaje poco común." + if (n > 1) " Ya la has despertado $n veces." else "",
                chispas = Chispas.Corazones,
            )
        }
        ev.filterIsInstance<Evento.HabitacionAbierta>().firstOrNull()?.let {
            if (it.porLaOtra) {
                val ella = posadas.app.datos.Otra.nombre(p.soyMei)
                val dp = e.dePaso?.takeIf { _ -> posadas.app.ui.posada.cuartoParaElDePaso(e) != null }
                return Momento(
                    "¡Otra habitación!",
                    "$ella ha corrido y te ha abierto la habitación ${it.habitacion.drop(1)}." + (dp?.let { d -> " ${d.huesped.nombre}, que estaba de paso, puede quedarse." } ?: " Decórala para quien venga."),
                    chispas = Chispas.Corazones,
                )
            }
            return Momento("¡Otra habitación!", "La habitación ${it.habitacion.drop(1)} ya está abierta. Decórala para quien venga.", chispas = Chispas.Ambas)
        }
        ev.filterIsInstance<Evento.DeseoCumplido>().firstOrNull()?.let {
            val nombre = e.huesped(it.huesped)?.nombre ?: "Tu huésped"
            return Momento(
                "¡Deseo cumplido!",
                "¡Qué ilusión le ha hecho a $nombre!" + if (it.deSuEstilo) " Es de su estilo." else "",
                monedas = it.propinaC / 100, huesped = hu(it.huesped), chispas = Chispas.Ambas,
            )
        }
        ev.filterIsInstance<Evento.RegaloDeCorazones>().firstOrNull()?.let {
            val nombre = e.huesped(it.huesped)?.nombre ?: "Tu huésped"
            val m = posadas.juego.Contenido.MUEBLE[it.mueble]
            val por = if (m?.pagina == "recuerdo") "Es el recuerdo de su especie: solo se consigue así." else "Es un regalo exclusivo de esta visita. No se vende en la tienda."
            return Momento("Un regalo para la posada", "$nombre te ha dejado ${Avisos.mueble(it.mueble)}. $por Está en tu almacén.", huesped = hu(it.huesped), chispas = Chispas.Corazones)
        }
        ev.filterIsInstance<Evento.Corazones>().firstOrNull()?.let {
            val nombre = e.huesped(it.huesped)?.nombre ?: "Tu huésped"
            return Momento("$nombre te tiene cariño", null, corazones = it.corazones, huesped = hu(it.huesped), chispas = Chispas.Corazones)
        }
        ev.filterIsInstance<Evento.Llegada>().firstOrNull { it.destino == Destino.BANCO }?.let {
            return Momento("¡Llaman a la puerta!", "${it.huesped.nombre} ha llegado con tu carrera y espera en el banco.", huesped = hu(it.huesped.id, Cara.Contento), chispas = Chispas.Corazones)
        }
        ev.filterIsInstance<Evento.PostalNueva>().firstOrNull { it.postal.tipo == posadas.juego.TipoPostal.REGALO && it.postal.huesped == "melchora" }?.let {
            return Momento(
                "Carta de Melchora",
                "Te escribe desde la posada de ${posadas.app.datos.Otra.nombre(p.soyMei)} y te manda un roscón. Está en tu almacén, y la postal, en el álbum.",
                huesped = HuespedUi("melchora", "Melchora", posadas.app.ui.posada.Especie.Melchora, 0, Cara.Encantado, 0, null),
                chispas = Chispas.Corazones,
            )
        }
        ev.filterIsInstance<Evento.Recogido>().firstOrNull()?.takeIf { it.paraTiC >= 100 }?.let {
            return Momento("Tarro recogido", "A la hucha común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), it.aHuchaC / 100.0)} monedas.", monedas = it.paraTiC / 100)
        }
        ev.filterIsInstance<Evento.DePasoSeVa>().firstOrNull()?.let {
            return Momento("Se va con una sonrisa", "Te deja una postal para el álbum.", monedas = it.propinaC / 100)
        }
        return null
    }
}

/** La tarjeta cae con rebote, suelta chispas y se va sola (o al tocar). */
@Composable
fun Celebracion(m: Momento, onFin: () -> Unit) {
    val entrada = remember(m) { Animatable(0f) }
    val chispas = remember(m) { Animatable(0f) }
    val vista = LocalView.current
    LaunchedEffect(m) {
        vista.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        launch { entrada.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 380f)) }
        launch { delay(120); chispas.animateTo(1f, tween(1100, easing = LinearEasing)) }
        delay(2800)
        entrada.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
        onFin()
    }
    Box(
        Modifier.fillMaxSize()
            .background(Linea.copy(alpha = .18f * entrada.value.coerceIn(0f, 1f)))
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onFin),
        contentAlignment = Alignment.Center,
    ) {
        // Chispas: salen del centro de la tarjeta hacia fuera, giran y se apagan.
        Canvas(Modifier.size(340.dp)) {
            val t = chispas.value
            if (t <= 0f || t >= 1f) return@Canvas
            val n = 14
            for (i in 0 until n) {
                val ang = (i * 2 * PI / n + (i % 3) * .21).toFloat()
                val dist = size.minDimension * (.18f + .3f * FastOutSlowInEasing.transform(t)) * (0.8f + (i % 4) * .1f)
                val c = Offset(center.x + cos(ang) * dist, center.y + sin(ang) * dist - 40f * t)
                val alfa = if (t < .7f) 1f else (1f - (t - .7f) / .3f)
                val esCorazon = when (m.chispas) { Chispas.Monedas -> false; Chispas.Corazones -> true; Chispas.Ambas -> i % 2 == 0 }
                rotate(t * 160f * (if (i % 2 == 0) 1 else -1), c) {
                    // Una de cada tres es confeti del lote 12: monedas y corazones siguen diciendo qué has ganado.
                    if (i % 3 == 2 && posadas.app.ui.arte.MUNDO.containsKey("c:confeti-1")) {
                        val lado = 14.dp.toPx()
                        translate(c.x - lado / 2, c.y - lado / 2) { celebra("confeti-${i % 6 + 1}", lado, alfa) }
                    } else if (esCorazon) corazonito(c, 9.dp.toPx(), alfa) else monedita(c, 8.dp.toPx(), alfa)
                }
            }
        }
        Panel(
            Modifier.widthIn(max = 320.dp).padding(24.dp)
                .graphicsLayer {
                    val v = entrada.value
                    scaleX = .6f + .4f * v; scaleY = .6f + .4f * v
                    rotationZ = (1f - v) * -6f
                    translationY = (1f - v) * -120f
                    alpha = v.coerceIn(0f, 1f)
                }
                .semantics { liveRegion = LiveRegionMode.Polite },
            forma = Formas.panelB,
            relleno = 18.dp,
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (m.mudanza && m.huesped != null) { Mudanza(m.huesped); Spacer(Modifier.height(6.dp)) }
                else m.huesped?.let { Chibi(it.especie, it.pelaje, it.cara, it.semilla, aspecto = it.aspecto, alto = 76.dp); Spacer(Modifier.height(6.dp)) }
                m.bota?.let { (mei, n) -> posadas.app.ui.posada.Progreso.BotaEnPequeno(mei, n, 130.dp); Spacer(Modifier.height(6.dp)) }
                Text(m.titulo, style = Tipo.titulo, textAlign = TextAlign.Center)
                m.texto?.let { Spacer(Modifier.height(4.dp)); Text(it, style = Tipo.texto.copy(color = TextoSuave), textAlign = TextAlign.Center) }
                m.monedas?.takeIf { it > 0 }?.let {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(28.dp); Spacer(Modifier.width(8.dp)); Text("+$it", style = Tipo.contador) }
                }
                m.corazones?.let { Spacer(Modifier.height(10.dp)); Corazones(it, tam = 22.dp) }
            }
        }
    }
}

private fun DrawScope.monedita(c: Offset, r: Float, alfa: Float) {
    drawCircle(MonedaCanto.copy(alpha = alfa), r, c)
    drawCircle(Moneda.copy(alpha = alfa), r * .68f, c)
    drawCircle(Linea.copy(alpha = alfa), r, c, style = Stroke(r * .22f))
}

private fun DrawScope.corazonito(c: Offset, w: Float, alfa: Float) {
    val x = c.x - w / 2; val y = c.y - w / 2
    val p = Path().apply {
        moveTo(x + w * .5f, y + w * .9f)
        cubicTo(x + w * .05f, y + w * .58f, x + w * .02f, y + w * .2f, x + w * .28f, y + w * .14f)
        cubicTo(x + w * .42f, y + w * .11f, x + w * .5f, y + w * .24f, x + w * .5f, y + w * .3f)
        cubicTo(x + w * .5f, y + w * .24f, x + w * .58f, y + w * .11f, x + w * .72f, y + w * .14f)
        cubicTo(x + w * .98f, y + w * .2f, x + w * .95f, y + w * .58f, x + w * .5f, y + w * .9f)
        close()
    }
    drawPath(p, Corazon.copy(alpha = alfa))
    drawPath(p, Linea.copy(alpha = alfa), style = Stroke(w * .12f))
}

/**
 * Lote 32: la mudanza en tres pasos (recoge la maleta, avanza con el asa más alta, cruza y la apoya).
 * Con movimiento reducido, la viñeta final quieta.
 */
@Composable
private fun Mudanza(h: HuespedUi) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val quieto = remember { android.provider.Settings.Global.getFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    val t = remember { Animatable(if (quieto) 1f else 0f) }
    LaunchedEffect(Unit) { if (!quieto) { delay(400); t.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) } }
    Box(Modifier.size(width = 240.dp, height = 84.dp)) {
        val x = (-70f + 70f * t.value)
        // Un saltito al andar: dos pasos en el recorrido; quieto al llegar.
        val bote = if (t.value in 0.01f..0.99f) kotlin.math.abs(sin(t.value * 2 * PI.toFloat() * 2)) * -5f else 0f
        Row(Modifier.align(Alignment.BottomCenter).offset(x = x.dp, y = bote.dp), verticalAlignment = Alignment.Bottom) {
            Chibi(h.especie, h.pelaje, h.cara, h.semilla, aspecto = h.aspecto, alto = 76.dp, animar = false)
            posadas.app.ui.arte.MUNDO["maleta"]?.let { mm ->
                Canvas(Modifier.padding(bottom = (4f + 4f * (1f - t.value)).dp).size(width = 26.dp, height = 21.dp)) {
                    scale(size.width / mm.w, size.height / mm.h, pivot = Offset.Zero) { pintar(mm.d, 1.65f) }
                }
            }
        }
    }
}
