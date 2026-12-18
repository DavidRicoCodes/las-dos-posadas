package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Auditoría del lote 20: hallazgos 3 (el de paso se queda) y 6 (el cuarto que abre la otra). */
class CooperacionTest {
    private val cfg = GameConfig()
    private fun inicial() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), AzarSemilla("c"), 0, cfg).estado

    @Test fun losCuartosQueAbreLaOtraLlevanSuMarca() {
        val e = inicial()
        val r = actualizarKmOtra(e, 120.0, cfg)
        val abiertas = r.eventos.filterIsInstance<Evento.HabitacionAbierta>()
        assertTrue(abiertas.isNotEmpty())
        assertTrue(abiertas.all { it.porLaOtra })
        abiertas.forEach { assertEquals(e.hoy, r.estado.habitacion(it.habitacion)!!.deLaOtra) }
        // Las que ya había siguen siendo tuyas.
        e.habitaciones.forEach { assertNull(r.estado.habitacion(it.id)!!.deLaOtra) }
    }

    @Test fun elDePasoSeQuedaEnElCuartoLibreSinCobrarDosVeces() {
        val base = inicial()
        val g = base.banco.first()
        val conDePaso = base.copy(huespedes = base.huespedes - g, dePaso = DePaso(g, 0, Gusto.LECTURA, atendido = true, atendidoDia = 0, resultado = 1))
        val libre = assertNotNull(conDePaso.habitaciones.firstOrNull { it.huesped == null })
        val r = aplicar(conDePaso, Accion.QuedarseDePaso(libre.id), AzarSemilla("q"), cfg)
        val se = assertNotNull(r.eventos.filterIsInstance<Evento.DePasoSeQueda>().firstOrNull())
        assertEquals(cfg.propinaDePasoOk * 100L, se.propinaC)
        assertNull(r.estado.dePaso)
        assertEquals(g.id, r.estado.habitacion(libre.id)!!.huesped)
        assertTrue(r.estado.residentes.any { it.id == g.id })
        // Ya no puede despedirse mañana con otra propina y otra postal.
        val manana = alDia(r.estado, 2, AzarSemilla("m"), cfg)
        assertTrue(manana.eventos.none { it is Evento.DePasoSeVa })
    }
}
