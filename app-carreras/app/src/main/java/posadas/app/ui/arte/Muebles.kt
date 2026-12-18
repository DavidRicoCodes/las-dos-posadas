package posadas.app.ui.arte

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Cereza
import posadas.app.ui.tema.Colorete
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.CristinaSombra
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.HierbaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiSombra
import posadas.app.ui.tema.Melocoton
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Moneda
import posadas.app.ui.tema.MonedaCanto
import posadas.app.ui.tema.Papel
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/*
 * Los muebles, dibujados a mano en código: una sola línea granate (la de la posada), relleno
 * plano y como mucho tres colores por pieza. Todo en una caja de 1×1 que se escala a `r`.
 * Nada de iconos de catálogo: cada mueble es él mismo, también en tamaño sello.
 */

private val Barro = Color(0xFFDE916A)
private val BarroSombra = Color(0xFFB86A48)
private val Madera = Color(0xFFCF9A64)
private val Limon = Color(0xFFF6D964)
private val Cielo = Color(0xFF9CC3E6)
private val Noche = Color(0xFF6A78B0)
private val Crema = Color(0xFFFFF1D6)
private val Seta = Color(0xFFE5675F)
private val Nyora = Color(0xFFC0392B)

/** El lápiz: rellena y repasa con la línea granate. Coordenadas en unidades de 0 a 1. */
private class Lapiz(val d: DrawScope, val r: Float, trazo: Float = 0f) {
    val grueso = if (trazo > 0f) trazo else max(1.2f, r * .05f)
    val st = Stroke(grueso, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun o(x: Float, y: Float) = Offset(x * r, y * r)
    fun s(w: Float, h: Float) = Size(w * r, h * r)

    fun caja(c: Color, x: Float, y: Float, w: Float, h: Float, esq: Float = .06f) {
        d.drawRoundRect(c, o(x, y), s(w, h), CornerRadius(esq * r))
        d.drawRoundRect(Linea, o(x, y), s(w, h), CornerRadius(esq * r), style = st)
    }
    fun bola(c: Color, x: Float, y: Float, rad: Float, borde: Boolean = true) {
        d.drawCircle(c, rad * r, o(x, y))
        if (borde) d.drawCircle(Linea, rad * r, o(x, y), style = st)
    }
    fun ovalo(c: Color, x: Float, y: Float, w: Float, h: Float) {
        d.drawOval(c, o(x, y), s(w, h)); d.drawOval(Linea, o(x, y), s(w, h), style = st)
    }
    fun raya(x1: Float, y1: Float, x2: Float, y2: Float, c: Color = Linea, ancho: Float = grueso) =
        d.drawLine(c, o(x1, y1), o(x2, y2), ancho, StrokeCap.Round)
    fun forma(c: Color, borde: Boolean = true, b: Trazo.() -> Unit) {
        val p = Trazo(r).apply(b).p
        d.drawPath(p, c)
        if (borde) d.drawPath(p, Linea, style = st)
    }
    fun linea(b: Trazo.() -> Unit, c: Color = Linea, ancho: Float = grueso) =
        d.drawPath(Trazo(r).apply(b).p, c, style = Stroke(ancho, cap = StrokeCap.Round, join = StrokeJoin.Round))
    fun recorte(b: Trazo.() -> Unit, dentro: () -> Unit) = d.clipPath(Trazo(r).apply(b).p) { dentro() }
}

private class Trazo(val r: Float) {
    val p = Path()
    fun m(x: Float, y: Float) = p.moveTo(x * r, y * r)
    fun l(x: Float, y: Float) = p.lineTo(x * r, y * r)
    fun q(x1: Float, y1: Float, x: Float, y: Float) = p.quadraticTo(x1 * r, y1 * r, x * r, y * r)
    fun c(x1: Float, y1: Float, x2: Float, y2: Float, x: Float, y: Float) = p.cubicTo(x1 * r, y1 * r, x2 * r, y2 * r, x * r, y * r)
    fun z() = p.close()
}

/**
 * El mueble `id` dentro de un cuadrado de lado `r`. Devuelve false si no tiene dibujo.
 * [trazo] fija el grosor de línea (en el cuarto ampliado, el mismo para piezas grandes y pequeñas).
 */
fun DrawScope.dibujoMueble(id: String, r: Float, trazo: Float = 0f): Boolean {
    // Las piezas con arte del cuarto (ArteCuarto.kt) se pintan con él, a la medida del hueco.
    PIEZAS[id]?.let { dibujo ->
        piezaDeCuarto(dibujo, huecoDeArte(id), r, if (trazo > 0f) trazo else max(1.2f, r * .05f))
        return true
    }
    val k = Lapiz(this, r, trazo)
    when (id) {
        // --- Luz ---
        "lamparita" -> k.lamparita()
        "farol_seta" -> k.farolSeta()
        "candil" -> k.candil()
        "lampara_magdalena" -> k.magdalena(lampara = true)
        "farol_barco" -> k.farol(Mei, MeiSombra)
        "vela" -> k.vela()
        "farol_nieve" -> k.farol(Cielo, Noche, nieve = true)
        "farolillo_papel" -> k.farolilloPapel()
        // --- Textil ---
        "cojin" -> k.cojin(Melocoton, retales = true)
        "cojin_lazo" -> k.cojin(Colorete, lazo = true)
        "manta_hojas" -> k.manta(Hierba, HierbaSombra)
        "mantel" -> k.mantel()
        "hamaca" -> k.hamaca()
        "edredon" -> k.edredon()
        "alfombra" -> k.alfombra(Cristina, CristinaSombra)
        "alfombra_oriente" -> k.alfombra(Cereza, Moneda, oriente = true)
        "camilla" -> k.camilla()
        // --- Plantas ---
        "maceta" -> k.maceta()
        "helecho" -> k.helecho()
        "limonero" -> k.limonero()
        "caracola" -> k.caracola()
        "planta_colgante" -> k.plantaColgante()
        // --- Lectura ---
        "libros" -> k.libros()
        "estante_rama" -> k.estante(Madera, rama = true)
        "estante_caramelo" -> k.estante(Colorete, rama = false)
        "atlas" -> k.atlas()
        "belen" -> k.belen()
        "globo" -> k.globo()
        "maleta_cuadro" -> k.maleta()
        // --- Golosinas ---
        "galletas" -> k.galletas()
        "tarta" -> k.tarta()
        "nyoras" -> k.nyoras()
        "leche_miel" -> k.lecheMiel()
        "roscon" -> k.roscon()
        // --- Otros ---
        "barreno" -> k.barreno()
        "botijo" -> k.botijo()
        "azulejo" -> k.azulejo()
        "columpio_mini" -> k.columpio()
        // --- Papeles: una muestra del rollo ---
        "papel_bosque", "papel_huerta", "papel_dulce", "papel_marinero", "papel_noche" -> k.muestraPapel(id)
        // --- Cuartos v2: camas, techo, pared y ventana ---
        "cama_hierro" -> k.camaHierro()
        "colcha_ganchillo" -> k.colcha()
        "cama_dosel" -> k.camaDosel()
        "bombilla" -> k.bombilla()
        "lampara_cesta" -> k.lamparaCesta()
        "cuadro_flores" -> k.cuadroFlores()
        "cortina_lino" -> k.cortina()
        else -> return muestraCapa(id, r)
    }
    return true
}


/** Para las listas: el mueble dibujado en un cuadrado de `tam`. */
@Composable
fun DibujoMueble(id: String, tam: Dp = 32.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(tam)) { dibujoMueble(id, size.minDimension) }
}

