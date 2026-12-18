package posadas.app.ui.posada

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.DibujoPrenda
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.FilaOpcion
import posadas.app.ui.comp.Hoja
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.Pastilla
import posadas.app.ui.comp.TituloHoja
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Tipo
import posadas.juego.Accion
import posadas.juego.Contenido
import posadas.juego.EstadoPosada
import posadas.juego.Parte
import posadas.juego.Ropa
import posadas.juego.motivoRechazo

/*
 * El armario (GDD 7.3), en el cuarto de la posadera: un espejo con la vista previa y una pestaña
 * por hueco (cabeza y cuello en la v1). Tocar una prenda te la prueba en el espejo; luego te la
 * pones, o la compras y te la pones. La ropa es para gustarse: no cambia nada del juego.
 */

private val PARTES_ROPA = listOf(Parte.CABEZA to "Cabeza", Parte.CUELLO to "Cuello")

/** Las prendas de la v1 que aún no han llegado se enseñan con de dónde vendrán; el resto, no. */
private val PROXIMAS = mapOf(
    "sombrero_paja" to "Llega con tus cordones",
    "pañuelo_lunares" to "Llega con tus cordones",
    "corona_reyes" to "La trae Melchora",
)

@Composable
fun HojaArmario(e: EstadoPosada, pos: PosaderaUi, cerrar: () -> Unit, hacer: (Accion) -> Unit) {
    var hueco by rememberSaveable { mutableStateOf(Parte.CABEZA) }
    var prueba by rememberSaveable { mutableStateOf<String?>(null) }
    val ropa = e.jugadora.ropa
    val puesta = ropa.puesta
    val prendas = Contenido.ROPA.filter { r ->
        r.parte == hueco && (r.id in ropa.tiene || r.id in e.ropaDisponible || r.id in PROXIMAS)
    }.sortedBy { r -> when { r.id in ropa.tiene -> 0; r.id in e.ropaDisponible -> 1; else -> 2 } }
    val probando = prueba?.let { Contenido.ROPA_POR_ID[it] }?.takeIf { it.id in ropa.tiene || it.id in e.ropaDisponible }
    val espejo = (if (probando != null) puesta + (probando.parte to probando.id) else puesta).values.toList()

    Hoja(cerrar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // El espejo: un óvalo de papel con marco de madera.
            Box(
                Modifier.size(112.dp, 136.dp)
                    .background(Papel, RoundedCornerShape(56.dp))
                    .border(4.dp, Miel, RoundedCornerShape(56.dp))
                    .border(2.dp, Linea, RoundedCornerShape(56.dp)),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Chibi(pos.especie, pos.pelaje, pos.cara, 17, Modifier.padding(bottom = 10.dp), alto = 104.dp, ropa = espejo, aspecto = pos.aspecto.copy(complemento = pos.aspecto.complemento.takeIf { espejo.none { r -> posadas.juego.Contenido.ROPA_POR_ID[r]?.parte == posadas.juego.parteComplemento(pos.aspecto.complemento?.substringBefore('-')) } }))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                TituloHoja("El armario de ${pos.nombre}", "Toca una prenda para verla en el espejo. La ropa solo cambia el aspecto.")
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PARTES_ROPA.forEach { (parte, nombre) ->
                Pastilla(fondo = if (parte == hueco) Miel else Papel, onClick = { hueco = parte; prueba = null }) {
                    Text(nombre, style = Tipo.textoFuerte)
                }
            }
        }
        prendas.forEach { r ->
            val tuya = r.id in ropa.tiene
            val llevas = puesta[r.parte] == r.id
            val aLaVenta = r.id in e.ropaDisponible
            val detalle = when {
                llevas -> "La llevas puesta"
                prueba == r.id -> "En prueba"
                tuya -> "Es tuya"
                aLaVenta -> null
                else -> PROXIMAS[r.id]
            }
            FilaOpcion(
                r.nombre, detalle,
                onClick = { prueba = if (prueba == r.id) null else r.id },
                habilitada = tuya || aLaVenta,
                icono = { DibujoPrenda(r.id, 36.dp) },
                derecha = {
                    if (!tuya && aLaVenta) Row(verticalAlignment = Alignment.CenterVertically) {
                        MonedaIcono(16.dp); Spacer(Modifier.width(4.dp)); Text("${r.precio}", style = Tipo.numero)
                    }
                },
            )
        }
        Acciones(e, probando, puesta[hueco], hueco, hacer) { prueba = null }
    }
}

@Composable
private fun Acciones(e: EstadoPosada, r: Ropa?, llevaAhi: String?, hueco: Parte, hacer: (Accion) -> Unit, listo: () -> Unit) {
    val tiene = e.jugadora.ropa.tiene
    when {
        r != null && e.jugadora.ropa.puesta[r.parte] == r.id ->
            BotonHoja("Quitármela", { hacer(Accion.Vestir(r.parte, null)); listo() }, Modifier.fillMaxWidth(), cara = Bandeja)
        r != null && r.id in tiene ->
            BotonHoja("Ponérmela", { hacer(Accion.Vestir(r.parte, r.id)); listo() }, Modifier.fillMaxWidth(), cara = Hierba)
        r != null -> {
            val compra = Accion.ComprarRopa(r.id)
            val motivo = motivoRechazo(e, compra)
            BotonHoja(
                if (motivo == null) "Comprar y poner · ${r.precio} monedas" else "Faltan ${r.precio - e.monedas} monedas",
                { hacer(compra); hacer(Accion.Vestir(r.parte, r.id)); listo() },
                Modifier.fillMaxWidth(), habilitado = motivo == null,
            )
        }
        llevaAhi != null ->
            Etiqueta(if (hueco == Parte.CABEZA) "Toca lo que llevas para quitártelo." else "Toca lo que llevas al cuello para quitártelo.")
    }
}
