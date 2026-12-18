package posadas.app.ui.posada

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import posadas.app.datos.Otra
import posadas.app.datos.Partida
import posadas.app.datos.Repositorio
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.icono
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.ChipCara
import posadas.app.ui.comp.Corazones
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.Hoja
import posadas.app.ui.comp.Panel
import posadas.app.ui.comp.TituloHoja
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.HierbaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Cereza
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.EstadoPosada

/**
 * Las pegatinas para la puerta de la otra: las 12 del lote 10 y, sin ofrecerse ya, las 4 de la v1
 * (siguen dibujándose si alguna quedó pegada).
 */
enum class Pegatina(val id: String, val nombre: String, val arte: String? = null) {
    Zapatilla("p01", "una zapatilla con alas", "pegatina-01"),
    Tazas("p02", "dos tazas", "pegatina-02"),
    DosCorazones("p03", "un corazón menta y lavanda", "pegatina-03"),
    Manana("p04", "un sol de mañana", "pegatina-04"),
    Aplauso("p05", "un aplauso", "pegatina-05"),
    Medalla("p06", "una medalla de chocolate", "pegatina-06"),
    Limon("p07", "un limón de Murcia", "pegatina-07"),
    Granada("p08", "una granada", "pegatina-08"),
    Madrono("p09", "un oso con madroño", "pegatina-09"),
    Choca("p10", "un gato y una ardilla chocando la mano", "pegatina-10"),
    Estrella("p11", "una estrella fugaz", "pegatina-11"),
    Tirita("p12", "una tirita con corazón", "pegatina-12"),
    Corazon("corazon", "un corazón"), Margarita("margarita", "una margarita"), Seta("seta", "una seta"), Fresa("fresa", "una fresa");

    companion object {
        /** Las que se ofrecen hoy, en el orden de la hoja. */
        val ofrecidas get() = entries.filter { it.arte != null }
    }
}

/** La rejilla de pegatinas para elegir: cuatro por fila, las ya dejadas hoy, apagadas y torcidas. */
@Composable
private fun RejillaPegatinas(dejadasHoy: Set<String>, onPegatina: (String) -> Unit, lado: androidx.compose.ui.unit.Dp = 64.dp) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Pegatina.ofrecidas.chunked(4).forEach { fila ->
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                fila.forEach { pg ->
                    val dejada = pg.id in dejadasHoy
                    Box(
                        Modifier.size(lado)
                            .background(if (dejada) Bandeja else Papel, Formas.botonB)
                            .border(2.dp, if (dejada) TextoSuave else Linea, Formas.botonB)
                            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, enabled = !dejada) { onPegatina(pg.id) }
                            .semantics { contentDescription = if (dejada) "Ya le has dejado ${pg.nombre}" else "Dejarle ${pg.nombre}" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.size(lado * .72f).graphicsLayer { alpha = if (dejada) .45f else 1f; rotationZ = if (dejada) -8f else 0f }) { dibujarPegatina(pg) }
                    }
                }
            }
        }
    }
}

/**
 * De visita en la posada de la otra: se ve todo y no se cambia nada (GDD §687). Se puede tocar a
 * sus huéspedes para ver su ficha y dejarle pegatinas en la puerta.
 */
