package posadas.app.ui.arte

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.ui.posada.Cara
import posadas.app.ui.posada.Especie
import posadas.app.ui.tema.Colorete
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Lengua
import posadas.app.ui.tema.Linea
import kotlin.math.abs

/*
 * Chibis provisionales en el estilo «Lápiz y caramelo» (ESTILO.md §8): cabeza un 10 % más ancha
 * que alta, cuerpo de judía, rasgos de especie en la silueta y la misma cara para todos.
 * Viewport 56 × 64 (1 unidad = 1 dp a tamaño 56 dp). La cara no tiembla.
 */
private const val W = 56f
private const val H = 64f

private const val CABEZA = "M 11 30 C 11 18 19 15 28 15 C 37 15 45 18 45 30 C 45 40 38 44 28 44 C 18 44 11 40 11 30 Z"
private const val CUERPO = "M 15 62 C 13 47 19 41 28 41 C 37 41 43 47 41 62 Z"

/** Pelajes: (base, sombra) por especie. El índice de pelaje elige uno. */
private val PELAJES: Map<Especie, List<Pair<Long, Long>>> = mapOf(
    Especie.Gata to listOf(0xFFF6E3C3 to 0xFFE2C49B, 0xFFF0B27A to 0xFFD98E55, 0xFFB9AFA8 to 0xFF958A84, 0xFF6E5A5E to 0xFF54434A, 0xFFFFF5E3 to 0xFFEAD7BE),
    Especie.Ardilla to listOf(0xFFE49A62 to 0xFFC4743F, 0xFFC98A5E to 0xFFA86A42, 0xFFB5A08C to 0xFF96806C, 0xFFE8B98A to 0xFFCC9663, 0xFF9C6B52 to 0xFF7E523E),
    Especie.Erizo to listOf(0xFFF3D9B5 to 0xFF9C7458, 0xFFF0D2B0 to 0xFF7E6250, 0xFFF6E0C4 to 0xFFB08A63),
    Especie.Liebre to listOf(0xFFE7CFB4 to 0xFFCDAE8D, 0xFFF4ECE2 to 0xFFDCCDBC, 0xFFC7A88A to 0xFFA88A6C),
    Especie.Raton to listOf(0xFFC9C0C4 to 0xFFA79CA2, 0xFFE9D9C8 to 0xFFCDB9A4, 0xFFB09A8E to 0xFF917C70),
    Especie.Rana to listOf(0xFFA9D08A to 0xFF7FB06A, 0xFFC6DD8E to 0xFF9EBE66, 0xFF8FC7A4 to 0xFF68A884),
    Especie.Melchora to listOf(0xFFF4ECE2 to 0xFFDCCDBC),
    Especie.Topo to listOf(0xFF96818A to 0xFF887079),
    Especie.Oveja to listOf(0xFFFFF5E3 to 0xFFDDCEC1),
    Especie.Pato to listOf(0xFFFCE0B8 to 0xFFDABD9F),
    Especie.Petirrojo to listOf(0xFFC4874D to 0xFFAD7548),
)

