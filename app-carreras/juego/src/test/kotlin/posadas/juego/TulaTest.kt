package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** GDD 3.8 y lote 32: Tula duerme tras 21 días (o el doble del hueco mediano) y despierta con la salida. */
class TulaTest {
    private val cfg = GameConfig()
    private fun inicial() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), AzarSemilla("t"), 0, cfg).estado
    private fun carrera(dia: Int) = Carrera("c-$dia", Dias.mediodia(dia), Dias.mediodia(dia), 4000, 1440)
    private fun correr(e: EstadoPosada, dia: Int) = procesarCarrera(e, carrera(dia), 0.0, AzarSemilla("t$dia"), cfg)

    @Test fun duermeALosVeintiunDiasYNoAntes() {
        val e = correr(inicial(), 2).estado
        assertFalse(tulaDuerme(e, 22))
        assertTrue(tulaDuerme(e, 23))
    }

    @Test fun quienSaleCadaQuinceDiasTieneUmbralDeTreinta() {
        var e = inicial()
        for (d in listOf(1, 16, 31, 46)) e = correr(e, d).estado
        assertEquals(30, umbralTula(e))
        assertFalse(tulaDuerme(e, 70))
    }

    @Test fun laSalidaLaDespiertaConPostalYPelajeRaro() {
        val e = correr(inicial(), 2).estado
        val r = correr(e, 40)
        assertTrue(r.eventos.any { it is Evento.TulaDespierta })
        assertEquals(1, despertaresDeTula(r.estado))
        // El que llega con esta salida trae pelaje raro garantizado.
        val llega = r.eventos.filterIsInstance<Evento.Llegada>().firstOrNull()?.huesped
        // Si llega un ilustre, la garantía sigue esperando al siguiente común.
        if (llega != null && llega.ilustre == null) assertTrue(llega.raro != null) else assertTrue(r.estado.sinRaro >= 5)
        // La siguiente salida, ya despierta, no la vuelve a despertar.
        assertFalse(correr(r.estado, 41).eventos.any { it is Evento.TulaDespierta })
    }

    @Test fun enAgostoLaSiestaEsParaLasDos() {
        var e = inicial()
        val agosto = Dias.dia(java.time.LocalDate.of(2027, 7, 31))
        e = correr(e, agosto - 3).estado
        val r = correr(e, agosto + 1)
        assertTrue(r.eventos.filterIsInstance<Evento.TulaDespierta>().single().siesta)
        assertFalse(correr(r.estado, agosto + 2).eventos.any { it is Evento.TulaDespierta })
    }

    @Test fun dosSalidasElMismoDiaUnSoloDespertar() {
        // Auditoría 3.1: 25 días sin salir y dos carreras el mismo día.
        var e = correr(inicial(), 2).estado
        val r1 = procesarCarrera(e, Carrera("a", Dias.mediodia(27), Dias.mediodia(27), 3000, 1100), 0.0, AzarSemilla("x"), cfg)
        val r2 = procesarCarrera(r1.estado, Carrera("b", Dias.mediodia(27) + 3_600_000, Dias.mediodia(27) + 3_600_000, 3000, 1100), 0.0, AzarSemilla("y"), cfg)
        assertEquals(1, r1.eventos.count { it is Evento.TulaDespierta } + r2.eventos.count { it is Evento.TulaDespierta })
        assertEquals(1, despertaresDeTula(r2.estado))
        assertFalse(tulaDuerme(r2.estado, 27))
    }

    @Test fun agostoDosSalidasYUnaAtrasadaUnaSolaSiesta() {
        val a = Dias.dia(java.time.LocalDate.of(2027, 8, 3))
        var e = correr(inicial(), a - 5).estado
        val r1 = correr(e, a)
        val r2 = procesarCarrera(r1.estado, Carrera("a2", Dias.mediodia(a) + 3_600_000, Dias.mediodia(a) + 3_600_000, 3000, 1100), 0.0, AzarSemilla("z"), cfg)
        // Llega tarde una del 1 de agosto: tampoco despierta.
        val r3 = correr(r2.estado, a - 2)
        assertEquals(1, listOf(r1, r2, r3).sumOf { r -> r.eventos.count { it is Evento.TulaDespierta } })
    }

    @Test fun unaCarreraAtrasadaNoLaVuelveADespertar() {
        val e = correr(inicial(), 2).estado
        val r1 = correr(e, 40)
        // Llega después una del día 30 (también tras 21 días de la del 2): Tula ya se despertó el 40.
        val r2 = correr(r1.estado, 30)
        assertEquals(1, despertaresDeTula(r2.estado))
    }
}
