package posadas.app.ui.posada

import posadas.app.ui.arte.icono
import posadas.app.ui.arte.dibujarPiso
import posadas.app.ui.arte.dibujarVentana
import posadas.app.ui.arte.motivoPapel
import posadas.app.ui.arte.dibujoMueble
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import posadas.app.ui.arte.BOTA
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.pintar
import posadas.app.ui.arte.teñir
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toArgb
import posadas.app.ui.arte.temblar
import posadas.app.ui.arte.asomado
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.CristinaSombra
import posadas.app.ui.tema.Grafito
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiSombra
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Moneda
import posadas.app.ui.tema.MonedaCanto
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo

/*
 * La zapatilla en corte (viewport 360 × 470 dp). Crece hacia arriba: las habitaciones 1-2
 * están abajo, junto al cuarto de la posadera, y la 5-6 arriba, bajo el cuello.
 * Los ojales del borde delantero son los de «tus cordones».
 */
internal const val VW = 360f
internal const val VH = 470f

private data class Rect(val x: Float, val y: Float, val w: Float, val h: Float)

// Los cuartos tienen la proporción del primer plano (360 × 280): así el zoom es el mismo dibujo (C1).
private const val CW = 84f
private const val CH = CW * AH / AW
private fun fila(i: Int) = 98f + i * (CH + 4f)
private val CUARTOS = mapOf(
    "h1" to Rect(26f, fila(2), CW, CH), "h2" to Rect(114f, fila(2), CW, CH),
    "h3" to Rect(26f, fila(1), CW, CH), "h4" to Rect(114f, fila(1), CW, CH),
    "h5" to Rect(26f, fila(0), CW, CH), "h6" to Rect(114f, fila(0), CW, CH),
)
private val POSADERA = Rect(26f, fila(3) + 2f, 172f, 410f - fila(3) - 2f)
private val RECIBIDOR = Rect(212f, 300f, 128f, 110f)

/**
 * La bota cerrada, vista de lejos: sobre la lona, una ventana por cuarto y el pespunte de cada piso.
 * - Cuarto sin abrir: contraventanas de madera.
 * - Abierto y vacío: cristal de cielo.
 * - Con huésped: visillos y, de noche, luz.
 * La posadera tiene dos ventanas y el recibidor, escaparate y puerta. Las jardineras de la etapa 2 caen bajo las ventanas.
 */
