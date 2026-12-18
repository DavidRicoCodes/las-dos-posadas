package posadas.app.ui.posada

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import posadas.app.ui.arte.pintar
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.Alignment
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.HierbaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.Tipo
import kotlin.math.abs
import kotlin.math.min

/*
 * El mundo (REVISION-1 §4.1): bota de Mei · jardín del lazo · bota de Cristina, siempre en ese orden
 * en los dos móviles. Tres niveles de cámara: el mundo entero, una pantalla (bota o jardín) y un cuarto.
 * Todo se dibuja en unidades de mundo (1 unidad = 1 dp a escala 1) y la cámara escala y mueve.
 */
internal const val ANCHO_JARDIN = 300f
internal const val ANCHO_MUNDO = VW * 2 + ANCHO_JARDIN
private const val SUELO_Y = 446f

enum class Vista { MUNDO, POSADA, CUARTO }

/** Centro x de cada pantalla: 0 = bota izquierda, 1 = jardín, 2 = bota derecha. */
internal fun centroPantalla(i: Int): Float = when (i) {
    0 -> VW / 2
    1 -> VW + ANCHO_JARDIN / 2
    else -> VW + ANCHO_JARDIN + VW / 2
}

/** Un cuarto de la bota [pantalla] (0 o 2) en unidades de mundo. */
internal fun rectEnMundo(pantalla: Int, id: String): Rect? {
    val dx = if (pantalla == 0) 0f else VW + ANCHO_JARDIN
    return rectCuarto(id, espejo = pantalla == 2)?.translate(dx, 0f)
}

private fun movimientoReducido(ctx: android.content.Context): Boolean =
    android.provider.Settings.Global.getFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