// ---------------------------------------------------------------- Luz

private fun Lapiz.lamparita() {
    raya(.5f, .52f, .5f, .86f)
    caja(MielSombra, .32f, .84f, .36f, .08f, .04f)
    forma(Mei) { m(.3f, .52f); l(.38f, .2f); l(.62f, .2f); l(.7f, .52f); z() }
    bola(Moneda, .5f, .58f, .05f)
    // la pinza
    raya(.66f, .3f, .8f, .24f); raya(.8f, .24f, .82f, .34f)
}

private fun Lapiz.farolSeta() {
    caja(Crema, .4f, .5f, .2f, .36f, .08f)
    bola(Moneda.copy(alpha = .9f), .5f, .66f, .06f, borde = false)
    forma(Seta) { m(.16f, .54f); c(.16f, .18f, .84f, .18f, .84f, .54f); z() }
    bola(Papel, .36f, .4f, .05f, borde = false); bola(Papel, .58f, .32f, .045f, borde = false); bola(Papel, .68f, .46f, .035f, borde = false)
    ovalo(HierbaSombra, .3f, .84f, .4f, .08f)
}

private fun Lapiz.candil() {
    forma(MonedaCanto) { m(.18f, .66f); c(.2f, .9f, .74f, .9f, .82f, .66f); z() }
    raya(.8f, .66f, .9f, .58f)
    linea({ m(.18f, .7f); c(.04f, .7f, .06f, .86f, .2f, .8f) })
    forma(Moneda) { m(.5f, .62f); c(.38f, .5f, .48f, .36f, .5f, .26f); c(.56f, .38f, .64f, .5f, .5f, .62f); z() }
}

private fun Lapiz.magdalena(lampara: Boolean) {
    forma(Colorete) { m(.24f, .54f); l(.32f, .88f); l(.68f, .88f); l(.76f, .54f); z() }
    for (x in listOf(.4f, .5f, .6f)) raya(x, .58f, x - (.5f - x) * .3f + 0f, .84f, Linea.copy(alpha = .5f), grueso * .7f)
    forma(Crema) { m(.2f, .56f); c(.12f, .3f, .34f, .2f, .5f, .22f); c(.66f, .2f, .88f, .3f, .8f, .56f); z() }
    if (lampara) bola(Moneda, .5f, .14f, .07f) else bola(Corazon, .5f, .16f, .06f)
    bola(Corazon, .38f, .4f, .03f, borde = false); bola(Mei, .6f, .36f, .03f, borde = false); bola(Moneda, .52f, .46f, .03f, borde = false)
}