internal fun DrawScope.fachadaCerrada(
    abiertos: Set<String>,
    huespedes: Map<String, HuespedUi>,
    noche: Boolean,
    sombra: Color,
    posadera: PosaderaUi? = null,
) {
    val g = 2.2f
    val madera = Color(0xFFC4874D)
    val cielo = Color(0xFFCFE4F3)
    val luz = Color(0xFFEBB574)
    val visillo = Color(0xFFFFF5E3)
    fun ventana(cx: Float, top: Float, w: Float, h: Float, estado: Int, quien: Triple<Especie, Int, AspectoUi>? = null) {
        // 0: cerrada (contraventanas) · 1: vacía · 2: con alguien dentro · 3: la de casa (siempre con vida)
        val o = Offset(cx - w / 2, top)
        val tam = Size(w, h)
        val r = CornerRadius(w * .18f)
        if (estado == 0) {
            drawRoundRect(madera, o, tam, r)
            drawLine(Linea, Offset(cx, top), Offset(cx, top + h), g)
            for (i in 1..3) {
                val y = top + h * i / 4f
                drawLine(Linea, Offset(o.x + 3f, y), Offset(cx - 3f, y), g * .6f)
                drawLine(Linea, Offset(cx + 3f, y), Offset(o.x + w - 3f, y), g * .6f)
            }
        } else {
            val dentro = estado >= 2
            if (noche && dentro) drawCircle(luz.copy(alpha = .28f), w * .95f, Offset(cx, top + h / 2))
            drawRoundRect(if (dentro && noche) luz else if (dentro) Color(0xFFFCE0B8) else cielo, o, tam, r)
            // Quien vive ahí se asoma; de noche, su sombra contra la luz.
            quien?.let { (e, pel, asp) ->
                asomado(e, pel, asp, androidx.compose.ui.geometry.Rect(o, tam), if (noche) Color(0xFFC4874D) else null)
            }
            if (dentro) {
                // Visillos recogidos a los lados: más recogidos si alguien se asoma.
                val v = if (quien != null && !noche) .2f else .34f
                val a = Path().apply { moveTo(o.x, top); lineTo(o.x + w * v, top); quadraticTo(o.x + w * v * .45f, top + h * .5f, o.x + w * v * .6f, top + h); lineTo(o.x, top + h); close() }
                val b = Path().apply { moveTo(o.x + w, top); lineTo(o.x + w * (1 - v), top); quadraticTo(o.x + w * (1 - v * .45f), top + h * .5f, o.x + w * (1 - v * .6f), top + h); lineTo(o.x + w, top + h); close() }
                for (c in listOf(a, b)) { drawPath(c, visillo); drawPath(c, Linea, style = Stroke(g * .6f)) }
            } else {
                drawLine(Linea, Offset(cx, top), Offset(cx, top + h), g * .7f)
                drawLine(Linea, Offset(o.x, top + h / 2), Offset(o.x + w, top + h / 2), g * .7f)
            }
        }
        drawRoundRect(Linea, o, tam, r, style = Stroke(g))
        // Alféizar.
        drawRoundRect(Papel, Offset(o.x - 3f, top + h - 1f), Size(w + 6f, 5f), CornerRadius(2f))
        drawRoundRect(Linea, Offset(o.x - 3f, top + h - 1f), Size(w + 6f, 5f), CornerRadius(2f), style = Stroke(g * .7f))
    }
    // Con el arte del lote 26: ventanas, pespunte, escaparate y puerta. Sin él, lo dibujado arriba.
    val arte = posadas.app.ui.arte.MUNDO["ventana-cerrada"] != null
    fun pieza(id: String, x: Float, y: Float, w: Float = 30f, h: Float = 32f, tinte: (Long) -> Long = { it }) {
        val l = posadas.app.ui.arte.MUNDO[id] ?: return
        translate(x, y) { scale(w / l.w, h / l.h, pivot = Offset.Zero) { pintar(l.d, 1.65f, tinte = tinte) } }
    }
    // La casa de la posadera siempre tiene vida: de noche, su cristal se enciende.
    val encendida: (Long) -> Long = if (noche) { c -> if (c == 0xFFCFE4F3L) 0xFFFCE0B8L else c } else { c -> c }
    // De día se asoma la mitad de los huéspedes (los demás, tras el visillo) y cambia cada día;
    // de noche duermen todos: solo su sombra contra la luz.
    val dia = java.time.LocalDate.now().dayOfYear
    val ocupados = huespedes.keys.filter { it in abiertos }.sorted()
    fun seAsoma(id: String) = !noche && (ocupados.size <= 1 || (ocupados.indexOf(id) + dia) % 2 == 0)
    // Pespuntes entre pisos: la costura de la bota.
    val pespunte = BOTA["pespunte"]
    if (arte && pespunte != null) {
        for (dy in listOf(0f, 69f, 139f)) translate(0f, dy) { pintar(pespunte, 2.2f) }
    } else {
        val raya = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 5f))
        for (i in 0..3) {
            val y = fila(i) - 3f
            drawLine(sombra, Offset(28f, y), Offset(196f, y), g * .9f, pathEffect = raya)
        }
    }
    for ((id, q) in CUARTOS) {
        val h = huespedes[id]
        val estado = when { id !in abiertos -> 0; h != null -> 2; else -> 1 }
        val cx = q.x + q.w / 2
        val top = q.y + 10f
        if (!arte) { ventana(cx, top, 30f, 32f, estado, h?.let { Triple(it.especie, it.pelaje, it.aspecto) }); continue }
        val x = cx - 15f
        when (estado) {
            0 -> pieza("ventana-cerrada", x, top)
            1 -> pieza("ventana-vacia", x, top)
            else -> {
                pieza(if (noche) "ventana-huesped-noche" else "ventana-huesped", x, top)
                if (h != null && seAsoma(id)) asomado(h.especie, h.pelaje, h.aspecto, androidx.compose.ui.geometry.Rect(x, top, x + 30f, top + 32f), null)
                else posadas.app.ui.arte.ASOMADOS["sombra"]?.let { s -> translate(x, top) { pintar(s, 1.65f) } }
            }
        }
    }
    // La casa de la posadera: dos ventanas, siempre con vida. En la de la izquierda se asoma ella.
    if (arte) {
        val izq = POSADERA.x + POSADERA.w * .25f
        val der = POSADERA.x + POSADERA.w * .75f
        val top = POSADERA.y + 16f
        pieza("ventana-casa", izq - 17f, top, 34f, 34f, encendida)
        // El asomado va en el cristal de la ventana (30 × 32, que en la de casa empieza 2 a la derecha).
        posadera?.let { asomado(it.especie, it.pelaje, it.aspecto, androidx.compose.ui.geometry.Rect(izq - 15f, top, izq + 15f, top + 32f), null) }
        pieza("ventana-casa", der - 17f, top, 34f, 34f, encendida)
    } else {
        ventana(POSADERA.x + POSADERA.w * .25f, POSADERA.y + 16f, 34f, 34f, 3, posadera?.let { Triple(it.especie, it.pelaje, it.aspecto) })
        ventana(POSADERA.x + POSADERA.w * .75f, POSADERA.y + 16f, 34f, 34f, 3)
    }
    // El recibidor: escaparate y puerta con su pomo.
    val escArte = BOTA["escaparate"]
    val puertaArte = BOTA["puerta"]
    if (arte && escArte != null && puertaArte != null) {
        if (noche) drawRoundRect(luz, Offset(231f, 339f), Size(46f, 26f), CornerRadius(2f))
        pintar(escArte, 2.2f, tinte = { c -> if (noche && c == 0xFFCFE4F3) 0xFFEBB574 else c })
        pintar(puertaArte, 2.2f)
        drawRoundRect(Papel, Offset(222f, 404f), Size(110f, 6f), CornerRadius(2f))
        drawRoundRect(Linea, Offset(222f, 404f), Size(110f, 6f), CornerRadius(2f), style = Stroke(g * .7f))
        return
    }
    val esc = androidx.compose.ui.geometry.Rect(226f, 334f, 282f, 372f)
    drawRoundRect(if (noche) luz else cielo, esc.topLeft, esc.size, CornerRadius(5f))
    drawLine(Linea, Offset(esc.center.x, esc.top), Offset(esc.center.x, esc.bottom), g * .7f)
    drawRoundRect(Linea, esc.topLeft, esc.size, CornerRadius(5f), style = Stroke(g))
    val puerta = Path().apply { moveTo(296f, 410f); lineTo(296f, 352f); quadraticTo(296f, 334f, 312f, 334f); quadraticTo(328f, 334f, 328f, 352f); lineTo(328f, 410f); close() }
    drawPath(puerta, madera); drawPath(puerta, Linea, style = Stroke(g))
    drawCircle(Color(0xFFEBB574), 2.6f, Offset(322f, 374f)); drawCircle(Linea, 2.6f, Offset(322f, 374f), style = Stroke(g * .6f))
    drawRoundRect(Papel, Offset(222f, 404f), Size(110f, 6f), CornerRadius(2f))
    drawRoundRect(Linea, Offset(222f, 404f), Size(110f, 6f), CornerRadius(2f), style = Stroke(g * .7f))
}

/** La fachada cerrada de muestra, con [cuartos] abiertos y nadie dentro: para la bota en pequeño de las hojas. */
internal fun DrawScope.fachadaDeMuestra(cuartos: Int, sombra: Color) = fachadaCerrada(CUARTOS.keys.take(cuartos).toSet(), emptyMap(), false, sombra)

