package posadas.app.ui.posada

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.camaBase
import posadas.app.ui.arte.colorPared
import posadas.app.ui.arte.dibujarPiso
import posadas.app.ui.arte.dibujarVentana
import posadas.app.ui.arte.dibujoMueble
import posadas.app.ui.arte.motivoPapel
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.ChipCara
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.FilaOpcion
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.IconoMueble
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.Panel
import posadas.app.ui.comp.textoCara
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Grafito
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiSombra
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Texto
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.Accion
import posadas.juego.Cambio
import posadas.juego.Contenido
import posadas.juego.EstadoPosada
import posadas.juego.GameConfig
import posadas.juego.Habitacion
import posadas.juego.Mueble
import posadas.juego.Sitio
import posadas.juego.caraSi
import posadas.juego.catalogoMuebles
import posadas.juego.cuartoSi
import posadas.juego.encantoDe
import posadas.juego.motivoRechazo
import posadas.juego.obra
import posadas.juego.opcionesDeseo
import posadas.juego.progresoDeseo
import posadas.juego.sitioDeMueble

/*
 * GDD pantalla 11 / REVISION-1 §4.2, «el cuarto ampliado»: un diorama pequeño. Pared al fondo con su
 * papel, suelo en perspectiva suave, la ventana con su vista, la lámpara del techo, la cama a un lado y
 * los huecos con tiza. Se toca un sitio y abajo salen solo las piezas que caben ahí, con la cara que
 * pondría el huésped y el encanto que tendría el cuarto. Sin arrastrar.
 */

private val NOMBRE_SITIO = mapOf(
    Sitio.PAPEL to "el papel", Sitio.PISO to "el suelo", Sitio.VISTA to "la ventana",
    Sitio.TECHO to "el techo", Sitio.PARED to "la pared", Sitio.VENTANA to "el alféizar",
    Sitio.MESA to "la mesilla", Sitio.CAMA to "la cama", Sitio.SUELO to "el rincón",
)
private val TIZA_SITIO = mapOf(
    Sitio.TECHO to "techo", Sitio.PARED to "pared", Sitio.VENTANA to "alféizar",
    Sitio.MESA to "mesilla", Sitio.CAMA to "cama", Sitio.SUELO to "rincón",
)

private fun nombre(id: String) = Contenido.MUEBLE[base(id)]?.nombre ?: id

private fun capaDe(h: Habitacion, s: Sitio): String? = when (s) {
    Sitio.PAPEL -> h.papel; Sitio.PISO -> h.suelo; Sitio.VISTA -> h.vista; else -> null
}

// ---------------------------------------------------------------- pantalla

