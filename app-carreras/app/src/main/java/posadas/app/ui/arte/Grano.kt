package posadas.app.ui.arte

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap

private fun crearGrano(lado: Int = 96, celda: Int = 2, semilla: Long = 2027): ImageBitmap {
    val px = lado * celda
    val azar = java.util.Random(semilla)
    val pixeles = IntArray(px * px)
    for (cy in 0 until lado) for (cx in 0 until lado) {
        val v = azar.nextFloat()
        val alfa = if (v > 0.55f) ((v - 0.55f) / 0.45f * 255).toInt() else 0
        val argb = (alfa shl 24) or 0x3A1F2B
        for (y in 0 until celda) for (x in 0 until celda)
            pixeles[(cy * celda + y) * px + cx * celda + x] = argb
    }
    return android.graphics.Bitmap.createBitmap(pixeles, px, px, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}

private val Grano: ImageBitmap by lazy { crearGrano() }

/** Grano de papel encima del contenido (ESTILO.md §5): 7 % en escena, 4 % en paneles. */
fun Modifier.granoDePapel(opacidad: Float = 0.07f): Modifier = drawWithCache {
    val pincel = ShaderBrush(ImageShader(Grano, TileMode.Repeated, TileMode.Repeated))
    onDrawWithContent {
        drawContent()
        drawRect(pincel, alpha = opacidad)
    }
}
