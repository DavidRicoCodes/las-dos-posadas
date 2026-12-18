package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Lote 19: huéspedes únicos que respetan las reglas de mezcla de Astra. */
class AspectoTest {
    private val especies = Contenido.ESPECIES_INICIO + Contenido.ESPECIES_OJAL + Aspectos.ESPECIES_POR_KM.map { it.second }

    @Test fun milSorteosCumplenLasReglas() {
        val vistos = mutableSetOf<String>()
        var raros = 0
        for (i in 0 until 1000) {
            val especie = especies[i % especies.size]
            val gusto = Gusto.entries[i % Gusto.entries.size]
            val rasgo = Contenido.RASGOS[i % Contenido.RASGOS.size]
            val s = Aspectos.sortear("t$i", especie, gusto, rasgo, AzarSemilla("a"), forzarRaro = false, primeraVez = i % 7 == 0)
            val acc = s.accesorios.map { assertNotNull(Aspectos.ACCESORIO[it]) }
            assertTrue(acc.size in 1..2, "$especie: ${s.accesorios}")
            // Siempre una pista del gusto, y lo que lleva le cabe.
            assertEquals(gusto.clave, acc.first().pista)
            acc.forEach { assertTrue(Aspectos.cabe(especie, it), "$especie no puede llevar ${it.id}") }
            if (acc.size == 2) assertTrue(Aspectos.juntos(acc[0], acc[1]), "${acc[0].id} + ${acc[1].id}")
            if (s.raro != null) {
                raros++; assertEquals(Aspectos.PELAJE_RARO, s.pelaje); assertEquals(null, s.marca)
            } else {
                val m = assertNotNull(s.marca)
                assertTrue(Aspectos.marcaVale(especie, m, acc), "$especie con $m y ${s.accesorios}")
                assertTrue(s.pelaje in 0 until Contenido.PELAJES)
            }
            vistos += "$especie|${s.pelaje}|${s.marca}|${s.raro}|${s.accesorios}"
        }
        assertTrue(raros in 20..90, "raros: $raros")
        assertTrue(vistos.size > 600, "combinaciones distintas: ${vistos.size}")
    }

    @Test fun laSextaLlegadaSinRaroLoEs() {
        val s = Aspectos.sortear("x", "erizo", Gusto.LUZ, "musical", AzarSemilla("a"), forzarRaro = true, primeraVez = false)
        assertNotNull(s.raro)
    }

    @Test fun lasEspeciesNuevasLleganConLosKm() {
        val cfg = GameConfig()
        val e = EstadoPosada()
        assertTrue("zorro" !in especiesPosibles(e, cfg))
        val lejos = actualizarKmOtra(e, 400.0, cfg).estado
        assertTrue(Aspectos.ESPECIES_POR_KM.all { it.second in especiesPosibles(lejos, cfg) })
    }
}
