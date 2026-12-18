package posadas.app.ui.posada

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import posadas.app.ui.arte.icono
import posadas.app.ui.comp.BloqueInfo
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.IconoMueble
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Tipo
import posadas.juego.Accion
import posadas.juego.CambioEstrella
import posadas.juego.EstadoPosada
import posadas.juego.GameConfig
import posadas.juego.planEstrella

private val ORDINAL = listOf("", "primera", "segunda", "tercera", "cuarta", "quinta")

private fun puntos(n: Int) = if (n == 1) "1 punto" else "$n puntos"

private fun lugar(c: CambioEstrella) = when (c.tipo) {
    CambioEstrella.Tipo.MUEBLE -> "En la habitación ${c.habitacion!!.drop(1)}"
    CambioEstrella.Tipo.FACHADA -> "En la fachada"
    CambioEstrella.Tipo.EXTERIOR -> "Por fuera de la bota"
    CambioEstrella.Tipo.MEJORA -> "En el recibidor"
}

private fun coste(c: CambioEstrella) = if (c.coste == 0) "Sin coste" else "${c.coste} monedas"

/**
 * Lote 45 · la estrella que falta, dentro de la hoja de la bota. Primero el permiso histórico: si ya se
 * ganó, se dice y no se propone nada. El cálculo es del motor ([planEstrella]); aquí solo se cuenta.
 */
@Composable
internal fun EstrellaQueFalta(e: EstadoPosada, config: GameConfig, estrellasObra: Int?, hacer: (Accion) -> Unit) {
    if (estrellasObra != null && posadas.juego.estrellasDePermiso(e, config) >= estrellasObra) {
        BloqueInfo("Ya tienes las estrellas para la obra.")
        return
    }
    val plan by produceState<posadas.juego.PlanEstrella?>(null, e) { value = withContext(Dispatchers.Default) { planEstrella(e, config) } }
    val p = plan ?: return
    var probando by remember(e) { mutableStateOf<CambioEstrella?>(null) }
    var todas by remember(e) { mutableStateOf(false) }
    val saldo = (e.monedasC / 100).toInt()
    val actual = posadas.juego.estrellas(e, config)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Cabecera: lo que falta, con la barra y su lectura completa (también con la barra oculta).
        Column(
            Modifier.fillMaxWidth().background(Bandeja, RoundedCornerShape(15.dp)).padding(14.dp)
                .clearAndSetSemantics { contentDescription = "Tienes ${p.puntos} de ${p.objetivo} puntos. Te faltan ${puntos(p.faltan)} para la ${ORDINAL[p.estrella]} estrella. $actual de 5 estrellas." },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(width = 40.dp, height = 34.dp)) { icono("estrella-cosida", size.width) }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Te faltan ${puntos(p.faltan)}", style = Tipo.titulo.copy(fontSize = Tipo.boton.fontSize * 1.15f))
                    Text("para la ${ORDINAL[p.estrella]} estrella.", style = Tipo.texto)
                }
            }
            Spacer(Modifier.height(10.dp))
            Barra(p.puntos.toFloat() / p.objetivo)
            Spacer(Modifier.height(4.dp))
            Row { Etiqueta("${p.puntos} de ${p.objetivo} puntos", Modifier.weight(1f)); Etiqueta("$actual de 5 estrellas") }
        }

        val m = p.mejor
        if (m == null) {
            BloqueInfo("Ahora mismo ningún cambio suelto suma puntos. Una habitación nueva, una pieza de la tienda nueva o el jardín abrirán otras opciones.")
            return
        }
        Text(if (p.alcanza) "La opción más barata en un cambio" else "Una forma de acercarte", style = Tipo.textoFuerte)
        Tarjeta(m, p.puntos)
        val otra = p.cambios.firstOrNull { it != m }
        if (otra != null && !todas) {
            Text("Otra posibilidad", style = Tipo.textoFuerte)
            Fila(otra)
        }
        if (todas) p.cambios.filter { it != m }.take(12).forEach { Fila(it) { probando = it } }
        BloqueInfo(
            when {
                m.coste == 0 -> "Conservarías tus $saldo monedas."
                m.coste <= saldo -> "Te quedarían ${saldo - m.coste} de $saldo monedas."
                else -> "Te faltan ${m.coste - saldo} monedas. Puedes probarlo ya y ahorrar para ponerlo."
            } + " La obra de la bota se paga aparte.",
        )
        val c = probando
        if (c == null) {
            BotonHoja("Probar ${m.nombre.replaceFirstChar { it.lowercase() }}", { probando = m }, Modifier.fillMaxWidth())
            if (p.cambios.size > 2) BotonHoja(if (todas) "Menos opciones" else "Ver todas las opciones", { todas = !todas }, Modifier.fillMaxWidth(), cara = Papel)
        } else {
            Probar(e, config, c, p.puntos, saldo, cerrar = { probando = null }) { c.accionesNecesarias.forEach(hacer); probando = null }
        }
    }
}

