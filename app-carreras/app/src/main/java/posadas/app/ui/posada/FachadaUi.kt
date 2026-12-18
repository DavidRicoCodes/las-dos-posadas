package posadas.app.ui.posada

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import posadas.app.datos.Partida
import posadas.app.ui.arte.BOTA
import posadas.app.ui.arte.pintar
import posadas.app.ui.arte.teñir
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.FilaOpcion
import posadas.app.ui.comp.Hoja
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.TituloHoja
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.CristinaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiSombra
import posadas.app.ui.tema.Tipo
import posadas.juego.Accion
import posadas.juego.Fachada
import posadas.juego.SitioFachada
import posadas.juego.motivoRechazo

/**
 * La fachada de cada etapa (C5). Cada versión tiene su pieza propia (lote 25), dibujada en el lienzo de la bota:
 * - las jardineras y el toldo sustituyen la etapa entera;
 * - la ventana redonda y los banderines van sobre la etapa sin su cristal o sin sus banderines (las «-base»).
 * Si falta una pieza, se vuelve a teñir el arte del lote 07, como antes.
 */
object FachadaArte {
    /** Colores del arte del lote 07 que cambia cada sitio, en el orden de [CAMBIO]. */
    private val ORIGEN: Map<SitioFachada, List<Long>> = mapOf(
        SitioFachada.JARDINERAS to listOf(0xFFEE6F87, 0xFFD4C6F0, 0xFFFCE0B8),
        SitioFachada.TOLDO to listOf(0xFFEE6F87),
        SitioFachada.VENTANA to listOf(0xFFCFE4F3),
        SitioFachada.BANDERINES to listOf(0xFFF4A3A0, 0xFFFCE0B8, 0xFFD4C6F0, 0xFFB5E3CC),
    )

    private val CAMBIO: Map<String, List<Long>> = mapOf(
        "jardinera_claveles" to listOf(0xFFEE6F87, 0xFFF4A3A0, 0xFFFFF5E3),
        "jardinera_margaritas" to listOf(0xFFFFF5E3, 0xFFFFF5E3, 0xFFFFF5E3),
        "jardinera_lavanda" to listOf(0xFFD4C6F0, 0xFFCFE4F3, 0xFFD4C6F0),
        "jardinera_azahar" to listOf(0xFFFFF5E3, 0xFFFFB574, 0xFFFFF5E3),
        "toldo_cielo" to listOf(0xFF6F9FCF),
        "toldo_naranja" to listOf(0xFFFFB574),
        "toldo_huerta" to listOf(0xFF7FB06A),
        "ventana_ambar" to listOf(0xFFFFB574),
        "ventana_rosa" to listOf(0xFFF4A3A0),
        "ventana_menta" to listOf(0xFFB5E3CC),
        "banderines_feria" to listOf(0xFFEE6F87, 0xFFFFF5E3, 0xFFEE6F87, 0xFFFFF5E3),
        "banderines_miel" to listOf(0xFFEBB574, 0xFFCFE4F3, 0xFFEBB574, 0xFFCFE4F3),
        "banderines_huerta" to listOf(0xFFFFB574, 0xFFA9D08A, 0xFFFFB574, 0xFFA9D08A),
    )

    /** Dónde está cada sitio en la bota (360 × 470), para el recorte que se prueba. */
    val REGION: Map<SitioFachada, androidx.compose.ui.geometry.Rect> = mapOf(
        SitioFachada.JARDINERAS to androidx.compose.ui.geometry.Rect(15f, 135f, 210f, 318f),
        SitioFachada.TOLDO to androidx.compose.ui.geometry.Rect(188f, 268f, 352f, 336f),
        SitioFachada.VENTANA to androidx.compose.ui.geometry.Rect(0f, 0f, 100f, 46f),
        SitioFachada.BANDERINES to androidx.compose.ui.geometry.Rect(186f, 150f, 330f, 300f),
    )

    /** Los colores con que se ve la versión [id] (para su muestra en la lista). */
    fun muestra(id: String): List<Long> {
        if (id == "jardinera_margaritas") return listOf(0xFFFFF5E3, 0xFFEBB574)
        val s = Fachada.PIEZA[id]?.sitio ?: return emptyList()
        return (CAMBIO[id] ?: ORIGEN.getValue(s)).distinct()
    }

