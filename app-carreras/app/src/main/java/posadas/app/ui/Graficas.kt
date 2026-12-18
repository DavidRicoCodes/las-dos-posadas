package posadas.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.datos.Analisis
import posadas.app.datos.Muestra
import posadas.app.datos.Punto
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Colorete
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Grafito
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Tipo
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

/*
 * Gráficas de Carreras con la mano de la posada (ESTILO.md): un solo color por gráfica, tinta
 * granate, relleno pastel y nada de rejillas. Los datos no tiemblan: la línea es la de verdad.
 */

/** Curva suave (por puntos medios) con relleno debajo. [muestras] en el tiempo; el eje Y va de [min] a [max]. */
@Composable
fun GraficaCurva(
    muestras: List<Muestra>,
    relleno: Color,
    descripcion: String,
    modifier: Modifier = Modifier,
    alto: Dp = 96.dp,
    min: Float? = null,
    max: Float? = null,
) {
    if (muestras.size < 2) return
    val lo = min ?: muestras.minOf { it.v }
    val hi = (max ?: muestras.maxOf { it.v }).let { if (it - lo < 1e-3f) lo + 1f else it }
    val t0 = muestras.first().t.toFloat()
    val t1 = muestras.last().t.toFloat().let { if (it <= t0) t0 + 1 else it }
    Canvas(modifier.fillMaxWidth().height(alto).semantics { contentDescription = descripcion }) {
        val pad = 3.dp.toPx()
        val w = size.width; val h = size.height - pad * 2
        val pts = muestras.map { Offset((it.t - t0) / (t1 - t0) * w, pad + h - (it.v - lo) / (hi - lo) * h) }
        val curva = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) {
                val a = pts[i - 1]; val b = pts[i]
                quadraticTo(a.x, a.y, (a.x + b.x) / 2, (a.y + b.y) / 2)
            }
            lineTo(pts.last().x, pts.last().y)
        }
        val area = Path().apply { addPath(curva); lineTo(w, size.height); lineTo(0f, size.height); close() }
        drawPath(area, relleno.copy(alpha = .55f))
        drawPath(curva, Linea, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Suelo de tinta, como el de los cuartos.
        drawLine(Linea, Offset(0f, size.height - 1.dp.toPx()), Offset(w, size.height - 1.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
    }
}

/** Barras de [valores] de izquierda a derecha; la última (la de ahora) en miel. Etiqueta de la más alta y de la última. */
@Composable
fun BarrasSemanas(semanas: List<Pair<LocalDate, Double>>, modifier: Modifier = Modifier) {
    if (semanas.isEmpty()) return
    val tope = max(semanas.maxOf { it.second }, 1.0)
    val desc = "Kilómetros por semana, de la más antigua a la actual. " + semanas.joinToString { Avisos.km(it.second) }
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(84.dp).semantics { contentDescription = desc }) {
            val n = semanas.size
            val hueco = 5.dp.toPx()
            val ancho = (size.width - hueco * (n - 1)) / n
            val r = CornerRadius(5.dp.toPx())
            semanas.forEachIndexed { i, (_, km) ->
                val x = i * (ancho + hueco)
                val ahora = i == n - 1
                if (km <= 0.0) {
                    // Semana sin salidas: una rayita de tiza, sin reproche.
                    drawLine(Grafito, Offset(x + ancho * .2f, size.height - 2.dp.toPx()), Offset(x + ancho * .8f, size.height - 2.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
                } else {
                    val alto = max(6.dp.toPx(), (km / tope * (size.height - 4.dp.toPx())).toFloat())
                    val tl = Offset(x, size.height - alto)
                    drawRoundRect(if (ahora) Miel else Bandeja, tl, Size(ancho, alto), r)
                    drawRoundRect(Linea, tl, Size(ancho, alto), r, style = Stroke(2.dp.toPx()))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Text("hace ${semanas.size - 1} semanas", Modifier.weight(1f), style = Tipo.etiqueta)
            Text("esta", style = Tipo.etiqueta)
        }
    }
}

/** Parciales por km: barras horizontales, más largas cuanto más ágil. El más ágil en hierba y el más tranquilo en papel. */
@Composable
fun BarrasParciales(parciales: List<Analisis.Parcial>, modifier: Modifier = Modifier) {
    if (parciales.isEmpty()) return
    val enteros = parciales.filter { it.metros == 1000 }
    val agil = enteros.minByOrNull { it.seg }
    val tranquilo = enteros.maxByOrNull { it.seg }.takeIf { enteros.size >= 2 }
    // Velocidad de cada parcial, en m/s, para que la barra crezca con lo ágil.
    val vel = parciales.map { it.metros.toFloat() / it.seg.coerceAtLeast(1) }
    val lo = vel.min() * .8f
    val hi = vel.max()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        parciales.forEachIndexed { i, p ->
            val ritmoTxt = ritmo(p.seg, p.metros / 1000.0).removeSuffix(" /km")
            val nota = when (p) { agil -> "el más ágil"; tranquilo -> "el más tranquilo"; else -> null }
            val etiqueta = if (p.metros == 1000) "km ${p.km}" else "${p.metros} m"
            Row(
                Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(etiqueta, Modifier.width(52.dp), style = Tipo.etiqueta)
                val f = if (hi - lo < 1e-3f) 1f else (vel[i] - lo) / (hi - lo)
                Box(Modifier.weight(1f)) {
                    Box(
                        Modifier.fillMaxWidth(.35f + .65f * f).height(22.dp)
                            .background(if (p == agil && enteros.size >= 2) Hierba else if (p == tranquilo) Papel else Bandeja, RoundedCornerShape(7.dp))
                            .border(2.dp, Linea, RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) { Text(ritmoTxt, style = Tipo.numero.copy(fontSize = Tipo.etiqueta.fontSize)) }
                }
                Text(nota ?: "", Modifier.width(92.dp).padding(start = 6.dp), style = Tipo.etiqueta)
            }
        }
    }
}

private val NOMBRES_ZONA = listOf("Suave", "A gusto", "Alegre", "Con fuerza", "A tope")
private val COLORES_ZONA = listOf(Mei, Hierba, Miel, Colorete, Corazon)

/** El tiempo en cada zona de pulso: una tira de colores y la leyenda con los minutos. */
@Composable
fun ZonasPulso(zonas: IntArray, modifier: Modifier = Modifier) {
    val total = zonas.sum()
    if (total <= 0) return
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(20.dp)) {
            val r = CornerRadius(8.dp.toPx())
            var x = 0f
            zonas.forEachIndexed { i, s ->
                val w = s.toFloat() / total * size.width
                if (w > 0f) drawRect(COLORES_ZONA[i], Offset(x, 0f), Size(w, size.height))
                x += w
            }
            drawRoundRect(Linea, Offset.Zero, size, r, style = Stroke(2.dp.toPx()))
        }
        zonas.forEachIndexed { i, s ->
            if (s < 30) return@forEachIndexed
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(12.dp).background(COLORES_ZONA[i], CircleShape).border(1.5.dp, Linea, CircleShape))
                Text(NOMBRES_ZONA[i], Modifier.padding(start = 8.dp).weight(1f), style = Tipo.texto)
                Text(duracion(s), style = Tipo.numero, textAlign = TextAlign.End)
            }
        }
    }
}