/** Los huecos de la bota (cuartos, posadera y recibidor), en unidades de la bota: para la bota en pequeño (C5). */
internal fun DrawScope.huecosDeLaBota(cuartos: Int) {
    val r = CUARTOS.values.take(cuartos) + POSADERA + RECIBIDOR
    for (q in r) {
        drawRect(Papel, Offset(q.x, q.y), Size(q.w, q.h))
        drawRect(Linea, Offset(q.x, q.y), Size(q.w, q.h), style = Stroke(2.2f))
    }
}
private val OTRA = Rect(232f, 26f, 116f, 150f)

private const val SILUETA = "M 20 418 L 20 70 C 20 44 34 34 56 32 L 170 28 C 196 27 206 38 206 60 L 208 232 C 208 246 216 252 230 256 L 300 280 C 336 292 350 318 350 352 L 350 418 Z"
private const val CUELLO = "M 22 70 C 22 48 36 38 56 36 L 170 32 C 194 31 203 41 204 60 L 204 80 L 22 88 Z"
private const val PUNTERA = "M 276 418 L 276 346 C 296 326 330 326 350 350 L 350 418 Z"
private const val SUELA = "M 18 412 L 352 412 C 360 412 364 418 362 426 L 359 444 C 358 450 353 454 346 454 L 22 454 C 14 454 10 450 10 444 L 10 422 C 10 416 13 412 18 412 Z"

