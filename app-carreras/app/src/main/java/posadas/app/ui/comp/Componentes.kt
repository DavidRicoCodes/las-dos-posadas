package posadas.app.ui.comp

import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import posadas.app.ui.arte.pintar
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Melocoton
import posadas.app.ui.tema.MelocotonSombra
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Texto
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo

/** Formas recortadas a mano: radios irregulares que varían entre componentes (ESTILO.md §7). */
object Formas {
    val panel = RoundedCornerShape(22.dp, 26.dp, 24.dp, 20.dp)
    val panelB = RoundedCornerShape(26.dp, 20.dp, 22.dp, 25.dp)
    // Lote 46: radio 15 (con el temblor mínimo de la casa) y 12 en la información.
    val boton = RoundedCornerShape(15.dp, 16.dp, 15.dp, 14.dp)
    val botonB = RoundedCornerShape(14.dp, 16.dp, 15.dp, 15.dp)
    val info = RoundedCornerShape(12.dp)
    val hoja = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    val pildora = CircleShape
}

fun Modifier.sombraPanel(forma: Shape, alto: Dp = 6.dp) =
    shadow(alto, forma, ambientColor = Linea.copy(alpha = .20f), spotColor = Linea.copy(alpha = .30f))

/**
 * Lote 46 · cuatro niveles. Principal: melocotón con base de tinta de 3 dp que se hunde al tocar.
 * Secundaria: papel, sin base. Desactivada: bandeja con aspa y el motivo debajo. (La información
 * va aparte, en [BloqueInfo].) Cara de 49 dp que crece en alto si la letra no cabe: nunca se corta
 * ni se reduce. Foco de teclado con reserva menta y línea de tinta a 6 dp. Sin ripple.
 */