@Composable
fun Mundo(
    vista: Vista,
    foco: Int,
    cuarto: Rect?,
    nombreIzquierda: String,
    nombreDerecha: String,
    onFoco: (Int) -> Unit,
    onVista: (Vista) -> Unit,
    onLlegada: (Vista) -> Unit,
    modifier: Modifier = Modifier,
    izquierda: @Composable BoxScope.() -> Unit,
    jardin: @Composable BoxScope.() -> Unit,
    derecha: @Composable BoxScope.() -> Unit,
    /**
     * La semana, de lunes a domingo, para la cola de la cometa.
     * 0: nadie · 1: la de la izquierda · 2: la de la derecha · 3: las dos.
     */
    semana: List<Int> = emptyList(),
    /** Quién llega por el camino a cada bota (0 izquierda, 2 derecha), de lejos. */
    viajeros: @Composable (Int) -> Unit = {},
    /** GDD 3.8: los lados (0 izquierda, 2 derecha) donde Tula duerme en el lazo. Sin contador ni aviso. */
    tula: Set<Int> = emptySet(),
) {
    val reducido = movimientoReducido(LocalContext.current)
    // El cielo del lote 11 según la hora, y las nubes que pasan despacio (quietas con movimiento reducido).
    val hora = remember { horaAhora() }
    val pasoNubes by androidx.compose.animation.core.rememberInfiniteTransition(label = "nubes").animateFloat(
        0f, 1f, androidx.compose.animation.core.infiniteRepeatable(tween(240_000, easing = androidx.compose.animation.core.LinearEasing)), label = "deriva",
    )
    val deriva = if (reducido) 0f else pasoNubes
    val densidad = LocalDensity.current.density
    val lazoAlfa by androidx.compose.animation.core.animateFloatAsState(if (vista == Vista.MUNDO || foco == 1) 1f else 0f, tween(360), label = "lazo")
    val vistaAhora by rememberUpdatedState(vista)
    val focoAhora by rememberUpdatedState(foco)
    var tam by remember { mutableStateOf(IntSize.Zero) }
    val w = tam.width / densidad
    val h = tam.height / densidad

    /** (zoom, centro x, centro y) de cada vista. La zapatilla apoya abajo; el mundo, algo por debajo del centro. */
    fun objetivo(v: Vista, f: Int, r: Rect?): Triple<Float, Float, Float> {
        // Siempre con el tamaño de ahora (el efecto puede arrancar con el de la primera composición).
        val w = tam.width / densidad
        val h = tam.height / densidad
        val zPosada = min(w / VW, h / VH)
        val zMundo = min(w / ANCHO_MUNDO, h / VH) * .96f
        return when {
        v == Vista.CUARTO && r != null -> {
            val z = min(w / (r.width * 1.06f), h / (r.height * 1.06f))
            Triple(z, r.center.x, r.center.y)
        }
        // De lejos, la loma queda en el último quinto: arriba, cielo.
        v == Vista.MUNDO -> Triple(zMundo, ANCHO_MUNDO / 2, VH - (h * .30f) / zMundo + 40f)
        else -> Triple(zPosada, centroPantalla(f), VH - (h / 2 - 6f) / zPosada)
        }
    }

    val z = remember { Animatable(1f) }
    val cx = remember { Animatable(centroPantalla(foco)) }
    val cy = remember { Animatable(VH / 2) }
    var colocada by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    suspend fun irA(v: Vista, f: Int, r: Rect?) {
        val (tz, tx, ty) = objetivo(v, f, r)
        if (!tz.isFinite() || !tx.isFinite() || !ty.isFinite()) return
        if (reducido || !colocada || !z.value.isFinite() || !cy.value.isFinite()) { z.snapTo(tz); cx.snapTo(tx); cy.snapTo(ty); colocada = true; return }
        val curva = tween<Float>(if (v == Vista.CUARTO || vistaAhora == Vista.CUARTO) 420 else 380, easing = FastOutSlowInEasing)
        coroutineScope {
            launch { z.animateTo(tz, curva) }
            launch { cx.animateTo(tx, curva) }
            launch { cy.animateTo(ty, curva) }
        }
    }

    LaunchedEffect(vista, foco, cuarto, tam) {
        if (tam.width <= 0 || tam.height <= 0) return@LaunchedEffect
        irA(vista, foco, cuarto)
        onLlegada(vista)
    }

    /** x de mundo bajo un punto de la pantalla (en px). */
    fun xMundo(px: Float): Float = (px - (tam.width / 2f - cx.value * densidad * z.value)) / (densidad * z.value)
    fun yMundo(py: Float): Float = (py - (tam.height / 2f - cy.value * densidad * z.value)) / (densidad * z.value)

    Box(
        modifier.clipToBounds().onSizeChanged { tam = it }
            // Pellizcar: alejar desde una pantalla, acercar desde el mundo.
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var zoom = 1f
                    var centro = Offset.Zero
                    var dos = false
                    do {
                        val ev = awaitPointerEvent()
                        if (ev.changes.count { it.pressed } >= 2) {
                            dos = true
                            zoom *= ev.calculateZoom()
                            centro = ev.calculateCentroid()
                            ev.changes.forEach { it.consume() }
                        }
                    } while (ev.changes.any { it.pressed })
                    if (!dos) return@awaitEachGesture
                    if (zoom < .82f && vistaAhora == Vista.POSADA) onVista(Vista.MUNDO)
                    if (zoom > 1.22f && vistaAhora == Vista.MUNDO) { onFoco(pantallaEn(xMundo(centro.x))); onVista(Vista.POSADA) }
                }
            }
            // De cerca, tocar el cielo vuelve a la vista de lejos (lo que se toca dentro de la bota lo recogen los cuartos).
            .then(
                if (vista != Vista.POSADA) Modifier else Modifier.pointerInput(Unit) {
                    detectTapGestures { o -> if (esCielo(xMundo(o.x), yMundo(o.y))) onVista(Vista.MUNDO) }
                },
            )
            // En una pantalla, deslizar lleva a la de al lado: bota · jardín · bota.
            .then(
                if (vista != Vista.POSADA) Modifier else Modifier.pointerInput(Unit) {
                    val vel = VelocityTracker()
                    detectHorizontalDragGestures(
                        onDragStart = { vel.resetTracking() },
                        onDragEnd = {
                            val v = vel.calculateVelocity().x / densidad
                            val proyectado = cx.value - v * .18f / z.value
                            val actual = focoAhora
                            val destino = (0..2).minBy { abs(centroPantalla(it) - proyectado) }.coerceIn(actual - 1, actual + 1)
                            if (destino == actual) scope.launch { irA(Vista.POSADA, actual, null) } else onFoco(destino)
                        },
                        onDragCancel = { scope.launch { irA(Vista.POSADA, focoAhora, null) } },
                    ) { change, dx ->
                        vel.addPosition(change.uptimeMillis, change.position)
                        change.consume()
                        scope.launch { cx.snapTo((cx.value - dx / densidad / z.value).coerceIn(centroPantalla(0) - 60f, centroPantalla(2) + 60f)) }
                    }
                },
            ),
    ) {
        if (tam.width <= 0 || tam.height <= 0) return@Box
        // El mundo, a su tamaño en unidades, movido y escalado por la cámara.
        Box(
            Modifier
                .layout { m, c ->
                    val p = m.measure(Constraints.fixed((ANCHO_MUNDO * densidad).toInt(), (VH * densidad).toInt()))
                    layout(c.maxWidth, c.maxHeight) { p.place(IntOffset.Zero) }
                }
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = z.value; scaleY = z.value
                    translationX = tam.width / 2f - cx.value * densidad * z.value
                    translationY = tam.height / 2f - cy.value * densidad * z.value
                },
        ) {
            Canvas(Modifier.fillMaxSize()) { if (posadas.app.ui.arte.MUNDO.isNotEmpty()) dibujarFondo(hora, deriva) else dibujarSuelo() }
            // La cometa de la semana (lote 26), atada al banco del jardín: el hilo pasa por detrás de las botas y del lazo.
            if (semana.isNotEmpty() && posadas.app.ui.arte.MUNDO["cometa"] != null) {
                val hoy = (java.time.LocalDate.now().dayOfWeek.value - 1).coerceIn(0, 6)
                Canvas(Modifier.fillMaxSize()) { withUnits(size.width / ANCHO_MUNDO) { dibujarCometa(semana, calma = semana.getOrElse(hoy) { 0 } == 0, deriva = deriva) } }
            }
            Box(Modifier.offset(0.dp, 0.dp).size(VW.dp, VH.dp), content = izquierda)
            Box(Modifier.offset(VW.dp, 0.dp).size(ANCHO_JARDIN.dp, VH.dp), content = jardin)
            Box(Modifier.offset((VW + ANCHO_JARDIN).dp, 0.dp).size(VW.dp, VH.dp), content = derecha)
            // El lazo se ve de lejos y desde el jardín; de cerca de una bota se aparta, para no tapar la fachada.
            Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = lazoAlfa }) { if (posadas.app.ui.arte.MUNDO.isNotEmpty()) dibujarLazoArte(hora, tula) else dibujarLazo() }
        }

        if (vista == Vista.MUNDO) {
            // En el mundo, tocar una bota o el jardín acerca la cámara a esa pantalla.
            Box(
                Modifier.fillMaxSize()
                    .semantics { contentDescription = "Las dos posadas y el jardín. Toca una para acercarte. " + textoCometa(semana) }
                    .pointerInput(Unit) { detectTapGestures { o -> onFoco(pantallaEn(xMundo(o.x))); onVista(Vista.POSADA) } },
            )
            // El camino de tierra (lote 26) que une las dos botas por la hierba: por él llegan los viajeros.
            // Va a la escala del mundo, bajo los letreros; las matas y las flores, a sus orillas.
            val yLetrero = h / 2 + (VH - cy.value) * z.value + 34f
            // Bajo el letrero, con sitio para que los viajeros (44 de alto) no lo tapen.
            val yCamino = yLetrero + 30f
            val x0 = w / 2 - cx.value * z.value
            Canvas(Modifier.fillMaxSize()) {
                val k = z.value * densidad
                translate(x0 * densidad, yCamino * densidad) { withUnits(k) { dibujarCamino(hora) } }
            }
            // Los letreros, a tamaño de lectura (no escalan con la cámara), en la hierba bajo cada pantalla.
            for ((i, texto) in listOf(nombreIzquierda, "El jardín", nombreDerecha).withIndex()) {
                val sx = w / 2 + (centroPantalla(i) - cx.value) * z.value
                val sy = h / 2 + (VH - cy.value) * z.value + 34f
                // El letrero de madera del lote 11 (100 × 30), con el nombre en su centro.
                posadas.app.ui.arte.MUNDO["letrero"]?.let { l ->
                    Canvas(Modifier.offset((sx - 50).dp, (sy - 26).dp).size(100.dp, 30.dp)) {
                        withUnits(size.width / l.w) { pintar(l.d, 2.2f) }
                    }
                }
                Text(
                    texto, style = Tipo.etiqueta.copy(color = Linea), textAlign = TextAlign.Center,
                    modifier = Modifier.offset((sx - 50).dp, (sy - 22).dp).size(100.dp, 22.dp),
                )
                // Los que vienen de paso o esperan cuarto, de pie en el camino, delante de su bota.
                if (i != 1) {
                    val pies = sy + 30f + 58f * z.value
                    Box(Modifier.offset((sx - 80).dp, (pies - 52f).dp).size(160.dp, 52.dp), contentAlignment = Alignment.BottomCenter) { viajeros(i) }
                }
            }
        }
    }
}

