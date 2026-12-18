package posadas.app.ui

import posadas.app.ui.arte.celebra
import androidx.compose.ui.graphics.drawscope.clipRect
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import posadas.app.ui.arte.Chibi
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.Panel
import posadas.app.ui.posada.HuespedUi
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.CristinaTexto
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiTexto
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import kotlin.math.sin

/*
 * GDD 1.4, «abrir la app tras correr»: el resumen-ritual de la carrera (3-4 s, saltable) y la
 * llegada (el rastro punteado hasta la puerta, y alguien llama). Entre los dos, si la carrera
 * abrió un cuarto, la tarjeta de «¡Otra habitación!»: los cordones avanzan antes de la llamada.
 */

/** Lo que enseña el ritual. */
data class DatosRitual(
    val km: Double,
    val tiempoS: Int,
    /** «por la tarde», «a mediodía»… */
    val cuando: String,
    val kmParaLaOtra: Double,
    val nombreOtra: String,
    val otraEsMei: Boolean,
)

/** La llegada: quién sigue el rastro y adónde va. */
data class DatosLlegada(
    val huesped: HuespedUi,
    val texto: String,
    val soyMei: Boolean,
)

fun cuandoDelDia(hora: Int) = when (hora) {
    in 6..11 -> "por la mañana"
    in 12..15 -> "a mediodía"
    in 16..20 -> "por la tarde"
    else -> "por la noche"
}

@Composable
fun RitualCarrera(d: DatosRitual, onFin: () -> Unit) {
    val entra = remember { Animatable(0f) }
    val cuenta = remember { Animatable(0f) }
    val regalo = remember { Animatable(0f) }
    val sello = remember { Animatable(0f) }
    LaunchedEffect(d) {
        launch { entra.animateTo(1f, tween(260)) }
        // El sello de la carrera (lote 12) se estampa cuando el número acaba de contar.
        launch { delay(1400); sello.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
        launch { delay(150); cuenta.animateTo(1f, tween(1300, easing = FastOutSlowInEasing)) }
        launch { delay(1500); regalo.animateTo(1f, tween(450)) }
        delay(3600)
        entra.animateTo(0f, tween(220))
        onFin()
    }
    Box(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = entra.value }
            .background(Papel)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onFin)
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Tus ${Avisos.km(d.km)} km ${d.cuando}", style = Tipo.titulo, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(
                Avisos.km(d.km * cuenta.value),
                style = Tipo.contador.copy(fontSize = Tipo.contador.fontSize * 3.6f, lineHeight = Tipo.contador.fontSize * 3.6f),
            )
            Text("kilómetros", style = Tipo.textoFuerte.copy(color = TextoSuave))
            // Las huellas del camino se van dibujando con la cuenta.
            androidx.compose.foundation.Canvas(Modifier.width(300.dp).height(50.dp)) {
                clipRect(right = size.width * cuenta.value) { celebra("huella-camino", size.width) }
            }
            Spacer(Modifier.height(4.dp))
            Text("${duracion(d.tiempoS)} en movimiento", style = Tipo.texto)
            Spacer(Modifier.height(18.dp))
            if (d.kmParaLaOtra > 0) {
                Text(
                    "Tu salida suma ${Avisos.km(d.kmParaLaOtra)} km al cordón de ${d.nombreOtra}.",
                    Modifier.graphicsLayer { alpha = regalo.value; translationY = (1f - regalo.value) * 24f },
                    style = Tipo.textoFuerte.copy(color = if (d.otraEsMei) MeiTexto else CristinaTexto),
                )
            }
        }
        // El sello de la carrera: los km en su hueco central (72 de 120), estampado algo torcido.
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = 72.dp, end = 24.dp).size(104.dp)
                .graphicsLayer { val v = sello.value; alpha = v; scaleX = 1.6f - .6f * v; scaleY = scaleX; rotationZ = -10f },
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) { celebra("sello-carrera", size.width) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Avisos.km(d.km), style = Tipo.numero.copy(color = Linea))
                Text("km", style = Tipo.etiqueta.copy(color = Linea, lineHeight = Tipo.etiqueta.fontSize))
            }
        }
        Etiqueta("Toca para seguir", Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp))
    }
}

