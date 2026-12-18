package posadas.app.ui.posada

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
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import posadas.app.ui.arte.CAMA_ATRAS
import posadas.app.ui.arte.CAMA_DELANTE
import posadas.app.ui.arte.Dibujo
import posadas.app.ui.arte.LUZ_MANANA
import posadas.app.ui.arte.LUZ_TARDE
import posadas.app.ui.arte.MESILLA
import posadas.app.ui.arte.MOTIVOS
import posadas.app.ui.arte.PIEZAS
import posadas.app.ui.arte.VISTAS
import posadas.app.ui.arte.CORTINAS
import posadas.app.ui.arte.huecoDeArte
import posadas.app.ui.arte.piezaEnHueco
import posadas.app.ui.arte.T
import posadas.app.ui.arte.dibujarVista
import posadas.app.ui.arte.llenar
import posadas.app.ui.arte.pintar
import posadas.app.ui.arte.colorPared
import posadas.app.ui.arte.dibujarPiso
import posadas.app.ui.arte.dibujoMueble
import posadas.app.ui.arte.motivoPapel
import posadas.app.ui.tema.Grafito
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Papel
import posadas.juego.Contenido
import posadas.juego.GameConfig
import posadas.juego.Habitacion
import posadas.juego.Sitio
import posadas.juego.sitioDeMueble

/*
 * El cuarto, dibujado una sola vez (C1). Lo usan la bota (de lejos, con línea gruesa y sin tiza) y el
 * primer plano de decorar (de cerca). Como es el mismo dibujo con la misma proporción, al tocar un
 * cuarto se hace un zoom de verdad: el cuarto de la bota crece hasta el primer plano.
 * Unidades: 360 × 280 (AW × AH); quien lo pinta escala.
 */


internal const val AW = 360f
internal const val AH = 280f
internal const val TECHO_Y = 10f
internal const val FONDO_Y = 196f
internal const val LADO = 26f
/** Grosor de línea de cerca. De lejos, en la bota, el mismo dibujo va con [G_LEJOS] para que se lea. */
internal const val G = 2.2f
internal const val G_LEJOS = 4.6f

internal val VENTANA = Rect(50f, 38f, 146f, 126f)
internal val MESILLA = Rect(190f, 178f, 226f, 224f)

/** Dónde va cada hueco de cada sitio (hasta 3: los sobrantes de partidas de antes también se ven). */
internal val HUECOS: Map<Sitio, List<Rect>> = mapOf(
    Sitio.TECHO to listOf(Rect(162f, 22f, 198f, 58f), Rect(252f, 22f, 288f, 58f), Rect(84f, 14f, 112f, 42f)),
    Sitio.PARED to listOf(Rect(168f, 68f, 214f, 114f), Rect(228f, 68f, 274f, 114f), Rect(288f, 74f, 324f, 110f)),
    Sitio.VENTANA to listOf(Rect(80f, 92f, 116f, 128f), Rect(40f, 104f, 72f, 136f), Rect(124f, 104f, 156f, 136f)),
    Sitio.MESA to listOf(Rect(188f, 140f, 228f, 180f), Rect(150f, 150f, 184f, 184f), Rect(44f, 150f, 74f, 180f)),
    Sitio.CAMA to listOf(Rect(232f, 158f, 340f, 228f)),
    Sitio.SUELO to listOf(Rect(34f, 208f, 90f, 264f), Rect(166f, 222f, 214f, 270f), Rect(290f, 232f, 330f, 272f)),
)

/** El hueco donde se dibuja el huésped. */
internal val HUESPED = Rect(98f, 186f, 162f, 262f)


/** Lo tocado: «PAPEL:0», «MESA:1»… (sitio y número de hueco dentro de su sitio). */
internal fun cod(s: Sitio, k: Int = 0) = "${s.name}:$k"
internal fun sitioCod(c: String) = Sitio.valueOf(c.substringBefore(':'))
internal fun numCod(c: String) = c.substringAfter(':').toInt()

internal fun base(id: String) = id.substringBefore('@')

/** Índices de [h].muebles que son de [s], en orden. */
internal fun delSitio(h: Habitacion, s: Sitio) = h.muebles.indices.filter { sitioDeMueble(h.muebles[it]) == s }

