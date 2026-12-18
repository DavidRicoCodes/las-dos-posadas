package posadas.app.ui.arte

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.ui.tema.Colorete
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.CristinaSombra
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.HierbaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiSombra
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Moneda
import posadas.app.ui.tema.Papel

/*
 * La ropa de la posadera, en las coordenadas del chibi (56 × 64): la cabeza va de x 11 a 45 y
 * de y 15 a 44; el cuello, en y 41-47. Misma línea granate que el cuerpo. Vale para todas las
 * especies (las orejas quedan debajo del gorro o asoman por detrás de la diadema).
 */

private const val G = 1.75f

private fun camino(b: Path.() -> Unit) = Path().apply(b)

private fun DrawScope.pieza(p: Path, c: Color) {
    drawPath(p, c)
    drawPath(p, Linea, style = Stroke(G, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.bolita(c: Color, x: Float, y: Float, r: Float, borde: Boolean = true) {
    drawCircle(c, r, Offset(x, y))
    if (borde) drawCircle(Linea, r, Offset(x, y), style = Stroke(G * .8f))
}

/** Dibuja lo que lleva puesto, de abajo arriba (primero el cuello, luego la cabeza). */
fun DrawScope.ropaPuesta(ids: List<String>) {
    ids.sortedBy { if (it in CUELLO) 0 else 1 }.forEach { prenda(it) }
}

private val CUELLO = setOf("bufanda_cordon", "pañuelo_lunares", "bufandas_gemelas", "chapa_sello")

/** Una prenda en coordenadas del chibi. Las que aún no tienen dibujo no pintan nada. */
fun DrawScope.prenda(id: String) {
    when (id) {
        "bufanda_cordon" -> {
            val cola = camino { moveTo(33f, 45f); lineTo(39f, 45f); lineTo(38.5f, 55f); lineTo(33.5f, 55f); close() }
            pieza(cola, Cristina)
            drawLine(CristinaSombra, Offset(34f, 51.5f), Offset(38f, 51.5f), 1.4f)
            val banda = camino { moveTo(13f, 42f); cubicTo(19f, 46.5f, 37f, 46.5f, 43f, 42f); lineTo(43.5f, 46f); cubicTo(37f, 50.5f, 19f, 50.5f, 12.5f, 46f); close() }
            pieza(banda, Cristina)
            for (x in listOf(19f, 25f, 31f, 37f)) drawLine(CristinaSombra, Offset(x, 45.6f), Offset(x + .6f, 48.8f), 1.3f, StrokeCap.Round)
        }
        "pañuelo_lunares" -> {
            val p = camino { moveTo(13f, 42f); cubicTo(19f, 46f, 37f, 46f, 43f, 42f); lineTo(29f, 56f); lineTo(27f, 56f); close() }
            clipPath(p) {
                pieza(p, Corazon)
                for ((x, y) in listOf(20f to 46f, 27f to 48f, 34f to 46f, 24f to 51f, 31f to 52f)) bolita(Papel, x, y, 1.3f, borde = false)
            }
            drawPath(p, Linea, style = Stroke(G, join = StrokeJoin.Round))
            bolita(Corazon, 28f, 45.5f, 2.2f)
        }
        "diadema_flor" -> {
            drawPath(camino { moveTo(14.5f, 25f); cubicTo(16f, 13.5f, 40f, 13.5f, 41.5f, 25f) }, Linea, style = Stroke(4.2f, cap = StrokeCap.Round))
            drawPath(camino { moveTo(14.5f, 25f); cubicTo(16f, 13.5f, 40f, 13.5f, 41.5f, 25f) }, HierbaSombra, style = Stroke(2f, cap = StrokeCap.Round))
            val cx = 35f; val cy = 16.5f
            for (i in 0 until 5) {
                val a = Math.toRadians(-90.0 + i * 72.0)
                bolita(Colorete, cx + (kotlin.math.cos(a) * 3.2f).toFloat(), cy + (kotlin.math.sin(a) * 3.2f).toFloat(), 2.3f)
            }
            bolita(Moneda, cx, cy, 1.8f)
            bolita(Hierba, 30f, 15.6f, 1.5f)
        }
        "gorro_lana" -> {
            pieza(camino { moveTo(11.5f, 27f); cubicTo(11f, 9f, 45f, 9f, 44.5f, 27f); close() }, MeiSombra)
            for (x in listOf(20f, 28f, 36f)) drawLine(Mei, Offset(x, 14f), Offset(x, 24f), 1.6f, StrokeCap.Round)
            pieza(camino { moveTo(10.5f, 24f); cubicTo(18f, 21.5f, 38f, 21.5f, 45.5f, 24f); lineTo(45.5f, 29f); cubicTo(38f, 26.5f, 18f, 26.5f, 10.5f, 29f); close() }, Mei)
            bolita(Papel, 28f, 9.5f, 3.4f)
        }
        "gorro_pompon" -> {
            pieza(camino { moveTo(11.5f, 27f); cubicTo(11f, 9f, 45f, 9f, 44.5f, 27f); close() }, Corazon)
            pieza(camino { moveTo(10.5f, 24f); cubicTo(18f, 21.5f, 38f, 21.5f, 45.5f, 24f); lineTo(45.5f, 29f); cubicTo(38f, 26.5f, 18f, 26.5f, 10.5f, 29f); close() }, Papel)
            bolita(Papel, 28f, 8.5f, 4.6f)
        }
        "corona_reyes" -> {
            pieza(camino { moveTo(17f, 19f); lineTo(18.5f, 8f); lineTo(23.5f, 13.5f); lineTo(28f, 5.5f); lineTo(32.5f, 13.5f); lineTo(37.5f, 8f); lineTo(39f, 19f); close() }, Moneda)
            bolita(Corazon, 28f, 15.2f, 1.6f, borde = false); bolita(Mei, 22f, 16f, 1.3f, borde = false); bolita(Mei, 34f, 16f, 1.3f, borde = false)
            bolita(Moneda, 28f, 5.2f, 1.4f)
        }
        "sombrero_paja" -> {
            drawOval(Miel, Offset(4f, 19.5f), Size(48f, 8f)); drawOval(Linea, Offset(4f, 19.5f), Size(48f, 8f), style = Stroke(G))
            pieza(camino { moveTo(17f, 23f); cubicTo(17f, 9f, 39f, 9f, 39f, 23f); close() }, Miel)
            pieza(camino { moveTo(17.3f, 19f); cubicTo(24f, 20.5f, 32f, 20.5f, 38.7f, 19f); lineTo(38.9f, 22.6f); cubicTo(32f, 24f, 24f, 24f, 17.1f, 22.6f); close() }, Corazon)
            drawLine(MielSombra, Offset(23f, 14f), Offset(24f, 17.5f), 1.2f, StrokeCap.Round)
            drawLine(MielSombra, Offset(31f, 13f), Offset(32f, 17f), 1.2f, StrokeCap.Round)
        }
        "gorra_correr" -> {
            pieza(camino { moveTo(13f, 25f); cubicTo(13f, 11f, 43f, 11f, 43f, 25f); close() }, CristinaSombra)
            pieza(camino { moveTo(30f, 24f); cubicTo(38f, 22f, 48f, 23f, 51f, 26f); cubicTo(46f, 28f, 38f, 27.5f, 30f, 27f); close() }, Cristina)
            bolita(Cristina, 28f, 12.5f, 1.6f)
        }
        "cinta_pelo" -> {
            drawPath(camino { moveTo(12f, 25f); cubicTo(14f, 13f, 42f, 13f, 44f, 25f) }, Linea, style = Stroke(5f, cap = StrokeCap.Round))
            drawPath(camino { moveTo(12f, 25f); cubicTo(14f, 13f, 42f, 13f, 44f, 25f) }, Corazon, style = Stroke(2.8f, cap = StrokeCap.Round))
        }
    }
}

/** Para las listas: la prenda sola, en un cuadrado de `tam` (se recorta la zona de la cabeza). */
@Composable
fun DibujoPrenda(id: String, tam: Dp = 34.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(tam)) {
        val cuello = id in CUELLO
        // Encuadre: 44×44 unidades alrededor de la cabeza o del cuello.
        val (x0, y0) = if (cuello) 6f to 26f else 6f to 2f
        val k = size.minDimension / 44f
        scale(k, k, pivot = Offset.Zero) { translate(-x0, -y0) { prenda(id) } }
    }
}