private fun Lapiz.farol(cuerpo: Color, techo: Color, nieve: Boolean = false) {
    raya(.5f, .06f, .5f, .14f)
    linea({ m(.42f, .1f); c(.42f, .02f, .58f, .02f, .58f, .1f) })
    forma(techo) { m(.28f, .28f); l(.5f, .12f); l(.72f, .28f); z() }
    caja(cuerpo, .32f, .28f, .36f, .48f, .04f)
    caja(Moneda, .4f, .36f, .2f, .32f, .1f)
    raya(.5f, .36f, .5f, .68f, Linea, grueso * .6f)
    caja(techo, .28f, .76f, .44f, .08f, .03f)
    if (nieve) {
        forma(Papel) { m(.24f, .3f); q(.3f, .16f, .5f, .1f); q(.7f, .16f, .76f, .3f); q(.66f, .26f, .6f, .32f); q(.52f, .26f, .44f, .32f); q(.36f, .26f, .24f, .3f); z() }
        bola(Papel, .26f, .92f, .03f); bola(Papel, .74f, .94f, .025f); bola(Papel, .84f, .5f, .025f)
    }
}

private fun Lapiz.vela() {
    ovalo(MonedaCanto, .2f, .72f, .6f, .16f)
    linea({ m(.78f, .78f); c(.92f, .74f, .92f, .9f, .8f, .86f) })
    caja(Crema, .4f, .36f, .2f, .42f, .04f)
    linea({ m(.42f, .44f); q(.46f, .5f, .5f, .44f) }, Linea.copy(alpha = .4f))
    forma(Moneda) { m(.5f, .34f); c(.42f, .26f, .46f, .16f, .5f, .1f); c(.56f, .18f, .6f, .26f, .5f, .34f); z() }
}

private fun Lapiz.farolilloPapel() {
    raya(.5f, .04f, .5f, .14f)
    caja(Linea, .42f, .12f, .16f, .06f, .02f)
    forma(Corazon) { m(.42f, .18f); c(.12f, .24f, .12f, .74f, .42f, .82f); l(.58f, .82f); c(.88f, .74f, .88f, .24f, .58f, .18f); z() }
    for (y in listOf(.34f, .5f, .66f)) linea({ m(.22f, y); q(.5f, y + .06f, .78f, y) }, Cereza, grueso * .7f)
    caja(Linea, .42f, .82f, .16f, .05f, .02f)
    raya(.5f, .87f, .5f, .96f)
}

// ---------------------------------------------------------------- Textil

private fun Lapiz.cojin(c: Color, retales: Boolean = false, lazo: Boolean = false) {
    val cuerpo: Trazo.() -> Unit = {
        m(.14f, .3f); q(.5f, .22f, .86f, .3f); q(.8f, .56f, .86f, .8f); q(.5f, .88f, .14f, .8f); q(.2f, .56f, .14f, .3f); z()
    }
    forma(c, b = cuerpo)
    if (retales) recorte(cuerpo) {
        d.drawRect(Mei, o(.14f, .2f), s(.36f, .36f)); d.drawRect(Moneda, o(.5f, .56f), s(.4f, .36f))
        linea({ m(.5f, .24f); l(.5f, .88f) }, Linea.copy(alpha = .6f), grueso * .6f)
        linea({ m(.12f, .56f); l(.88f, .56f) }, Linea.copy(alpha = .6f), grueso * .6f)
    }
    if (retales) linea(cuerpo)
    if (lazo) {
        forma(Corazon) { m(.5f, .55f); l(.32f, .44f); l(.34f, .66f); z() }
        forma(Corazon) { m(.5f, .55f); l(.68f, .44f); l(.66f, .66f); z() }
        bola(Corazon, .5f, .55f, .05f)
    }
    for (p in listOf(.14f to .3f, .86f to .3f, .86f to .8f, .14f to .8f)) bola(c, p.first, p.second, .035f)
}

private fun Lapiz.manta(c: Color, sombra: Color) {
    forma(c) { m(.12f, .36f); l(.88f, .3f); l(.84f, .8f); l(.16f, .84f); z() }
    for ((x, y) in listOf(.32f to .5f, .58f to .46f, .46f to .7f, .72f to .66f)) {
        forma(sombra, borde = false) { m(x - .08f, y + .04f); q(x, y - .1f, x + .08f, y - .04f); q(x, y + .1f, x - .08f, y + .04f); z() }
    }
    linea({ m(.16f, .84f); l(.14f, .9f); m(.3f, .83f); l(.29f, .9f); m(.46f, .82f); l(.46f, .89f); m(.62f, .82f); l(.63f, .88f); m(.78f, .8f); l(.8f, .87f) })
}

private fun Lapiz.mantel() {
    val cuerpo: Trazo.() -> Unit = { m(.12f, .3f); l(.88f, .3f); l(.9f, .76f); q(.5f, .86f, .1f, .76f); z() }
    forma(Papel, b = cuerpo)
    recorte(cuerpo) {
        for (i in 0..4) d.drawRect(Corazon.copy(alpha = .55f), o(.12f + i * .16f, .3f), s(.08f, .6f))
        for (j in 0..3) d.drawRect(Corazon.copy(alpha = .45f), o(.1f, .34f + j * .14f), s(.8f, .07f))
    }
    linea(cuerpo)
}

private fun Lapiz.hamaca() {
    raya(.1f, .2f, .1f, .9f); raya(.9f, .2f, .9f, .9f)
    linea({ m(.1f, .3f); q(.5f, .9f, .9f, .3f) }, Linea, grueso)
    forma(Bandeja) { m(.18f, .36f); q(.5f, .86f, .82f, .36f); q(.5f, .6f, .18f, .36f); z() }
    for (x in listOf(.3f, .42f, .54f, .66f)) raya(x, .44f, x + .04f, .64f, Linea.copy(alpha = .45f), grueso * .6f)
    bola(Mei, .44f, .48f, .07f)
}