    /** El tinte de la etapa [n] con las versiones [puestas]. */
    fun tinte(n: Int, puestas: Map<SitioFachada, String>): (Long) -> Long {
        val s = SitioFachada.entries.firstOrNull { it.etapa == n } ?: return { it }
        val hacia = puestas[s]?.let { CAMBIO[it] } ?: return { it }
        val mapa = ORIGEN.getValue(s).zip(hacia).toMap()
        return { c -> mapa[c] ?: c }
    }

    /**
     * Las etapas 2..[etapa] con su fachada.
     * - [obra]: el andamio de palillos, el día que espera el estreno.
     * - [noche]: las luces de cada etapa, que se suman.
     */
    fun DrawScope.etapas(etapa: Int, puestas: Map<SitioFachada, String>, obra: Boolean = false, noche: Boolean = false) {
        val hasta = etapa.coerceAtMost(5)
        for (n in 2..hasta) {
            val s = SitioFachada.entries.firstOrNull { it.etapa == n }
            val pieza = s?.let { BOTA[puestas[it] ?: Fachada.porDefecto(it).id] }
            val base = when (n) { 4, 5 -> BOTA["etapa-$n-base"]; else -> null }
            when {
                pieza != null && (n == 2 || n == 3) -> pintar(pieza, 2.2f)
                pieza != null && base != null -> { pintar(base, 2.2f); pintar(pieza, 2.2f) }
                else -> BOTA["etapa-$n"]?.let { pintar(it, 2.2f, tinte = tinte(n, puestas)) }
            }
        }
        if (obra) BOTA["andamio"]?.let { pintar(it, 2.2f) }
        if (noche) for (n in 2..hasta) BOTA["luz-$n"]?.let { pintar(it, 2.2f) }
    }
}

/** La bota entera, pequeña, con la fachada [puestas] y lo de fuera ([exterior]). */
@Composable
internal fun BotaConFachada(esMei: Boolean, etapa: Int, puestas: Map<SitioFachada, String>, exterior: List<String>, alto: Dp, cuartos: Int = 6) {
    val (lona, sombra) = if (esMei) Mei to MeiSombra else Cristina to CristinaSombra
    Canvas(Modifier.size(alto * (VW / VH), alto)) {
        val k = size.height / VH
        scale(k, k, Offset.Zero) {
            val tinte = teñir(lona.argb(), sombra.argb())
            BOTA["bota-base"]?.let { pintar(it, 2.2f, tinte = tinte) }
            for (pieza in piezasDeFuera(exterior, esMei)) BOTA[pieza]?.let { pintar(it, 2.2f, tinte = tinte) }
            fachadaDeMuestra(cuartos, sombra)
            with(FachadaArte) { etapas(etapa, puestas) }
        }
    }
}

/** Un trozo ampliado de la bota: el sitio que se está probando. */
@Composable
private fun RecorteBota(esMei: Boolean, etapa: Int, puestas: Map<SitioFachada, String>, exterior: List<String>, region: androidx.compose.ui.geometry.Rect, ancho: Dp, cuartos: Int) {
    val (lona, sombra) = if (esMei) Mei to MeiSombra else Cristina to CristinaSombra
    Canvas(Modifier.size(ancho, ancho * (region.height / region.width))) {
        val k = size.width / region.width
        clipRect {
            scale(k, k, Offset.Zero) {
                translate(-region.left, -region.top) {
                    val tinte = teñir(lona.argb(), sombra.argb())
                    BOTA["bota-base"]?.let { pintar(it, 2.2f, tinte = tinte) }
                    for (pieza in piezasDeFuera(exterior, esMei)) BOTA[pieza]?.let { pintar(it, 2.2f, tinte = tinte) }
                    fachadaDeMuestra(cuartos, sombra)
                    with(FachadaArte) { etapas(etapa, puestas) }
                }
            }
        }
        drawRoundRect(Linea, style = Stroke(1.5.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()))
    }
}

/** Muestra de colores de una versión: unas bolitas con el trazo de la casa. */
@Composable
private fun Muestra(colores: List<Long>, tam: Dp = 34.dp) {
    Canvas(Modifier.size(tam)) {
        val n = colores.size.coerceAtLeast(1)
        val r = size.minDimension * (if (n > 2) .2f else .26f)
        colores.forEachIndexed { i, c ->
            val a = (i.toFloat() / n) * 6.283f - 1.57f
            val centro = if (n == 1) center else center + Offset(kotlin.math.cos(a), kotlin.math.sin(a)) * (size.minDimension * .2f)
            drawCircle(Color(c), r, centro)
            drawCircle(Linea, r, centro, style = Stroke(1.5.dp.toPx()))
        }
    }
}

