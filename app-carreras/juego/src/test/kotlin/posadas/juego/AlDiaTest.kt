package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals

/** Auditoría del lote 20, hallazgo 2: el orden de entrada no cambia lo cobrado. */
class AlDiaTest {
    private val cfg = GameConfig()

    private fun conResidente(): EstadoPosada {
        var e = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), AzarSemilla("a"), 0, cfg).estado
        for (g in e.banco) {
            val libre = e.habitaciones.firstOrNull { it.huesped == null } ?: break
            e = aplicar(e, Accion.Instalar(g.id, libre.id), AzarSemilla("i"), cfg).estado
        }
        check(e.residentes.isNotEmpty())
        return e
    }

    private fun carrera(dia: Int) = Carrera("c-$dia", Dias.mediodia(dia), Dias.mediodia(dia), 4000, 1440)

    @Test fun elDiaDeAltaNoSeCobraNingunaNoche() {
        val e = conResidente()
        val r = alDia(e, 0, AzarSemilla("x"), cfg)
        assertEquals(e.tarro.acumuladoC, r.estado.tarro.acumuladoC)
    }

    @Test fun laNocheDeHoySeCobraMananaYSoloUnaVez() {
        val e = conResidente()
        val d1 = alDia(e, 1, AzarSemilla("x"), cfg).estado
        assertEquals(0, d1.tarro.ultimaNoche)
        val otraVez = alDia(d1, 1, AzarSemilla("x"), cfg).estado
        assertEquals(d1.tarro.acumuladoC, otraVez.tarro.acumuladoC)
        assertEquals(1, alDia(d1, 2, AzarSemilla("x"), cfg).estado.tarro.ultimaNoche)
    }

    @Test fun daIgualEntrarPorLaPosadaQuePorLaCarrera() {
        val e = conResidente()
        val azar = { AzarSemilla("mismo") }
        val porPosada = procesarCarrera(alDia(e, 1, azar(), cfg).estado, carrera(1), 0.0, azar(), cfg).estado
        val porCarrera = alDia(procesarCarrera(e, carrera(1), 0.0, azar(), cfg).estado, 1, azar(), cfg).estado
        assertEquals(porPosada.tarro.acumuladoC, porCarrera.tarro.acumuladoC)
        assertEquals(porPosada.tarro.ultimaNoche, porCarrera.tarro.ultimaNoche)
        assertEquals(porPosada.monedasC, porCarrera.monedasC)
        // Y al día siguiente siguen iguales.
        assertEquals(alDia(porPosada, 2, azar(), cfg).estado.tarro.acumuladoC, alDia(porCarrera, 2, azar(), cfg).estado.tarro.acumuladoC)
    }
}
