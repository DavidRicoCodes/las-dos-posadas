package posadas.app.ui.posada

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.datos.Otra
import posadas.app.datos.Partida
import posadas.app.datos.Repositorio
import posadas.app.ui.arte.Dibujo
import posadas.app.ui.arte.JARDIN
import posadas.app.ui.arte.MUNDO
import posadas.app.ui.arte.pintar
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.FilaOpcion
import posadas.app.ui.comp.Hoja
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.TituloHoja
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Tipo
import posadas.juego.DisenoJardin
import posadas.juego.EstadoJardin
import posadas.juego.JardinReglas
import posadas.juego.PapelJardin
import posadas.juego.PiezaJardin

/*
 * El jardín del lazo (C3, `diseno-juego/jardin-c3.md`): 12 × 5 casillas entre las dos botas, de las dos,
 * pagado con la hucha común. En el mundo ocupa 300 × 470 unidades; el suelo (lote 11) va de y 316 a 446
 * y cada casilla mide 25 de ancho. Las piezas (lote 06) se dibujan en lienzos de 120 con la casilla de 48.
 */
private const val CELDA = 25f

/** Base (y de apoyo) de cada fila en el mundo: la 0 al fondo, la 4 delante. */
private fun baseFila(f: Int) = 342f + 24.5f * f

/** Lo que cambia el aspecto de las piezas de función. */
data class EstadosJardin(val regado: Boolean, val carta: Boolean, val farolillos: Boolean, val hoy: Int)

fun estadosJardin(p: Partida): EstadosJardin {
    val hoy = Repositorio.diaDeHoy(p)
    val corriHoy = p.posada.carrerasDia.dia == hoy && p.posada.carrerasDia.n > 0
    val corrioHoy = p.otra?.carrerasDia?.let { it.dia == hoy && it.n > 0 } == true
    return EstadosJardin(
        regado = posadas.juego.regado(p.posada, hoy),
        carta = p.pegatinasRecibidas.any { it.dia >= hoy - 1 },
        farolillos = horaAhora() == Hora.NOCHE || (corriHoy && corrioHoy),
        hoy = hoy,
    )
}

/** El dibujo de una pieza puesta, con su estado. */
private fun arteJardin(pz: PiezaJardin, e: EstadosJardin): Dibujo? = JARDIN[
    when (pz.id) {
        "buzon" -> if (e.carta) "buzon-carta" else "buzon-vacio"
        "regadera" -> if (e.regado) "regadera-llena" else "regadera-vacia"
        "farolillos" -> if (e.farolillos) "farolillos-encendidos" else "farolillos-apagados"
        // Los limones maduran y se recogen: tres días verdes, tres maduros.
        "limonero_grande" -> if ((e.hoy - pz.dia).mod(6) >= 3) "limonero_grande-maduro" else "limonero_grande-verde"
        else -> pz.id
    }
]

/** El dibujo de catálogo: el estado más vistoso (la regadera tumbada no se entiende suelta). */
private fun arteCatalogo(id: String): Dibujo? = JARDIN[
    when (id) {
        "buzon" -> "buzon-carta"; "regadera" -> "regadera-llena"; "farolillos" -> "farolillos-encendidos"
        "limonero_grande" -> "limonero_grande-maduro"; else -> id
    }
]