private fun Lapiz.edredon() {
    forma(Noche) { m(.1f, .3f); q(.5f, .24f, .9f, .3f); l(.9f, .82f); q(.5f, .9f, .1f, .82f); z() }
    raya(.1f, .56f, .9f, .56f, Linea.copy(alpha = .5f), grueso * .7f)
    raya(.5f, .28f, .5f, .86f, Linea.copy(alpha = .5f), grueso * .7f)
    for ((x, y) in listOf(.28f to .42f, .7f to .4f, .32f to .72f, .68f to .7f)) estrella(x, y, .06f, Moneda)
}

private fun Lapiz.estrella(x: Float, y: Float, rad: Float, c: Color) {
    forma(c, borde = false) {
        for (i in 0 until 10) {
            val a = -Math.PI / 2 + i * Math.PI / 5
            val rr = if (i % 2 == 0) rad else rad * .45f
            val px = x + (cos(a) * rr).toFloat(); val py = y + (sin(a) * rr).toFloat()
            if (i == 0) m(px, py) else l(px, py)
        }
        z()
    }
}

private fun Lapiz.alfombra(c: Color, borde: Color, oriente: Boolean = false) {
    if (oriente) {
        caja(c, .08f, .3f, .84f, .48f, .04f)
        caja(borde, .16f, .38f, .68f, .32f, .03f)
        forma(c) { m(.5f, .42f); l(.66f, .54f); l(.5f, .66f); l(.34f, .54f); z() }
        for (y in listOf(.34f, .44f, .54f, .64f, .74f)) { raya(.02f, y, .08f, y, Linea, grueso * .7f); raya(.92f, y, .98f, y, Linea, grueso * .7f) }
    } else {
        ovalo(c, .06f, .34f, .88f, .44f)
        ovalo(borde, .2f, .42f, .6f, .28f)
        ovalo(Papel, .34f, .5f, .32f, .12f)
    }
}

private fun Lapiz.camilla() {
    forma(Corazon) { m(.16f, .38f); l(.84f, .38f); l(.92f, .86f); l(.08f, .86f); z() }
    recorte({ m(.16f, .38f); l(.84f, .38f); l(.92f, .86f); l(.08f, .86f); z() }) {
        for (i in 0..5) d.drawRect(Cereza.copy(alpha = .45f), o(.08f + i * .15f, .38f), s(.06f, .5f))
    }
    linea({ m(.16f, .38f); l(.84f, .38f); l(.92f, .86f); l(.08f, .86f); z() })
    ovalo(Madera, .12f, .3f, .76f, .14f)
    // el brasero asoma: un brillo cálido abajo
    ovalo(Melocoton, .36f, .8f, .28f, .1f)
}

// ---------------------------------------------------------------- Plantas

private fun Lapiz.macetaBase(c: Color = Barro, sombra: Color = BarroSombra) {
    forma(c) { m(.28f, .6f); l(.72f, .6f); l(.66f, .9f); l(.34f, .9f); z() }
    caja(sombra, .24f, .56f, .52f, .1f, .03f)
}

private fun Lapiz.hoja(x: Float, y: Float, dx: Float, dy: Float, c: Color = Hierba) {
    forma(c) { m(x, y); q(x + dx * .5f - dy * .35f, y + dy * .5f + dx * .35f, x + dx, y + dy); q(x + dx * .5f + dy * .35f, y + dy * .5f - dx * .35f, x, y); z() }
}

private fun Lapiz.maceta() {
    hoja(.5f, .56f, -.26f, -.3f); hoja(.5f, .56f, .28f, -.26f); hoja(.5f, .56f, .02f, -.44f, HierbaSombra)
    macetaBase()
}

private fun Lapiz.helecho() {
    // las frondas: hojas largas con su nervio, que salen del tocón
    for ((dx, dy, c) in listOf(Triple(-.36f, -.3f, HierbaSombra), Triple(.36f, -.32f, HierbaSombra), Triple(-.16f, -.5f, Hierba), Triple(.18f, -.5f, Hierba), Triple(.0f, -.56f, Hierba))) {
        hoja(.5f, .6f, dx, dy, c)
        linea({ m(.5f, .6f); q(.5f + dx * .5f, .6f + dy * .62f, .5f + dx * .85f, .6f + dy * .85f) }, Linea.copy(alpha = .45f), grueso * .6f)
    }
    forma(Madera) { m(.22f, .62f); l(.78f, .62f); l(.82f, .92f); l(.18f, .92f); z() }
    ovalo(Crema, .22f, .56f, .56f, .14f)
    ovalo(Madera, .36f, .59f, .28f, .07f)
}

private fun Lapiz.limonero() {
    raya(.5f, .62f, .5f, .4f, MielSombra, grueso * 1.6f)
    bola(Hierba, .5f, .3f, .22f)
    bola(HierbaSombra, .38f, .24f, .06f, borde = false)
    bola(Limon, .4f, .36f, .06f); bola(Limon, .62f, .26f, .06f); bola(Limon, .56f, .42f, .05f)
    macetaBase(Papel, Mei)
}