@Composable
fun BotonGordito(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cara: Color = Melocoton,
    alto: Dp = 49.dp,
    estilo: TextStyle = Tipo.botonGrande,
    forma: Shape = Formas.boton,
    habilitado: Boolean = true,
    motivo: String? = null,
    icono: (@Composable () -> Unit)? = null,
) {
    val interaccion = remember { MutableInteractionSource() }
    val pulsado by interaccion.collectIsPressedAsState()
    val enfocado by interaccion.collectIsFocusedAsState()
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val quieto = remember { android.provider.Settings.Global.getFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    val secundario = cara == Papel || cara == Bandeja
    val base = if (habilitado && !secundario && !quieto) 3.dp else 0.dp
    val hundido by animateDpAsState(
        targetValue = if (pulsado && habilitado) base else 0.dp,
        animationSpec = if (pulsado) tween(70, easing = FastOutLinearInEasing) else spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "hundido",
    )
    val vista = LocalView.current
    // Ancho: el que pida quien lo usa (fillMaxWidth, weight); si no pide, abraza su texto.
    Column(modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max)) {
        Box(
            Modifier
                .fillMaxWidth()
                .anilloDeFoco(enfocado, forma)
                .semantics { if (!habilitado && motivo != null) stateDescription = "No disponible. $motivo" }
                .clickable(interaccion, indication = null, enabled = habilitado, role = Role.Button) {
                    vista.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onClick()
                },
            propagateMinConstraints = true,
        ) {
            if (base > 0.dp) Box(Modifier.matchParentSize().padding(top = base).background(Linea, forma))
            Row(
                Modifier.padding(bottom = base)
                    .offset { IntOffset(0, hundido.roundToPx()) }
                    .heightIn(min = alto)
                    .background(if (!habilitado) Bandeja else if (cara == Bandeja) Papel else cara, forma)
                    .then(if (habilitado) Modifier.border(2.2.dp, Linea, forma) else Modifier)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!habilitado) { Aspa(); Spacer(Modifier.width(12.dp)) }
                else icono?.let { it(); Spacer(Modifier.width(10.dp)) }
                Text(texto, style = estilo.copy(color = if (habilitado) Texto else TextoSuave), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        if (!habilitado && motivo != null) {
            Spacer(Modifier.height(6.dp))
            Text(motivo, Modifier.clearAndSetSemantics {}, style = Tipo.texto.copy(fontSize = 14.sp, lineHeight = 19.sp, color = TextoSuave))
        }
    }
}

/** Mismo botón con la letra de las hojas. */
@Composable
fun BotonHoja(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, habilitado: Boolean = true, cara: Color = Melocoton, motivo: String? = null) =
    BotonGordito(texto, onClick, modifier, cara = cara, estilo = Tipo.boton, forma = Formas.botonB, habilitado = habilitado, motivo = motivo)

/** Lote 46 · nivel información: bandeja sin borde ni relieve; explica saldo o consecuencia y no se toca. */
@Composable
fun BloqueInfo(texto: String, modifier: Modifier = Modifier) =
    Box(modifier.fillMaxWidth().heightIn(min = 49.dp).background(Bandeja, Formas.info).padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(texto, style = Tipo.textoFuerte.copy(fontSize = 16.sp, lineHeight = 21.sp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }

@Composable
private fun Aspa() = androidx.compose.foundation.Canvas(Modifier.size(14.dp)) {
    val w = 2.2.dp.toPx()
    drawLine(Linea, androidx.compose.ui.geometry.Offset.Zero, androidx.compose.ui.geometry.Offset(size.width, size.height), w, androidx.compose.ui.graphics.StrokeCap.Round)
    drawLine(Linea, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(0f, size.height), w, androidx.compose.ui.graphics.StrokeCap.Round)
}

private fun Modifier.anilloDeFoco(enfocado: Boolean, forma: Shape): Modifier = if (!enfocado) this else drawBehind {
    val fuera = 6.dp.toPx()
    val contorno = forma.createOutline(androidx.compose.ui.geometry.Size(size.width + 2 * fuera, size.height + 2 * fuera), layoutDirection, this)
    translate(-fuera, -fuera) {
        drawOutline(contorno, posadas.app.ui.tema.Mei)
        drawOutline(contorno, Linea, style = androidx.compose.ui.graphics.drawscope.Stroke(2.2.dp.toPx()))
    }
}

/** Panel de papel con borde de tinta. No tiembla: el texto debe leerse limpio. */
@Composable
fun Panel(modifier: Modifier = Modifier, forma: Shape = Formas.panel, fondo: Color = Papel, relleno: Dp = 14.dp, contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.sombraPanel(forma).background(fondo, forma).border(2.5.dp, Linea, forma).padding(relleno),
        content = contenido,
    )
}

/** Pastilla (monedas, chips). Alto mínimo 48 dp. */
@Composable
fun Pastilla(modifier: Modifier = Modifier, fondo: Color = Papel, onClick: (() -> Unit)? = null, contenido: @Composable BoxScope.() -> Unit) {
    val m = modifier.heightIn(min = 48.dp).sombraPanel(Formas.pildora, 4.dp).background(fondo, Formas.pildora).border(2.5.dp, Linea, Formas.pildora)
    Box(
        (if (onClick != null) m.clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick) else m)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.CenterStart,
        content = contenido,
    )
}

/** Moneda dibujada (provisional hasta el arte final). */
@Composable
fun MonedaIcono(tam: Dp = 26.dp) {
    // La moneda de la posada (lote 31), con su estrella; sin arte, dos círculos.
    val arte = posadas.app.ui.arte.ICONOS["barra-moneda"]
    if (arte != null) androidx.compose.foundation.Canvas(Modifier.size(tam)) {
        scale(size.width / arte.w, size.height / arte.h, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            pintar(arte.d, 1.5f)
        }
    }
    else Box(Modifier.size(tam).background(posadas.app.ui.tema.MonedaCanto, CircleShape).border(2.dp, Linea, CircleShape).padding(4.dp).background(posadas.app.ui.tema.Moneda, CircleShape))
}

@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier, color: Color = TextoSuave) = Text(texto, modifier, style = Tipo.etiqueta.copy(color = color))
