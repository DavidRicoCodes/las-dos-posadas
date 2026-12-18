package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Lote 30: el costurero de los ilustres, de solar a torre, y las mudanzas. */
class ResidenciaTest {
    private val cfg = GameConfig()
    private fun azar(s: String = "r") = AzarSemilla(s)

    /** Una posada con un ilustre instalado que llegó a 5 corazones el día [casa]. */
    private fun conIlustreDeCasa(casa: Int, costurero: Boolean): EstadoPosada {
        var e = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), azar("0"), 0, cfg).estado
        val g = e.banco.first()
        e = aplicar(e, Accion.Instalar(g.id, e.habitaciones.first { it.huesped == null }.id), azar(), cfg).estado
        e = e.copy(huespedes = e.huespedes.map { if (it.id == g.id) it.copy(ilustre = "felix", nombre = "Félix", diaDeCasa = casa) else it })
        return conJardin(e, EstadoJardin(costurero = if (costurero) 0 else -1))
    }

    @Test fun elSolarSeCompraConLaHuchaUnaSolaVez() {
        val j = EstadoJardin()
        assertTrue(JardinReglas.comprarCosturero(j, 449_00, 3) is Plantado.No)
        val r = JardinReglas.comprarCosturero(j, 500_00, 3) as Plantado.Hecho
        assertEquals(3, r.jardin.costurero)
        assertEquals(50_00, r.huchaC)
        assertTrue(JardinReglas.comprarCosturero(r.jardin, 900_00, 4) is Plantado.No)
    }

    @Test fun crecePorPlantasSegunLasMudanzas() {
        val solar = EstadoJardin()
        val comprado = EstadoJardin(costurero = 5)
        assertEquals(0, JardinReglas.plantaCosturero(solar, 7))
        assertEquals(listOf(1, 1, 2, 2, 3, 3, 4), listOf(0, 5, 6, 10, 11, 19, 20).map { JardinReglas.plantaCosturero(comprado, it) })
    }

    @Test fun conCostureroSeMudaYDejaElCuartoLibre() {
        val e = conIlustreDeCasa(casa = 2, costurero = true)
        val hab = e.habitaciones.first { it.huesped != null }.id
        // Aún no han pasado los días: se queda.
        val antes = mutableListOf<Evento>()
        assertTrue(e.mudanzas(4, cfg, antes).album.mudados.isEmpty())
        val ev = mutableListOf<Evento>()
        val d = e.mudanzas(2 + cfg.diasHastaMudanza, cfg, ev)
        assertEquals(listOf("felix"), d.album.mudados)
        assertNull(d.habitacion(hab)?.huesped)
        assertTrue(d.huespedes.none { it.ilustre == "felix" })
        assertTrue(ev.single() is Evento.Mudanza)
        // Sigue siendo suyo: insignia.
        assertTrue("felix" in insignias(d.copy(album = d.album.copy(ilustres = d.album.ilustres + "felix"))))
    }

    @Test fun sinCostureroNadieSeMuda() {
        val e = conIlustreDeCasa(casa = 2, costurero = false)
        assertTrue(e.mudanzas(30, cfg, mutableListOf()).album.mudados.isEmpty())
    }
}