@Composable
fun EscenaPosada(
    escena: EscenaUi,
    ojalesHechos: Int,
    onCuarto: (String) -> Unit,
    onHuesped: (String) -> Unit,
    onBanco: (String) -> Unit,
    onDePaso: (String) -> Unit,
    onTarro: () -> Unit,
    onPosadera: () -> Unit,
    onOtra: () -> Unit,
    modifier: Modifier = Modifier,
    /** La zapatilla de la derecha del mundo se dibuja en espejo: las dos se miran, con el jardín en medio. */
    espejo: Boolean = false,
    /** La otra, pequeña al fondo, con el lazo (la pantalla antigua). En el mundo, el lazo lo dibuja el mundo. */
    conOtra: Boolean = true,
    /** Dónde queda cada cuarto en la ventana, para que el primer plano crezca desde ahí. */
    marcos: MutableMap<String, androidx.compose.ui.geometry.Rect>? = null,
    /**
     * De 0 a 1: cuánto se ve la bota cerrada. De lejos (1) se ve la fachada, con sus ventanas y lo decorado;
     * de cerca (0), el interior sin nada por delante. Entre medias, se funden.
     */
    cerrada: Float = 0f,
) {
    val config = remember { posadas.juego.GameConfig() }
    val hora = remember { horaAhora() }
    val (lona, lonaSombra) = if (escena.esMei) Mei to MeiSombra else Cristina to CristinaSombra
    val (lonaOtra, lonaOtraSombra) = if (escena.otraEsMei) Mei to MeiSombra else Cristina to CristinaSombra
    val rutas = remember {
        listOf(SILUETA, CUELLO, PUNTERA, SUELA).mapIndexed { i, d -> temblar(d, 2027 + i, amp = 1.2f).toPath() }
    }
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        // Cabe entera: a lo ancho y, si hay límite, también a lo alto.
        val s = if (constraints.hasBoundedHeight) minOf(maxWidth.value / VW, maxHeight.value / VH) else maxWidth.value / VW
        val alto = (VH * s).dp
        fun Rect.mod() = Modifier.offset(((if (espejo) VW - x - w else x) * s).dp, (y * s).dp).size((w * s).dp, (h * s).dp)
        Box(Modifier.size((VW * s).dp, alto)) {
            Canvas(Modifier.fillMaxSize()) {
                // En espejo: x' = ancho − x·k (escala −k con el pivote en ancho / (1 + k)).
                val k = size.width / VW
                scale(if (espejo) -k else k, size.height / VH, Offset(if (espejo) size.width / (1 + k) else 0f, 0f)) {
                    if (conOtra) {
                    // La otra posada, pequeña, al fondo, y el lazo que las une.
                    dibujarOtra(lonaOtra, lonaOtraSombra, escena.otraCuartos)
                    // Sale del primer ojal y llega al ojal alto de la otra, con un lazo en medio.
                    val lazo = Path().apply { moveTo(209f, 104f); cubicTo(222f, 70f, 236f, 96f, 250f, 78f); cubicTo(262f, 62f, 282f, 92f, 297f, 80f) }
                    drawPath(lazo, Linea, style = Stroke(5f, cap = StrokeCap.Round))
                    drawPath(lazo, Corazon, style = Stroke(2.6f, cap = StrokeCap.Round))
                    for (sg in listOf(-1f, 1f)) {
                        val ala = Path().apply { moveTo(250f, 78f); cubicTo(250f + sg * 4f, 64f, 250f + sg * 16f, 68f, 250f + sg * 12f, 80f); close() }
                        drawPath(ala, Corazon); drawPath(ala, Linea, style = Stroke(1.6f))
                    }
                    drawCircle(Corazon, 3f, Offset(250f, 78f)); drawCircle(Linea, 3f, Offset(250f, 78f), style = Stroke(1.4f))
                    }
                    // La zapatilla propia: el arte del lote 07, con la lona del color de la dueña.
                    val base = BOTA["bota-base"]
                    if (base != null) {
                        val tinte = teñir(lona.argb(), lonaSombra.argb())
                        pintar(base, 2.2f, tinte = tinte)
                        for (pieza in piezasDeFuera(escena.exterior, escena.esMei)) BOTA[pieza]?.let { pintar(it, 2.2f, tinte = tinte) }
                    } else {
                    drawPath(rutas[0], lona)
                    drawPath(rutas[1], lonaSombra)
                    drawPath(rutas[2], Papel)
                    drawPath(rutas[3], Papel)
                    drawLine(lonaSombra, Offset(20f, 440f), Offset(352f, 440f), 3f)
                    for (r in rutas) drawPath(r, Linea, style = Stroke(3f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    // Marcos de los cuartos.
                    for (r in escena.cuartos.mapNotNull { CUARTOS[it.id] } + POSADERA + RECIBIDOR) {
                        drawRoundRect(lonaSombra, Offset(r.x - 3f, r.y - 3f), Size(r.w + 6f, r.h + 6f), CornerRadius(8f))
                    }
                    }
                    // Ojales: los cordones. Los hechos, rellenos de miel.
                    for (i in 0 until 6) {
                        val c = Offset(205f, 104f + i * 24f)
                        drawCircle(if (i < ojalesHechos) Miel else Papel, 4.5f, c)
                        drawCircle(Linea, 4.5f, c, style = Stroke(1.75f))
                    }
                }
            }
            // La otra posada se puede tocar para visitarla.
            if (conOtra) Box(OTRA.mod().toque("Visitar la otra posada", onOtra))

            // El interior: se desvanece cuando la bota se cierra (vista de lejos).
            Box(Modifier.matchParentSize().graphicsLayer { alpha = 1f - cerrada }) {
            Cuarto(
                titulo = escena.posadera.nombre, modifier = POSADERA.mod(), papel = Bandeja, abierto = true, muebles = emptyList(), huecos = 0, s = s,
                onClick = onPosadera,
            ) {
                // Su armario, en la esquina contraria al sillón (que va en espejo con la bota): tocar el cuarto lo abre.
                val lado = if (espejo) Alignment.BottomEnd else Alignment.BottomStart
                fun Modifier.desde(x: Float) = if (espejo) padding(end = (x * s).dp, bottom = (8 * s).dp) else padding(start = (x * s).dp, bottom = (8 * s).dp)
                Canvas(Modifier.align(lado).desde(14f).size((34 * s).dp, (50 * s).dp)) {
                    val w = size.width; val h = size.height; val g = 1.75.dp.toPx()
                    drawRoundRect(MielSombra, Offset(w * .02f, h * .04f), Size(w * .96f, h * .9f), CornerRadius(w * .14f))
                    drawRoundRect(Linea, Offset(w * .02f, h * .04f), Size(w * .96f, h * .9f), CornerRadius(w * .14f), style = Stroke(g))
                    drawLine(Linea, Offset(w * .5f, h * .12f), Offset(w * .5f, h * .86f), g)
                    drawCircle(Moneda, w * .05f, Offset(w * .4f, h * .5f)); drawCircle(Moneda, w * .05f, Offset(w * .6f, h * .5f))
                    drawRect(Linea, Offset(w * .12f, h * .94f), Size(w * .1f, h * .06f)); drawRect(Linea, Offset(w * .78f, h * .94f), Size(w * .1f, h * .06f))
                }
                // La posadera, entre su armario y el sillón.
                Chibi(escena.posadera.especie, escena.posadera.pelaje, escena.posadera.cara, 17, Modifier.align(lado).desde(52f), alto = (50 * s).dp, ropa = escena.posadera.ropa, aspecto = escena.posadera.aspecto)
            }
            // El sillón de la posadera (lote 25): ahí espera el ilustre que llega sin cuarto libre.
            Canvas(Modifier.fillMaxSize()) {
                val k = size.width / VW
                scale(if (espejo) -k else k, size.height / VH, Offset(if (espejo) size.width / (1 + k) else 0f, 0f)) {
                    BOTA["sillon"]?.let { pintar(it, 2.2f) }
                }
            }
            escena.recibidor.sillon?.let { h ->
                Box(Rect(133f, 318f, 56f, 64f).mod().clickable { onBanco(h.id) }.semantics { contentDescription = "${h.nombre} espera en tu sillón" }) {
                    Chibi(h.especie, h.pelaje, h.cara, h.semilla, Modifier.align(Alignment.BottomCenter), alto = (62 * s).dp, aspecto = h.aspecto)
                }
            }
            for (c in escena.cuartos) {
                val r = CUARTOS[c.id] ?: continue
                Cuarto(
                    titulo = null,
                    modifier = r.mod().then(if (marcos != null) Modifier.onGloballyPositioned { marcos[c.id] = it.boundsInWindow() } else Modifier),
                    papel = posadas.app.ui.arte.colorPared(c.papel?.id),
                    abierto = c.abierto, muebles = c.muebles, huecos = c.huecos, kmParaAbrir = c.kmParaAbrir, s = s,
                    papelId = c.papel?.id, suelo = c.suelo, vista = c.vista,
                    onClick = { onCuarto(c.id) },
                    dibujo = c.hab?.let { hab -> { VistaCuarto(hab, config, 0f, hora, c.huesped, onHuesped = c.huesped?.let { h -> { onHuesped(h.id) } }) } },
                ) {}
            }
            Recibidor(escena.recibidor, RECIBIDOR.mod(), s, onBanco, onDePaso, onTarro)
            }
            // La fachada cerrada: ventanas (con luz si hay huésped), la puerta del recibidor y lo que crece por fuera.
            if (cerrada > 0f) Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = cerrada }) {
                val k = size.width / VW
                scale(if (espejo) -k else k, size.height / VH, Offset(if (espejo) size.width / (1 + k) else 0f, 0f)) {
                    fachadaCerrada(
                        escena.cuartos.filter { it.abierto }.map { it.id }.toSet(),
                        escena.cuartos.mapNotNull { c -> c.huesped?.let { c.id to it } }.toMap(),
                        hora == Hora.NOCHE, lonaSombra, escena.posadera,
                    )
                }
            }
            // C5: lo que crece por fuera (lote 07), por delante de los marcos para que asomen las flores.
            val medidor = androidx.compose.ui.text.rememberTextMeasurer()
            if (escena.etapa > 1 && cerrada > 0f) Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = cerrada }) {
                val k = size.width / VW
                scale(if (espejo) -k else k, size.height / VH, Offset(if (espejo) size.width / (1 + k) else 0f, 0f)) {
                    with(FachadaArte) { etapas(escena.etapa, escena.fachada, obra = escena.obra, noche = hora == Hora.NOCHE) }
                }
                // El letrero de la etapa 3 lleva la inicial de la posadera (sin espejo, para que se lea).
                if (escena.etapa >= 3) {
                    val ky = size.height / VH
                    val inicial = escena.posadera.nombre.take(1).uppercase()
                    val estilo = Tipo.textoFuerte.copy(color = Linea, fontSize = (13f * ky).toSp())
                    val t = medidor.measure(inicial, estilo)
                    val cx = if (espejo) size.width - 208f * k else 208f * k
                    drawText(t, topLeft = Offset(cx - t.size.width / 2f, 312f * ky - t.size.height / 2f))
                }
            }
        }
    }
}

