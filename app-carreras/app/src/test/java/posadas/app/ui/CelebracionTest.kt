package posadas.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import posadas.juego.Destino
import posadas.juego.Estilo
import posadas.juego.Gusto
import posadas.juego.Evento
import posadas.juego.Huesped

/** Auditoría 3.6: cada carrera con su huésped; varias juntas, una sola página de regreso. */
class CelebracionTest {
    private fun h(id: String, nombre: String) = Huesped(id = id, especie = "zorro", nombre = nombre, pelaje = 0, estilo = Estilo.DULCE, gusto = Gusto.values().first(), rasgo = "", llegada = 0, esperaHasta = 0)

    @Test fun laLlegadaEsLaDeSuCarreraNoLaPrimeraDelLote() {
        val c = Evento.CarreraContada("r1", 3, 5.0, traeHuesped = true)
        // Antes de la carrera, alguien del banco largo pasa a un cuarto: no es el huésped de esta carrera.
        val ev = listOf(Evento.Llegada(h("viejo", "Lía"), Destino.BANCO), c, Evento.Llegada(h("g-r1", "Bruno"), Destino.BANCO))
        assertEquals("Bruno", Momentos.llegadaDe(ev, c)!!.huesped.nombre)
    }

    @Test fun cadaCarreraDeUnLoteTieneLaSuya() {
        val a = Evento.CarreraContada("a", 3, 5.0, true)
        val b = Evento.CarreraContada("b", 4, 5.0, true)
        val ev = listOf(a, Evento.Llegada(h("g-a", "Ana"), Destino.BANCO), b, Evento.Llegada(h("g-b", "Bea"), Destino.DE_PASO))
        assertEquals("Ana", Momentos.llegadaDe(ev, a)!!.huesped.nombre)
        assertEquals("Bea", Momentos.llegadaDe(ev, b)!!.huesped.nombre)
        assertTrue(Momentos.llegadaDe(listOf(Evento.CarreraContada("c", 4, 0.0, false)), Evento.CarreraContada("c", 4, 0.0, false)) == null)
    }

    @Test fun elSubtituloDelRegresoCuentaSalidasYVisitas() {
        assertEquals("Dos salidas, dos visitas", subtituloRegreso(2, 2))
        assertEquals("Tres salidas, una visita", subtituloRegreso(3, 1))
        assertEquals("Dos salidas", subtituloRegreso(2, 0))
        assertEquals("12 salidas, 12 visitas", subtituloRegreso(12, 12))
    }
}