/** Pelajes del arte del lote 08 (los propone Astra en sus NOTAS): base y sombra que sustituyen a los centinelas. */
private val PELAJES_ARTE: Map<Especie, List<Pair<Long, Long>>> = mapOf(
    Especie.Gata to listOf(0xFFF6E3C3 to 0xFFD5BFA7, 0xFFFFB574 to 0xFFDD9A67, 0xFFBCADA6 to 0xFFA69490, 0xFFFFF5E3 to 0xFFDDCEC1, 0xFF997576 to 0xFF8A6669),
    Especie.Ardilla to listOf(0xFFC4874D to 0xFFAD7548, 0xFFEBB574 to 0xFFCC9A67, 0xFFE99764 to 0xFFCB825A, 0xFFB79884 to 0xFFA28374, 0xFFAB6247 to 0xFF995743),
    // Huéspedes: tres comunes y el raro (índice 3), de la tabla del lote 19.
    Especie.Erizo to listOf(0xFFF6E3C3 to 0xFFD5BFA7, 0xFFEBB574 to 0xFFCC9A67, 0xFFFCE0B8 to 0xFFDABD9F, 0xFFB5E3CC to 0xFFA1BFAF),
    Especie.Liebre to listOf(0xFFF6E3C3 to 0xFFD5BFA7, 0xFFFFF5E3 to 0xFFDDCEC1, 0xFFB6A69D to 0xFFA18E89, 0xFFF4A3A0 to 0xFFD48C8B),
    Especie.Raton to listOf(0xFFB7ACB2 to 0xFFA2939A, 0xFFF6E3C3 to 0xFFD5BFA7, 0xFFD4C6F0 to 0xFFBAA8CC, 0xFF6F9FCF to 0xFF6888B1),
    Especie.Rana to listOf(0xFFA9D08A to 0xFF97B079, 0xFFB5E3CC to 0xFFA1BFAF, 0xFF7FB06A to 0xFF75965F, 0xFFFCE0B8 to 0xFFDABD9F),
    Especie.Topo to listOf(0xFF96818A to 0xFF887079, 0xFFB1A1AC to 0xFF9D8A95, 0xFFC4874D to 0xFFAD7548, 0xFFD4C6F0 to 0xFFBAA8CC),
    Especie.Oveja to listOf(0xFFFFF5E3 to 0xFFDDCEC1, 0xFFF6E3C3 to 0xFFD5BFA7, 0xFFD4C6F0 to 0xFFBAA8CC, 0xFFB5E3CC to 0xFFA1BFAF),
    Especie.Pato to listOf(0xFFFCE0B8 to 0xFFDABD9F, 0xFFFFF5E3 to 0xFFDDCEC1, 0xFFEBB574 to 0xFFCC9A67, 0xFFF4A3A0 to 0xFFD48C8B),
    Especie.Petirrojo to listOf(0xFFC4874D to 0xFFAD7548, 0xFFEBB574 to 0xFFCC9A67, 0xFFA29288 to 0xFF917E78, 0xFFCFE4F3 to 0xFFB6C0CE),
    Especie.Melchora to listOf(0xFFF6E3C3 to 0xFFD5BFA7, 0xFFFFF5E3 to 0xFFDDCEC1, 0xFFEBB574 to 0xFFCC9A67, 0xFFD4C6F0 to 0xFFBAA8CC),
    Especie.Zorro to listOf(0xFFFFB574 to 0xFFDD9A67, 0xFFEBB574 to 0xFFCC9A67, 0xFFC4874D to 0xFFAD7548, 0xFFEE6F87 to 0xFFCF6277),
    Especie.Tejon to listOf(0xFF96818A to 0xFF887079, 0xFFB1A1AC to 0xFF9D8A95, 0xFFC4874D to 0xFFAD7548, 0xFFCFE4F3 to 0xFFB6C0CE),
    Especie.Nutria to listOf(0xFFC4874D to 0xFFAD7548, 0xFFEBB574 to 0xFFCC9A67, 0xFFB79884 to 0xFFA28374, 0xFFB5E3CC to 0xFFA1BFAF),
    // Lote 36: la segunda tanda. Los tres de ESPECIES.md y un cuarto, el raro, de la paleta.
    Especie.Ajolote to listOf(0xFFF4A3A0 to 0xFFD48C8B, 0xFFB5E3CC to 0xFFA1BFAF, 0xFFD4C6F0 to 0xFFBAA8CC, 0xFFFFF5E3 to 0xFFDDCEC1),
    Especie.Tucan to listOf(0xFF414974 to 0xFF434367, 0xFF96818A to 0xFF887079, 0xFF6F9FCF to 0xFF6888B1, 0xFFEE6F87 to 0xFFCF6277),
    Especie.Abeja to listOf(0xFFEBB574 to 0xFFCC9A67, 0xFFFFB574 to 0xFFDD9A67, 0xFFFCE0B8 to 0xFFDABD9F, 0xFFD4C6F0 to 0xFFBAA8CC),
    Especie.Burro to listOf(0xFFB79884 to 0xFFA28374, 0xFFB7ACB2 to 0xFFA2939A, 0xFFF6E3C3 to 0xFFD5BFA7, 0xFFCFE4F3 to 0xFFB6C0CE),
    Especie.Buho to listOf(0xFFEBB574 to 0xFFCC9A67, 0xFFB79884 to 0xFFA28374, 0xFFD4C6F0 to 0xFFBAA8CC, 0xFF414974 to 0xFF434367),
    Especie.Cabra to listOf(0xFFF6E3C3 to 0xFFD5BFA7, 0xFFFFF5E3 to 0xFFDDCEC1, 0xFFB6A69D to 0xFFA18E89, 0xFFFFB574 to 0xFFDD9A67),
    Especie.Cerdita to listOf(0xFFF4A3A0 to 0xFFD48C8B, 0xFFF7B9A1 to 0xFFD69D8C, 0xFFFCE0B8 to 0xFFDABD9F, 0xFFD4C6F0 to 0xFFBAA8CC),
    Especie.Tortuga to listOf(0xFFA9D08A to 0xFF97B079, 0xFF7FB06A to 0xFF75965F, 0xFFB5E3CC to 0xFFA1BFAF, 0xFF6F9FCF to 0xFF6888B1),
    Especie.Caracol to listOf(0xFFEBB574 to 0xFFCC9A67, 0xFFF4A3A0 to 0xFFD48C8B, 0xFFD4C6F0 to 0xFFBAA8CC, 0xFFB5E3CC to 0xFFA1BFAF),
    // Ilustres (lote 13): un solo pelaje, el que propone Astra en sus NOTAS.
    Especie.Bartolo to listOf(0xFFC4874D to 0xFFAD7548),
    Especie.Cayetano to listOf(0xFFA9D08A to 0xFF97B079),
    Especie.Nieves to listOf(0xFFEBB574 to 0xFFCC9A67),
    Especie.Abu to listOf(0xFFFFB574 to 0xFFDD9A67),
    Especie.Candida to listOf(0xFFFFF5E3 to 0xFFDDCEC1),
    // Los 14 del lote 29: un solo par de colores cada uno (NOTAS).
    Especie.Felix to listOf(0xFF96818A to 0xFF887079),
    Especie.Ines to listOf(0xFFEBB574 to 0xFFCC9A67),
    Especie.Rosario to listOf(0xFFB7ACB2 to 0xFFA2939A),
    Especie.Blasco to listOf(0xFFFFF5E3 to 0xFFDDCEC1),
    Especie.Rufina to listOf(0xFFC4874D to 0xFFAD7548),
    Especie.Gaspar to listOf(0xFFFCE0B8 to 0xFFDABD9F),
    Especie.Pilar to listOf(0xFFB1A1AC to 0xFF9D8A95),
    Especie.Anselmo to listOf(0xFF6F9FCF to 0xFF6888B1),
    Especie.Mercedes to listOf(0xFF414974 to 0xFF434367),
    Especie.Jacinta to listOf(0xFFFFB574 to 0xFFDD9A67),
    Especie.Leonor to listOf(0xFF6F9FCF to 0xFF6888B1),
    Especie.Facundo to listOf(0xFFF4A3A0 to 0xFFD48C8B),
    Especie.Trinidad to listOf(0xFFEBB574 to 0xFFCC9A67),
    Especie.Eusebio to listOf(0xFFB6A69D to 0xFFA18E89),
)

