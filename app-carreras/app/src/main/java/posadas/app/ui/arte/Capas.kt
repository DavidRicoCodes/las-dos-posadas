package posadas.app.ui.arte

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Colorete
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.HierbaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Moneda
import posadas.app.ui.tema.Papel
import kotlin.math.cos
import kotlin.math.sin

/*
 * Las capas del cuarto (REVISION-1 §4.2): el papel de la pared, el suelo en perspectiva suave y la
 * ventana con su vista. Mismo lápiz que los muebles: línea granate, relleno plano, pocos colores.
 * Se usan en el cuarto ampliado y, en pequeño, como muestra en las listas.
 */

private val Madera = Color(0xFFCF9A64)
private val MaderaSombra = Color(0xFFB07A48)
private val Barro = Color(0xFFDE916A)
private val BarroSombra = Color(0xFFB86A48)
private val Cielo = Color(0xFF9CC3E6)
private val CieloClaro = Color(0xFFCFE4F3)
private val Mar = Color(0xFF6F9FCF)
private val Noche = Color(0xFF6A78B0)
private val NocheHondo = Color(0xFF4E5A8C)
private val Limon = Color(0xFFF6D964)
private val Rosa = Color(0xFFFBDDE3)
private val Cubierta = Color(0xFFBF9670)
private val SueloDesnudo = Color(0xFFE2B47C)

/** Color de fondo de la pared según el papel (o la pared desnuda). */
fun colorPared(papel: String?): Color = when (papel) {
    "papel_bosque" -> Color(0xFFDCEBCB)
    "papel_huerta" -> Color(0xFFFFF0B8)
    "papel_dulce" -> Rosa
    "papel_marinero" -> Papel
    "papel_noche" -> Color(0xFFCDD3EE)
    else -> Papel
}

/** El dibujito repetido del papel, dentro de [r]. [paso] es la separación entre motivos. */
fun DrawScope.motivoPapel(papel: String?, r: Rect, paso: Float, g: Float) {
    if (papel == null) return
    clipRect(r.left, r.top, r.right, r.bottom) {
        if (papel == "papel_marinero") {
            var x = r.left
            while (x < r.right) { drawRect(Cielo.copy(alpha = .55f), Offset(x, r.top), Size(paso * .3f, r.height)); x += paso * .62f }
            return@clipRect
        }
        var fila = 0
        var y = r.top + paso * .5f
        while (y < r.bottom + paso) {
            var x = r.left + (if (fila % 2 == 0) paso * .3f else paso * .8f)
            while (x < r.right + paso) {
                val t = paso * .16f
                when (papel) {
                    "papel_bosque" -> hojita(x, y, t * 1.4f, HierbaSombra.copy(alpha = .7f))
                    "papel_huerta" -> { drawCircle(Limon, t, Offset(x, y)); drawCircle(MielSombra.copy(alpha = .5f), t, Offset(x, y), style = Stroke(g * .5f)) }
                    "papel_dulce" -> corazonito(x, y, t * 1.1f, Corazon.copy(alpha = .55f))
                    else -> estrellita(x, y, t * 1.1f, Moneda)
                }
                x += paso
            }
            y += paso * .8f; fila++
        }
    }
}

private fun DrawScope.hojita(x: Float, y: Float, t: Float, c: Color) {
    val p = Path().apply { moveTo(x, y + t); quadraticTo(x - t * .9f, y, x, y - t); quadraticTo(x + t * .9f, y, x, y + t); close() }
    drawPath(p, c)
}

private fun DrawScope.corazonito(x: Float, y: Float, t: Float, c: Color) {
    val p = Path().apply {
        moveTo(x, y + t); cubicTo(x - t * 1.6f, y - t * .2f, x - t * .6f, y - t * 1.4f, x, y - t * .4f)
        cubicTo(x + t * .6f, y - t * 1.4f, x + t * 1.6f, y - t * .2f, x, y + t); close()
    }
    drawPath(p, c)
}

fun DrawScope.estrellita(x: Float, y: Float, t: Float, c: Color) {
    val p = Path()
    for (i in 0 until 10) {
        val a = -Math.PI / 2 + i * Math.PI / 5
        val rr = if (i % 2 == 0) t else t * .45f
        val px = x + (cos(a) * rr).toFloat(); val py = y + (sin(a) * rr).toFloat()
        if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
    }
    p.close(); drawPath(p, c)
}

/**
 * El suelo [piso] en el trapecio de fondo [arriba] (más estrecho) y frente [abajo]: las juntas se
 * abren hacia delante, que es lo que da la perspectiva sin dibujar un punto de fuga.
 */