private fun Lapiz.caracola() {
    forma(Colorete) { m(.18f, .86f); c(.1f, .5f, .42f, .4f, .62f, .5f); c(.86f, .6f, .9f, .86f, .7f, .9f); z() }
    linea({ m(.3f, .82f); c(.3f, .6f, .56f, .58f, .64f, .72f); c(.68f, .8f, .56f, .84f, .52f, .76f) }, Linea, grueso * .8f)
    hoja(.38f, .46f, -.14f, -.3f); hoja(.46f, .44f, .14f, -.32f, HierbaSombra)
}

private fun Lapiz.plantaColgante() {
    raya(.3f, .04f, .44f, .34f, Linea, grueso * .7f); raya(.7f, .04f, .56f, .34f, Linea, grueso * .7f)
    caja(Linea, .46f, .02f, .08f, .05f, .02f)
    // las ramas que cuelgan, con sus hojitas
    linea({ m(.3f, .5f); c(.2f, .62f, .26f, .78f, .2f, .94f) }, HierbaSombra, grueso)
    linea({ m(.7f, .5f); c(.82f, .62f, .74f, .76f, .8f, .9f) }, HierbaSombra, grueso)
    hoja(.24f, .66f, -.12f, .04f); hoja(.22f, .82f, .12f, .04f); hoja(.76f, .64f, .12f, .04f); hoja(.78f, .8f, -.12f, .04f)
    hoja(.5f, .32f, -.16f, -.14f); hoja(.5f, .32f, .16f, -.14f); hoja(.5f, .32f, .0f, -.2f, HierbaSombra)
    forma(Barro) { m(.26f, .32f); l(.74f, .32f); q(.72f, .58f, .5f, .6f); q(.28f, .58f, .26f, .32f); z() }
    raya(.3f, .42f, .7f, .42f, Crema, grueso * 1.2f)
}

// ---------------------------------------------------------------- Lectura

private fun Lapiz.libros() {
    caja(Cielo, .16f, .7f, .66f, .14f, .03f)
    caja(Corazon, .22f, .56f, .58f, .14f, .03f)
    caja(Mei, .18f, .42f, .62f, .14f, .03f)
    raya(.74f, .45f, .74f, .53f, Papel, grueso); raya(.28f, .73f, .28f, .81f, Papel, grueso)
    forma(Moneda) { m(.56f, .42f); l(.56f, .3f); l(.6f, .34f); l(.64f, .3f); l(.64f, .42f); z() }
}

private fun Lapiz.estante(c: Color, rama: Boolean) {
    if (rama) {
        linea({ m(.12f, .92f); q(.16f, .5f, .12f, .08f) }, MielSombra, grueso * 2f)
        linea({ m(.88f, .92f); q(.84f, .5f, .88f, .08f) }, MielSombra, grueso * 2f)
        hoja(.12f, .2f, .14f, -.08f)
    } else { caja(c, .1f, .08f, .8f, .86f, .08f); caja(Crema, .16f, .14f, .68f, .74f, .05f) }
    for (y in listOf(.46f, .86f)) caja(if (rama) Madera else c, .12f, y, .76f, .06f, .02f)
    caja(Cielo, .22f, .22f, .08f, .24f, .02f); caja(Corazon, .3f, .26f, .08f, .2f, .02f); caja(Mei, .38f, .2f, .08f, .26f, .02f)
    bola(Moneda, .66f, .38f, .07f)
    caja(Cristina, .24f, .66f, .2f, .2f, .04f); caja(Limon, .54f, .62f, .08f, .24f, .02f); caja(Colorete, .62f, .66f, .08f, .2f, .02f)
}

private fun Lapiz.atlas() {
    forma(Noche) { m(.12f, .26f); l(.5f, .32f); l(.88f, .26f); l(.88f, .8f); l(.5f, .86f); l(.12f, .8f); z() }
    raya(.5f, .32f, .5f, .86f)
    estrella(.3f, .5f, .07f, Moneda); estrella(.7f, .46f, .05f, Moneda); estrella(.66f, .66f, .06f, Papel)
    bola(Papel, .32f, .68f, .02f, borde = false); bola(Papel, .22f, .4f, .02f, borde = false)
    raya(.3f, .5f, .32f, .68f, Papel.copy(alpha = .6f), grueso * .5f)
}

private fun Lapiz.belen() {
    forma(Madera) { m(.1f, .48f); l(.5f, .16f); l(.9f, .48f); z() }
    caja(Bandeja, .16f, .46f, .68f, .4f, .03f)
    forma(Barro) { m(.28f, .86f); q(.28f, .6f, .38f, .6f); q(.46f, .6f, .46f, .86f); z() }
    forma(Cielo) { m(.54f, .86f); q(.54f, .6f, .62f, .6f); q(.72f, .6f, .72f, .86f); z() }
    bola(Crema, .37f, .58f, .05f); bola(Crema, .63f, .58f, .05f)
    estrella(.5f, .1f, .07f, Moneda)
}