/** Las marcas heredadas del lote 08 conservan su blanco roto; las nuevas toman el color de la NOTAS del lote 19. */
private val MARCAS_08 = setOf("antifaz", "pecas", "calcetines")

/** Color de #E6E6E6 (marcas y raros nuevos): blanco roto sobre pelaje oscuro; sobre claro, la base con 29 % de tinta. */
private fun colorMarca(base: Long): Long {
    val r = (base shr 16 and 0xFF).toInt(); val g = (base shr 8 and 0xFF).toInt(); val b = (base and 0xFF).toInt()
    val luz = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
    if (luz < 0.62) return 0xFFFFF5E3
    fun mezcla(c: Int, t: Int) = Math.round(c * .71 + t * .29).toInt()
    return 0xFF000000 or (mezcla(r, 0x4A).toLong() shl 16) or (mezcla(g, 0x28).toLong() shl 8) or mezcla(b, 0x32).toLong()
}

/** Nombre del archivo del lote 08 de cada especie. */
private fun Especie.arte(): String = if (this == Especie.PandaRoja) "panda-roja" else name.lowercase()

/** Orden de la ropa, de dentro afuera: cuerpo, espalda, cuello y cabeza. */
private fun ordenPrenda(id: String): Int = when (posadas.juego.Contenido.ROPA_POR_ID[id]?.parte) {
    posadas.juego.Parte.CUERPO -> 0; posadas.juego.Parte.ESPALDA -> 1; posadas.juego.Parte.CUELLO -> 2; else -> 3
}