/**
 * ¿Es cielo este punto del mundo? Lo que queda por encima de la loma y fuera de las dos botas (caña y puntera).
 * En el jardín, todo lo que está por encima de la loma.
 */
private fun esCielo(wx: Float, wy: Float): Boolean {
    if (wy > 300f) return false
    val local = when {
        wx < VW -> wx
        wx < VW + ANCHO_JARDIN -> return wy < 210f
        else -> VW - (wx - VW - ANCHO_JARDIN) // la de la derecha va en espejo
    }
    val enCana = local in 0f..222f && wy > 0f
    val enPuntera = local > 200f && wy > 250f
    return !enCana && !enPuntera
}

private fun pantallaEn(wx: Float): Int = when {
    wx < VW -> 0
    wx < VW + ANCHO_JARDIN -> 1
    else -> 2
}

/** La loma: sigue bajo las tres pantallas y se alarga hacia abajo para la vista de lejos. */
private fun DrawScope.dibujarSuelo() {
    val p = Path().apply {
        moveTo(-400f, SUELO_Y + 6f)
        cubicTo(120f, SUELO_Y - 10f, 300f, SUELO_Y + 4f, ANCHO_MUNDO / 2, SUELO_Y - 14f)
        cubicTo(ANCHO_MUNDO - 300f, SUELO_Y + 4f, ANCHO_MUNDO - 120f, SUELO_Y - 10f, ANCHO_MUNDO + 400f, SUELO_Y + 6f)
        lineTo(ANCHO_MUNDO + 400f, 2400f); lineTo(-400f, 2400f); close()
    }
    val k = size.width / ANCHO_MUNDO
    withUnits(k) {
        drawPath(p, Hierba)
        drawPath(p, Linea, style = Stroke(2.5f, cap = StrokeCap.Round))
        // Briznas sueltas, a mano.
        for (i in 0 until 40) {
            val x = -200f + i * 37f + (i * 13 % 11)
            val y = SUELO_Y + 22f + (i * 29 % 70)
            drawLine(HierbaSombra, Offset(x, y), Offset(x + 3f, y - 7f), 2f, StrokeCap.Round)
        }
    }
}