private fun Lapiz.globo() {
    linea({ m(.22f, .56f); c(.22f, .14f, .78f, .1f, .82f, .5f) }, MielSombra, grueso * 1.2f)
    bola(Cielo, .5f, .42f, .26f)
    forma(Hierba) { m(.36f, .3f); q(.46f, .22f, .52f, .32f); q(.48f, .44f, .38f, .42f); z() }
    forma(Hierba) { m(.56f, .48f); q(.7f, .42f, .7f, .56f); q(.6f, .64f, .56f, .48f); z() }
    raya(.5f, .68f, .5f, .8f, MielSombra, grueso * 1.4f)
    ovalo(Madera, .3f, .8f, .4f, .1f)
}

private fun Lapiz.maleta() {
    caja(Barro, .14f, .36f, .72f, .48f, .08f)
    caja(BarroSombra, .14f, .36f, .72f, .1f, .04f)
    linea({ m(.38f, .36f); l(.38f, .26f); l(.62f, .26f); l(.62f, .36f) })
    raya(.3f, .46f, .3f, .84f, Crema, grueso * 1.4f); raya(.7f, .46f, .7f, .84f, Crema, grueso * 1.4f)
    bola(Moneda, .5f, .58f, .04f)
    caja(Papel, .42f, .66f, .18f, .1f, .02f)
}

// ---------------------------------------------------------------- Golosinas

private fun Lapiz.galletas() {
    caja(Papel, .26f, .3f, .48f, .58f, .12f)
    bola(Madera, .42f, .56f, .1f); bola(Madera, .58f, .72f, .09f)
    bola(BarroSombra, .4f, .54f, .02f, borde = false); bola(BarroSombra, .45f, .6f, .02f, borde = false); bola(BarroSombra, .6f, .7f, .02f, borde = false)
    caja(Corazon, .3f, .2f, .4f, .12f, .04f)
    bola(Corazon, .5f, .16f, .04f)
}

private fun Lapiz.tarta() {
    caja(Mei, .14f, .66f, .72f, .2f, .05f)
    caja(Papel, .24f, .46f, .52f, .2f, .05f)
    caja(Colorete, .34f, .3f, .32f, .16f, .05f)
    linea({ m(.14f, .7f); q(.22f, .76f, .3f, .7f); q(.38f, .76f, .46f, .7f); q(.54f, .76f, .62f, .7f); q(.7f, .76f, .78f, .7f); q(.82f, .74f, .86f, .7f) }, Papel, grueso)
    bola(Corazon, .5f, .24f, .06f)
    raya(.5f, .18f, .54f, .12f, HierbaSombra, grueso)
    caja(Bandeja, .08f, .86f, .84f, .06f, .03f)
}

private fun Lapiz.nyoras() {
    raya(.5f, .04f, .5f, .9f, MielSombra, grueso)
    for ((i, y) in listOf(.18f, .34f, .5f, .66f).withIndex()) {
        val lado = if (i % 2 == 0) -1f else 1f
        forma(Nyora) { m(.5f, y); q(.5f + lado * .3f, y - .02f, .5f + lado * .28f, y + .14f); q(.5f + lado * .14f, y + .18f, .5f, y); z() }
    }
    bola(Nyora, .5f, .84f, .08f)
    raya(.5f, .02f, .5f, .06f, HierbaSombra, grueso * 1.2f)
}

private fun Lapiz.lecheMiel() {
    forma(Papel) { m(.24f, .3f); l(.66f, .3f); l(.62f, .88f); l(.28f, .88f); z() }
    forma(Crema, borde = false) { m(.25f, .4f); l(.65f, .4f); l(.62f, .86f); l(.28f, .86f); z() }
    linea({ m(.24f, .3f); l(.66f, .3f); l(.62f, .88f); l(.28f, .88f); z() })
    linea({ m(.66f, .42f); c(.84f, .42f, .84f, .7f, .64f, .7f) })
    // el tarrito de miel, al lado
    forma(Moneda) { m(.68f, .74f); l(.9f, .74f); l(.88f, .92f); l(.7f, .92f); z() }
    caja(MonedaCanto, .66f, .7f, .26f, .06f, .02f)
    linea({ m(.38f, .22f); q(.34f, .14f, .4f, .08f) }, Linea.copy(alpha = .5f), grueso * .7f)
    linea({ m(.52f, .22f); q(.48f, .14f, .54f, .08f) }, Linea.copy(alpha = .5f), grueso * .7f)
}

private fun Lapiz.roscon() {
    ovalo(Madera, .08f, .34f, .84f, .48f)
    ovalo(Papel, .34f, .5f, .32f, .14f)
    for ((x, y, c) in listOf(Triple(.22f, .5f, Mei), Triple(.36f, .4f, Corazon), Triple(.58f, .38f, Moneda), Triple(.76f, .5f, Seta), Triple(.66f, .7f, Mei), Triple(.3f, .7f, Moneda))) {
        caja(c, x - .05f, y - .03f, .1f, .06f, .02f)
    }
    bola(Papel, .46f, .4f, .02f, borde = false); bola(Papel, .7f, .6f, .02f, borde = false); bola(Papel, .2f, .62f, .02f, borde = false)
}

// ---------------------------------------------------------------- Otros

private fun Lapiz.barreno() {
    forma(Cielo) { m(.1f, .46f); l(.9f, .46f); l(.8f, .86f); l(.2f, .86f); z() }
    ovalo(Papel, .1f, .38f, .8f, .16f)
    bola(Papel, .3f, .34f, .08f); bola(Papel, .44f, .3f, .06f); bola(Papel, .62f, .32f, .07f)
    raya(.16f, .62f, .84f, .62f, Linea.copy(alpha = .5f), grueso * .7f)
}