@Composable
fun PantallaDecorar(e: EstadoPosada, id: String, onVolver: () -> Unit, hacer: (Accion) -> Unit, origen: Rect? = null, nombreOtra: String = "La otra") {
    val hab = e.habitacion(id) ?: run { onVolver(); return }
    // El zoom (C1): el cuarto sale de su sitio en la bota ([origen], en coordenadas de ventana) y crece
    // hasta el primer plano; al volver, encoge hasta allí. Es el mismo dibujo, así que no cambia nada.
    val t = remember { androidx.compose.animation.core.Animatable(if (origen == null) 1f else 0f) }
    var destino by remember { mutableStateOf<Rect?>(null) }
    val alcance = androidx.compose.runtime.rememberCoroutineScope()
    var saliendo by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(destino != null) {
        if (destino != null && t.value < 1f) t.animateTo(1f, androidx.compose.animation.core.tween(440, easing = androidx.compose.animation.core.FastOutSlowInEasing))
    }
    val volver: () -> Unit = {
        if (!saliendo) {
            saliendo = true
            alcance.launch {
                if (origen != null && destino != null) t.animateTo(0f, androidx.compose.animation.core.tween(340, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                onVolver()
            }
        }
    }
    androidx.activity.compose.BackHandler { volver() }
    val hora = remember { horaAhora() }
    val config = remember { GameConfig() }
    var tocado by rememberSaveable(id) { mutableStateOf<String?>(null) }
    var prueba by rememberSaveable(id) { mutableStateOf<String?>(null) }
    val huesped = hab.huesped?.let { e.huesped(it) }
    val hu = huesped?.let { Mapeo.huesped(e, it, true) }
    val fem = posadas.app.ui.Avisos.femenina(huesped?.nombre)

    val sitio = tocado?.let(::sitioCod)
    // El hueco del motor: el índice del mueble que hay en ese hueco, o null (uno libre del sitio, o una capa).
    val huecoMotor: Int? = tocado?.let { c -> if (sitioCod(c).esCapa) null else delSitio(hab, sitioCod(c)).getOrNull(numCod(c)) }
    val tras = prueba?.let { cuartoSi(e, id, it, huecoMotor) }
    val visto = tras?.first ?: hab
    val encantoAhora = encantoDe(hab, config)
    val encantoPrueba = tras?.let { encantoDe(it.first, config) }

    val caraAhora = huesped?.let { runCatching { caraSi(e, it.id, id) }.getOrNull() }?.let(Mapeo::cara)
    // Lo que pidió cumple su deseo al ponerlo, y eso caraSi no lo cuenta: la cara sale de opcionesDeseo.
    val deseos: Map<String, Cara> = huesped?.let { g ->
        runCatching { opcionesDeseo(e, g.id) }.getOrDefault(emptyList()).associate { it.mueble.id to Mapeo.cara(it.cara) }
    } ?: emptyMap()
    val caraPrueba = if (huesped != null && prueba != null) {
        deseos[prueba] ?: runCatching { caraSi(e, huesped.id, id, Cambio.Poner(prueba!!, huecoMotor)) }.getOrNull()?.let(Mapeo::cara)
    } else null

    val tv = t.value
    Box(Modifier.fillMaxSize()) {
    // El velo: el cielo de la app tapa la bota mientras el cuarto crece.
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = t.value }.background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(posadas.app.ui.tema.CieloAlto, posadas.app.ui.tema.CieloBajo))))
    // El cuarto se queda arriba, fijo: lo que se prueba abajo se ve en él sin subir.
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.graphicsLayer { alpha = ((t.value - .5f) * 2f).coerceIn(0f, 1f) }, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Habitación ${id.removePrefix("h")}", style = Tipo.titulo)
                Text(
                    huesped?.let { "Es de ${it.nombre}" + (caraAhora?.let { c -> ", que está ${textoCara(c, fem)}" } ?: "") }
                        ?: "Libre: quien llegue la elegirá por lo que tenga",
                    style = Tipo.etiqueta,
                )
                // Hallazgo 6 del lote 20: lo que hizo la otra se queda escrito en la puerta.
                hab.deLaOtra?.let {
                    Text("La abrió $nombreOtra con sus kilómetros", style = Tipo.etiqueta.copy(color = posadas.app.ui.tema.TextoSuave))
                }
            }
            BotonHoja("Volver", volver, cara = Papel)
        }

        // ---- El cuarto ----
        Box(
            Modifier.fillMaxWidth().aspectRatio(AW / AH)
                .onGloballyPositioned { destino = it.boundsInWindow() }
                .zIndex(1f)
                .graphicsLayer {
                    val o = origen; val d = destino
                    if (o != null && d != null && d.width > 0f) {
                        val f = t.value
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                        val k = o.width / d.width + (1f - o.width / d.width) * f
                        scaleX = k; scaleY = k
                        translationX = (o.left - d.left) * (1f - f)
                        translationY = (o.top - d.top) * (1f - f)
                    } else if (o != null) alpha = 0f
                },
        ) {
            VistaCuarto(
                hab = visto, actual = hab, config = config, t = tv, hora = hora, tocado = tocado, nuevo = prueba,
                huesped = hu?.let { it.copy(cara = caraPrueba ?: it.cara) },
                onTocar = { c -> tocado = c; prueba = null },
            )
        }

        Column(Modifier.weight(1f).graphicsLayer { alpha = ((t.value - .5f) * 2f).coerceIn(0f, 1f) }.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // ---- Encanto y deseo ----
        Encanto(encantoAhora, encantoPrueba, config.encantoParaEncantado, explicar = tocado == null)
        huesped?.let { g ->
            val d = Mapeo.deseo(g)
            if (d != null && g.deseo != null) {
                val progreso = runCatching { progresoDeseo(e, g.id) }.getOrDefault(emptyList())
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${g.nombre} sueña con ${d.texto}.", style = Tipo.textoFuerte)
                    if (progreso.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        progreso.forEach { (clave, hecho) -> Paso(textoPaso(clave), hecho) }
                    }
                }
            }
        }

        // ---- Qué pasaría ----
        Panel(Modifier.fillMaxWidth()) {
            val s = sitio
            val m = prueba?.let { Contenido.MUEBLE[it] }
            when {
                s == null -> Text("Toca un hueco, la pared, el suelo o la ventana. Después elige una pieza abajo.", style = Tipo.texto)
                m != null -> {
                    val frase = when {
                        huesped == null || caraPrueba == null -> "Así quedaría el cuarto."
                        caraAhora != null && caraPrueba.ordinal > caraAhora.ordinal -> "${huesped.nombre} pasaría a ${textoCara(caraPrueba, fem)}."
                        caraAhora != null && caraPrueba.ordinal < caraAhora.ordinal -> "${huesped.nombre} pasaría a ${textoCara(caraPrueba, fem)}: le gusta más lo que hay."
                        else -> "${huesped.nombre} seguiría ${textoCara(caraPrueba, fem)}."
                    }
                    Text(frase, style = Tipo.textoFuerte)
                    encantoPrueba?.takeIf { it != encantoAhora }?.let {
                        Text("El encanto ${if (it > encantoAhora) "subiría" else "bajaría"} de $encantoAhora a $it.", style = Tipo.texto)
                    }
                    tras?.second?.let { sale -> Etiqueta("${nombre(sale)} iría al almacén.") }
                    val accion = Accion.Colocar(id, m.id, huecoMotor)
                    val motivo = motivoRechazo(e, accion)
                    val delAlmacen = (e.almacen[m.id] ?: 0) > 0
                    val costeObra = obra(e, id, m.id)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BotonHoja(
                            when {
                                delAlmacen && costeObra > 0 -> "Hacer la obra · $costeObra"
                                delAlmacen -> "Ponerlo"
                                costeObra > 0 -> "Comprar y hacer la obra · ${m.precio + costeObra} monedas"
                                else -> "Comprar y poner · ${m.precio}"
                            },
                            { hacer(accion); prueba = null; tocado = null },
                            Modifier.weight(1f), habilitado = motivo == null,
                        )
                        BotonHoja("Otro", { prueba = null }, cara = Papel)
                    }
                    if (motivo != null) Etiqueta(motivo.replaceFirstChar { it.uppercase() })
                }
                else -> {
                    val actual = if (s.esCapa) capaDe(hab, s) else huecoMotor?.let { hab.muebles[it] }
                    val donde = NOMBRE_SITIO[s] ?: "este sitio"
                    Text(
                        when {
                            s == Sitio.PISO && actual != null -> "El suelo es ${nombre(actual).lowercase()}. Cambiarlo es una obra de ${config.costeObraPiso}."
                            s == Sitio.VISTA && actual != null -> "La ventana da ${vistaA(actual)}. Cambiarla es una obra de ${config.costeObraVista}."
                            s == Sitio.PISO -> "El primer suelo no lleva coste de obra."
                            s == Sitio.VISTA -> "La primera vista no lleva coste de obra."
                            actual != null -> "En ${donde} está ${nombre(actual).lowercase()}. Elige abajo otra cosa para cambiarlo, o quítalo."
                            s == Sitio.PAPEL -> "La pared, sin papel. Elige uno abajo."
                            else -> "${donde.replaceFirstChar { it.uppercase() }}, libre. Elige abajo qué poner."
                        },
                        style = Tipo.texto,
                    )
                    if (actual != null && (s == Sitio.PAPEL || !s.esCapa)) {
                        Spacer(Modifier.height(6.dp))
                        BotonHoja("Guardar en el almacén", { hacer(Accion.Quitar(id, if (s == Sitio.PAPEL) null else huecoMotor)); tocado = null }, Modifier.fillMaxWidth(), cara = Papel)
                    }
                }
            }
        }

        // ---- Lo que cabe ahí: almacén y tienda ----
        val s = sitio
        if (s != null) {
            fun vale(m: Mueble) = m.sitio == s
            val primero = compareByDescending<Mueble> { it.id in deseos }
            val almacen = e.almacen.filterValues { it > 0 }.keys.mapNotNull { Contenido.MUEBLE[it] }.filter(::vale).sortedWith(primero)
            // Toda la página desbloqueada, también lo que aún no se puede pagar: así se ve a qué aspirar.
            val tienda = runCatching { catalogoMuebles(e) }.getOrDefault(emptyList())
                .filter { m -> vale(m) && almacen.none { it.id == m.id } && m.id != capaDe(hab, s) }
                .sortedWith(primero.thenBy { it.precio })
            if (almacen.isNotEmpty()) {
                Etiqueta("EN TU ALMACÉN")
                almacen.forEach { m -> Opcion(e, id, huesped?.id, m, huecoMotor, true, prueba == m.id, deseos[m.id], fem) { prueba = m.id } }
            }
            Etiqueta("DE LA TIENDA")
            if (tienda.isEmpty()) Etiqueta("Por ahora has visto todas las opciones. Tu cordón abre más páginas.")
            tienda.forEach { m -> Opcion(e, id, huesped?.id, m, huecoMotor, false, prueba == m.id, deseos[m.id], fem) { prueba = m.id } }
        }
        Spacer(Modifier.height(8.dp))
        }
    }
    }
}