/** Hoja «Tu bota por fuera»: probar y poner cada versión, como en el armario. */
@Composable
internal fun HojaFachada(p: Partida, cerrar: () -> Unit, hacer: (Accion) -> Unit) {
    val e = p.posada
    var probando by remember { mutableStateOf<String?>(null) }
    val puestas = SitioFachada.entries.mapNotNull { s -> Fachada.puesta(e, s)?.let { s to it.id } }.toMap()
    val vista = probando?.let { id -> puestas + (Fachada.PIEZA.getValue(id).sitio to id) } ?: puestas
    val otra = posadas.app.datos.Otra.nombre(p.soyMei)
    Hoja(cerrar) {
        TituloHoja("Tu bota por fuera", "Cada sitio con una versión distinta de la inicial suma puntos para tus estrellas.")
        Row(verticalAlignment = Alignment.CenterVertically) {
            BotaConFachada(p.soyMei, e.etapa, puestas, e.exterior, 132.dp, e.habitaciones.size)
            Spacer(Modifier.width(12.dp))
            Etiqueta(if (e.etapa < 2) "Con cada etapa se abre un sitio nuevo para decorar. El primero, las jardineras." else "Toca una versión para probarla en su sitio.", Modifier.weight(1f))
        }
        for (s in SitioFachada.entries) {
            Spacer(Modifier.height(8.dp))
            TituloHoja(s.nombre, null)
            if (e.etapa < s.etapa) {
                Etiqueta("Llega con la etapa ${s.etapa}: ${Progreso.ETAPAS[s.etapa - 1].lowercase()}.")
                continue
            }
            for (pieza in Fachada.deSitio(s)) {
                val tiene = Fachada.tiene(e, pieza.id)
                val puesta = puestas[s] == pieza.id
                FilaOpcion(
                    pieza.nombre,
                    when {
                        puesta -> "puesta"
                        pieza.id == probando -> "probándola"
                        tiene -> "es tuya"
                        else -> null
                    },
                    onClick = { probando = if (puesta || probando == pieza.id) null else pieza.id },
                    icono = { Muestra(FachadaArte.muestra(pieza.id)) },
                    derecha = { if (!tiene) Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(16.dp); Spacer(Modifier.width(3.dp)); Text("${pieza.precio}", style = Tipo.textoFuerte) } },
                )
                // Probándola: su sitio ampliado y el botón, justo debajo.
                if (pieza.id == probando) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RecorteBota(p.soyMei, e.etapa, vista, e.exterior, FachadaArte.REGION.getValue(s), 260.dp, e.habitaciones.size)
                        val motivo = motivoRechazo(e, Accion.PonerFachada(pieza.id))
                        BotonGordito(
                            when {
                                tiene -> "Ponerla"
                                motivo != null -> "Faltan ${pieza.precio - e.monedasC / 100} monedas"
                                else -> "Comprarla y ponerla · ${pieza.precio}"
                            },
                            { hacer(Accion.PonerFachada(pieza.id)); probando = null }, Modifier.fillMaxWidth(), habilitado = motivo == null,
                        )
                    }
                }
            }
        }
        // Lo de siempre (GDD §7.4): cordones, parches, puntera y veleta, que se ganan con los ojales.
        Spacer(Modifier.height(8.dp))
        TituloHoja("Cordones, parches y puntera", null)
        val aLaVenta = posadas.juego.exteriorDisponible(e)
        if (aLaVenta.isEmpty()) Etiqueta("Se ganan con los ojales de tus cordones.")
        for (x in aLaVenta) {
            val tiene = x.id in e.exterior
            val motivo = if (tiene) null else motivoRechazo(e, Accion.ComprarExterior(x.id))
            FilaOpcion(
                x.nombre, if (tiene) "puesta" else null,
                onClick = if (tiene) null else ({ hacer(Accion.ComprarExterior(x.id)) }),
                habilitada = !tiene, atenuada = motivo != null,
                derecha = { if (!tiene) Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(16.dp); Spacer(Modifier.width(3.dp)); Text("${x.precio}", style = Tipo.textoFuerte) } },
            )
        }
    }
}

/** Para el resto de la app: qué hay puesto en la fachada de [e]. */
fun fachadaPuesta(e: posadas.juego.EstadoPosada): Map<SitioFachada, String> =
    SitioFachada.entries.mapNotNull { s -> Fachada.puesta(e, s)?.let { s to it.id } }.toMap()
