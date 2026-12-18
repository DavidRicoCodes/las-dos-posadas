package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Auditoría 3.2: los topes diarios (2 salidas, 10 km) se cuentan por la fecha de la actividad. */
class LimitesTest {
    private val cfg = GameConfig()
    private fun inicial() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), AzarSemilla("l"), 0, cfg).estado
    private fun carrera(id: String, dia: Int, km: Double, hora: Int = 12) =
        Carrera(id, Dias.mediodia(dia) + (hora - 12) * 3_600_000L, Dias.mediodia(dia) + (hora - 12) * 3_600_000L + 1_200_000, (km * 1000).toInt(), (km * 400).toInt())
    private fun correr(e: EstadoPosada, c: Carrera) = procesarCarrera(e, c, 0.0, AzarSemilla(c.id), cfg)

    @Test fun unaTerceraSalidaAtrasadaNoSumaNiTraeVisita() {
        var e = inicial()
        for (c in listOf(carrera("d1a", 1, 2.5, 9), carrera("d1b", 1, 2.5, 18), carrera("d2a", 2, 2.5))) e = correr(e, c).estado
        assertEquals(7.5, e.cordones.kmPropios, 1e-9)
        val tarde = correr(e, carrera("d1c", 1, 2.5, 20))
        assertEquals(7.5, tarde.estado.cordones.kmPropios, 1e-9)
        assertFalse(tarde.eventos.any { it is Evento.Llegada || it is Evento.OjalAlcanzado })
    }

    @Test fun enCualquierOrdenSeRespetanLosTopesDeCadaFecha() {
        // Cuentan las dos primeras que se reciben de cada fecha, hasta 10 km; nunca más, llegue cuando llegue.
        val cs = listOf(carrera("a", 1, 6.0, 9), carrera("b", 1, 6.0, 18), carrera("c", 2, 3.0), carrera("d", 1, 2.0, 20))
        for (orden in listOf(cs, cs.reversed(), listOf(cs[2], cs[0], cs[3], cs[1]))) {
            val e = orden.fold(inicial()) { e, c -> correr(e, c).estado }
            val d1 = e.carrerasDias.first { it.dia == 1 }
            assertTrue(d1.n <= 2 && d1.km <= 10.0 + 1e-9)
            assertEquals(d1.km + 3.0, e.cordones.kmPropios, 1e-9)
        }
    }

    @Test fun cercaDeMedianocheCuentaElDiaDeLaSalida() {
        // A las 23:50 del día 1 y a las 00:10 del día 2: cada una en su fecha (hora de Madrid).
        var e = inicial()
        e = correr(e, carrera("x1", 1, 2.0, 9)).estado
        e = correr(e, carrera("x2", 1, 2.0, 18)).estado
        val noche = Carrera("x3", Dias.mediodia(1) + 11 * 3_600_000L + 50 * 60_000L, Dias.mediodia(1) + 12 * 3_600_000L + 10 * 60_000L, 3000, 1200)
        val r = correr(e, noche)
        assertEquals(4.0, r.estado.cordones.kmPropios, 1e-9)
        val madrugada = Carrera("x4", Dias.mediodia(2) - 11 * 3_600_000L - 50 * 60_000L, Dias.mediodia(2) - 11 * 3_600_000L, 3000, 1200)
        assertEquals(7.0, correr(r.estado, madrugada).estado.cordones.kmPropios, 1e-9)
    }

    @Test fun unaActividadCorregidaNoSeVuelveAContar() {
        // Si la fuente corrige una actividad ya importada (mismo id, otra distancia), se queda la primera.
        val e = correr(inicial(), carrera("c1", 1, 3.0)).estado
        val r = correr(e, carrera("c1", 1, 5.0))
        assertEquals(3.0, r.estado.cordones.kmPropios, 1e-9)
        assertEquals(0, r.eventos.size)
    }
}