/** El trazo de la ruta sobre papel, sin mapa: la salida en hierba y la llegada en corazón. */
@Composable
fun TrazoRuta(ruta: List<Punto>, modifier: Modifier = Modifier) {
    if (ruta.size < 2) return
    val la0 = ruta.minOf { it.la }; val la1 = ruta.maxOf { it.la }
    val lo0 = ruta.minOf { it.lo }; val lo1 = ruta.maxOf { it.lo }
    // Los grados de longitud se estrechan con la latitud.
    val k = cos(Math.toRadians((la0 + la1) / 2)).toFloat()
    Canvas(modifier.fillMaxWidth().height(180.dp).semantics { contentDescription = "El trazo de la ruta" }) {
        val pad = 14.dp.toPx()
        val ancho = ((lo1 - lo0) * k).toFloat().coerceAtLeast(1e-6f)
        val alto = (la1 - la0).toFloat().coerceAtLeast(1e-6f)
        val esc = min((size.width - pad * 2) / ancho, (size.height - pad * 2) / alto)
        val dx = (size.width - ancho * esc) / 2; val dy = (size.height - alto * esc) / 2
        fun p(q: Punto) = Offset(dx + ((q.lo - lo0) * k).toFloat() * esc, dy + (la1 - q.la).toFloat() * esc)
        val camino = Path().apply { val a = p(ruta[0]); moveTo(a.x, a.y); ruta.drop(1).forEach { val b = p(it); lineTo(b.x, b.y) } }
        drawPath(camino, Miel, style = Stroke(7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(camino, Linea, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 7f))))
        listOf(ruta.first() to Hierba, ruta.last() to Colorete).forEach { (q, c) ->
            drawCircle(c, 6.dp.toPx(), p(q)); drawCircle(Linea, 6.dp.toPx(), p(q), style = Stroke(2.dp.toPx()))
        }
    }
}
