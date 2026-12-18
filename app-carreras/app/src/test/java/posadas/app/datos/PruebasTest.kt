package posadas.app.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import posadas.juego.EstadoPosada

/** Auditoría 3.7: las herramientas de pruebas van en debug y no en la de entrega (se ejecuta en las dos). */
class PruebasTest {
    @Test fun soloEnLaVersionDePruebas() {
        assertEquals(posadas.app.BuildConfig.DEBUG, Pruebas.activas)
    }

    @Test fun enLaDeEntregaLaOtraNoSeSimulaNiSeAdelantanDias() {
        val p = Partida(soyMei = true, posada = EstadoPosada(), diasExtra = 30)
        if (Pruebas.activas) return
        assertNull(Pasos.ellaHastaHoy(p, 40))
        assertEquals(Repositorio.diaDeHoy(p.copy(diasExtra = 0)), Repositorio.diaDeHoy(p))
    }
}