private fun vistaA(id: String) = when (base(id)) {
    "vista_pinar" -> "al pinar"; "vista_huerta" -> "a la huerta"; "vista_pasteleria" -> "a la pastelería"
    "vista_mar" -> "al mar"; "vista_estrellas" -> "a las estrellas"; else -> "afuera"
}

private fun textoPaso(clave: String): String = when {
    clave == "papel" -> "el papel"
    clave == "suelo" -> "el suelo"
    clave.startsWith("muebles:") -> "3 piezas (${clave.removePrefix("muebles:")})"
    else -> Mapeo.GUSTO_CORTO[clave] ?: clave
}

/** Un paso de un deseo de ambiente o de conjunto: tachado a mano si ya está. */
@Composable
private fun Paso(texto: String, hecho: Boolean) {
    val forma = RoundedCornerShape(10.dp)
    Row(
        Modifier.background(if (hecho) Mei else Papel, forma).border(1.5.dp, if (hecho) MeiSombra else Grafito, forma)
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .semantics { contentDescription = texto + if (hecho) ", ya está" else ", falta" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(12.dp)) {
            val w = size.width
            if (hecho) drawPath(
                Path().apply { moveTo(w * .1f, w * .55f); lineTo(w * .4f, w * .85f); lineTo(w * .92f, w * .15f) },
                Linea, style = Stroke(w * .16f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            ) else drawCircle(Grafito, w * .38f, style = Stroke(w * .12f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * .2f, w * .14f))))
        }
        Spacer(Modifier.width(5.dp))
        Text(texto, style = Tipo.etiqueta.copy(color = Texto))
    }
}