/** El lazo: sale del ojal de una bota y llega al de la otra, con banderines de las dos y un lazo en medio. */
private fun DrawScope.dibujarLazo() {
    val k = size.width / ANCHO_MUNDO
    val a = ojalDelLazo(false)
    val b = ojalDelLazo(true).let { Offset(it.x + VW + ANCHO_JARDIN, it.y) }
    val mid = Offset((a.x + b.x) / 2, 60f)
    withUnits(k) {
        val cuerda = Path().apply {
            moveTo(a.x, a.y)
            cubicTo(a.x + 90f, a.y - 4f, mid.x - 150f, mid.y + 70f, mid.x, mid.y + 40f)
            cubicTo(mid.x + 150f, mid.y + 70f, b.x - 90f, b.y - 4f, b.x, b.y)
        }
        // Banderines colgando de la cuerda, alternando menta y lavanda.
        val medida = androidx.compose.ui.graphics.PathMeasure().apply { setPath(cuerda, false) }
        val largo = medida.length
        for (i in 1 until 14) {
            val d = largo * i / 14f
            if (abs(d - largo / 2) < 26f) continue
            val p = medida.getPosition(d)
            val bandera = Path().apply { moveTo(p.x - 7f, p.y); lineTo(p.x + 7f, p.y); lineTo(p.x, p.y + 15f); close() }
            drawPath(bandera, if (i % 2 == 0) Mei else Cristina)
            drawPath(bandera, Linea, style = Stroke(1.6f))
        }
        drawPath(cuerda, Linea, style = Stroke(5f, cap = StrokeCap.Round))
        drawPath(cuerda, Corazon, style = Stroke(2.6f, cap = StrokeCap.Round))
        // El lazo de en medio.
        val c = medida.getPosition(largo / 2)
        for (sg in listOf(-1f, 1f)) {
            val ala = Path().apply { moveTo(c.x, c.y); cubicTo(c.x + sg * 6f, c.y - 18f, c.x + sg * 22f, c.y - 12f, c.x + sg * 16f, c.y + 3f); close() }
            drawPath(ala, Corazon); drawPath(ala, Linea, style = Stroke(1.8f))
            val cola = Path().apply { moveTo(c.x, c.y); lineTo(c.x + sg * 9f, c.y + 20f); lineTo(c.x + sg * 3f, c.y + 18f); close() }
            drawPath(cola, Corazon); drawPath(cola, Linea, style = Stroke(1.6f))
        }
        drawCircle(Corazon, 4f, c); drawCircle(Linea, 4f, c, style = Stroke(1.6f))
    }
}