internal val CAMAS_ENTERAS = setOf("cama_hierro", "cama_dosel", "hamaca")

/** De lejos el huésped se ve más grande que de cerca: es lo primero que hay que reconocer en la bota. */
internal val HUESPED_LEJOS = Rect(60f, 84f, 196f, 266f)
/** El bocadillo de su deseo, de lejos (de cerca el deseo va escrito debajo). */
internal val BOCADILLO_LEJOS = Rect(168f, 18f, 262f, 126f)

/** Los huecos que se ven: los de su capacidad y los que sobren de partidas de antes. */
internal fun huecosVisibles(hab: Habitacion, config: GameConfig): List<Triple<Sitio, Int, String?>> =
    GameConfig.SITIOS_HUECO.flatMap { s ->
        val ids = delSitio(hab, s).map { hab.muebles[it] }
        val n = maxOf(config.capacidad(s, hab.nivel), ids.size).coerceAtMost(HUECOS.getValue(s).size)
        (0 until n).map { i -> Triple(s, i, ids.getOrNull(i)) }
    }

enum class Hora { MANANA, TARDE, NOCHE }

/** La hora del cuarto: la luz de la ventana sigue la del móvil. */
fun horaAhora(): Hora = when (java.time.LocalTime.now().hour) {
    in 7..13 -> Hora.MANANA
    in 14..19 -> Hora.TARDE
    else -> Hora.NOCHE
}

/**
 * El cuarto entero en 360 × 280: caja, capas, luz de la hora y muebles. [detalle] (0 de lejos, 1 de
 * cerca) enciende la tiza de los huecos libres y de la ventana sin vista; [g] es el grosor de línea.
 */
internal fun DrawScope.dibujarCuartoEntero(
    hab: Habitacion, huecos: List<Triple<Sitio, Int, String?>>, g: Float, detalle: Float, hora: Hora,
    tocado: String? = null, nuevo: String? = null, actual: Habitacion = hab,
) {
    cuarto(hab, tocado?.let(::sitioCod), g, detalle, hora)
    for ((s, i, m) in huecos) {
        val r = HUECOS.getValue(s)[i]
        pieza(s, r, m, tocado == cod(s, i), esNuevo = m != null && base(m) == nuevo && m !in actual.muebles, g, detalle)
    }
    if (hora == Hora.NOCHE) noche(hab, huecos, g)
}

/** La luz que entra por la ventana y cae en el suelo: corta y clara por la mañana, larga y de miel por la tarde. */
private fun DrawScope.luzDeVentana(hora: Hora) {
    when (hora) {
        Hora.MANANA -> pintar(LUZ_MANANA, 0f)
        Hora.TARDE -> pintar(LUZ_TARDE, 0f)
        Hora.NOCHE -> {}
    }
}

/** El cristal de la ventana (dentro del marco). */
private val CRISTAL = Rect(55f, 43f, 141f, 121f)
private val SIN_CRISTAL = Path().apply {
    addRect(Rect(0f, 0f, AW, AH)); addRect(CRISTAL); fillType = PathFillType.EvenOdd
}

/**
 * De noche: el cuarto en penumbra azul (menos la ventana, que ya es de noche) y, si hay lámparas, su
 * corro de luz en tres escalones, sin degradado. La lámpara se vuelve a pintar encima de su luz.
 */
private fun DrawScope.noche(hab: Habitacion, huecos: List<Triple<Sitio, Int, String?>>, g: Float) {
    drawPath(SIN_CRISTAL, Color(0xFF414974).copy(alpha = .30f))
    if (hab.vista?.let(::base) !in VISTAS) drawRect(Color(0xFF262A63).copy(alpha = .42f), CRISTAL.topLeft, CRISTAL.size)
    val luz = Color(0xFFFCE0B8)
    for ((s, i, m) in huecos) {
        if (m == null || Contenido.MUEBLE[base(m)]?.gusto?.clave != "luz") continue
        val r = HUECOS.getValue(s)[i]
        val c = r.center
        for ((k, a) in listOf(2.5f to .16f, 1.65f to .24f, .9f to .40f)) drawCircle(luz.copy(alpha = a), r.width * k, c)
        pieza(s, r, m, sel = false, esNuevo = false, G = g, detalle = 0f)
    }
}