/** El encanto del cuarto: una cinta que se llena, con la marca a partir de la que se puede quedar encantado. */
@Composable
private fun Encanto(ahora: Int, prueba: Int?, umbral: Int, explicar: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Encanto del cuarto", style = Tipo.textoFuerte, modifier = Modifier.weight(1f))
            Text(if (prueba != null && prueba != ahora) "$ahora → $prueba" else "$ahora", style = Tipo.numero)
        }
        Canvas(Modifier.fillMaxWidth().height(14.dp)) {
            val r = CornerRadius(size.height / 2)
            drawRoundRect(Bandeja, cornerRadius = r)
            val p = prueba ?: ahora
            val alto = maxOf(p, ahora) / 100f
            val bajo = minOf(p, ahora) / 100f
            if (alto > 0) drawRoundRect(if (p > ahora) Miel.copy(alpha = .5f) else Miel, size = Size(size.width * alto, size.height), cornerRadius = r)
            if (bajo > 0) drawRoundRect(Miel, size = Size(size.width * bajo, size.height), cornerRadius = r)
            val x = size.width * umbral / 100f
            drawLine(Linea, Offset(x, -2f), Offset(x, size.height + 2f), 2.dp.toPx(), StrokeCap.Round)
            drawRoundRect(Linea, cornerRadius = r, style = Stroke(2.dp.toPx()))
        }
        if (explicar) Etiqueta("Desde $umbral, lo que le haga ilusión puede dejarle encantado. Suben el encanto las capas, la lámpara, la cama, los huecos llenos y que todo sea de un estilo.")
    }
}