private inline fun DrawScope.withUnits(k: Float, bloque: DrawScope.() -> Unit) {
    drawContext.canvas.save()
    drawContext.canvas.scale(k, k)
    bloque()
    drawContext.canvas.restore()
}

/** Una capa o pieza del lote 11 en ([x], [y]) del mundo. */
private fun DrawScope.capa(id: String, x: Float = 0f, y: Float = 0f, tinte: (Long) -> Long = { it }) {
    val l = posadas.app.ui.arte.MUNDO[id] ?: return
    drawContext.canvas.save(); drawContext.canvas.translate(x, y)
    pintar(l.d, 2.2f, tinte = tinte)
    drawContext.canvas.restore()
}

/**
 * El fondo del lote 11, de atrás adelante: cielo de la hora (alargado hacia arriba y a los lados para la
 * vista de lejos), sol o luna, pájaros por la mañana, tres nubes que pasan y la loma con su hierba.
 */
private fun DrawScope.dibujarFondo(hora: Hora, deriva: Float) {
    val k = size.width / ANCHO_MUNDO
    val h = when (hora) { Hora.MANANA -> "manana"; Hora.TARDE -> "tarde"; Hora.NOCHE -> "noche" }
    withUnits(k) {
        posadas.app.ui.arte.MUNDO["cielo-$h"]?.let { cielo ->
            val arriba = cielo.d.trazos.firstOrNull()?.relleno ?: 0L
            if (arriba != 0L) drawRect(androidx.compose.ui.graphics.Color(arriba), Offset(-1600f, -4000f), androidx.compose.ui.geometry.Size(ANCHO_MUNDO + 3200f, 4002f))
            for (dx in listOf(-ANCHO_MUNDO, 0f, ANCHO_MUNDO)) capa("cielo-$h", dx)
        }
        // Sol y luna, apartados del nudo del lazo: el sol sale por la izquierda y se pone por la derecha.
        when (hora) {
            Hora.MANANA -> capa("sol", -330f, -70f)
            Hora.TARDE -> capa("sol", 300f, -40f)
            Hora.NOCHE -> capa("luna", 290f, -70f)
        }
        if (hora == Hora.MANANA) capa("pajaros")
        // La bandada del lote 26, por la tarde, en el cielo alto que solo se ve de lejos.
        if (hora == Hora.TARDE) capa("bandada", 300f, -300f)
        // Nubes de 140 × 60, cada una a su altura y su paso; dan la vuelta por los bordes.
        // Las dos del lote 26 van más arriba: llenan el cielo de la vista de lejos sin llegar a la cometa.
        // De noche, las nubes se ven contra la luna: gris azulado (hoja del lote 26).
        val nubeDeNoche: (Long) -> Long = if (hora == Hora.NOCHE) { c -> if (c == 0xFFFFF5E3L || c == 0xFFF6E3C3L) 0xFF7E83A3L else c } else { c -> c }
        val nubes = listOf(Triple(80f, 60f, 1f), Triple(520f, 120f, .7f), Triple(860f, 36f, .85f), Triple(100f, -470f, .6f), Triple(740f, -230f, .9f))
        for ((i, n) in nubes.withIndex()) {
            val ancho = ANCHO_MUNDO + 400f
            val x = ((n.first + deriva * ancho * n.third) % ancho) - 200f
            capa("nube-${i + 1}", x, n.second, tinte = nubeDeNoche)
        }
        // La hierba sigue hacia abajo y a los lados (la vista de lejos ve más que el lienzo), del color de la hora (lote 31).
        val suelo = tinteSuelo(hora)
        capa("loma", tinte = suelo)
        // La loma acaba en el lienzo: la hierba sigue por abajo y por los lados, tapando sus bordes con tinta.
        val verde = androidx.compose.ui.graphics.Color(suelo(0xFFA9D08A))
        drawRect(verde, Offset(-1600f, 470.5f), androidx.compose.ui.geometry.Size(ANCHO_MUNDO + 3200f, 3000f))
        drawRect(verde, Offset(-1600f, 432.5f), androidx.compose.ui.geometry.Size(1599.6f, 60f))
        drawRect(verde, Offset(ANCHO_MUNDO + .4f, 426.5f), androidx.compose.ui.geometry.Size(1600f, 60f))
        drawLine(Linea, Offset(-1600f, 431f), Offset(-1f, 431f), 2.2f)
        drawLine(Linea, Offset(ANCHO_MUNDO + 1f, 425f), Offset(ANCHO_MUNDO + 1600f, 425f), 2.2f)
    }
}