// La caja del cuarto (arte del asistente, ArteCuarto): viga del techo, aristas, rodapié y la forma del suelo.
private val PARED_FONDO = Rect(LADO, TECHO_Y, AW - LADO, FONDO_Y)
private val FORMA_PARED = Path().apply { addRect(PARED_FONDO) }
private val FORMA_SUELO = PathParser().parsePathString("M26 196H334L363 228V284H-3V228Z").toPath()
private val CAJA = Dibujo(listOf(
    T("M0 0H360L334 10Q180 9 26 10Z", 0xFFC4874D, linea = 0xFF4A2832),
    T("M26 10Q25 102 26 196L0 225 M334 10Q335 99 334 196L360 225", 0, linea = 0xFF4A2832),
    T("M0 213L26 185Q180 187 334 185L360 213V225L334 196H26L0 225Z", 0xFFEBB574, linea = 0xFF4A2832),
    T("M26 185V196M334 185V196", 0, linea = 0xFF4A2832),
))
private val MARCO = Dibujo(listOf(T("M53 38H143A3 3 0 0 1 146 41V123A3 3 0 0 1 143 126H53A3 3 0 0 1 50 123V41A3 3 0 0 1 53 38Z", 0xFFEBB574, linea = 0xFF4A2832)))
private val MARCO_DELANTE = Dibujo(listOf(
    T("M55 43H141V121H55Z", 0, linea = 0xFF4A2832),
    T("M96 43L95 121H101L101 43Z", 0xFFEBB574, linea = 0xFF4A2832),
    T("M46 128L50 125Q99 126 146 125L151 128L150 134Q102 135 46 134Z", 0xFFF6E3C3, linea = 0xFF4A2832),
    T("M47 129Q92 130 150 129", 0, linea = 0xFF4A2832),
))

/**
 * Paredes, techo, suelo, ventana y mesilla. Lo tocado se marca con un trazo de lápiz más gordo.
 * De lejos ([detalle] 0) el dibujito del papel se apaga un poco: el que manda es el huésped.
 */
private fun DrawScope.cuarto(h: Habitacion, tocado: Sitio?, G: Float, detalle: Float, hora: Hora) {
    val papel = h.papel?.let(::base)
    val motivoPared = papel?.let { MOTIVOS[it] }
    val pared = motivoPared?.let { Color(it.dibujo.trazos[0].relleno) } ?: colorPared(papel)
    // las paredes de los lados, un tono más hondas que la del fondo
    drawRect(lerp(pared, Color(0xFFC4874D), .15f), Offset.Zero, Size(AW, AH))
    // la pared del fondo, con su papel
    val alfaMotivo = .45f + .55f * detalle
    if (motivoPared != null) llenar(FORMA_PARED, PARED_FONDO, motivoPared, G, alfaMotivo)
    else {
        drawRect(pared, PARED_FONDO.topLeft, PARED_FONDO.size)
        motivoPapel(papel, PARED_FONDO, 34f, G)
    }
    // el suelo
    val piso = h.suelo?.let(::base)
    val motivoSuelo = piso?.let { MOTIVOS[it] }
    when {
        motivoSuelo != null -> llenar(FORMA_SUELO, Rect(0f, FONDO_Y, AW, AH), motivoSuelo, G)
        piso == null -> drawPath(FORMA_SUELO, Color(0xFFF6E3C3))
        else -> clipPath(FORMA_SUELO) { dibujarPiso(piso, LADO to AW - LADO, -36f to AW + 36f, FONDO_Y, AH, G) }
    }
    drawPath(FORMA_SUELO, Linea, style = Stroke(G, join = StrokeJoin.Round))
    pintar(CAJA, G)
    luzDeVentana(hora)
    // ventana: marco, vista (o la tiza de dónde irá) y alféizar
    pintar(MARCO, G)
    val vista = h.vista?.let(::base)
    clipRect(CRISTAL.left, CRISTAL.top, CRISTAL.right, CRISTAL.bottom) {
        when {
            vista != null && vista in VISTAS -> pintar(VISTAS.getValue(vista)[hora.ordinal], G)
            vista != null -> dibujarVista(vista, CRISTAL, G)
            else -> {
                drawRect(Papel, CRISTAL.topLeft, CRISTAL.size)
                if (detalle > 0f) drawRect(
                    Grafito.copy(alpha = .9f * detalle), Offset(CRISTAL.left + 5, CRISTAL.top + 5), Size(CRISTAL.width - 10, CRISTAL.height - 10),
                    style = Stroke(G * .8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f))),
                )
            }
        }
    }
    pintar(MARCO_DELANTE, G)
    // la mesilla, siempre (lo que va encima es el hueco «mesilla»)
    pintar(MESILLA, G)

    // lo tocado de las capas
    val marca = Stroke(G * 1.6f, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f)))
    when (tocado) {
        Sitio.PAPEL -> drawRect(Linea, Offset(LADO + 3, TECHO_Y + 3), Size(AW - 2 * LADO - 6, FONDO_Y - TECHO_Y - 6), style = marca)
        Sitio.PISO -> drawPath(Path().apply { moveTo(LADO, FONDO_Y + 2); lineTo(AW - LADO, FONDO_Y + 2); lineTo(AW - 3, AH - 3); lineTo(3f, AH - 3); close() }, Linea, style = marca)
        Sitio.VISTA -> drawRoundRect(Linea, Offset(VENTANA.left - 4, VENTANA.top - 4), Size(VENTANA.width + 8, VENTANA.height + 8), CornerRadius(8f), style = marca)
        else -> {}
    }
}