@Composable
private fun Opcion(e: EstadoPosada, hab: String, huesped: String?, m: Mueble, hueco: Int?, delAlmacen: Boolean, elegida: Boolean, deseo: Cara?, fem: Boolean, onClick: () -> Unit) {
    val cara = deseo ?: huesped?.let { runCatching { caraSi(e, it, hab, Cambio.Poner(m.id, hueco)) }.getOrNull() }?.let(Mapeo::cara)
    val costeObra = obra(e, hab, m.id)
    val alcanza = delAlmacen || (m.precio + costeObra) * 100L <= e.monedasC
    val sub = listOfNotNull(
        if (deseo != null) "le haría ilusión" else null,
        m.estilo?.clave?.let { Mapeo.ESTILO_DE[it] ?: it }, m.gusto?.let { Mapeo.NOMBRE_GUSTO[it.clave] ?: it.clave },
        if (costeObra > 0) "obra $costeObra" else null,
        if (!alcanza) "Falta por cubrir · ${m.precio + costeObra - e.monedasC / 100} monedas" else null,
    ).joinToString(" · ").ifEmpty { null }
    Box(if (elegida) Modifier.border(3.dp, Linea, Formas.botonB) else Modifier) {
        FilaOpcion(
            m.nombre, sub, onClick = onClick, atenuada = !alcanza,
            icono = { IconoMueble(m.id, m.gusto?.clave, 38.dp) },
            derecha = {
                Column(horizontalAlignment = Alignment.End) {
                    if (delAlmacen) Etiqueta("almacén")
                    else Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(16.dp); Spacer(Modifier.width(4.dp)); Text("${m.precio}", style = Tipo.numero) }
                    cara?.let { ChipCara(it, "→ ", fem) }
                }
            },
        )
    }
}

// ---------------------------------------------------------------- el diorama

/**
 * El cuarto dibujado, de lejos ([t] = 0, en la bota) a de cerca ([t] = 1, para decorar). Con
 * [onTocar], las zonas se pueden tocar (solo de cerca). El mismo dibujo en los dos sitios.
 */