/** Pinta una pieza de lienzo 120 con su centro en [cx] y su base en [base], con [celda] unidades por casilla. */
/** Lote 41 (NOCHE.md): una sustitución por color de origen para la tarde y la noche del jardín. */
private val TARDE_JARDIN = mapOf(0xFFA9D08AL to 0xFFC3C87FL, 0xFF7FB06AL to 0xFF879F64L, 0xFFF6E3C3L to 0xFFFCE0B8L, 0xFFC4874DL to 0xFFB57951L, 0xFFEBB574L to 0xFFEDA562L, 0xFFFFF5E3L to 0xFFFFF0D7L, 0xFFB5E3CCL to 0xFFC3DBACL, 0xFFD4C6F0L to 0xFFE0BADCL, 0xFFEE6F87L to 0xFFEA6873L, 0xFFF4A3A0L to 0xFFF59689L, 0xFFFFB574L to 0xFFFFA467L, 0xFFFCE0B8L to 0xFFFFD49CL, 0xFF414974L to 0xFF504368L, 0xFF6F9FCFL to 0xFF889DC1L, 0xFFCFE4F3L to 0xFFEAD4D4L, 0xFFA65062L to 0xFFA34859L, 0xFFCF815CL to 0xFFCB7352L, 0xFFF6D1A0L to 0xFFF9C38EL)
private val NOCHE_JARDIN = mapOf(0xFFA9D08AL to 0xFF526981L, 0xFF7FB06AL to 0xFF3B4666L, 0xFFF6E3C3L to 0xFF9188ABL, 0xFFC4874DL to 0xFF514763L, 0xFFEBB574L to 0xFF88708AL, 0xFFFFF5E3L to 0xFFB4B9D7L, 0xFFB5E3CCL to 0xFF638999L, 0xFFD4C6F0L to 0xFF8B82AEL, 0xFFEE6F87L to 0xFFB95E83L, 0xFFF4A3A0L to 0xFFA77C9DL, 0xFFFFB574L to 0xFFB07A78L, 0xFFFCE0B8L to 0xFFA396ACL, 0xFF414974L to 0xFF303552L, 0xFF6F9FCFL to 0xFF4B6897L, 0xFFCFE4F3L to 0xFF7899BBL, 0xFFA65062L to 0xFF724565L, 0xFFCF815CL to 0xFF805976L, 0xFFF6D1A0L to 0xFF937B92L)

internal fun tinteJardin(hora: Hora, sin: Set<Long> = emptySet()): (Long) -> Long {
    val m = when (hora) { Hora.MANANA -> return { it }; Hora.TARDE -> TARDE_JARDIN; Hora.NOCHE -> NOCHE_JARDIN }
    return { c -> if (c in sin) c else m[c] ?: c }
}

private fun DrawScope.piezaJardin(d: Dibujo, cx: Float, base: Float, celda: Float, alfa: Float = 1f, tinte: (Long) -> Long = { it }) {
    val s = celda / 48f
    withTransform({ translate(cx - 60f * s, base - 108f * s); scale(s, s, Offset.Zero) }) { pintar(d, 2.4f, alfa, tinte) }
}

private fun DrawScope.piezasEnOrden(j: EstadoJardin, e: EstadosJardin, dibujar: DrawScope.(PiezaJardin, Dibujo) -> Unit) {
    for (pz in j.piezas.sortedWith(compareBy({ it.fila }, { it.col }))) arteJardin(pz, e)?.let { dibujar(pz, it) }
}