/** El archivo de arte de una prenda (la ñ no va en los nombres; las bufandas gemelas, una de cada color). */
private fun prendaArte(id: String, especie: Especie): Prenda? = ROPA_ARTE[
    when (id) {
        "pañuelo_lunares" -> "panuelo_lunares"
        "bufandas_gemelas" -> if (especie == Especie.Ardilla) "bufandas_gemelas_lavanda" else "bufandas_gemelas"
        else -> id
    }
]

/**
 * El personaje con el arte del lote 08, en coordenadas 56 × 64: detrás, lo de detrás de la ropa, el cuerpo,
 * la ropa, lo de delante, la cara y la corona. Devuelve false si la especie aún no tiene arte.
 */
private fun DrawScope.personajeArte(
    e: Especie, pelaje: Int, cara: Cara, parpadeo: Float, ropa: List<String>,
    aspecto: posadas.app.ui.posada.AspectoUi = posadas.app.ui.posada.AspectoUi(),
    /** Otra pose del mismo personaje, si la hay: «saluda» (lote 27). */
    pose: String? = null,
): Boolean {
    val capas = pose?.let { PERSONAJES["${e.arte()}-$it"] } ?: PERSONAJES[e.arte()] ?: return false
    // Las posaderas (lote 27): seis pelajes, cada uno con su capa de marca y su color.
    val posa = PELAJES_POSADERA[e]?.let { it[abs(pelaje) % it.size] }
    val (base, sombra) = posa?.let { it.base to it.sombra } ?: PELAJES_ARTE[e]?.let { it[abs(pelaje) % it.size] } ?: return false
    val tinte = teñir(base, sombra)
    val g = 1.75f
    val prendas = ropa.sortedBy(::ordenPrenda).mapNotNull { prendaArte(it, e) }
    // Orden del lote 19: detrás, cuerpo, marca o motivo raro, lo del cuello, delante, cara y lo demás que trae.
    val marca = aspecto.raro?.let { "raro-$it" } ?: aspecto.marca?.let { "marca-$it" }
    val tinteMarca: (Long) -> Long = if (aspecto.marca in MARCAS_08) tinte else {
        val m = colorMarca(base); { c -> if (c == 0xFFE6E6E6) m else tinte(c) }
    }
    val acc = aspecto.accesorios.mapNotNull { id -> posadas.juego.Aspectos.ACCESORIO[id]?.let { it to ACCESORIOS[id] } }.filter { it.second != null }
    capas.detras?.let { pintar(it, g, tinte = tinte) }
    for (p in prendas) p.detras?.let { pintar(it, g) }
    pintar(capas.cuerpo, g, tinte = tinte)
    marca?.let { FIGURAS[it] }?.let { pintar(it, g, tinte = tinteMarca) }
    if (posa != null) FIGURAS["marca-${e.arte()}-${posa.id}"]?.let { m -> pintar(m, g, tinte = { c -> if (c == 0xFFE6E6E6) posa.marca else tinte(c) }) }
    // El complemento va al final, salvo el delantal, que queda bajo las manos (NOTAS del lote 27).
    val complemento = aspecto.complemento?.let { FIGURAS["complemento-$it"] }
    val bajoLasManos = aspecto.complemento?.startsWith("delantal") == true
    for (p in prendas) pintar(p.prenda, g)
    if (bajoLasManos) complemento?.let { pintar(it, g) }
    for ((a, d) in acc) if (a.zona == posadas.juego.Zona.CUELLO) pintar(d!!, g)
    capas.delante?.let { pintar(it, g, tinte = tinte) }
    val gesto = when {
        cara != Cara.Encantado && parpadeo < .5f -> "parpadeo"
        cara == Cara.AGusto -> "a_gusto"
        cara == Cara.Contento -> "contento"
        else -> "encantado"
    }
    CARAS[gesto]?.let { pintar(it, g) }
    for ((a, d) in acc) if (a.zona != posadas.juego.Zona.CUELLO) pintar(d!!, g)
    if (!bajoLasManos) complemento?.let { pintar(it, g) }
    if (e == Especie.Melchora && ropa.none { posadas.juego.Contenido.ROPA_POR_ID[it]?.parte == posadas.juego.Parte.CABEZA }) {
        FIGURAS["melchora-corona"]?.let { pintar(it, g) }
    }
    return true
}

private fun colores(e: Especie, pelaje: Int): Pair<Color, Color> {
    val l = PELAJES[e] ?: PELAJES.getValue(Especie.Raton)
    val (a, b) = l[abs(pelaje) % l.size]
    return Color(a) to Color(b)
}