fun DrawScope.dibujarPiso(piso: String?, arriba: Pair<Float, Float>, abajo: Pair<Float, Float>, y0: Float, y1: Float, g: Float) {
    val forma = Path().apply { moveTo(arriba.first, y0); lineTo(arriba.second, y0); lineTo(abajo.second, y1); lineTo(abajo.first, y1); close() }
    val base = when (piso) {
        "piso_tarima" -> Madera; "piso_musgo" -> Hierba; "piso_barro" -> Barro; "piso_damero" -> Rosa
        "piso_cubierta" -> Cubierta; "piso_noche" -> Noche; else -> SueloDesnudo
    }
    drawPath(forma, base)
    // Un punto del suelo: u de 0 a 1 a lo ancho, v de 0 (fondo) a 1 (delante).
    fun punto(u: Float, v: Float): Offset {
        val l = arriba.first + (abajo.first - arriba.first) * v
        val r = arriba.second + (abajo.second - arriba.second) * v
        return Offset(l + (r - l) * u, y0 + (y1 - y0) * v)
    }
    // Filas que se separan hacia delante.
    val filas = listOf(0f, .16f, .36f, .62f, 1f)
    val junta = Linea.copy(alpha = .32f)
    clipPath(forma) {
        when (piso) {
            "piso_tarima", "piso_cubierta" -> {
                val n = if (piso == "piso_tarima") 9 else 7
                for (i in 1 until n) drawLine(junta, punto(i / n.toFloat(), 0f), punto(i / n.toFloat(), 1f), g * .6f)
                // las testas de las tablas, al tresbolillo
                for ((k, v) in filas.dropLast(1).withIndex()) for (i in 0 until n) if ((i + k) % 3 == 0) {
                    val u = (i + .5f) / n
                    drawLine(junta, punto(u - .5f / n, v + .1f), punto(u + .5f / n, v + .1f), g * .6f)
                }
                if (piso == "piso_cubierta") for (v in filas.drop(1).dropLast(1)) for (i in 0 until n) drawCircle(Linea.copy(alpha = .4f), g * .5f, punto((i + .5f) / n, v))
            }
            "piso_barro" -> {
                for (i in 1 until 7) drawLine(BarroSombra, punto(i / 7f, 0f), punto(i / 7f, 1f), g * .7f)
                for (v in filas.drop(1).dropLast(1)) drawLine(BarroSombra, punto(0f, v), punto(1f, v), g * .7f)
            }
            "piso_damero" -> for (k in 0 until filas.size - 1) for (i in 0 until 8) if ((i + k) % 2 == 0) {
                val c = Path().apply {
                    val a = punto(i / 8f, filas[k]); val b = punto((i + 1) / 8f, filas[k])
                    val d = punto((i + 1) / 8f, filas[k + 1]); val e = punto(i / 8f, filas[k + 1])
                    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(d.x, d.y); lineTo(e.x, e.y); close()
                }
                drawPath(c, Colorete.copy(alpha = .75f))
            }
            "piso_musgo" -> for ((u, v) in listOf(.12f to .3f, .34f to .7f, .52f to .2f, .7f to .6f, .88f to .35f, .22f to .9f, .8f to .9f)) {
                val p = punto(u, v); drawOval(HierbaSombra.copy(alpha = .6f), Offset(p.x - g * 7, p.y - g * 2.4f), Size(g * 14, g * 4.8f))
            }
            "piso_noche" -> for ((u, v) in listOf(.1f to .3f, .3f to .75f, .45f to .2f, .62f to .55f, .82f to .25f, .9f to .8f, .2f to .55f)) {
                val p = punto(u, v); estrellita(p.x, p.y, g * 2.6f, Moneda)
            }
            else -> for (i in 1 until 5) drawLine(Linea.copy(alpha = .14f), punto(i / 5f, 0f), punto(i / 5f, 1f), g * .6f)
        }
    }
    drawPath(forma, Linea, style = Stroke(g, join = StrokeJoin.Round))
}

