package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** C5: la fachada decorable que abre cada etapa. */
class FachadaTest {
    private val cfg = GameConfig()
    private fun inicial() = estadoInicial(HuespedInicial.COMUN, Jugadora(), AzarSemilla("f"), 0, cfg).estado.copy(monedasC = 100_000)

    @Test fun cadaEtapaAbreSuSitio() {
        val e = inicial()
        assertEquals("llega con la etapa 2", motivoRechazo(e, Accion.PonerFachada("jardinera_lavanda"), cfg))
        assertNull(Fachada.puesta(e, SitioFachada.JARDINERAS))
        val e2 = e.copy(etapa = 2)
        assertEquals("jardinera_geranios", Fachada.puesta(e2, SitioFachada.JARDINERAS)?.id)
        assertNull(Fachada.puesta(e2, SitioFachada.TOLDO))
        assertNotNull(motivoRechazo(e2, Accion.PonerFachada("toldo_cielo"), cfg))
    }

    @Test fun seCompraUnaVezYSumaALasEstrellas() {
        val e = inicial().copy(etapa = 2)
        val antes = puntosPosada(e, cfg)
        val r = aplicar(e, Accion.PonerFachada("jardinera_lavanda"), AzarSemilla(), cfg)
        assertEquals(e.monedasC - 9_000, r.estado.monedasC)
        assertEquals("jardinera_lavanda", Fachada.puesta(r.estado, SitioFachada.JARDINERAS)?.id)
        assertTrue(puntosPosada(r.estado, cfg) > antes)
        // Volver a la de serie y otra vez a la lavanda no cuesta nada.
        val vuelta = aplicar(r.estado, Accion.PonerFachada("jardinera_geranios"), AzarSemilla(), cfg).estado
        assertEquals(r.estado.monedasC, vuelta.monedasC)
        assertEquals(0, Fachada.decorados(vuelta))
        val otraVez = aplicar(vuelta, Accion.PonerFachada("jardinera_lavanda"), AzarSemilla(), cfg).estado
        assertEquals(r.estado.monedasC, otraVez.monedasC)
        assertEquals("ya está puesta", motivoRechazo(otraVez, Accion.PonerFachada("jardinera_lavanda"), cfg))
    }

    @Test fun sinMonedasNo() {
        val e = inicial().copy(etapa = 5, monedasC = 5_000)
        assertTrue(motivoRechazo(e, Accion.PonerFachada("banderines_feria"), cfg)!!.startsWith("te faltan"))
    }
}