/** El rectángulo de un cuarto en unidades de la zapatilla (360 × 470), ya en espejo si hace falta. */
internal fun rectCuarto(id: String, espejo: Boolean): androidx.compose.ui.geometry.Rect? {
    val r = (if (id == "posadera") POSADERA else CUARTOS[id]) ?: return null
    val x = if (espejo) VW - r.x - r.w else r.x
    return androidx.compose.ui.geometry.Rect(x, r.y, x + r.w, r.y + r.h)
}

/** Dónde está el primer ojal (de donde sale el lazo), en unidades de la zapatilla. */
internal fun ojalDelLazo(espejo: Boolean): Offset = Offset(if (espejo) VW - 205f else 205f, 104f)

private fun Modifier.toque(desc: String, onClick: () -> Unit): Modifier = this
    .semantics { contentDescription = desc }
    .clickable(MutableInteractionSource(), indication = null, role = Role.Button, onClick = onClick)

private fun DrawScope.dibujarOtra(lona: Color, sombra: Color, cuartos: Int) {
    // Silueta simplificada, a escala 0,32, sin cuartos: solo el bulto y su luz encendida.
    val o = OTRA
    val k = o.w / 340f
    val p = Path().apply {
        moveTo(o.x + 10 * k, o.y + o.h - 6); lineTo(o.x + 10 * k, o.y + 30); quadraticTo(o.x + 10 * k, o.y + 8, o.x + 40 * k, o.y + 8)
        lineTo(o.x + 180 * k, o.y + 6); quadraticTo(o.x + 200 * k, o.y + 6, o.x + 200 * k, o.y + 30); lineTo(o.x + 204 * k, o.y + 82)
        quadraticTo(o.x + 330 * k, o.y + 96, o.x + 336 * k, o.y + 128); lineTo(o.x + 336 * k, o.y + o.h - 6); close()
    }
    drawPath(p, lona)
    drawPath(p, Linea, style = Stroke(2.25f))
    drawRoundRect(Papel, Offset(o.x + 8, o.y + o.h - 10), Size(o.w - 8, 10f), CornerRadius(4f))
    drawRoundRect(Linea, Offset(o.x + 8, o.y + o.h - 10), Size(o.w - 8, 10f), CornerRadius(4f), style = Stroke(2f))
    // Sus cuartos abiertos, encendidos, de abajo arriba (como en la grande).
    for (i in 0 until cuartos.coerceIn(0, 6)) {
        val pos = Offset(o.x + 16 + (i % 2) * 26, o.y + 34 + (2 - i / 2) * 30)
        drawRoundRect(Moneda.copy(alpha = .75f), pos, Size(18f, 16f), CornerRadius(3f))
        drawRoundRect(Linea.copy(alpha = .6f), pos, Size(18f, 16f), CornerRadius(3f), style = Stroke(1.2f))
    }
}

internal fun colorPapel(estilo: String?): Color = when (estilo) {
    "bosque" -> Color(0xFFDCEBCB)
    "huerta" -> Color(0xFFFFF0B8)
    "dulce" -> Color(0xFFFBDDE3)
    else -> Papel
}