/** La vista [vista] dentro del cristal [r] (sin marco). */
fun DrawScope.dibujarVista(vista: String?, r: Rect, g: Float) {
    clipRect(r.left, r.top, r.right, r.bottom) {
        val w = r.width; val h = r.height
        fun x(f: Float) = r.left + w * f
        fun y(f: Float) = r.top + h * f
        when (vista) {
            "vista_estrellas" -> {
                drawRect(NocheHondo, r.topLeft, r.size)
                for ((a, b) in listOf(.18f to .22f, .42f to .14f, .66f to .3f, .3f to .5f, .82f to .58f, .56f to .7f)) estrellita(x(a), y(b), w * .05f, Moneda)
                drawCircle(Moneda, w * .1f, Offset(x(.78f), y(.2f)))
                drawCircle(NocheHondo, w * .085f, Offset(x(.83f), y(.16f)))
                drawRect(Noche, Offset(r.left, y(.82f)), Size(w, h * .2f))
            }
            "vista_mar" -> {
                drawRect(CieloClaro, r.topLeft, r.size)
                drawRect(Mar, Offset(r.left, y(.56f)), Size(w, h * .5f))
                for (f in listOf(.68f, .82f)) drawLine(Papel.copy(alpha = .7f), Offset(x(.12f), y(f)), Offset(x(.4f), y(f)), g * .7f, StrokeCap.Round)
                // un velero
                val vela = Path().apply { moveTo(x(.62f), y(.24f)); lineTo(x(.62f), y(.5f)); lineTo(x(.8f), y(.5f)); close() }
                drawPath(vela, Papel); drawPath(vela, Linea, style = Stroke(g * .7f, join = StrokeJoin.Round))
                drawLine(Linea, Offset(x(.54f), y(.53f)), Offset(x(.84f), y(.53f)), g, StrokeCap.Round)
            }
            "vista_huerta" -> {
                drawRect(CieloClaro, r.topLeft, r.size)
                drawRect(Hierba, Offset(r.left, y(.5f)), Size(w, h * .5f))
                for (f in listOf(.62f, .76f, .9f)) drawLine(HierbaSombra, Offset(r.left, y(f)), Offset(r.right, y(f - .06f)), g * 1.2f, StrokeCap.Round)
                drawLine(MielSombra, Offset(x(.3f), y(.62f)), Offset(x(.3f), y(.4f)), g * 1.4f)
                drawCircle(HierbaSombra, w * .16f, Offset(x(.3f), y(.32f)))
                for ((a, b) in listOf(.22f to .3f, .36f to .24f, .34f to .4f)) drawCircle(Limon, w * .035f, Offset(x(a), y(b)))
            }
            "vista_pasteleria" -> {
                drawRect(CieloClaro, r.topLeft, r.size)
                drawRect(Papel, Offset(x(.08f), y(.3f)), Size(w * .84f, h * .72f))
                // el toldo a rayas
                for (i in 0 until 6) drawRect(if (i % 2 == 0) Corazon else Papel, Offset(x(.08f + i * .14f), y(.3f)), Size(w * .14f, h * .14f))
                drawRect(Linea, Offset(x(.08f), y(.3f)), Size(w * .84f, h * .14f), style = Stroke(g * .6f))
                drawRoundRect(Rosa, Offset(x(.24f), y(.54f)), Size(w * .52f, h * .3f), CornerRadius(g * 2))
                drawCircle(Colorete, w * .06f, Offset(x(.4f), y(.68f))); drawCircle(Moneda, w * .06f, Offset(x(.58f), y(.68f)))
            }
            "vista_pinar" -> {
                drawRect(CieloClaro, r.topLeft, r.size)
                drawOval(Hierba, Offset(x(-.2f), y(.55f)), Size(w * 1.4f, h * .8f))
                for ((a, b, t) in listOf(Triple(.22f, .7f, .22f), Triple(.5f, .62f, .3f), Triple(.78f, .72f, .2f))) {
                    val p = Path().apply { moveTo(x(a), y(b - t * 1.6f)); lineTo(x(a + t * .5f), y(b)); lineTo(x(a - t * .5f), y(b)); close() }
                    drawPath(p, HierbaSombra); drawPath(p, Linea, style = Stroke(g * .6f, join = StrokeJoin.Round))
                }
            }
            "vista_tejados" -> {
                drawRect(CieloClaro, r.topLeft, r.size)
                // el campanario y los tejados de teja, unos detrás de otros
                drawRect(Papel, Offset(x(.62f), y(.18f)), Size(w * .14f, h * .6f))
                drawRect(Linea, Offset(x(.62f), y(.18f)), Size(w * .14f, h * .6f), style = Stroke(g * .6f))
                drawPath(Path().apply { moveTo(x(.6f), y(.2f)); lineTo(x(.69f), y(.06f)); lineTo(x(.78f), y(.2f)); close() }, Barro)
                drawCircle(Linea, w * .025f, Offset(x(.69f), y(.3f)))
                for ((a, b, c) in listOf(Triple(-.1f, .62f, .5f), Triple(.36f, .7f, .44f), Triple(.7f, .6f, .46f))) {
                    val p = Path().apply { moveTo(x(a), y(b + .1f)); lineTo(x(a + c * .5f), y(b - .08f)); lineTo(x(a + c), y(b + .1f)); close() }
                    drawRect(Papel, Offset(x(a + .04f), y(b + .1f)), Size(w * (c - .08f), h * .4f))
                    drawPath(p, Barro); drawPath(p, Linea, style = Stroke(g * .6f, join = StrokeJoin.Round))
                    drawLine(BarroSombra, Offset(x(a + .06f), y(b + .06f)), Offset(x(a + c - .06f), y(b + .06f)), g * .6f)
                }
            }
            else -> drawRect(CieloClaro, r.topLeft, r.size)
        }
    }
}

