package posadas.app.ui.arte

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

/*
 * Cómo se pinta el arte que viene en SVG (ArteCuarto.kt, generado): cada trazo es su `d` con su
 * relleno y su línea. La línea se pinta con el grosor que se pida (de cerca o de lejos), no con el del
 * SVG, para que el mismo dibujo valga en la bota y en el primer plano.
 */

/** Un trazo: [d] del SVG, [relleno] y [linea] en ARGB (0 = sin), y su sitio dentro del dibujo. */
internal class T(
    val d: String,
    val relleno: Long,
    val linea: Long = 0,
    val alfa: Float = 1f,
    /** Las transformaciones de sus grupos, en orden, de 3 en 3: (0, x, y) desplaza; (1, grados, 0) gira. */
    val mueve: FloatArray? = null,
    val parImpar: Boolean = false,
    val discontinua: Boolean = false,
)

internal class Dibujo(val trazos: List<T>) {
    /** Los caminos se leen una vez, la primera vez que se pinta. */
    val caminos: List<Path> by lazy {
        trazos.map { t -> PathParser().parsePathString(t.d).toPath().also { if (t.parImpar) it.fillType = PathFillType.EvenOdd } }
    }
}

/** Un motivo que se repite (papel, suelo): una baldosa de [ancho] × [alto]. Su primer trazo es el fondo. */
internal class Motivo(val ancho: Float, val alto: Float, val dibujo: Dibujo)

/**
 * Pinta [d] con línea de grosor [g]. [alfa] multiplica la de cada trazo; [tinte] cambia un color por
 * otro (para usar un mismo motivo en otra gama). [desde] salta los primeros trazos.
 */
internal fun DrawScope.pintar(d: Dibujo, g: Float, alfa: Float = 1f, tinte: (Long) -> Long = { it }, desde: Int = 0) {
    val linea = Stroke(g, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val raya = Stroke(g * .8f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f)))
    for (i in desde until d.trazos.size) {
        val t = d.trazos[i]
        val p = d.caminos[i]
        val a = (t.alfa * alfa).coerceIn(0f, 1f)
        if (a <= 0f) continue
        fun cuerpo() {
            if (t.relleno != 0L) drawPath(p, Color(tinte(t.relleno)), alpha = a)
            if (t.linea != 0L) drawPath(p, Color(tinte(t.linea)), alpha = a, style = if (t.discontinua) raya else linea)
        }
        val m = t.mueve
        if (m == null) cuerpo() else conMovimientos(m, 0) { cuerpo() }
    }
}

private fun DrawScope.conMovimientos(m: FloatArray, i: Int, cuerpo: DrawScope.() -> Unit) {
    if (i >= m.size) return cuerpo()
    if (m[i] == 0f) translate(m[i + 1], m[i + 2]) { conMovimientos(m, i + 3, cuerpo) }
    else rotate(m[i + 1], pivot = androidx.compose.ui.geometry.Offset.Zero) { conMovimientos(m, i + 3, cuerpo) }
}

/**
 * Llena [forma] con el motivo [m]: el fondo de una vez y el dibujito repetido encima con [alfaMotivo]
 * (de lejos se baja, para que el papel no compita con el huésped).
 */
internal fun DrawScope.llenar(forma: Path, limites: Rect, m: Motivo, g: Float, alfaMotivo: Float = 1f, tinte: (Long) -> Long = { it }) {
    clipPath(forma) {
        drawPath(forma, Color(tinte(m.dibujo.trazos[0].relleno)))
        var y = limites.top - (limites.top % m.alto + m.alto) % m.alto
        while (y < limites.bottom) {
            var x = limites.left - (limites.left % m.ancho + m.ancho) % m.ancho
            while (x < limites.right) {
                translate(x, y) { pintar(m.dibujo, g * .8f, alfaMotivo, tinte, desde = 1) }
                x += m.ancho
            }
            y += m.alto
        }
    }
}

/**
 * El hueco del cuarto (360 × 280) en el que está dibujada la pieza [id]: el primero de su sitio, salvo
 * las que el contrato de arte coloca en otro sitio.
 */