private fun circulo(cx: Float, cy: Float, r: Float) = "M ${cx - r} $cy a $r $r 0 1 0 ${2 * r} 0 a $r $r 0 1 0 ${-2 * r} 0 Z"

private val cache = HashMap<Triple<Especie, Int, Int>, ImageVector>()

/** El cuerpo de la pieza (todo menos la cara), temblado una sola vez y cacheado. */
fun cuerpoChibi(e: Especie, pelaje: Int, semilla: Int): ImageVector = cache.getOrPut(Triple(e, pelaje, semilla)) {
    val (base, sombra) = colores(e, pelaje)
    ImageVector.Builder("chibi_$e", W.dp, H.dp, W, H).apply {
        val s = semilla
        when (e) {
            Especie.Ardilla -> forma("M 40 60 C 56 58 58 34 48 28 C 43 38 52 47 39 50 Z", sombra, s + 9)
            Especie.Erizo -> forma("M 10 34 L 6 28 L 11 25 L 8 19 L 14 19 L 14 13 L 20 16 L 23 11 L 27 15 L 32 11 L 34 16 L 40 13 L 41 19 L 47 19 L 44 25 L 49 28 L 45 34 Z", sombra, s + 9)
            else -> Unit
        }
        forma(CUERPO, base, s + 1)
        // Barriguita de un tono (la única sombra permitida es plana).
        forma("M 21 61 C 20 52 23 48 28 48 C 33 48 36 52 35 61 Z", sombra.copy(alpha = .45f), s + 2, grosor = 0f, temblor = false)
        when (e) {
            Especie.Gata -> { forma("M 14 24 L 14 11 L 23 18 Z", base, s + 3); forma("M 42 24 L 42 11 L 33 18 Z", base, s + 4) }
            Especie.Ardilla -> { forma("M 15 22 C 12 10 18 8 22 17 Z", base, s + 3); forma("M 41 22 C 44 10 38 8 34 17 Z", base, s + 4) }
            Especie.Liebre, Especie.Melchora -> { forma("M 20 19 C 15 2 24 1 25 17 Z", base, s + 3); forma("M 36 19 C 41 2 32 1 31 17 Z", base, s + 4) }
            Especie.Raton -> { forma(circulo(15f, 18f, 8f), base, s + 3); forma(circulo(41f, 18f, 8f), base, s + 4) }
            Especie.Rana -> { forma(circulo(19f, 18f, 7f), base, s + 3); forma(circulo(37f, 18f, 7f), base, s + 4) }
            else -> Unit
        }
        forma(CABEZA, base, s + 5)
        if (e == Especie.Erizo) forma("M 16 28 C 18 21 38 21 40 28 C 40 38 34 42 28 42 C 22 42 16 38 16 28 Z", Color(0xFFFFF5E3).copy(alpha = .6f), s + 6, grosor = 0f, temblor = false)
        if (e == Especie.Melchora) forma("M 17 18 L 19 9 L 24 14 L 28 7 L 32 14 L 37 9 L 39 18 Z", Color(0xFFFFD25A), s + 7, grosor = 1.75f)
    }.build()
}

