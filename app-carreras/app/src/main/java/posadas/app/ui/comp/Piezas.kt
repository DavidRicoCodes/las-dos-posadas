package posadas.app.ui.comp

import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import posadas.app.ui.arte.pintar
import posadas.app.ui.arte.dibujoMueble
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.ui.posada.Cara
import posadas.app.ui.posada.iconoCategoria
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Grafito
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.arte.icono
import posadas.app.ui.tema.Texto
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo

/** Corazones dibujados (no glifo: la fuente no lo tiene y el emoji está prohibido). */
@Composable
fun Corazones(n: Int, max: Int = 5, tam: Dp = 14.dp) {
    Row(Modifier.semantics { contentDescription = "$n de $max corazones" }, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 0 until max) {
            Canvas(Modifier.size(tam)) {
                if (icono(if (i < n) "corazon-lleno" else "corazon-vacio", size.minDimension)) return@Canvas
                val w = size.width
                val p = Path().apply {
                    moveTo(w * .5f, w * .9f)
                    cubicTo(w * .05f, w * .58f, w * .02f, w * .2f, w * .28f, w * .14f)
                    cubicTo(w * .42f, w * .11f, w * .5f, w * .24f, w * .5f, w * .3f)
                    cubicTo(w * .5f, w * .24f, w * .58f, w * .11f, w * .72f, w * .14f)
                    cubicTo(w * .98f, w * .2f, w * .95f, w * .58f, w * .5f, w * .9f)
                    close()
                }
                drawPath(p, if (i < n) Corazon else Papel)
                drawPath(p, if (i < n) Linea else Grafito, style = Stroke(1.4.dp.toPx()))
            }
        }
    }
}

/** [fem]: concuerda con el nombre del huésped («contenta», «encantada»). */
fun textoCara(c: Cara, fem: Boolean = false) = when (c) {
    Cara.AGusto -> "a gusto"
    Cara.Contento -> if (fem) "contenta" else "contento"
    Cara.Encantado -> if (fem) "encantada" else "encantado"
}
fun colorCara(c: Cara) = when (c) { Cara.AGusto -> Bandeja; Cara.Contento -> Miel; Cara.Encantado -> Hierba }

/** Chip con la cara que pondría (o que pone). */
@Composable
fun ChipCara(c: Cara, prefijo: String = "", fem: Boolean = false) {
    Text(
        prefijo + textoCara(c, fem),
        Modifier.background(colorCara(c), RoundedCornerShape(10.dp)).border(1.5.dp, Linea, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
        style = Tipo.etiqueta.copy(color = Texto),
    )
}

/** El mueble dibujado; si no tuviera dibujo, el icono de su categoría. */
@Composable
fun IconoMueble(id: String, categoria: String?, tam: Dp = 28.dp) {
    Canvas(Modifier.size(tam)) { if (!dibujoMueble(id, size.minDimension)) iconoCategoria(categoria ?: "", size.minDimension) }
}

/** Icono de categoría (para los deseos que no piden un mueble concreto). */
@Composable
fun IconoCategoria(categoria: String?, tam: Dp = 28.dp) {
    Canvas(Modifier.size(tam)) { iconoCategoria(categoria ?: "", size.minDimension) }
}

/** Fila tocable de una lista de opciones: icono, título, detalle y algo a la derecha. */
@Composable
fun FilaOpcion(
    titulo: String,
    detalle: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    habilitada: Boolean = true,
    /** Se ve apagada (no llega el dinero) pero se puede tocar para probarla. */
    atenuada: Boolean = false,
    icono: @Composable () -> Unit = {},
    derecha: @Composable () -> Unit = {},
) {
    val forma = Formas.botonB
    val viva = habilitada && !atenuada
    val base = modifier.fillMaxWidth().heightIn(min = 56.dp)
        .background(if (viva) Papel else Bandeja, forma).border(2.dp, if (viva) Linea else Grafito, forma)
    Row(
        (if (onClick != null && habilitada) base.clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick) else base)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icono()
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = Tipo.textoFuerte.copy(color = if (viva) Texto else TextoSuave))
            if (detalle != null) Text(detalle, style = Tipo.etiqueta)
        }
        derecha()
    }
}

/** Hoja inferior de papel. Sin asa Material: una muesca de tinta. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Hoja(onCerrar: () -> Unit, contenido: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = Formas.hoja,
        containerColor = Papel,
        scrimColor = Linea.copy(alpha = .35f),
        dragHandle = { Box(Modifier.padding(top = 10.dp, bottom = 4.dp).size(44.dp, 5.dp).background(Grafito, RoundedCornerShape(3.dp))) },
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = contenido,
        )
    }
}

@Composable
fun TituloHoja(texto: String, sub: String? = null) {
    Column {
        Text(texto, style = Tipo.titulo)
        if (sub != null) Text(sub, style = Tipo.texto.copy(color = TextoSuave))
    }
}

/**
 * Barra de progreso de cordón. Con el arte del lote 31 (160 × 24): el cabo con su ojal a la izquierda, el
 * cordón que se estira a lo ancho y el lazo al final; el avance se pinta dentro del cordón. Sin arte, trenzado.
 */
@Composable
fun BarraCordon(progreso: Float, modifier: Modifier = Modifier, color: Color = Miel) {
    val inicio = posadas.app.ui.arte.ICONOS["barra-progreso-inicio"]
    val nudo = posadas.app.ui.arte.ICONOS["barra-progreso-nudo"]
    if (inicio != null && nudo != null) {
        Canvas(modifier.heightIn(min = 16.dp)) {
            val k = size.height / 24f
            val w = size.width / k
            scale(k, k, pivot = Offset.Zero) {
                // El cordón: de x 14 a 25 antes del final (en el arte, 14…135 de 160).
                val fin = w - 25f
                val r = androidx.compose.ui.geometry.CornerRadius(4f)
                drawRoundRect(Color(0xFFF6E3C3), Offset(14f, 8f), androidx.compose.ui.geometry.Size(fin - 14f, 8f), r)
                val avance = (fin - 20f) * progreso.coerceIn(0f, 1f)
                if (avance > 0f) drawRoundRect(color, Offset(17f, 9f), androidx.compose.ui.geometry.Size(avance + 3f, 6f), androidx.compose.ui.geometry.CornerRadius(3f))
                drawRoundRect(Linea, Offset(14f, 8f), androidx.compose.ui.geometry.Size(fin - 14f, 8f), r, style = Stroke(1.6f))
                pintar(inicio.d, 1.6f)
                translate(w - 160f, 0f) { pintar(nudo.d, 1.6f) }
            }
        }
        return
    }
    Canvas(modifier.heightIn(min = 12.dp)) {
        val h = size.height; val w = size.width
        val r = androidx.compose.ui.geometry.CornerRadius(h / 2)
        drawRoundRect(Papel, cornerRadius = r)
        val pw = (w * progreso.coerceIn(0f, 1f))
        if (pw > 0f) {
            drawRoundRect(color, size = androidx.compose.ui.geometry.Size(maxOf(pw, h), h), cornerRadius = r)
            var x = h * .3f
            while (x < pw - h * .3f) { drawLine(Linea.copy(alpha = .25f), Offset(x, h * .8f), Offset(x + h * .5f, h * .2f), 1.5.dp.toPx()); x += h * .7f }
        }
        drawRoundRect(Linea, cornerRadius = r, style = Stroke(2.dp.toPx()))
    }
}