/** El rastro punteado cruza la tarjeta, el huésped lo sigue con su maleta y llama a la puerta. */
@Composable
fun LlegadaPuerta(d: DatosLlegada, onFin: () -> Unit) {
    val entra = remember { Animatable(0f) }
    val camino = remember { Animatable(0f) }
    val toc = remember { Animatable(0f) }
    val vista = LocalView.current
    LaunchedEffect(d) {
        launch { entra.animateTo(1f, tween(240)) }
        camino.animateTo(1f, tween(1700, easing = LinearEasing))
        vista.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        toc.animateTo(1f, tween(700))
        delay(1500)
        entra.animateTo(0f, tween(200))
        onFin()
    }
    val lona = if (d.soyMei) Mei else Cristina
    val densidad = LocalDensity.current
    Box(
        Modifier.fillMaxSize()
            .background(Linea.copy(alpha = .18f * entra.value))
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onFin)
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center,
    ) {
        Panel(Modifier.width(320.dp).graphicsLayer { alpha = entra.value; scaleX = .9f + .1f * entra.value; scaleY = scaleX }, forma = Formas.panelB) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(288.dp, 180.dp)) {
                    // El camino, en dp: de abajo a la izquierda hasta la puerta.
                    val camin = remember(densidad) {
                        with(densidad) {
                            Path().apply {
                                moveTo(0f, 168.dp.toPx())
                                cubicTo(70.dp.toPx(), 120.dp.toPx(), 140.dp.toPx(), 190.dp.toPx(), 218.dp.toPx(), 160.dp.toPx())
                            }
                        }
                    }
                    val medida = remember(camin) { PathMeasure().apply { setPath(camin, false) } }
                    Canvas(Modifier.matchParentSize()) {
                        // Suelo
                        drawRoundRect(Color(0xFFCFE3B5), Offset(0f, size.height - 22.dp.toPx()), Size(size.width, 22.dp.toPx()), CornerRadius(10.dp.toPx()))
                        // El rastro, hasta donde ha llegado
                        val hecho = Path()
                        medida.getSegment(0f, medida.length * camino.value, hecho, true)
                        drawPath(
                            hecho, Linea.copy(alpha = .75f),
                            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 14f))),
                        )
                        // La puerta, en un trozo de lona de su zapatilla
                        val x0 = 226.dp.toPx(); val y0 = 64.dp.toPx()
                        drawRoundRect(lona, Offset(x0 - 8.dp.toPx(), y0 - 10.dp.toPx()), Size(70.dp.toPx(), 118.dp.toPx()), CornerRadius(14.dp.toPx()))
                        drawRoundRect(Linea, Offset(x0 - 8.dp.toPx(), y0 - 10.dp.toPx()), Size(70.dp.toPx(), 118.dp.toPx()), CornerRadius(14.dp.toPx()), style = Stroke(2.5.dp.toPx()))
                        val giro = if (toc.value in .01f..0.99f) sin(toc.value * 6 * Math.PI.toFloat()) * 2.5f else 0f
                        rotate(giro, Offset(x0 + 27.dp.toPx(), y0 + 98.dp.toPx())) {
                            drawRoundRect(Miel, Offset(x0, y0), Size(54.dp.toPx(), 96.dp.toPx()), CornerRadius(26.dp.toPx(), 26.dp.toPx()))
                            drawRoundRect(Linea, Offset(x0, y0), Size(54.dp.toPx(), 96.dp.toPx()), CornerRadius(26.dp.toPx(), 26.dp.toPx()), style = Stroke(2.5.dp.toPx()))
                            drawLine(MielSombra, Offset(x0 + 27.dp.toPx(), y0 + 10.dp.toPx()), Offset(x0 + 27.dp.toPx(), y0 + 92.dp.toPx()), 2.dp.toPx())
                            drawCircle(Linea, 3.5.dp.toPx(), Offset(x0 + 40.dp.toPx(), y0 + 54.dp.toPx()))
                        }
                    }
                    // El huésped camina sobre el rastro (y da saltitos)
                    val p = medida.getPosition(medida.length * camino.value)
                    val salto = if (camino.value < 1f) (sin(camino.value * 40f) * 3f) else 0f
                    val alto = 52.dp
                    Box(
                        Modifier.offset {
                            IntOffset((p.x - 22.dp.toPx()).toInt(), (p.y - alto.toPx() + salto.dp.toPx() - 4.dp.toPx()).toInt())
                        },
                    ) { Chibi(d.huesped.especie, d.huesped.pelaje, d.huesped.cara, d.huesped.semilla, aspecto = d.huesped.aspecto, alto = alto, animar = false) }
                    // «toc, toc»
                    if (toc.value > 0f) {
                        Text(
                            "toc, toc",
                            Modifier.align(Alignment.TopEnd).padding(end = 2.dp, top = 22.dp).graphicsLayer { alpha = toc.value; translationY = -10f * toc.value },
                            style = Tipo.textoFuerte,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(if (toc.value > 0f) "¡Llaman a la puerta!" else "Se oyen pasos en la entrada…", style = Tipo.titulo, textAlign = TextAlign.Center)
                Text(d.texto, Modifier.graphicsLayer { alpha = toc.value }, style = Tipo.texto.copy(color = TextoSuave), textAlign = TextAlign.Center)
            }
        }
    }
}