/** La cara: ojos, boca y coloretes, en coordenadas del viewport. Nunca triste. */
private fun DrawScope.cara(e: Especie, c: Cara, parpadeo: Float) {
    val ojoY = if (e == Especie.Rana) 18f else 31.5f
    val sep = if (e == Especie.Rana) 9f else 7.1f
    val cx = 28f
    val tinta = Linea
    for (lado in listOf(-1f, 1f)) {
        val x = cx + lado * sep
        when (c) {
            Cara.Encantado -> {
                val p = Path().apply { moveTo(x - 2.2f, ojoY + 1f); quadraticTo(x, ojoY - 2.4f, x + 2.2f, ojoY + 1f) }
                drawPath(p, tinta, style = Stroke(1.75f, cap = StrokeCap.Round))
            }
            Cara.AGusto -> {
                // A gusto: ojos entornados, tranquilos (medio párpado), sin brillo.
                val h = 1.9f * parpadeo.coerceIn(0.15f, 1f)
                drawOval(tinta, Offset(x - 1.4f, ojoY - h / 2 + 0.4f), Size(2.8f, h))
                drawLine(tinta, Offset(x - 1.9f, ojoY - 0.9f), Offset(x + 1.9f, ojoY - 0.9f), 0.9f, StrokeCap.Round)
            }
            Cara.Contento -> {
                // Contento: ojos redondos y grandes con dos brillos.
                val h = 3.6f * parpadeo.coerceIn(0.1f, 1f)
                drawOval(tinta, Offset(x - 1.5f, ojoY - h / 2), Size(3f, h))
                if (parpadeo > 0.5f) {
                    drawCircle(Color.White, 0.7f, Offset(x + 0.55f, ojoY - 0.85f))
                    drawCircle(Color.White, 0.35f, Offset(x - 0.6f, ojoY + 0.8f))
                }
            }
        }
        val alfa = when (c) { Cara.AGusto -> .35f; Cara.Contento -> .8f; Cara.Encantado -> .95f }
        val bY = if (e == Especie.Rana) 33f else 35.2f
        drawOval(Colorete.copy(alpha = alfa), Offset(x + lado * 1.6f - 2.6f, bY - 1.5f), Size(5.2f, 3f))
        if (c == Cara.Encantado) for (k in 0..2) {
            val bx = x + lado * 1.6f - 1.6f + k * 1.4f
            drawLine(Corazon.copy(alpha = .7f), Offset(bx, bY + 0.8f), Offset(bx + 1f, bY - 0.8f), 0.6f, StrokeCap.Round)
        }
    }
    val bocaY = if (e == Especie.Rana) 30f else 35f
    val anchoBoca = if (e == Especie.Rana) 6f else 2.2f
    when (c) {
        Cara.AGusto -> drawPath(Path().apply { moveTo(cx - anchoBoca * .7f, bocaY + 0.3f); quadraticTo(cx, bocaY + 0.9f, cx + anchoBoca * .7f, bocaY + 0.3f) }, tinta, style = Stroke(1.2f, cap = StrokeCap.Round))
        Cara.Contento -> drawPath(Path().apply {
            val a = anchoBoca * 1.25f
            moveTo(cx - a, bocaY - 0.5f); quadraticTo(cx - a / 2, bocaY + 2.3f, cx, bocaY)
            quadraticTo(cx + a / 2, bocaY + 2.3f, cx + a, bocaY - 0.5f)
        }, tinta, style = Stroke(1.4f, cap = StrokeCap.Round))
        Cara.Encantado -> {
            val boca = Path().apply { moveTo(cx - anchoBoca, bocaY - 0.4f); lineTo(cx + anchoBoca, bocaY - 0.4f); quadraticTo(cx + anchoBoca, bocaY + 3.4f, cx, bocaY + 3.4f); quadraticTo(cx - anchoBoca, bocaY + 3.4f, cx - anchoBoca, bocaY - 0.4f); close() }
            drawPath(boca, Lengua)
            drawPath(boca, tinta, style = Stroke(1.1f))
        }
    }
    if (e == Especie.Gata || e == Especie.Raton) {
        drawCircle(Corazon, 0.9f, Offset(cx, bocaY - 1.9f))
    }
}

/**
 * Un chibi con balanceo de reposo (desfasado por su semilla: nunca al unísono).
 * [alto] es el alto en dp; el ancho sale de la proporción 56:64.
 */