/** La cuerda del lazo del lote 11, con banderines menta y lavanda alternos, el nudo y, de noche, luciérnagas. */
private fun DrawScope.dibujarLazoArte(hora: Hora, tula: Set<Int> = emptySet()) {
    val k = size.width / ANCHO_MUNDO
    withUnits(k) {
        capa("lazo-cuerda")
        // Los banderines cuelgan de la cuerda: y = 110 − 70 ((x − 510) / 450)², centrados (−12).
        var i = 0
        var x = 100f
        while (x <= 920f) {
            if (abs(x - 510f) > 46f) {
                val y = 110f - 70f * ((x - 510f) / 450f).let { it * it }
                capa(if (i % 2 == 0) "banderin-menta" else "banderin-lavanda", x - 12f, y - 2f)
                i++
            }
            x += 58f
        }
        capa("lazo-nudo")
        // Tula (lote 08 y 32) duerme bajo su hoja con el vientre en la cuerda, a un lado del nudo.
        posadas.app.ui.arte.FIGURAS["tula-dormida"]?.let { t ->
            for (lado in tula) {
                val bx = if (lado == 0) 370f else 650f
                val by = 110f - 70f * ((bx - 510f) / 450f).let { it * it }
                drawContext.canvas.save(); drawContext.canvas.translate(bx - 30f, by - 34f); drawContext.canvas.scale(.75f, .75f)
                pintar(t, 2.2f)
                drawContext.canvas.restore()
            }
        }
        if (hora == Hora.NOCHE) capa("luciernagas")
    }
}


/**
 * El suelo según la hora (lote 31, NOCHE.md): la hierba, su sombra y, con [camino], la tierra y sus piedras.
 * De mañana, los colores del arte.
 */
internal fun tinteSuelo(hora: Hora, camino: Boolean = false): (Long) -> Long {
    val m = when (hora) {
        Hora.MANANA -> return { it }
        Hora.TARDE -> mapOf(0xFFA9D08AL to 0xFFC3C87FL, 0xFF7FB06AL to 0xFF879F64L, 0xFFF6E3C3L to 0xFFFCE0B8L, 0xFFEBB574L to 0xFFB57951L)
        Hora.NOCHE -> mapOf(0xFFA9D08AL to 0xFF526981L, 0xFF7FB06AL to 0xFF3B4666L, 0xFFF6E3C3L to 0xFF9188ABL, 0xFFEBB574L to 0xFF514763L)
    }.let { if (camino) it else it.filterKeys { k -> k == 0xFFA9D08AL || k == 0xFF7FB06AL } }
    return { c -> m[c] ?: c }
}

