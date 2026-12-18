package posadas.juego

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Lote 45: la estrella que falta se calcula sobre la posada entera tras cada cambio, y gana el más barato que llega. */
class EstrellaTest {
    private val cfg = GameConfig()
    private fun inicio() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), AzarSemilla("0"), 0, cfg).estado

    @Test fun cadaGananciaEsLaRealTrasAplicarElCambio() {
        val e = inicio().copy(monedasC = 100_000)
        val plan = assertNotNull(planEstrella(e, cfg))
        assertTrue(plan.cambios.isNotEmpty())
        for (c in plan.cambios.take(12)) {
            var tras = e
            for (a in c.accionesNecesarias) tras = aplicar(tras, a, config = cfg).estado
            assertEquals(c.ganancia, puntosPosada(tras, cfg) - plan.puntos, "${c.tipo} ${c.id} en ${c.habitacion}")
        }
    }

    @Test fun elMejorEsElMasBaratoDeLosQueLlegan() {
        val e = inicio().copy(monedasC = 100_000)
        val plan = assertNotNull(planEstrella(e, cfg))
        val m = assertNotNull(plan.mejor)
        if (plan.alcanza) {
            assertTrue(m.ganancia >= plan.faltan)
            assertTrue(plan.cambios.filter { it.ganancia >= plan.faltan }.all { it.coste >= m.coste })
        }
        // Lo gratis (del almacén) cuesta 0 y lo de la tienda, su precio.
        for (c in plan.cambios.filter { it.tipo == CambioEstrella.Tipo.MUEBLE }) {
            val enAlmacen = (e.almacen[c.id] ?: 0) > 0
            assertEquals(if (enAlmacen) 0 else M.getValue(c.id).precio, c.coste)
        }
    }

    @Test fun conCincoEstrellasNoHayPlan() {
        val e = inicio()
        val cfg5 = cfg.copy(estrellasUmbral = listOf(0, 0, 0, 0))
        assertEquals(null, planEstrella(e, cfg5))
    }
}
