package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Las reglas del jardín del lazo (`diseno-juego/jardin-c3.md`). */
class JardinTest {
    private val j0 = EstadoJardin()

    @Test fun elCatalogoTiene25PiezasYTodasConArte() {
        assertEquals(25, JardinReglas.DISENOS.size)
        assertEquals(4, JardinReglas.DISENOS.count { it.papel == PapelJardin.PRODUCTIVA })
        assertEquals(4, JardinReglas.DISENOS.count { it.papel == PapelJardin.FUNCION })
        assertEquals(17, JardinReglas.DISENOS.count { it.papel == PapelJardin.ENCANTO })
    }

    @Test fun elJardinDePartidaNoSePisaYCabe() {
        val vistas = mutableSetOf<Pair<Int, Int>>()
        for (p in j0.piezas) for (c in p.col until p.col + JardinReglas.ancho(p.id)) {
            assertTrue(c in 0 until JardinReglas.COLUMNAS && p.fila in 0 until JardinReglas.FILAS)
            assertTrue(vistas.add(c to p.fila), "casilla ($c, ${p.fila}) dos veces")
        }
    }

    @Test fun plantarCobraDeLaHuchaYOcupaLaCasilla() {
        val r = JardinReglas.plantar(j0, 10_000, "lavanda_macizo", 3, 2, "cristina", 5)
        assertIs<Plantado.Hecho>(r)
        assertEquals(10_000 - 4_000, r.huchaC)
        assertEquals("lavanda_macizo", JardinReglas.en(r.jardin, 3, 2)?.id)
        assertEquals(r.pieza!!.n + 1, r.jardin.siguiente)
    }

    @Test fun sinHuchaNoSePlanta() {
        assertIs<Plantado.No>(JardinReglas.plantar(j0, 3_999, "lavanda_macizo", 3, 2, "mei", 5))
    }

    @Test fun lasCasillasNoSePisanYLasDoblesNoSeSalen() {
        // El banco de partida ocupa (5, 2) y (6, 2).
        assertNotNull(JardinReglas.motivo(j0, 99_999, "seto", 6, 2))
        assertNotNull(JardinReglas.motivo(j0, 99_999, "arco_rosas", 11, 0))
        assertNotNull(JardinReglas.motivo(j0, 99_999, "arco_rosas", 4, 2))
        assertNull(JardinReglas.motivo(j0, 99_999, "arco_rosas", 10, 0))
    }

    @Test fun lasProductivasYLasDeFuncionSonUnicas() {
        val r = JardinReglas.plantar(j0, 99_999, "colmena", 0, 0, "mei", 1) as Plantado.Hecho
        assertNotNull(JardinReglas.motivo(r.jardin, 99_999, "colmena", 2, 0))
        assertNotNull(JardinReglas.motivo(j0, 99_999, "buzon", 2, 0))
        // Las de encanto se repiten.
        val r2 = JardinReglas.plantar(r.jardin, r.huchaC, "margaritas", 3, 0, "mei", 1) as Plantado.Hecho
        assertNull(JardinReglas.motivo(r2.jardin, r2.huchaC, "margaritas", 4, 0))
    }

    @Test fun moverEsGratisYRespetaElSitio() {
        val banco = j0.piezas.first { it.id == "banco_lazo" }
        assertNull(JardinReglas.mover(j0, banco.n, 0, 4)) // ahí está la valla
        val movido = assertNotNull(JardinReglas.mover(j0, banco.n, 6, 2)) // se solapa consigo mismo: vale
        assertEquals(6, movido.piezas.first { it.n == banco.n }.col)
    }

    @Test fun lasProductivasPaganCadaNocheYMasSiEstaRegado() {
        val cfg = GameConfig()
        val sinCorrer = EstadoPosada(hoy = 10, productivasJardin = 2)
        assertEquals(2 * cfg.jardinRentaC, rentaJardinC(sinCorrer, cfg))
        val regada = sinCorrer.copy(carrerasDia = CarrerasDia(dia = 6, n = 1, km = 4.0))
        assertEquals(Math.round(2 * cfg.jardinRentaC * cfg.jardinRiego), rentaJardinC(regada, cfg))
        // A los 7 días se seca, sin castigo: vuelve a la renta base.
        assertEquals(2 * cfg.jardinRentaC, rentaJardinC(regada.copy(hoy = 13), cfg))
    }

    @Test fun laRentaEntraEnElTarroDeNoche() {
        val e = estadoInicial(HuespedInicial.COMUN, Jugadora(), AzarSemilla("j"), 0, GameConfig()).estado
        val antes = noches(e, 1)
        val despues = noches(conJardin(e, (JardinReglas.plantar(j0, 99_999, "colmena", 0, 0, "mei", 0) as Plantado.Hecho).jardin), 1)
        assertEquals(GameConfig().jardinRentaC, despues.tarro.acumuladoC - antes.tarro.acumuladoC)
    }

    private fun noches(e: EstadoPosada, n: Int): EstadoPosada = pasarNoches(e, e.tarro.ultimaNoche + n, AzarSemilla("n"), GameConfig()).estado
}