internal fun huecoDeArte(id: String): Rect = when (id) {
    in CORTINAS -> Rect(40f, 24f, 156f, 132f)
    "cuadro_seta" -> Rect(228f, 68f, 274f, 114f)
    "maceta" -> Rect(80f, 92f, 116f, 128f) // lote 0: dibujada en el alféizar
    else -> when (posadas.juego.sitioDeMueble(id)) {
        posadas.juego.Sitio.TECHO -> Rect(162f, 22f, 198f, 58f)
        posadas.juego.Sitio.PARED -> Rect(168f, 68f, 214f, 114f)
        posadas.juego.Sitio.VENTANA -> Rect(80f, 92f, 116f, 128f)
        posadas.juego.Sitio.MESA -> Rect(188f, 140f, 228f, 180f)
        posadas.juego.Sitio.CAMA -> Rect(232f, 158f, 340f, 228f)
        else -> Rect(34f, 208f, 90f, 264f)
    }
}

/** La pieza [d], dibujada en [origen] (coordenadas del cuarto), puesta en [destino] (el mismo ancho a escala). */
internal fun DrawScope.piezaEnHueco(d: Dibujo, origen: Rect, destino: Rect, g: Float) {
    val k = destino.width / origen.width
    translate(destino.left, destino.top) {
        scale(k, k, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            translate(-origen.left, -origen.top) { pintar(d, g / k) }
        }
    }
}

/**
 * Una pieza dibujada en las coordenadas del cuarto, dentro del hueco [enCuarto], pintada en un
 * cuadrado de lado [lado] desde el origen (para las listas): a lo ancho del cuadrado y centrada en alto.
 */
internal fun DrawScope.piezaDeCuarto(d: Dibujo, enCuarto: Rect, lado: Float, g: Float) {
    val k = lado / maxOf(enCuarto.width, enCuarto.height)
    val dx = (lado - enCuarto.width * k) / 2f
    val dy = (lado - enCuarto.height * k) / 2f
    translate(dx, dy) {
        scale(k, k, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            translate(-enCuarto.left, -enCuarto.top) { pintar(d, g / k) }
        }
    }
}

/** Las piezas de ventana que enmarcan la ventana entera (se dibujan en su sitio, sin escalar). */
internal val CORTINAS = setOf("cortina_lino", "cortina_hojas", "visillo_encaje", "cortina_ganchillo")

/** Un personaje en tres capas: lo de detrás (cola, oreja de atrás), el cuerpo y lo de delante (hocico, brazos). */
internal class Capas(val detras: Dibujo?, val cuerpo: Dibujo, val delante: Dibujo?)

/** Una prenda: lo que va encima y, si lo hay, lo que va detrás de la cabeza (ala de sombrero, capa, mochila). */
internal class Prenda(val prenda: Dibujo, val detras: Dibujo?)

/** Los dos grises centinela del arte: base y sombra del color que pone la app (pelaje, lona de la bota). */
internal const val CENTINELA_BASE = 0xFFC8C8C8
internal const val CENTINELA_SOMBRA = 0xFFA0A0A0

/** Cambia los centinelas por [base] y [sombra] (ARGB). */
internal fun teñir(base: Long, sombra: Long): (Long) -> Long = { c ->
    when (c) { CENTINELA_BASE -> base; CENTINELA_SOMBRA -> sombra; else -> c }
}

/** Un dibujo con su lienzo (ancho y alto del viewBox), para pintarlo a cualquier tamaño. */
internal class Lienzo(val d: Dibujo, val w: Float, val h: Float)

/** Pinta el icono [id] del lote 10 centrado en un cuadrado de [lado] desde el origen. Devuelve false si no hay arte. */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.icono(id: String, lado: Float, alfa: Float = 1f): Boolean {
    val l = ICONOS[id] ?: return false
    val k = lado / maxOf(l.w, l.h)
    drawContext.canvas.save()
    drawContext.canvas.translate((lado - l.w * k) / 2f, (lado - l.h * k) / 2f)
    drawContext.canvas.scale(k, k)
    pintar(l.d, 2.6f, alfa)
    drawContext.canvas.restore()
    return true
}

/** Pinta una pieza de celebración del lote 12 («c:id») a [ancho] de lienzo, desde el origen. */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.celebra(id: String, ancho: Float, alfa: Float = 1f): Boolean {
    val l = MUNDO["c:$id"] ?: return false
    val k = ancho / l.w
    drawContext.canvas.save(); drawContext.canvas.scale(k, k)
    pintar(l.d, 2.2f, alfa)
    drawContext.canvas.restore()
    return true
}

/** Pinta el icono [id] del lote 10 a [ancho] desde el origen, sin centrarlo (postales y papel de carta). */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.iconoAncho(id: String, ancho: Float): Boolean {
    val l = ICONOS[id] ?: return false
    val k = ancho / l.w
    drawContext.canvas.save(); drawContext.canvas.scale(k, k)
    pintar(l.d, 2.6f)
    drawContext.canvas.restore()
    return true
}