@Composable
private fun Cuarto(
    titulo: String?, modifier: Modifier, papel: Color, abierto: Boolean, muebles: List<MuebleUi>, huecos: Int,
    kmParaAbrir: Double? = null, s: Float = 1f, papelId: String? = null, suelo: String? = null, vista: String? = null,
    onClick: () -> Unit,
    /** Con el cuarto del motor: el mismo dibujo que de cerca (C1). Sin él, el dibujo antiguo. */
    dibujo: (@Composable () -> Unit)? = null,
    contenido: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    // Al abrirse, el cuarto pasa de boceto a color de abajo arriba (ESTILO.md §6).
    val revelado = remember { androidx.compose.animation.core.Animatable(if (abierto) 1f else 0f) }
    androidx.compose.runtime.LaunchedEffect(abierto) {
        if (!abierto) revelado.snapTo(0f)
        else if (revelado.value < 1f) {
            kotlinx.coroutines.delay(3000) // después de la tarjeta de «¡Otra habitación!»
            revelado.animateTo(1f, tween(1500, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
    }
    val r = revelado.value
    Box(modifier.clipToBounds().toque(titulo ?: if (abierto) "Habitación" else "Habitación cerrada", onClick)) {
        if (abierto && dibujo != null) {
            // Al abrirse se revela de abajo arriba sobre el boceto.
            if (r < 1f) Canvas(Modifier.fillMaxSize()) { boceto(1f - r * .6f) }
            Box(Modifier.fillMaxSize().graphicsLayer { clip = true; shape = RevelarDesdeAbajo(r) }) { dibujo() }
            Canvas(Modifier.fillMaxSize()) { drawRect(Linea, style = Stroke(2.dp.toPx())) }
        } else Canvas(Modifier.fillMaxSize()) {
            if (!abierto || r < 1f) boceto(if (abierto) 1f - r * .6f else 1f)
            if (abierto) {
                clipRect(top = size.height * (1f - r)) {
                    val w = size.width; val h = size.height; val g = 1.1.dp.toPx()
                    drawRect(papel)
                    motivoPapel(papelId, androidx.compose.ui.geometry.Rect(0f, 0f, w, h * .8f), w * .3f, g)
                    if (suelo != null || papelId != null || vista != null) {
                        // cuarto v2: el suelo de verdad, en perspectiva, y la ventana si tiene vista
                        dibujarPiso(suelo, w * .06f to w * .94f, 0f to w, h * .8f, h, g)
                        if (vista != null) dibujarVentana(vista, androidx.compose.ui.geometry.Rect(w * .7f, h * .1f, w * .94f, h * .36f), g)
                    } else {
                        drawRect(Miel, Offset(0f, h * .84f), Size(w, h * .16f))
                        drawLine(MielSombra, Offset(0f, h * .84f), Offset(w, h * .84f), 2f)
                    }
                }
                if (r < 1f) {
                    val y = size.height * (1f - r)
                    drawLine(Linea.copy(alpha = .35f), Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx())
                }
            }
            drawRect(Linea, style = Stroke(2.dp.toPx()))
        }
        if (abierto && dibujo == null) {
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = r }) {
                // Lo que tiene puesto, en fila sobre el suelo (con 6 huecos ya no caben fichas vacías).
                Row(Modifier.align(Alignment.BottomEnd).padding(end = (2 * s).dp, bottom = (9 * s).dp)) {
                    for (m in muebles.take(3)) FichaMueble(m, (14 * s).dp)
                }
                contenido()
            }
        } else if (!abierto) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Candado()
                if (kmParaAbrir != null) Text(
                    if (kmParaAbrir <= 0.0) "1.ª carrera" else String.format(java.util.Locale("es", "ES"), "%.1f km", kmParaAbrir),
                    style = Tipo.etiqueta.copy(color = TextoSuave, fontSize = 11.sp), textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Boceto a grafito con rayado a −32° (ESTILO.md §6). */
private fun DrawScope.boceto(alfa: Float) {
    drawRect(Papel)
    clipRect {
        val paso = 5.dp.toPx()
        var x = -size.height
        while (x < size.width) {
            drawLine(Grafito.copy(alpha = .25f * alfa), Offset(x, size.height), Offset(x + size.height * 1.6f, 0f), 1f)
            x += paso
        }
    }
    drawLine(Grafito.copy(alpha = alfa), Offset(0f, size.height * .84f), Offset(size.width, size.height * .84f), 1.5f)
}

@Composable
private fun Candado() {
    Canvas(Modifier.size(18.dp, 20.dp)) {
        val w = size.width; val h = size.height
        drawArc(Grafito, 180f, 180f, false, Offset(w * .2f, h * .05f), Size(w * .6f, h * .7f), style = Stroke(2.dp.toPx()))
        drawRoundRect(Papel, Offset(0f, h * .42f), Size(w, h * .58f), CornerRadius(4.dp.toPx()))
        drawRoundRect(Grafito, Offset(0f, h * .42f), Size(w, h * .58f), CornerRadius(4.dp.toPx()), style = Stroke(1.75.dp.toPx()))
    }
}

/** Icono provisional de mueble por categoría (hasta que lleguen las piezas dibujadas). */
@Composable
fun FichaMueble(m: MuebleUi?, tam: Dp) {
    Canvas(Modifier.padding(1.dp).size(tam)) {
        val r = size.minDimension
        if (m == null) {
            drawRoundRect(Grafito.copy(alpha = .5f), style = Stroke(1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(3f, 3f))), cornerRadius = CornerRadius(4f))
            return@Canvas
        }
        if (!dibujoMueble(m.id, r)) iconoCategoria(m.categoria, r)
    }
}

fun DrawScope.iconoCategoria(categoria: String, r: Float, tinta: Color = Linea) {
    // Los iconos de gusto del lote 10 (luz, textil, plantas, lectura y golosinas).
    if (tinta == Linea && posadas.app.ui.arte.ICONOS.containsKey("gusto-$categoria") && icono("gusto-$categoria", r)) return
    val st = Stroke(maxOf(1.2f, r * .08f), cap = StrokeCap.Round)
    when (categoria) {
        "luz" -> { drawCircle(Moneda, r * .3f, Offset(r * .5f, r * .38f)); drawCircle(tinta, r * .3f, Offset(r * .5f, r * .38f), style = st); drawLine(tinta, Offset(r * .5f, r * .68f), Offset(r * .5f, r * .92f), st.width) }
        "textil" -> { drawRoundRect(Corazon.copy(alpha = .6f), Offset(r * .12f, r * .3f), Size(r * .76f, r * .46f), CornerRadius(r * .15f)); drawRoundRect(tinta, Offset(r * .12f, r * .3f), Size(r * .76f, r * .46f), CornerRadius(r * .15f), style = st) }
        "plantas" -> { drawCircle(Color(0xFFA9D08A), r * .26f, Offset(r * .5f, r * .36f)); drawCircle(tinta, r * .26f, Offset(r * .5f, r * .36f), style = st); drawRect(MielSombra, Offset(r * .32f, r * .6f), Size(r * .36f, r * .3f)); drawRect(tinta, Offset(r * .32f, r * .6f), Size(r * .36f, r * .3f), style = st) }
        "lectura" -> { drawRect(Color(0xFF8FB8DE), Offset(r * .18f, r * .3f), Size(r * .64f, r * .2f)); drawRect(Corazon.copy(alpha = .7f), Offset(r * .24f, r * .52f), Size(r * .56f, r * .2f)); drawRect(tinta, Offset(r * .18f, r * .3f), Size(r * .64f, r * .42f), style = st) }
        "golosinas" -> { drawRoundRect(Papel, Offset(r * .24f, r * .22f), Size(r * .52f, r * .66f), CornerRadius(r * .12f)); drawCircle(MielSombra, r * .09f, Offset(r * .42f, r * .55f)); drawCircle(Corazon, r * .09f, Offset(r * .6f, r * .68f)); drawRoundRect(tinta, Offset(r * .24f, r * .22f), Size(r * .52f, r * .66f), CornerRadius(r * .12f), style = st) }
        else -> { drawRoundRect(Bandeja, Offset(r * .15f, r * .15f), Size(r * .7f, r * .7f), CornerRadius(r * .15f)); drawRoundRect(tinta, Offset(r * .15f, r * .15f), Size(r * .7f, r * .7f), CornerRadius(r * .15f), style = st) }
    }
}

/** Bocadillo de pensamiento: nube con el icono de lo que quiere. Flota 3 dp. */
@Composable
fun Bocadillo(d: DeseoUi, modifier: Modifier = Modifier, tam: Dp = 26.dp) {
    val t = rememberInfiniteTransition(label = "flota")
    val dy by t.animateFloat(0f, -3f, infiniteRepeatable(tween(2600, easing = EaseInOutSine), RepeatMode.Reverse), label = "dy")
    Canvas(modifier.size(tam, tam * 1.15f).graphicsLayer { translationY = dy * density }.semantics { contentDescription = "Quiere " + d.texto }) {
        val w = size.width
        val nube = Path().apply {
            moveTo(w * .2f, w * .78f)
            cubicTo(w * .02f, w * .78f, w * .0f, w * .5f, w * .16f, w * .42f)
            cubicTo(w * .12f, w * .14f, w * .44f, w * .02f, w * .56f, w * .18f)
            cubicTo(w * .74f, w * .04f, w * 1.0f, w * .2f, w * .9f, w * .46f)
            cubicTo(w * 1.02f, w * .64f, w * .9f, w * .8f, w * .76f, w * .78f)
            close()
        }
        drawPath(nube, Papel)
        drawPath(nube, Linea, style = Stroke(1.75.dp.toPx()))
        drawCircle(Papel, w * .07f, Offset(w * .22f, w * .92f)); drawCircle(Linea, w * .07f, Offset(w * .22f, w * .92f), style = Stroke(1.5.dp.toPx()))
        drawCircle(Papel, w * .045f, Offset(w * .1f, w * 1.06f)); drawCircle(Linea, w * .045f, Offset(w * .1f, w * 1.06f), style = Stroke(1.25.dp.toPx()))
        val k = w * .5f
        translateIcono(w * .25f, w * .18f) {
            if (d.itemId == null || !dibujoMueble(d.itemId, k)) iconoCategoria(d.categoria ?: "", k)
        }
    }
}

private fun DrawScope.translateIcono(x: Float, y: Float, bloque: DrawScope.() -> Unit) {
    drawContext.transform.translate(x, y)
    bloque()
    drawContext.transform.translate(-x, -y)
}

@Composable
private fun Recibidor(r: RecibidorUi, modifier: Modifier, s: Float, onBanco: (String) -> Unit, onDePaso: (String) -> Unit, onTarro: () -> Unit) {
    val fondo = BOTA["recibidor-fondo"]
    Box(modifier) {
        if (fondo != null) Canvas(Modifier.fillMaxSize()) {
            // El arte del lote 07 está en coordenadas de la bota: el recibidor va de (212, 300) a (340, 410).
            scale(size.width / RECIBIDOR.w, size.height / RECIBIDOR.h, Offset.Zero) {
                translate(-RECIBIDOR.x, -RECIBIDOR.y) {
                    pintar(fondo, 2.2f)
                    val tarro = when { r.tarroLleno < .2f -> "vacio"; r.tarroLleno < .7f -> "medio"; else -> "lleno" }
                    // C4: cada mejora cambia su pieza (mostrador-2, banco largo, butaca doble y los tarros 2 y 3).
                    val m = r.mejoras
                    val piezas = listOf(
                        if ("mostrador" in m) "mostrador-2" else "mostrador",
                        if ("banco_largo" in m) "banco-largo" else "banco",
                        if ("butaca" in m) "butaca-2" else "butaca",
                        "tarro-${r.tarroNivel}-$tarro",
                    )
                    for (id in piezas) BOTA[id]?.let { pintar(it, 2.2f) }
                }
            }
        } else Canvas(Modifier.fillMaxSize()) {
            drawRect(Papel)
            drawRect(Miel, Offset(0f, size.height * .86f), Size(size.width, size.height * .14f))
            // Banco (izquierda) y mostrador (derecha).
            drawRoundRect(MielSombra, Offset(size.width * .04f, size.height * .66f), Size(size.width * .5f, size.height * .08f), CornerRadius(4f))
            drawRoundRect(Linea, Offset(size.width * .04f, size.height * .66f), Size(size.width * .5f, size.height * .08f), CornerRadius(4f), style = Stroke(1.75.dp.toPx()))
            drawRoundRect(Miel, Offset(size.width * .64f, size.height * .5f), Size(size.width * .34f, size.height * .36f), CornerRadius(5f))
            drawRoundRect(Linea, Offset(size.width * .64f, size.height * .5f), Size(size.width * .34f, size.height * .36f), CornerRadius(5f), style = Stroke(2.dp.toPx()))
            drawRect(Linea, style = Stroke(2.dp.toPx()))
        }
        // Quien espera en el banco (como mucho se ven dos).
        Row(Modifier.align(Alignment.BottomStart).padding(start = (2 * s).dp, bottom = ((if (fondo != null) 12 else 16) * s).dp)) {
            val sentados = r.banco + r.espera
            val visibles = if (sentados.size > 3) 2 else 3
            val tam = if (sentados.size >= 3) 34 else 40
            sentados.take(visibles).forEach { h ->
                val espera = h in r.espera
                Box(Modifier.toque(if (espera) "${h.nombre} espera sitio" else "${h.nombre} espera cuarto") { if (espera) onDePaso(h.id) else onBanco(h.id) }) { Chibi(h.especie, h.pelaje, h.cara, h.semilla, aspecto = h.aspecto, alto = (tam * s).dp, pose = "sentado") }
            }
            if (sentados.size > visibles) {
                val resto = sentados.drop(visibles)
                Text(
                    "+${resto.size}",
                    Modifier.align(Alignment.CenterVertically).toque("${if (resto.size == 1) "Espera una visita más" else "Esperan ${resto.size} visitas más"}") { resto.first().let { if (it in r.espera) onDePaso(it.id) else onBanco(it.id) } }
                        .background(Papel, androidx.compose.foundation.shape.CircleShape)
                        .border(1.5.dp, Linea, androidx.compose.foundation.shape.CircleShape)
                        .padding(horizontal = (6 * s).dp, vertical = (2 * s).dp),
                    style = Tipo.etiqueta.copy(color = Linea, fontSize = (11 * s).sp),
                )
            }
        }
        // El de paso, en la butaca (encima del banco si no hay nadie esperando).
        r.dePaso?.let { h ->
            if (fondo != null) {
                // En la butaca del lote 07 (x 291-321 de la bota), con el deseo encima.
                // Con la butaca doble (x 291-338), el primero se corre a la izquierda y el segundo ocupa la otra plaza.
                val dos = r.dePasoDos
                val fin = if ("butaca" in r.mejoras) 22 else 14
                Box(Modifier.align(Alignment.BottomEnd).padding(end = (fin * s).dp, bottom = (6 * s).dp).toque("${h.nombre}, de paso") { onDePaso(h.id) }) {
                    // Lote 36: sentados en la butaca, la cadera sobre el cojín y la cara en su sitio.
                    Chibi(h.especie, h.pelaje, h.cara, h.semilla, aspecto = h.aspecto, alto = (36 * s).dp, pose = "sentado")
                }
                h.deseo?.let { Bocadillo(it, Modifier.align(Alignment.BottomEnd).padding(end = ((fin - 10) * s).dp, bottom = (42 * s).dp), (22 * s).dp) }
                if (dos != null) {
                    Box(Modifier.align(Alignment.BottomEnd).padding(end = (2 * s).dp, bottom = (6 * s).dp).toque("${dos.nombre}, de paso") { onDePaso(dos.id) }) {
                        Chibi(dos.especie, dos.pelaje, dos.cara, dos.semilla, aspecto = dos.aspecto, alto = (32 * s).dp, pose = "sentado")
                    }
                    if (h.deseo == null) dos.deseo?.let { Bocadillo(it, Modifier.align(Alignment.BottomEnd).padding(end = (0 * s).dp, bottom = (38 * s).dp), (22 * s).dp) }
                }
            } else {
            Box(Modifier.align(Alignment.TopStart).padding(start = (24 * s).dp, top = (4 * s).dp).toque("${h.nombre}, de paso") { onDePaso(h.id) }) {
                Chibi(h.especie, h.pelaje, h.cara, h.semilla, aspecto = h.aspecto, alto = (36 * s).dp)
            }
            h.deseo?.let { Bocadillo(it, Modifier.align(Alignment.TopStart).padding(start = (58 * s).dp), (22 * s).dp) }
            }
        }
        // El tarro, sobre el mostrador.
        if (fondo != null) {
            // El tarro del arte, sobre el mostrador (x 216-246, y 313-343 de la bota): aquí solo se toca.
            Box(Modifier.align(Alignment.TopStart).padding(start = (3 * s).dp, top = (12 * s).dp).size((34 * s).dp, (32 * s).dp).toque("Tarro: ${r.tarroMonedas} monedas", onTarro))
        } else
        Box(Modifier.align(Alignment.TopEnd).padding(end = (10 * s).dp, top = (14 * s).dp).size((28 * s).dp, (38 * s).dp).toque("Tarro: ${r.tarroMonedas} monedas", onTarro)) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width; val h = size.height
                val nivel = r.tarroLleno.coerceIn(0f, 1f)
                drawRoundRect(Papel, Offset(0f, h * .12f), Size(w, h * .88f), CornerRadius(w * .25f))
                if (nivel > 0f) drawRoundRect(Moneda, Offset(w * .08f, h * (1f - .82f * nivel)), Size(w * .84f, h * .82f * nivel - h * .04f), CornerRadius(w * .2f))
                if (nivel > 0f) drawCircle(MonedaCanto, w * .12f, Offset(w * .5f, h * (1f - .82f * nivel) + w * .2f))
                drawRoundRect(Linea, Offset(0f, h * .12f), Size(w, h * .88f), CornerRadius(w * .25f), style = Stroke(2.dp.toPx()))
                drawRoundRect(Corazon, Offset(w * .1f, 0f), Size(w * .8f, h * .16f), CornerRadius(3f))
                drawRoundRect(Linea, Offset(w * .1f, 0f), Size(w * .8f, h * .16f), CornerRadius(3f), style = Stroke(1.75.dp.toPx()))
            }
        }
    }
}

/** Recorta lo que queda por debajo de la fracción [r] revelada (el cuarto se pinta de abajo arriba). */
private class RevelarDesdeAbajo(private val r: Float) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(size: Size, layoutDirection: androidx.compose.ui.unit.LayoutDirection, density: androidx.compose.ui.unit.Density) =
        androidx.compose.ui.graphics.Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, size.height * (1f - r), size.width, size.height))
}

/** ARGB de un color, como lo guarda el arte generado. */
internal fun Color.argb(): Long = toArgb().toLong() and 0xFFFFFFFFL

/**
 * Lo que se pinta encima de la bota, en orden: puntera, parches, cordones y veleta. Los cordones son los
 * comprados; si no hay, los del color de la dueña (una zapatilla sin cordones parece rota).
 */
internal fun piezasDeFuera(exterior: List<String>, esMei: Boolean): List<String> = buildList {
    if ("puntera_cereza" in exterior) add("puntera-cereza")
    if ("parche_limon" in exterior) add("parche-limon")
    if ("parche_estrella" in exterior) add("parche-estrella")
    add(when {
        "cordon_lavanda" in exterior -> "cordones-lavanda"
        "cordon_menta" in exterior -> "cordones-menta"
        esMei -> "cordones-menta"
        else -> "cordones-lavanda"
    })
    if ("veleta" in exterior) add("veleta")
}