private fun Lapiz.botijo() {
    forma(Crema) { m(.5f, .2f); c(.12f, .26f, .1f, .86f, .5f, .88f); c(.9f, .86f, .88f, .26f, .5f, .2f); z() }
    linea({ m(.3f, .3f); c(.32f, .08f, .68f, .08f, .7f, .3f) })
    forma(Crema) { m(.74f, .38f); l(.9f, .26f); l(.92f, .3f); l(.8f, .46f); z() }
    caja(Crema, .4f, .14f, .1f, .1f, .02f)
    linea({ m(.2f, .6f); q(.5f, .68f, .8f, .6f) }, Barro, grueso)
}

private fun Lapiz.azulejo() {
    caja(Papel, .14f, .14f, .72f, .72f, .04f)
    caja(Cielo, .2f, .2f, .6f, .6f, .02f)
    forma(Noche) { m(.5f, .26f); l(.74f, .5f); l(.5f, .74f); l(.26f, .5f); z() }
    bola(Moneda, .5f, .5f, .08f)
    for ((x, y) in listOf(.2f to .2f, .8f to .2f, .2f to .8f, .8f to .8f)) bola(Noche, x, y, .05f, borde = false)
}

private fun Lapiz.columpio() {
    linea({ m(.1f, .9f); l(.24f, .1f); l(.76f, .1f); l(.9f, .9f) }, MielSombra, grueso * 1.4f)
    raya(.36f, .1f, .36f, .66f); raya(.64f, .1f, .64f, .66f)
    caja(Colorete, .3f, .64f, .4f, .08f, .03f)
    forma(Corazon) { m(.5f, .58f); c(.38f, .5f, .4f, .4f, .46f, .44f); c(.48f, .45f, .5f, .48f, .5f, .5f); c(.5f, .48f, .52f, .45f, .54f, .44f); c(.6f, .4f, .62f, .5f, .5f, .58f); z() }
}

// ---------------------------------------------------------------- Papeles

/** Un trozo de papel pintado enrollado por abajo, con su dibujito repetido. */
private fun Lapiz.muestraPapel(id: String) {
    val fondo = when (id) { "papel_bosque" -> Mei; "papel_huerta" -> Crema; "papel_dulce" -> Color(0xFFFADADD); "papel_marinero" -> Papel; else -> Noche }
    val trozo: Trazo.() -> Unit = { m(.16f, .1f); l(.84f, .1f); l(.84f, .74f); l(.16f, .74f); z() }
    forma(fondo, b = trozo)
    recorte(trozo) {
        when (id) {
            "papel_marinero" -> for (i in 0..4) d.drawRect(Cielo, o(.16f + i * .16f, .1f), s(.08f, .7f))
            else -> for ((x, y) in listOf(.3f to .24f, .66f to .3f, .44f to .48f, .26f to .62f, .72f to .6f)) when (id) {
                "papel_bosque" -> hoja(x, y + .06f, .04f, -.12f, HierbaSombra)
                "papel_huerta" -> bola(Limon, x, y, .05f)
                "papel_dulce" -> { bola(Corazon, x, y, .045f, borde = false); raya(x, y - .05f, x + .02f, y - .08f, HierbaSombra, grueso * .8f) }
                else -> estrella(x, y, .05f, Moneda)
            }
        }
    }
    linea(trozo)
    // el rollo
    ovalo(fondo, .12f, .7f, .76f, .16f)
    ovalo(Papel, .74f, .72f, .12f, .12f)
}

// ---------------------------------------------------------------- Cuartos v2

private fun Lapiz.camaHierro() {
    // cabecero y piecero de barrotes, con su bola de latón
    linea({ m(.84f, .9f); l(.84f, .3f); q(.84f, .22f, .76f, .22f); l(.7f, .22f); q(.64f, .22f, .64f, .3f); l(.64f, .56f) }, Linea, grueso * 1.2f)
    for (x in listOf(.7f, .76f)) raya(x, .26f, x, .56f, Linea, grueso * .7f)
    bola(Moneda, .84f, .2f, .035f)
    caja(Papel, .1f, .56f, .78f, .16f, .04f)
    forma(Cielo) { m(.1f, .58f); l(.58f, .58f); l(.6f, .78f); l(.1f, .78f); z() }
    caja(Crema, .62f, .48f, .18f, .1f, .05f)
    raya(.14f, .72f, .14f, .9f, Linea, grueso * 1.2f); raya(.84f, .72f, .84f, .9f)
}

private fun Lapiz.colcha() {
    val cuerpo: Trazo.() -> Unit = { m(.1f, .3f); l(.9f, .3f); l(.88f, .82f); q(.5f, .9f, .12f, .82f); z() }
    forma(Crema, b = cuerpo)
    recorte(cuerpo) {
        // los cuadraditos de ganchillo, cada uno con su flor
        for (i in 0..3) for (j in 0..2) {
            val x = .14f + i * .19f; val y = .34f + j * .17f
            bola(if ((i + j) % 2 == 0) Limon else Colorete, x + .08f, y + .07f, .05f, borde = false)
            bola(Crema, x + .08f, y + .07f, .018f, borde = false)
        }
        for (i in 1..3) raya(.1f + i * .19f, .3f, .1f + i * .19f, .9f, Linea.copy(alpha = .35f), grueso * .5f)
        for (j in 1..2) raya(.1f, .3f + j * .17f, .9f, .3f + j * .17f, Linea.copy(alpha = .35f), grueso * .5f)
    }
    linea(cuerpo)
    for (x in listOf(.2f, .36f, .52f, .68f, .82f)) bola(Crema, x, .86f, .025f)
}