@Composable
fun PantallaVisita(p: Partida, onVolver: () -> Unit, onPegatina: (String) -> Unit) {
    val ella = p.otra ?: return
    val nombre = Otra.nombre(p.soyMei)
    // Solo sus cuartos abiertos: su zapatilla se ve terminada, nunca a medias (GDD §98, I1).
    val escena = remember(ella, p.posada.habitaciones.size) {
        Mapeo.escena(ella, !p.soyMei, p.posada.habitaciones.size).let { it.copy(cuartos = it.cuartos.filter { c -> c.abierto }) }
    }
    var ficha by remember { mutableStateOf<String?>(null) }
    val hoy = Repositorio.diaDeHoy(p)
    val dejadasHoy = p.pegatinas.filter { it.dia == hoy }.map { it.tipo }.toSet()

    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("La posada de $nombre", style = Tipo.titulo)
                Etiqueta("${ella.residentes.size} huéspedes · ${ella.habitaciones.size} habitaciones · solo mirar")
            }
            BotonHoja("Volver", onVolver, Modifier.width(112.dp), cara = Papel)
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Paisaje(Modifier.matchParentSize())
            EscenaPosada(
                escena, ella.cordones.ojal.coerceIn(0, 6),
                onCuarto = { id -> ella.habitacion(id)?.huesped?.let { ficha = it } },
                onHuesped = { ficha = it },
                onBanco = { ficha = it },
                onDePaso = { ficha = it },
                onTarro = {}, onPosadera = {}, onOtra = onVolver,
                modifier = Modifier.fillMaxSize().padding(bottom = 10.dp),
            )
        }
        Panel(Modifier.fillMaxWidth(), relleno = 12.dp) {
            Text("Déjale una pegatina en la puerta", style = Tipo.textoFuerte)
            Etiqueta(if (dejadasHoy.isEmpty()) "La verá en su puerta cuando se sincronicen las posadas." else "Hoy llevas ${dejadasHoy.size}. Las verá al sincronizar las posadas.")
            Spacer(Modifier.height(8.dp))
            RejillaPegatinas(dejadasHoy, onPegatina, 52.dp)
        }
    }

    ficha?.let { id -> FichaAjena(ella, id) { ficha = null } }
}

/** La hoja de pegatinas para la puerta de la otra, desde su bota en el mundo. */
@Composable
internal fun HojaPegatinas(p: Partida, onPegatina: (String) -> Unit, cerrar: () -> Unit) {
    val nombre = Otra.nombre(p.soyMei)
    val hoy = Repositorio.diaDeHoy(p)
    val dejadasHoy = p.pegatinas.filter { it.dia == hoy }.map { it.tipo }.toSet()
    Hoja(cerrar) {
        Text("Una pegatina para $nombre", style = Tipo.titulo)
        Etiqueta(if (dejadasHoy.isEmpty()) "Se la dejas en la puerta. La verá cuando se sincronicen las posadas." else "Hoy llevas ${dejadasHoy.size}. Las verá al sincronizar las posadas.")
        Spacer(Modifier.height(12.dp))
        RejillaPegatinas(dejadasHoy, onPegatina)
    }
}

/** La ficha de un huésped de la otra: lo mismo que la tuya, sin botones. */
@Composable
internal fun FichaAjena(e: EstadoPosada, id: String, cerrar: () -> Unit) {
    val h = e.huesped(id) ?: return
    val cuarto = e.habitacionDe(id)
    val hu = Mapeo.huesped(e, h, cuarto != null)
    Hoja(cerrar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chibi(hu.especie, hu.pelaje, hu.cara, hu.semilla, aspecto = hu.aspecto, alto = 64.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(h.nombre, style = Tipo.titulo)
                Corazones(hu.corazones)
                if (cuarto != null) { Spacer(Modifier.height(4.dp)); ChipCara(hu.cara, "Está ", fem = posadas.app.ui.Avisos.femenina(h.nombre)) }
            }
        }
        Etiqueta(
            when {
                cuarto != null -> "Vive en la habitación ${cuarto.id.drop(1)} · " + posadas.app.ui.plural(h.deseosCumplidos, "deseo cumplido", "deseos cumplidos")
                e.dePaso?.huesped?.id == id -> "Está de paso, en la butaca del recibidor."
                else -> "Espera cuarto en el banco."
            },
        )
        Mapeo.deseo(h)?.let { Text("Sueña con ${it.texto}.", style = Tipo.texto) }
    }
}