@Composable
private fun Barra(f: Float) {
    Box(Modifier.fillMaxWidth().height(14.dp).background(Papel, RoundedCornerShape(7.dp)).border(2.dp, Linea, RoundedCornerShape(7.dp))) {
        Box(Modifier.fillMaxWidth(f.coerceIn(0.04f, 1f)).height(14.dp).padding(2.dp).background(Hierba, RoundedCornerShape(5.dp)))
    }
}

@Composable
private fun Icono(c: CambioEstrella, lado: Dp) = when (c.tipo) {
    CambioEstrella.Tipo.MUEBLE -> IconoMueble(c.id, posadas.juego.Contenido.MUEBLES.firstOrNull { it.id == c.id }?.gusto?.clave, lado)
    CambioEstrella.Tipo.MEJORA -> Progreso.PiezaBota(c.id, lado)
    else -> Canvas(Modifier.size(lado)) { icono("estrella-cosida", size.minDimension) }
}

@Composable
private fun Tarjeta(c: CambioEstrella, puntosAhora: Int) {
    Column(
        Modifier.fillMaxWidth().background(Mei, RoundedCornerShape(15.dp)).border(2.2.dp, Linea, RoundedCornerShape(15.dp)).padding(14.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icono(c, 48.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(c.nombre, style = Tipo.boton)
                Text(lugar(c), style = Tipo.texto)
                Text("${coste(c)} · +${puntos(c.ganancia)}", style = Tipo.texto)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Llegarías a ${puntosAhora + c.ganancia} puntos." + (c.sale?.let { " Lo que hay ahora iría al almacén." } ?: ""), style = Tipo.textoFuerte)
    }
}

@Composable
private fun Fila(c: CambioEstrella, onClick: (() -> Unit)? = null) {
    val m = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    Row((if (onClick != null) m.then(Modifier.semantics(mergeDescendants = true) {}) else m), verticalAlignment = Alignment.CenterVertically) {
        Text(c.nombre, Modifier.weight(1f), style = Tipo.texto)
        Text("${coste(c)} · +${c.ganancia}", style = Tipo.textoFuerte)
        if (onClick != null) { Spacer(Modifier.width(8.dp)); BotonHoja("Probar", onClick, cara = Papel) }
    }
    Box(Modifier.fillMaxWidth().height(1.5.dp).background(Bandeja))
}

/** Antes de cobrar: cómo quedaría (el cuarto, si es un mueble), el precio total, el saldo y el efecto. */
@Composable
private fun Probar(e: EstadoPosada, config: GameConfig, c: CambioEstrella, puntosAhora: Int, saldo: Int, cerrar: () -> Unit, confirmar: () -> Unit) {
    val hora = remember { horaAhora() }
    if (c.tipo == CambioEstrella.Tipo.MUEBLE) {
        val hab = e.habitacion(c.habitacion!!)
        val tras = hab?.let { posadas.juego.cuartoSi(e, it.id, c.id, null, config) }
        if (hab != null && tras != null) {
            val hu = hab.huesped?.let { e.huesped(it) }?.let { Mapeo.huesped(e, it, true) }
            VistaCuarto(tras.first, config, 1f, hora, hu, actual = hab, nuevo = c.id)
        }
    }
    val primera = c.accionesNecesarias.first()
    val motivo = posadas.juego.motivoRechazo(e, primera, config)
    BloqueInfo("${puntosAhora} → ${puntosAhora + c.ganancia} puntos. " + if (c.coste == 0) "No cuesta nada." else "Cuesta ${c.coste}; te quedarían ${saldo - c.coste} monedas.")
    BotonHoja(
        if (c.coste == 0) "Ponerlo" else "Ponerlo por ${c.coste} monedas", confirmar, Modifier.fillMaxWidth(),
        habilitado = motivo == null, motivo = motivo,
    )
    BotonHoja("Volver", cerrar, Modifier.fillMaxWidth(), cara = Papel)
}
