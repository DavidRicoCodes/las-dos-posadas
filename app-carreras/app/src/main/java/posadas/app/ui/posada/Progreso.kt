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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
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
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Tipo
import posadas.juego.Accion
import posadas.juego.GameConfig
import posadas.juego.Recibidor
import posadas.juego.estrellas
import posadas.juego.faltaParaEtapa
import posadas.juego.motivoRechazo
import posadas.juego.puntosParaEstrella
import posadas.juego.siguienteEtapa

/** C4 y C5: el nombre y lo que da cada mejora, en la voz de la posada. */
internal object Progreso {
    data class Mejora(val nombre: String, val da: String, val pieza: String)

    val MEJORAS = mapOf(
        Recibidor.TINAJA to Mejora("Tinaja", "El tarro guarda 4 días de propinas en vez de 3.", "tarro-2-medio"),
        Recibidor.TINAJA_LAZO to Mejora("Tinaja con lazo", "Guarda 5 días, y cada noche se paga un poco más.", "tarro-3-medio"),
        Recibidor.MOSTRADOR to Mejora("Mostrador nuevo", "La propina al instalarse pasa del doble a dos veces y media la tarifa.", "mostrador-2"),
        Recibidor.BUTACA to Mejora("Butaca doble", "Caben dos huéspedes de paso a la vez.", "butaca-2"),
        Recibidor.BANCO_LARGO to Mejora("Banco largo", "Si no hay cuarto ni butaca, hasta dos esperan un par de noches en vez de seguir su viaje.", "banco-largo"),
    )

    /** Las cajas del lote 07 (NOTAS.md), para enseñar cada pieza sola. */
    private val CAJAS = mapOf(
        "tarro-2-medio" to Rect(216f, 316f, 246f, 343f),
        "tarro-3-medio" to Rect(216f, 313f, 246f, 343f),
        "mostrador-2" to Rect(215f, 326f, 296f, 369f),
        "butaca-2" to Rect(291f, 371f, 338f, 407f),
        "banco-largo" to Rect(215f, 375f, 287f, 408f),
    )

    val ETAPAS = listOf("Recién estrenada", "Con jardinera", "Con toldo", "Con buhardilla", "De cuento")

    /** Lo que trae cada etapa, para la hoja y para el estreno. */
    val TRAE = listOf(
        "",
        "Flores en los alféizares de todos los cuartos.",
        "Un toldo de rayas sobre el recibidor.",
        "Una buhardilla con chimenea en lo alto.",
        "Enredadera por la caña, veleta y banderines.",
    )

    @Composable
    fun PiezaBota(id: String, lado: Dp) {
        val d = BOTA[id]; val c = CAJAS[id]
        Canvas(Modifier.size(lado)) {
            if (d == null || c == null) return@Canvas
            val k = minOf(size.width / c.width, size.height / c.height) * .92f
            translate((size.width - c.width * k) / 2, (size.height - c.height * k) / 2) {
                scale(k, k, Offset.Zero) { translate(-c.left, -c.top) { pintar(d, 2.2f) } }
            }
        }
    }

    /** La bota entera con sus etapas hasta [etapa], para ver cómo quedará. */
    @Composable
    fun BotaEnPequeno(esMei: Boolean, etapa: Int, alto: Dp, cuartos: Int = 6) {
        val (lona, sombra) = if (esMei) Mei to MeiSombra else Cristina to CristinaSombra
        Canvas(Modifier.size(alto * (VW / VH), alto)) {
            val k = size.height / VH
            scale(k, k, Offset.Zero) {
                BOTA["bota-base"]?.let { pintar(it, 2.2f, tinte = teñir(lona.argb(), sombra.argb())) }
                fachadaDeMuestra(cuartos, sombra)
                for (n in 2..etapa.coerceAtMost(5)) BOTA["etapa-$n"]?.let { pintar(it, 2.2f) }
            }
        }
    }

