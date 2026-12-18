package posadas.app.ui.arte

import android.graphics.PathMeasure
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.toPath
import posadas.app.ui.tema.Grafito
import posadas.app.ui.tema.Linea
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

private fun azar(i: Int, semilla: Int): Float {
    var h = i * 374_761_393 + semilla * 668_265_263
    h = (h xor (h ushr 13)) * 1_274_126_177
    return ((h xor (h ushr 16)) and 0xFFFF) / 32_767.5f - 1f
}

private fun ruido(x: Float, semilla: Int): Float {
    val i = floor(x).toInt()
    val f = x - i
    val t = f * f * (3 - 2 * f)
    return azar(i, semilla) * (1 - t) + azar(i + 1, semilla) * t
}

/** Trazo de lápiz precalculado (ESTILO.md §4). Una vez por pieza y semilla; nunca por fotograma. */
fun temblar(nodosOriginales: List<PathNode>, semilla: Int, amp: Float = 0.8f, paso: Float = 4f, onda: Float = 0.12f): List<PathNode> {
    val medida = PathMeasure(nodosOriginales.toPath().asAndroidPath(), false)
    val pos = FloatArray(2)
    val tan = FloatArray(2)
    val nodos = mutableListOf<PathNode>()
    var contorno = 0
    do {
        val largo = medida.length
        if (largo < paso) { contorno++; continue }
        val cerrado = medida.isClosed
        val s0 = semilla + contorno * 7_919
        val n = max(4, (largo / paso).roundToInt())
        val pts = List(if (cerrado) n else n + 1) { i ->
            val s = largo * i / n
            medida.getPosTan(s, pos, tan)
            val k = if (cerrado) s / largo else 0f
            val desvio = amp * (ruido(s * onda, s0) * (1 - k) + ruido((s - largo) * onda, s0) * k)
            Offset(pos[0] - tan[1] * desvio, pos[1] + tan[0] * desvio)
        }
        fun medio(a: Offset, b: Offset) = Offset((a.x + b.x) / 2, (a.y + b.y) / 2)
        if (cerrado) {
            val m0 = medio(pts.last(), pts[0])
            nodos += PathNode.MoveTo(m0.x, m0.y)
            for (i in pts.indices) {
                val p = pts[i]; val m = medio(p, pts[(i + 1) % pts.size])
                nodos += PathNode.QuadTo(p.x, p.y, m.x, m.y)
            }
            nodos += PathNode.Close
        } else {
            nodos += PathNode.MoveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.lastIndex) {
                val p = pts[i]; val m = medio(p, pts[i + 1])
                nodos += PathNode.QuadTo(p.x, p.y, m.x, m.y)
            }
            nodos += PathNode.LineTo(pts.last().x, pts.last().y)
        }
        contorno++
    } while (medida.nextContour())
    return nodos
}

fun temblar(d: String, semilla: Int, amp: Float = 0.8f): List<PathNode> =
    temblar(PathParser().parsePathString(d).toNodes(), semilla, amp)

/** Igual que [temblar] pero como Path, para dibujar en Canvas. */
fun rutaTemblada(d: String, semilla: Int, amp: Float = 0.8f): Path = temblar(d, semilla, amp).toPath()

enum class Modo { Color, Boceto }

/** Una forma de la pieza: relleno plano + contorno granate; en boceto, solo grafito. */
fun ImageVector.Builder.forma(
    d: String, relleno: Color?, semilla: Int, modo: Modo = Modo.Color,
    grosor: Float = 2.25f, amp: Float = 0.8f, temblor: Boolean = true,
) {
    val nodos = if (temblor) temblar(d, semilla, amp) else PathParser().parsePathString(d).toNodes()
    if (modo == Modo.Color && relleno != null) addPath(nodos, fill = SolidColor(relleno))
    if (grosor <= 0f) return
    addPath(
        nodos,
        stroke = SolidColor(if (modo == Modo.Color) Linea else Grafito),
        strokeAlpha = if (modo == Modo.Color) 1f else 0.85f,
        strokeLineWidth = if (modo == Modo.Color) grosor else grosor * 0.7f,
        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    )
}