/** El jardín en el mundo: el suelo de Astra, el costurero de los ilustres (lote 30) y las piezas, del fondo hacia delante. */
@Composable
fun JardinDelLazo(
    jardin: EstadoJardin, estados: EstadosJardin, mudanzas: Int, onClick: () -> Unit, onCosturero: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val planta = JardinReglas.plantaCosturero(jardin, mudanzas)
    val hora = remember { horaAhora() }
    val tinte = remember(hora) { tinteJardin(hora) }
    // Los farolillos encendidos conservan la luz de sus globos.
    val tinteLuz = remember(hora) { tinteJardin(hora, setOf(0xFFFCE0B8L, 0xFFEBB574L)) }
    val costurero = if (planta == 0) "Un solar con un cartel: ahí irá el costurero de los ilustres" else "El costurero de los ilustres, con $mudanzas ${if (mudanzas == 1) "vecino" else "vecinos"}"
    Box(
        modifier.fillMaxSize()
            .semantics {
                contentDescription = "El jardín del lazo, con ${jardin.piezas.size} piezas. $costurero."
                onClick("Decorar el jardín") { onClick(); true }
                customActions = listOf(CustomAccessibilityAction("Abrir la residencia") { onCosturero(); true })
            }
            .pointerInput(Unit) {
                detectTapGestures { o ->
                    val k = size.width / ANCHO_JARDIN
                    val x = o.x / k; val y = o.y / k
                    // El costurero ocupa el fondo del jardín, por encima de la primera fila de casillas.
                    if (x in 35f..265f && y in 140f..318f) onCosturero() else onClick()
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val k = size.width / ANCHO_JARDIN
            withTransform({ scale(k, k, Offset.Zero) }) {
                JARDIN["suelo"]?.let { pintar(it, 2.2f, tinte = tinte) }
                MUNDO[if (planta == 0) "residencia-solar" else "residencia-$planta"]?.let { pintar(it.d, 2.2f, tinte = tinte) }
                if (planta > 0) for (i in 1..mudanzas.coerceAtMost(20)) MUNDO["costurero-ventana-%02d".format(i)]?.let { pintar(it.d, 2.2f) }
                piezasEnOrden(jardin, estados) { pz, d ->
                    piezaJardin(d, pz.col * CELDA + CELDA * JardinReglas.ancho(pz.id) / 2f, baseFila(pz.fila), CELDA,
                        tinte = if (pz.id == "farolillos" && estados.farolillos) tinteLuz else tinte)
                }
            }
        }
    }
}

/** Icono de catálogo de una pieza del jardín. */
@Composable
fun IconoJardin(id: String, tam: Dp) {
    val d = remember(id) { arteCatalogo(id) }
    Canvas(Modifier.size(tam)) {
        if (d == null) return@Canvas
        val k = size.width / 120f
        withTransform({ scale(k, k, Offset.Zero) }) { pintar(d, 2.4f) }
    }
}

private fun queHace(d: DisenoJardin): String = when (d.id) {
    "buzon" -> "Cuando tu amiga te deja algo, asoma una carta en el buzón."
    "regadera" -> "Llena si has corrido esta semana: el jardín rinde más"
    "farolillos" -> "De noche, y los días que corréis las dos"
    "banco_lazo" -> "Para sentarse a esperar"
    else -> if (d.papel == PapelJardin.PRODUCTIVA) "Cada noche, 1 moneda a cada tarro (1,5 si está regado)" else "+${d.encanto} de encanto"
}

private fun monedasConDecimal(c: Long): String =
    if (c % 100 == 0L) "${c / 100}" else "%.1f".format(java.util.Locale.forLanguageTag("es-ES"), c / 100.0)

/** La hoja del jardín: lo que da, la hucha y la tienda del jardín (REVISION-1 §5.1, lote 15 §3). */
@Composable
fun HojaJardin(p: Partida, cerrar: () -> Unit, onElegir: (String) -> Unit, onMover: () -> Unit) {
    val j = p.jardin
    val hucha = p.huchaC / 100
    val prod = JardinReglas.productivas(j)
    Hoja(cerrar) {
        TituloHoja("El jardín del lazo", "El jardín y la hucha son de las dos. Los cambios se comparten al sincronizar.")
        Row(verticalAlignment = Alignment.CenterVertically) {
            MonedaIcono(22.dp); Spacer(Modifier.width(6.dp))
            Text("$hucha en la hucha", style = Tipo.textoFuerte)
            Spacer(Modifier.weight(1f))
            Text("Encanto ${JardinReglas.encanto(j)}", style = Tipo.textoFuerte)
        }
        val renta = posadas.juego.rentaJardinC(p.posada)
        if (prod > 0) Etiqueta(
            "Esta noche el jardín aporta ${monedasConDecimal(renta)} monedas a tu tarro. Cada posada recibe su parte según el riego. " +
                if (posadas.juego.regado(p.posada)) "Está regado: has corrido esta semana." else "En una semana con salida, tu tarro recibe un 50 % más del jardín.",
        ) else Etiqueta("La hucha se llena con lo que rebosa de los tarros y con el 10 % de cada recogida.")
        BotonHoja("Mover una pieza", onMover, Modifier.fillMaxWidth(), cara = Papel)
        for ((papel, titulo) in listOf(PapelJardin.PRODUCTIVA to "Dan monedas", PapelJardin.FUNCION to "Tienen una función", PapelJardin.ENCANTO to "Decoran")) {
            Text(titulo, style = Tipo.textoFuerte, modifier = Modifier.padding(top = 6.dp))
            JardinReglas.DISENOS.filter { it.papel == papel }.forEach { d ->
                val tiene = d.unica && JardinReglas.yaTiene(j, d.id)
                val llega = p.huchaC >= d.precio * 100L
                FilaOpcion(
                    d.nombre, if (tiene) "Ya lo tenéis" else queHace(d) + if (d.ancho == 2) " · 2 casillas" else "",
                    onClick = { onElegir(d.id) }, habilitada = !tiene, atenuada = !tiene && !llega,
                    icono = { IconoJardin(d.id, 44.dp) },
                    derecha = { Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(16.dp); Spacer(Modifier.width(4.dp)); Text("${d.precio}", style = Tipo.numero) } },
                )
            }
        }
    }
}