    /** Estrellas dibujadas con el trazo de la casa: llenas en miel, las que faltan en papel. */
    @Composable
    fun Estrellas(n: Int, lado: Dp = 18.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(5) { i ->
                Canvas(Modifier.size(lado)) {
                    val r = size.minDimension / 2; val c = Offset(size.width / 2, size.height / 2)
                    val p = Path()
                    for (j in 0 until 10) {
                        val a = Math.toRadians(-90.0 + j * 36.0)
                        val rr = if (j % 2 == 0) r * .92f else r * .42f
                        val x = c.x + (rr * Math.cos(a)).toFloat(); val y = c.y + (rr * Math.sin(a)).toFloat()
                        if (j == 0) p.moveTo(x, y) else p.lineTo(x, y)
                    }
                    p.close()
                    drawPath(p, if (i < n) Miel else Papel)
                    drawPath(p, Linea, style = Stroke(1.5.dp.toPx(), join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
            }
        }
    }
}

/**
 * El tarro y todo lo que hace crecer la posada: el tarro (recoger), las mejoras del recibidor (C4) y la bota
 * que crece por etapas (C5). Se abre al tocar el tarro o el mostrador.
 */
@Composable
internal fun HojaRecibidor(p: Partida, cerrar: () -> Unit, hacer: (Accion) -> Unit, abrirFachada: () -> Unit = {}) {
    val e = p.posada
    val config = GameConfig()
    val t = e.tarro.acumuladoC / 100
    Hoja(cerrar) {
        TituloHoja("El tarro de las propinas", "Lo que pagan tus huéspedes cada noche. Si se llena, lo que sobra va a la hucha de las dos.")
        Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(30.dp); Spacer(Modifier.width(8.dp)); Text("$t", style = Tipo.contador) }
        Etiqueta("Al recoger, el 90 % es para ti y el 10 % va a la hucha común. Saldo común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), p.huchaC / 100.0)} monedas.")
        BotonGordito("Recoger", { hacer(Accion.Recoger) }, Modifier.fillMaxWidth(), habilitado = t > 0)

        Spacer(Modifier.height(10.dp))
        TituloHoja("Mejorar el recibidor", null)
        for (id in Recibidor.MEJORAS) {
            val m = Progreso.MEJORAS.getValue(id)
            val tiene = id in e.mejoras
            val precio = Recibidor.precio(id, config) ?: continue
            val motivo = if (tiene) null else motivoRechazo(e, Accion.Mejorar(id), config)
            val requisito = if (tiene) null else Recibidor.requisito(e, id, config)
            FilaOpcion(
                m.nombre,
                when {
                    tiene -> "Ya la tienes. ${m.da}"
                    requisito != null -> "${m.da} Se puede ${requisito.replaceFirst("antes, ", "después de ")}."
                    else -> m.da
                },
                onClick = if (tiene || requisito != null) null else ({ hacer(Accion.Mejorar(id)) }),
                habilitada = !tiene && requisito == null,
                atenuada = motivo == "no llegan las monedas",
                icono = { Progreso.PiezaBota(m.pieza, 38.dp) },
                derecha = { if (!tiene) Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(16.dp); Spacer(Modifier.width(3.dp)); Text("$precio", style = Tipo.textoFuerte) } },
            )
        }

        Spacer(Modifier.height(10.dp))
        SeccionBota(p, config, hacer, abrirFachada)
    }
}

@Composable
private fun SeccionBota(p: Partida, config: GameConfig, hacer: (Accion) -> Unit, abrirFachada: () -> Unit) {
    val e = p.posada
    val n = estrellas(e, config)
    TituloHoja("Tu posada: ${Progreso.ETAPAS[(e.etapa - 1).coerceIn(0, 4)].lowercase()}", null)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Progreso.Estrellas(n)
        Spacer(Modifier.width(8.dp))
        Etiqueta(puntosParaEstrella(e, config)?.let { "Puntos de la posada: ${posadas.juego.puntosPosada(e, config)}." } ?: "Cinco estrellas: más bonita, imposible.")
    }
    val s = siguienteEtapa(e, config)
    // Lote 45: qué falta para la estrella siguiente y el cambio más barato que la consigue.
    if (puntosParaEstrella(e, config) != null && e.obra == null) EstrellaQueFalta(e, config, s?.estrellas, hacer)
    posadas.app.ui.comp.BotonHoja("Decorar la bota por fuera", abrirFachada, Modifier.fillMaxWidth(), cara = posadas.app.ui.tema.Bandeja)
    if (s == null) { Etiqueta("Ya es una posada de cuento. No le falta nada."); return }
    if (e.obra != null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Progreso.BotaEnPequeno(p.soyMei, s.etapa, 92.dp)
            Spacer(Modifier.width(12.dp))
            Column { Text("En obras", style = Tipo.textoFuerte); Etiqueta("Mañana por la mañana se estrena: ${Progreso.TRAE[s.etapa - 1].replaceFirstChar { it.lowercase() }}") }
        }
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Progreso.BotaEnPequeno(p.soyMei, s.etapa, 92.dp)
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Siguiente: ${Progreso.ETAPAS[s.etapa - 1].lowercase()}", style = Tipo.textoFuerte)
            Etiqueta(Progreso.TRAE[s.etapa - 1])
            val km = e.cordones.km(config)
            Etiqueta("Cordones: ${posadas.app.ui.Avisos.km(minOf(km, s.km))} de ${posadas.app.ui.Avisos.km(s.km)} km" + if (s.kmAyuda) " (ya pide menos)" else "")
            // Las estrellas ya ganadas no se pierden para la obra (aunque un cuarto nuevo baje la media).
            Etiqueta(if (n < s.estrellas && posadas.juego.estrellasDePermiso(e, config) >= s.estrellas) "Estrellas: ya las conseguiste" else "Estrellas: $n de ${s.estrellas}")
            Etiqueta("La obra: ${s.obra} monedas")
        }
    }
    val falta = faltaParaEtapa(e, config)
    val motivo = motivoRechazo(e, Accion.Ampliar, config)
    BotonGordito(
        if (falta == null) "Pagar la obra" else "Aún no: ${falta}",
        { hacer(Accion.Ampliar) }, Modifier.fillMaxWidth(), habilitado = motivo == null,
    )
    if (falta == null && motivo != null) Etiqueta("Para la obra faltan ${s.obra - e.monedasC / 100} monedas.")
}