/** Un hueco: su pieza, o la tiza de dónde va. La cama siempre tiene su somier. */
private fun DrawScope.pieza(s: Sitio, r: Rect, m: String?, sel: Boolean, esNuevo: Boolean, G: Float, detalle: Float) {
    val id = m?.let(::base)
    if (s == Sitio.CAMA) {
        val somier = id == null || id !in CAMAS_ENTERAS
        if (somier) pintar(CAMA_ATRAS, G)
        val arte = id?.let { PIEZAS[it] }
        if (arte != null) pintar(arte, G)
        else if (id != null) {
            // las camas enteras se dibujan en su cuadrado, apoyadas en el suelo (el dosel sube por la pared)
            if (id in CAMAS_ENTERAS) translate(r.left, r.bottom - r.width) { dibujoMueble(id, r.width, G) }
            else {
                // la colcha o la manta, sobre el colchón
                val lado = r.height * .9f
                translate(r.left + 2f, r.bottom - lado - r.height * .02f) { dibujoMueble(id, lado, G) }
            }
        }
        if (somier) pintar(CAMA_DELANTE, G)
    } else if (id != null) {
        val cortina = s == Sitio.VENTANA && id in CORTINAS
        val rr = if (cortina) Rect(VENTANA.left - 10, VENTANA.top - 14, VENTANA.right + 10, VENTANA.bottom + 6) else r
        if (s == Sitio.TECHO) drawLine(Linea, Offset(rr.center.x, TECHO_Y), Offset(rr.center.x, rr.top + 2), G * .8f)
        val arte = PIEZAS[id]
        if (arte != null) piezaEnHueco(arte, huecoDeArte(id), if (cortina) huecoDeArte(id) else r, G)
        else {
            if (s == Sitio.MESA || s == Sitio.SUELO) drawOval(Linea.copy(alpha = .12f), Offset(rr.left + 4, rr.bottom - 6), Size(rr.width - 8, 8f))
            translate(rr.left, rr.top) { dibujoMueble(id, rr.width, G) }
        }
    }
    // La tiza de los huecos libres solo se ve de cerca (de lejos sería ruido).
    if (sel || esNuevo || (id == null && detalle > 0f)) {
        val c = when { sel -> Linea; esNuevo -> MielSombra; else -> Grafito.copy(alpha = .9f * detalle) }
        drawRoundRect(
            c, Offset(r.left + 1, r.top + 1), Size(r.width - 2, r.height - 2), CornerRadius(8f),
            style = Stroke(if (sel) G * 1.4f else G * .8f, pathEffect = if (sel) null else PathEffect.dashPathEffect(floatArrayOf(7f, 5f))),
        )
    }
}