internal fun DrawScope.dibujarPegatina(p: Pegatina) {
    // El arte del lote 10 ya trae su troquel blanco.
    if (p.arte != null && icono(p.arte, size.minDimension)) return
    val w = size.width
    val tinta = Stroke(2.dp.toPx())
    // Borde blanco de pegatina troquelada.
    drawCircle(Color.White, w * .48f, center)
    drawCircle(Linea.copy(alpha = .25f), w * .48f, center, style = Stroke(1.dp.toPx()))
    when (p) {
        Pegatina.Corazon -> {
            val c = Path().apply {
                moveTo(w * .5f, w * .82f)
                cubicTo(w * .1f, w * .56f, w * .1f, w * .24f, w * .32f, w * .22f)
                cubicTo(w * .42f, w * .21f, w * .5f, w * .3f, w * .5f, w * .36f)
                cubicTo(w * .5f, w * .3f, w * .58f, w * .21f, w * .68f, w * .22f)
                cubicTo(w * .9f, w * .24f, w * .9f, w * .56f, w * .5f, w * .82f); close()
            }
            drawPath(c, Corazon); drawPath(c, Linea, style = tinta)
        }
        Pegatina.Margarita -> {
            for (i in 0 until 8) {
                val a = Math.toRadians(i * 45.0)
                val pc = Offset(w * .5f + (Math.cos(a) * w * .2f).toFloat(), w * .5f + (Math.sin(a) * w * .2f).toFloat())
                drawCircle(Papel, w * .12f, pc); drawCircle(Linea, w * .12f, pc, style = Stroke(1.5.dp.toPx()))
            }
            drawCircle(Miel, w * .12f, center); drawCircle(Linea, w * .12f, center, style = tinta)
        }
        Pegatina.Seta -> {
            drawRoundRect(Papel, Offset(w * .4f, w * .48f), Size(w * .2f, w * .3f), androidx.compose.ui.geometry.CornerRadius(w * .06f))
            drawRoundRect(Linea, Offset(w * .4f, w * .48f), Size(w * .2f, w * .3f), androidx.compose.ui.geometry.CornerRadius(w * .06f), style = tinta)
            val sombrero = Path().apply { moveTo(w * .16f, w * .52f); cubicTo(w * .16f, w * .14f, w * .84f, w * .14f, w * .84f, w * .52f); close() }
            drawPath(sombrero, Cereza); drawPath(sombrero, Linea, style = tinta)
            drawCircle(Papel, w * .05f, Offset(w * .38f, w * .36f)); drawCircle(Papel, w * .04f, Offset(w * .6f, w * .32f))
        }
        else -> {
            val f = Path().apply { moveTo(w * .5f, w * .84f); cubicTo(w * .16f, w * .66f, w * .2f, w * .3f, w * .5f, w * .32f); cubicTo(w * .8f, w * .3f, w * .84f, w * .66f, w * .5f, w * .84f); close() }
            drawPath(f, Corazon); drawPath(f, Linea, style = tinta)
            for ((x, y) in listOf(.4f to .48f, .58f to .5f, .5f to .62f, .44f to .7f)) drawCircle(MielSombra, w * .018f, Offset(w * x, w * y))
            val hoja = Path().apply { moveTo(w * .32f, w * .3f); lineTo(w * .5f, w * .36f); lineTo(w * .68f, w * .3f); lineTo(w * .5f, w * .22f); close() }
            drawPath(hoja, Hierba); drawPath(hoja, HierbaSombra, style = Stroke(1.5.dp.toPx()))
        }
    }
}

/**
 * Las pegatinas que la otra me ha dejado esta semana, pegadas abajo en mi bota, torcidas como
 * pegadas con prisa. Solo se miran: no piden nada.
 */
@Composable
internal fun PegatinasEnMiPuerta(p: Partida, modifier: Modifier = Modifier) {
    val hoy = posadas.app.datos.Repositorio.diaDeHoy(p)
    val recientes = p.pegatinasRecibidas.filter { it.dia >= hoy - 6 }.takeLast(4)
    if (recientes.isEmpty()) return
    val ella = posadas.app.datos.Otra.nombre(p.soyMei)
    Row(
        modifier.semantics(mergeDescendants = true) {
            contentDescription = "$ella te ha dejado " + recientes.mapNotNull { r -> Pegatina.entries.firstOrNull { it.id == r.tipo }?.nombre }.joinToString(", ")
        },
        horizontalArrangement = Arrangement.spacedBy((-6).dp),
    ) {
        recientes.forEachIndexed { i, r ->
            val pg = Pegatina.entries.firstOrNull { it.id == r.tipo } ?: return@forEachIndexed
            Canvas(Modifier.size(28.dp).graphicsLayer { rotationZ = listOf(-12f, 7f, -4f, 10f)[i % 4] }) { dibujarPegatina(pg) }
        }
    }
}