/** Las orillas del camino (lote 26): pocas piezas y pequeñas, lejos de los letreros y de los viajeros. (id, x, y) */
private val ORILLAS = listOf(
    Triple("mata-1", 40f, -20f), Triple("mata-2", 930f, -14f), Triple("piedra", 770f, 34f),
    Triple("mata-3", 600f, 100f), Triple("flores-camino", 652f, 98f), Triple("flores-camino", 340f, 128f),
)

/** El camino de tierra de bota a bota (1020 × 124, origen arriba a la izquierda), con sus orillas. */
private fun DrawScope.dibujarCamino(hora: Hora) {
    val t = tinteSuelo(hora, camino = true)
    posadas.app.ui.arte.MUNDO["camino"]?.let { pintar(it.d, 2.2f, tinte = t) }
    for ((id, x, y) in ORILLAS) {
        val l = posadas.app.ui.arte.MUNDO[id] ?: continue
        translate(x, y) { scale(1.6f, 1.6f, pivot = Offset.Zero) { pintar(l.d, 1.65f, tinte = t) } }
    }
}

/** La semana de la cometa, para quien no la ve. */
private fun textoCometa(semana: List<Int>): String {
    if (semana.isEmpty()) return ""
    val dias = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")
    val texto = semana.mapIndexedNotNull { i, v -> if (v == 0) null else dias[i] + ": " + when (v) { 1 -> "Mei"; 2 -> "Cristina"; else -> "las dos" } }
    return "La cometa de la semana. " + texto.ifEmpty { listOf("La cometa de esta semana tiene los lazos en blanco.") }.joinToString(". ")
}

/**
 * La cometa de la semana del lote 26, en unidades del mundo (cometa-hilo.md, con el mundo en y 0).
 * - El hilo va del nudo de la cometa al respaldo del banco (510, 368); en un día tranquilo
 *   (hoy no ha salido nadie) la cometa baja 52 y el hilo cae más flojo.
 * - La cola lleva siete lazos, de lunes a domingo, repartidos por su largo: sin color, menta (Mei),
 *   lavanda (Cristina) o los dos con corazón.
 * - Se mece un poco con el aire; con movimiento reducido, quieta.
 */
private fun DrawScope.dibujarCometa(semana: List<Int>, calma: Boolean, deriva: Float) {
    val mundo = posadas.app.ui.arte.MUNDO
    val cometa = mundo["cometa"] ?: return
    val dy = if (calma) 52f else 0f
    val hilo = Path().apply {
        if (calma) { moveTo(538f, -330f); cubicTo(875f, 18f, 248f, 146f, 510f, 368f) }
        else { moveTo(538f, -382f); cubicTo(800f, -241f, 288f, 62f, 510f, 368f) }
    }
    drawPath(hilo, Linea, style = Stroke(2.4f, cap = StrokeCap.Round))
    val nudo = Offset(538f, -382f + dy)
    val vaiven = kotlin.math.sin(deriva * 2f * Math.PI.toFloat() * 10f) * 3f
    rotate(vaiven, nudo) {
        val cola = Path().apply { moveTo(nudo.x, nudo.y); cubicTo(526f, -316f + dy, 428f, -272f + dy, 492f, -173f + dy) }
        drawPath(cola, Linea, style = Stroke(1.8f, cap = StrokeCap.Round))
        val medida = androidx.compose.ui.graphics.PathMeasure().apply { setPath(cola, false) }
        val e = 1.4f
        for (i in 0 until 7) {
            val id = when (semana.getOrElse(i) { 0 }) { 1 -> "cola-lazo-mei"; 2 -> "cola-lazo-cristina"; 3 -> "cola-lazo-dos"; else -> "cola-lazo-vacio" }
            val l = mundo[id] ?: continue
            val p = medida.getPosition(medida.length * (i + 1) / 7f)
            translate(p.x - l.w / 2 * e, p.y - l.h / 2 * e) { scale(e, e, pivot = Offset.Zero) { pintar(l.d, 1.65f) } }
        }
        // La cometa (70 × 80) con su nudo (37, 73) donde nace la cola.
        val k = 1.3f
        translate(nudo.x - 37f * k, nudo.y - 73f * k) { scale(k, k, pivot = Offset.Zero) { pintar(cometa.d, 2.2f) } }
    }
}