/** La ventana entera: marco de madera clara, cristal con su vista y el alféizar. */
fun DrawScope.dibujarVentana(vista: String?, r: Rect, g: Float) {
    val marco = g * 2.2f
    drawRoundRect(Bandeja, r.topLeft, r.size, CornerRadius(g * 2))
    val cristal = Rect(r.left + marco, r.top + marco, r.right - marco, r.bottom - marco)
    dibujarVista(vista, cristal, g)
    drawLine(Bandeja, Offset(cristal.center.x, cristal.top), Offset(cristal.center.x, cristal.bottom), marco * .8f)
    drawLine(Bandeja, Offset(cristal.left, cristal.center.y), Offset(cristal.right, cristal.center.y), marco * .8f)
    drawRect(Linea, cristal.topLeft, cristal.size, style = Stroke(g * .6f))
    drawRoundRect(Linea, r.topLeft, r.size, CornerRadius(g * 2), style = Stroke(g))
    // alféizar
    val alf = Rect(r.left - g * 3, r.bottom - g, r.right + g * 3, r.bottom + g * 3)
    drawRoundRect(MaderaSombra, alf.topLeft, alf.size, CornerRadius(g))
    drawRoundRect(Linea, alf.topLeft, alf.size, CornerRadius(g), style = Stroke(g))
}

/** Muestra de una capa en un cuadrado de lado [r] (para las listas y los huecos). */
fun DrawScope.muestraCapa(id: String, r: Float): Boolean {
    val g = maxOf(1.2f, r * .05f)
    // Con arte del asistente: el motivo en una baldosa redondeada, o la ventana con su vista de mañana.
    MOTIVOS[id]?.let { m ->
        val k = r / 110f
        val forma = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, 110f, 110f, CornerRadius(14f))) }
        scale(k, k, pivot = Offset.Zero) {
            llenar(forma, Rect(0f, 0f, 110f, 110f), m, g / k)
            drawPath(forma, Linea, style = Stroke(g / k))
        }
        return true
    }
    VISTAS[id]?.let { v ->
        val marco = Rect(50f, 38f, 146f, 126f)
        val cristal = Rect(55f, 43f, 141f, 121f)
        val k = r / 108f
        translate((r - marco.width * k) / 2f, (r - marco.height * k) / 2f) {
            scale(k, k, pivot = Offset.Zero) {
                translate(-marco.left, -marco.top) {
                    drawRoundRect(Color(0xFFEBB574), marco.topLeft, marco.size, CornerRadius(3f))
                    clipRect(cristal.left, cristal.top, cristal.right, cristal.bottom) { pintar(v[0], g / k) }
                    drawRect(Linea, cristal.topLeft, cristal.size, style = Stroke(g / k))
                    drawRoundRect(Linea, marco.topLeft, marco.size, CornerRadius(3f), style = Stroke(g / k))
                }
            }
        }
        return true
    }
    when {
        id.startsWith("piso_") -> {
            dibujarPiso(id, r * .22f to r * .78f, r * .06f to r * .94f, r * .3f, r * .84f, g)
        }
        id.startsWith("vista_") -> dibujarVentana(id, Rect(r * .16f, r * .14f, r * .84f, r * .74f), g)
        else -> return false
    }
    return true
}

/** Para el banco de la cama: el somier y la almohada sobre los que va la colcha o manta. */
fun DrawScope.camaBase(r: Rect, g: Float) {
    val w = r.width; val h = r.height
    val cabecero = Rect(r.right - w * .14f, r.top, r.right, r.bottom)
    drawRoundRect(Madera, cabecero.topLeft, cabecero.size, CornerRadius(g * 3, g * 3))
    drawRoundRect(Linea, cabecero.topLeft, cabecero.size, CornerRadius(g * 3, g * 3), style = Stroke(g))
    val colchon = Rect(r.left, r.top + h * .4f, r.right - w * .1f, r.bottom - h * .14f)
    drawRoundRect(Papel, colchon.topLeft, colchon.size, CornerRadius(g * 2))
    drawRoundRect(Linea, colchon.topLeft, colchon.size, CornerRadius(g * 2), style = Stroke(g))
    val alm = Rect(r.right - w * .36f, r.top + h * .26f, r.right - w * .14f, r.top + h * .5f)
    drawRoundRect(Bandeja, alm.topLeft, alm.size, CornerRadius(g * 3))
    drawRoundRect(Linea, alm.topLeft, alm.size, CornerRadius(g * 3), style = Stroke(g))
    for (x in listOf(r.left + w * .04f, r.right - w * .14f)) drawLine(Linea, Offset(x, r.bottom - h * .14f), Offset(x, r.bottom), g * 1.4f, StrokeCap.Round)
}