/** Qué se está haciendo en la cuadrícula. */
sealed interface EnJardin {
    data class Plantar(val id: String) : EnJardin
    data object Mover : EnJardin
}

/**
 * Colocar en el jardín (lote 15, pantalla 3): media cuadrícula (6 × 5) con casillas de 52 dp,
 * dos botones para cambiar de mitad, y el precio y el saldo antes de plantar.
 */
@Composable
fun PantallaJardin(
    p: Partida, que: EnJardin,
    onPlantar: (String, Int, Int) -> Unit,
    onMover: (Long, Int, Int) -> Unit,
    onVolver: () -> Unit,
) {
    androidx.activity.compose.BackHandler(onBack = onVolver)
    val j = p.jardin
    val estados = remember(p) { estadosJardin(p) }
    var mitad by rememberSaveable { mutableStateOf(0) }
    var col by rememberSaveable { mutableStateOf(-1) }
    var fila by rememberSaveable { mutableStateOf(-1) }
    var moviendo by rememberSaveable { mutableStateOf(-1L) }
    val plantar = (que as? EnJardin.Plantar)?.id
    val d = plantar?.let { JardinReglas.DISENO[it] }
    val pieza = j.piezas.firstOrNull { it.n == moviendo }
    val hayCasilla = col >= 0 && fila >= 0
    val motivo = when {
        !hayCasilla -> null
        d != null -> JardinReglas.motivo(j, p.huchaC, d.id, col, fila)
        pieza != null -> if (JardinReglas.cabe(j, pieza.id, col, fila, ignorar = pieza.n)) null else "${if (JardinReglas.ancho(pieza.id) == 1) "Busca una casilla libre." else "Busca dos casillas libres seguidas."}"
        else -> null
    }
    val probando = when { d != null -> d.id; pieza != null -> pieza.id; else -> null }

    Box(Modifier.fillMaxSize().background(Papel)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Etiqueta("Hucha común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), p.huchaC / 100.0)} monedas")
                    Text(
                        when {
                            d != null -> if (hayCasilla) "¿Aquí está bien?" else "¿Dónde va ${d.articulo}?"
                            pieza == null -> "¿Qué quieres mover?"
                            else -> "¿A dónde la llevas?"
                        },
                        style = Tipo.titulo,
                    )
                }
                BotonHoja("Volver", onVolver, cara = Papel)
            }
            Text(
                "Columnas ${mitad * 6 + 1} a ${mitad * 6 + 6} de 12" + if (hayCasilla) " · columna ${col + 1}, fila ${fila + 1}" else "",
                style = Tipo.etiqueta, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            )
            val lado = 52.dp
            Box(
                Modifier.align(Alignment.CenterHorizontally).size(lado * 6, lado * 5).clipToBounds()
                    .semantics { contentDescription = "Media cuadrícula del jardín: seis columnas y cinco filas. Toca una casilla." }
                    .pointerInput(mitad, moviendo, plantar, j) {
                        detectTapGestures { o ->
                            val c = mitad * 6 + (o.x / size.width * 6).toInt().coerceIn(0, 5)
                            val f = (o.y / size.height * 5).toInt().coerceIn(0, 4)
                            if (que == EnJardin.Mover && moviendo < 0) {
                                JardinReglas.en(j, c, f)?.let { moviendo = it.n; col = -1; fila = -1 }
                            } else { col = c; fila = f }
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val cel = size.width / 6
                    for (fc in 0 until 5) for (cc in 0 until 6) {
                        drawRect(if ((cc + fc) % 2 == 0) Hierba else Hierba.copy(alpha = .8f), Offset(cc * cel, fc * cel), Size(cel, cel))
                    }
                    // Lo elegido: la pieza que se mueve y la casilla (o las dos) donde iría.
                    fun marca(c0: Int, f0: Int, w: Int) = drawRect(Miel.copy(alpha = .55f), Offset((c0 - mitad * 6) * cel, f0 * cel), Size(cel * w, cel))
                    pieza?.let { marca(it.col, it.fila, JardinReglas.ancho(it.id)) }
                    if (hayCasilla && probando != null) marca(col, fila, JardinReglas.ancho(probando))
                    for (i in 0..6) drawLine(Linea.copy(alpha = .35f), Offset(i * cel, 0f), Offset(i * cel, size.height), 1.5f)
                    for (i in 0..5) drawLine(Linea.copy(alpha = .35f), Offset(0f, i * cel), Offset(size.width, i * cel), 1.5f)
                    // Las piezas, a la escala de la cuadrícula (una casilla = 48 del lienzo); la que se mueve, en sombra.
                    piezasEnOrden(j, estados) { pz, dib ->
                        val enPrueba = pieza != null && pz.n == pieza.n && hayCasilla
                        val cx = (pz.col - mitad * 6) * cel + cel * JardinReglas.ancho(pz.id) / 2f
                        piezaJardin(dib, cx, (pz.fila + 1) * cel - cel * .08f, cel, if (enPrueba) .3f else 1f)
                    }
                    // La prueba: la pieza en su sitio nuevo, más transparente si no cabe.
                    if (hayCasilla && probando != null) arteCatalogo(probando)?.let { dib ->
                        val cx = (col - mitad * 6) * cel + cel * JardinReglas.ancho(probando) / 2f
                        piezaJardin(dib, cx, (fila + 1) * cel - cel * .08f, cel, if (motivo == null) .95f else .4f)
                    }
                    drawRect(Linea, Offset.Zero, size, style = Stroke(2.5.dp.toPx()))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonHoja("Primera mitad", { mitad = 0 }, Modifier.weight(1f), cara = if (mitad == 0) Miel else Papel)
                BotonHoja("Segunda mitad", { mitad = 1 }, Modifier.weight(1f), cara = if (mitad == 1) Miel else Papel)
            }
            val ella = Otra.nombre(p.soyMei)
            when {
                motivo != null -> Text(motivo, style = Tipo.texto, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                d != null -> {
                    val h = p.huchaC / 100
                    Text("$h − ${d.precio} = ${h - d.precio} monedas en la hucha", style = Tipo.textoFuerte, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Centrada("$ella verá dónde lo has puesto.")
                }
                pieza != null -> Centrada("Mover es gratis. $ella lo verá en su sitio nuevo.")
                else -> Centrada("Toca la pieza que quieres mover.")
            }
            Spacer(Modifier.weight(1f))
            if (d != null) BotonGordito("Colocar por ${d.precio} monedas", { onPlantar(d.id, col, fila) }, Modifier.fillMaxWidth(), habilitado = hayCasilla && motivo == null, motivo = if (!hayCasilla) "Toca una casilla libre." else null)
            else BotonGordito("Dejarla aquí", { pieza?.let { onMover(it.n, col, fila) } }, Modifier.fillMaxWidth(), habilitado = pieza != null && hayCasilla && motivo == null)
        }
    }
}

@Composable
private fun Centrada(texto: String) =
    Text(texto, Modifier.fillMaxWidth(), style = Tipo.etiqueta.copy(color = posadas.app.ui.tema.TextoSuave), textAlign = TextAlign.Center)