@Composable
fun Chibi(
    especie: Especie, pelaje: Int, cara: Cara, semilla: Int,
    modifier: Modifier = Modifier, alto: Dp = 52.dp, animar: Boolean = true,
    /** Lo que lleva puesto (solo la posadera). */
    ropa: List<String> = emptyList(),
    /** Marca, motivo raro y lo que trae (huéspedes del lote 19). */
    aspecto: posadas.app.ui.posada.AspectoUi = posadas.app.ui.posada.AspectoUi(),
    /** Otra pose, si la especie la tiene («saluda»). */
    pose: String? = null,
) {
    val cuerpo = remember(especie, pelaje, semilla) { cuerpoChibi(especie, pelaje, semilla) }
    val pintor = rememberVectorPainter(cuerpo)
    val trans = rememberInfiniteTransition(label = "reposo")
    val desfase = (abs(semilla) % 2400)
    val giro by trans.animateFloat(-2.5f, 2.5f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse, StartOffset(desfase)), label = "giro")
    val parpado by trans.animateFloat(
        1f, 1f,
        infiniteRepeatable(androidx.compose.animation.core.keyframes {
            durationMillis = 2500 + (abs(semilla) % 3500)
            1f at 0; 1f at durationMillis - 130; 0.1f at durationMillis - 70; 1f at durationMillis
        }),
        label = "parpadeo",
    )
    // Encantado: un saltito cada pocos segundos (dos botes cortos).
    val salto by trans.animateFloat(
        0f, 0f,
        infiniteRepeatable(androidx.compose.animation.core.keyframes {
            durationMillis = 3200 + (abs(semilla) % 1800)
            0f at 0; 0f at 2400; 1f at 2560; 0f at 2720; .55f at 2840; 0f at 2960
        }),
        label = "salto",
    )
    Canvas(
        modifier.size(alto * (W / H), alto).graphicsLayer {
            if (animar) {
                rotationZ = giro; transformOrigin = TransformOrigin(0.5f, 1f)
                if (cara == Cara.Encantado) translationY = -salto * size.height * .09f
            }
        },
    ) {
        // Sombra de contacto plana.
        drawOval(Linea.copy(alpha = .12f), Offset(size.width * .2f, size.height * .93f), Size(size.width * .6f, size.height * .07f))
        val p = if (animar && cara != Cara.Encantado) parpado else 1f
        var hecho = false
        scale(size.width / W, size.height / H, pivot = Offset.Zero) { hecho = personajeArte(especie, pelaje, cara, p, ropa, aspecto, pose) }
        if (!hecho) {
            with(pintor) { draw(size) }
            scale(size.width / W, size.height / H, pivot = Offset.Zero) {
                cara(especie, cara, p)
                if (ropa.isNotEmpty()) ropaPuesta(ropa)
            }
        }
    }
}

/**
 * Alguien asomado a una ventana de la bota cerrada: la cabeza y los hombros, recortados por el marco.
 * [sombra]: de noche se ve solo su silueta contra la luz.
 * Con el arte de los lotes 26, 27 y 31 (cabeza, orejas y patitas en el alféizar, 30 × 32 sobre la ventana);
 * las especies que aún no lo tienen, recortando la cabeza de su chibi.
 */
internal fun DrawScope.asomado(e: Especie, pelaje: Int, aspecto: posadas.app.ui.posada.AspectoUi, marco: androidx.compose.ui.geometry.Rect, sombra: Color?) {
    ASOMADOS[e.arte()]?.let { d ->
        val posa = PELAJES_POSADERA[e]?.let { it[abs(pelaje) % it.size] }
        val (base, somb) = posa?.let { it.base to it.sombra } ?: PELAJES_ARTE[e]?.let { it[abs(pelaje) % it.size] } ?: (0xFFC8C8C8 to 0xFFA0A0A0)
        translate(marco.left, marco.top) {
            scale(marco.width / 30f, marco.height / 32f, pivot = Offset.Zero) { pintar(d, 1.65f, tinte = teñir(base, somb)) }
        }
        return
    }
    val capas = PERSONAJES[e.arte()] ?: return
    // La cabeza del chibi mide unas 40 unidades de ancho y los ojos quedan hacia y 30: los ojos, a media ventana.
    val s = marco.width / 44f
    val dx = marco.center.x - W / 2 * s
    val dy = marco.top + marco.height * .58f - 30f * s
    val forma = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(marco, androidx.compose.ui.geometry.CornerRadius(marco.width * .18f))) }
    clipPath(forma) {
        translate(dx, dy) {
            scale(s, s, pivot = Offset.Zero) {
                if (sombra != null) {
                    val c = sombra.toArgb().toLong() and 0xFFFFFFFFL
                    val t: (Long) -> Long = { c }
                    capas.detras?.let { pintar(it, 1.75f, tinte = t) }
                    pintar(capas.cuerpo, 1.75f, tinte = t)
                    capas.delante?.let { pintar(it, 1.75f, tinte = t) }
                } else personajeArte(e, pelaje, Cara.Contento, 1f, emptyList(), aspecto)
            }
        }
    }
}

/** La silueta de un ilustre que aún no ha venido (lote 13): tinta plana, sin pelaje ni cara. */
@Composable
fun Silueta(id: String, alto: Dp, modifier: Modifier = Modifier) {
    val capas = PERSONAJES["silueta-$id"] ?: return
    Canvas(modifier.size(alto * (W / H), alto)) {
        scale(size.width / W, size.height / H, pivot = Offset.Zero) {
            capas.detras?.let { pintar(it, 1.75f) }
            pintar(capas.cuerpo, 1.75f)
            capas.delante?.let { pintar(it, 1.75f) }
        }
    }
}