@Composable
internal fun VistaCuarto(
    hab: Habitacion, config: GameConfig, t: Float, hora: Hora, huesped: HuespedUi?,
    modifier: Modifier = Modifier, actual: Habitacion = hab, tocado: String? = null, nuevo: String? = null,
    onTocar: ((String) -> Unit)? = null, onHuesped: (() -> Unit)? = null,
) {
    BoxWithConstraints(
        modifier.fillMaxWidth().aspectRatio(AW / AH).clip(RoundedCornerShape((14f * t).dp)),
    ) {
        val k = maxWidth.value / AW
        fun Rect.mod() = Modifier.offset((left * k).dp, (top * k).dp).size((width * k).dp, (height * k).dp)
        val huecos = remember(hab, config) { huecosVisibles(hab, config) }
        val g = G_LEJOS + (G - G_LEJOS) * t

        Canvas(Modifier.fillMaxSize()) {
            val px = size.width / AW
            withTransform({ scale(px, px, Offset.Zero) }) {
                dibujarCuartoEntero(hab, huecos, g, t, hora, tocado, nuevo, actual)
            }
        }

        if (onTocar != null && t >= 1f) {
            // Las zonas tocables, de atrás adelante: la pared, el suelo, la ventana y cada hueco.
            Zona(Modifier.fillMaxSize(), "La pared: ${hab.papel?.let(::nombre) ?: "sin papel"}", tocado == cod(Sitio.PAPEL)) { onTocar(cod(Sitio.PAPEL)) }
            Zona(Rect(0f, FONDO_Y, AW, AH).mod(), "El suelo: ${hab.suelo?.let(::nombre) ?: "desnudo"}", tocado == cod(Sitio.PISO)) { onTocar(cod(Sitio.PISO)) }
            Zona(VENTANA.mod(), "La ventana: ${hab.vista?.let(::nombre) ?: "sin vista"}", tocado == cod(Sitio.VISTA)) { onTocar(cod(Sitio.VISTA)) }
        }
        if (t > 0f) for ((s, i, m) in huecos) {
            val r = HUECOS.getValue(s)[i]
            val vacio = m == null
            val tiza = Tipo.etiqueta.copy(fontSize = (8.5f * k).sp, lineHeight = (9f * k).sp, color = TextoSuave.copy(alpha = t))
            // El del alféizar se rotula debajo del alféizar, que encima está el cristal.
            if (vacio && s == Sitio.VENTANA) Box(Rect(r.left - 20f, VENTANA.bottom + 4f, r.right + 20f, VENTANA.bottom + 18f).mod(), contentAlignment = Alignment.Center) {
                Text(TIZA_SITIO[s] ?: "", style = tiza, maxLines = 1)
            }
            Box(r.mod()) {
                if (onTocar != null && t >= 1f) Zona(Modifier.fillMaxSize(), "${NOMBRE_SITIO[s]}: ${m?.let(::nombre) ?: "libre"}", tocado == cod(s, i)) { onTocar(cod(s, i)) }
                if (vacio && s != Sitio.VENTANA) Text(
                    TIZA_SITIO[s] ?: "", Modifier.align(if (s == Sitio.CAMA) Alignment.TopCenter else Alignment.BottomCenter).padding(vertical = (2 * k).dp),
                    style = tiza, textAlign = TextAlign.Center, maxLines = 1,
                )
            }
        }
        if (huesped != null) {
            // De lejos, más grande (es lo que hay que reconocer); de cerca, a su tamaño.
            fun l(a: Float, b: Float) = a + (b - a) * t
            val r = Rect(l(HUESPED_LEJOS.left, HUESPED.left), l(HUESPED_LEJOS.top, HUESPED.top), l(HUESPED_LEJOS.right, HUESPED.right), l(HUESPED_LEJOS.bottom, HUESPED.bottom))
            Box(
                r.mod().then(if (onHuesped != null) Modifier.clickable(remember { MutableInteractionSource() }, null, role = Role.Button, onClickLabel = huesped.nombre) { onHuesped() } else Modifier),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Chibi(huesped.especie, huesped.pelaje, huesped.cara, huesped.semilla, aspecto = huesped.aspecto, alto = (r.height * k * .94f).dp)
            }
            if (t < 1f) huesped.deseo?.let { d ->
                Box(BOCADILLO_LEJOS.mod().graphicsLayer { alpha = 1f - t }) { Bocadillo(d, Modifier.fillMaxSize(), (BOCADILLO_LEJOS.width * k).dp) }
            }
        }
    }
}

@Composable
private fun Zona(modifier: Modifier, descripcion: String, sel: Boolean, onClick: () -> Unit) {
    Box(
        modifier
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .semantics { selected = sel; contentDescription = descripcion },
    )
}