private fun Lapiz.camaDosel() {
    // los palos y el tejadillo de tela, con sus caídas recogidas
    raya(.14f, .2f, .14f, .9f, MielSombra, grueso * 1.4f); raya(.86f, .2f, .86f, .9f, MielSombra, grueso * 1.4f)
    forma(Colorete) { m(.08f, .22f); q(.5f, .02f, .92f, .22f); q(.5f, .16f, .08f, .22f); z() }
    forma(Colorete.copy(alpha = .85f)) { m(.14f, .22f); q(.26f, .4f, .16f, .56f); l(.22f, .56f); q(.3f, .38f, .22f, .22f); z() }
    forma(Colorete.copy(alpha = .85f)) { m(.86f, .22f); q(.74f, .4f, .84f, .56f); l(.78f, .56f); q(.7f, .38f, .78f, .22f); z() }
    caja(Papel, .14f, .58f, .72f, .16f, .04f)
    forma(Corazon) { m(.14f, .6f); l(.6f, .6f); l(.62f, .78f); l(.14f, .78f); z() }
    caja(Crema, .64f, .52f, .18f, .1f, .05f)
    bola(Moneda, .5f, .08f, .03f)
}

private fun Lapiz.bombilla() {
    raya(.5f, .0f, .5f, .3f)
    forma(Bandeja) { m(.22f, .5f); q(.24f, .3f, .5f, .3f); q(.76f, .3f, .78f, .5f); z() }
    bola(Moneda, .5f, .58f, .1f)
    linea({ m(.46f, .56f); l(.5f, .6f); l(.54f, .56f) }, Linea.copy(alpha = .6f), grueso * .7f)
    for ((a, b) in listOf(.3f to .74f, .5f to .8f, .7f to .74f)) raya(.5f + (a - .5f) * .6f, .7f, a, b, MonedaCanto.copy(alpha = .7f), grueso * .8f)
}

private fun Lapiz.lamparaCesta() {
    raya(.5f, .0f, .5f, .22f)
    forma(Madera) { m(.18f, .56f); q(.2f, .22f, .5f, .22f); q(.8f, .22f, .82f, .56f); z() }
    recorte({ m(.18f, .56f); q(.2f, .22f, .5f, .22f); q(.8f, .22f, .82f, .56f); z() }) {
        for (y in listOf(.32f, .42f, .52f)) raya(.1f, y, .9f, y, MielSombra, grueso * .9f)
        for (x in listOf(.3f, .42f, .54f, .66f)) raya(x, .2f, x + .04f, .6f, Crema.copy(alpha = .6f), grueso * .6f)
    }
    linea({ m(.18f, .56f); q(.2f, .22f, .5f, .22f); q(.8f, .22f, .82f, .56f); z() })
    bola(Moneda, .5f, .62f, .08f)
    hoja(.24f, .5f, -.1f, .16f); hoja(.76f, .5f, .1f, .16f, HierbaSombra)
}

private fun Lapiz.cuadroFlores() {
    raya(.5f, .08f, .3f, .22f, Linea, grueso * .7f); raya(.5f, .08f, .7f, .22f, Linea, grueso * .7f)
    caja(Madera, .16f, .2f, .68f, .66f, .04f)
    caja(Crema, .24f, .28f, .52f, .5f, .02f)
    linea({ m(.5f, .72f); q(.46f, .54f, .4f, .42f) }, HierbaSombra, grueso)
    linea({ m(.5f, .72f); q(.54f, .54f, .62f, .44f) }, HierbaSombra, grueso)
    bola(Colorete, .4f, .4f, .06f); bola(Moneda, .62f, .42f, .055f); bola(Cristina, .5f, .36f, .05f)
    caja(Corazon, .44f, .66f, .12f, .06f, .02f)
}

private fun Lapiz.cortina() {
    raya(.08f, .14f, .92f, .14f, MielSombra, grueso * 1.6f)
    bola(MielSombra, .08f, .14f, .035f); bola(MielSombra, .92f, .14f, .035f)
    forma(Crema) { m(.12f, .16f); l(.44f, .16f); q(.4f, .5f, .24f, .6f); q(.3f, .76f, .18f, .9f); l(.12f, .9f); z() }
    forma(Crema) { m(.88f, .16f); l(.56f, .16f); q(.6f, .5f, .76f, .6f); q(.7f, .76f, .82f, .9f); l(.88f, .9f); z() }
    caja(Colorete, .18f, .56f, .12f, .06f, .03f); caja(Colorete, .7f, .56f, .12f, .06f, .03f)
    for (x in listOf(.2f, .3f, .7f, .8f)) raya(x, .2f, x - (x - .5f) * .1f, .5f, Linea.copy(alpha = .3f), grueso * .5f)
}
