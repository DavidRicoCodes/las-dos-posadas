package posadas.juego

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Auditoría 7.1: una compra se puede deshacer justo después, y solo esa. */
class TiendaTest {
    private val cfg = GameConfig()
    private fun conMonedas() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), AzarSemilla("0"), 0, cfg).estado
        .let { it.copy(monedasC = 100_000) }

    @Test fun deshacerLaCompraDevuelveTodo() {
        val e0 = conMonedas()
        val m = comprables(e0).first { it.id !in e0.coleccion }
        val c = aplicar(e0, Accion.Comprar(m.id), config = cfg).estado
        assertEquals(e0.monedasC - m.precio * 100L, c.monedasC)
        val d = aplicar(c, Accion.Devolver(m.id), config = cfg)
        assertEquals(e0.monedasC, d.estado.monedasC)
        assertEquals(e0.almacen[m.id], d.estado.almacen[m.id])
        assertEquals(e0.coleccion, d.estado.coleccion)
        // Dos veces, no: la segunda se rechaza.
        assertNotNull(motivoRechazo(d.estado, Accion.Devolver(m.id)))
    }

    @Test fun otraAccionOlvidaLaUltimaCompra() {
        val e0 = conMonedas()
        val m = comprables(e0).first()
        val c = aplicar(e0, Accion.Comprar(m.id), config = cfg).estado
        val tras = aplicar(c, Accion.Recoger, config = cfg).estado
        assertNull(tras.ultimaCompra)
        assertNotNull(motivoRechazo(tras, Accion.Devolver(m.id)))
    }
}
