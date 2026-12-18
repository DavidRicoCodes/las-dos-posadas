package posadas.app.datos

import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import posadas.juego.EstadoPosada
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

/** Auditoría 3.4: no confundir «no hay partida» con «no se puede leer», y no perder la última buena. */
class ArchivoPartidaTest {
    @get:Rule val tmp = TemporaryFolder()
    private fun partida(monedas: Long) = Partida(soyMei = true, posada = EstadoPosada(monedasC = monedas))

    @Test fun sinNadaEsNueva() {
        assertEquals(Repositorio.Carga.NUEVA, ArchivoPartida(tmp.root).leer().second)
    }

    @Test fun siLaActualSeEstropeaSeAbreLaAnterior() {
        val a = ArchivoPartida(tmp.root)
        a.guardar(partida(100)); a.guardar(partida(200))
        File(tmp.root, "partida.json").writeText("{roto")
        val (p, c) = a.leer()
        assertEquals(Repositorio.Carga.LISTA, c)
        assertEquals(100L, p!!.posada.monedasC)
    }

    @Test fun siNingunaSeLeeEsIlegibleYNoSeBorra() {
        val a = ArchivoPartida(tmp.root)
        a.guardar(partida(100))
        File(tmp.root, "partida.json").writeText("{roto")
        File(tmp.root, "partida.anterior.json").delete()
        val (p, c) = a.leer()
        assertNull(p)
        assertEquals(Repositorio.Carga.ILEGIBLE, c)
        assertTrue(File(tmp.root, "partida.json").exists() && File(tmp.root, "partida.ilegible.json").exists())
    }

    @Test fun empezarDeCeroNoResucitaLaAnterior() {
        val a = ArchivoPartida(tmp.root)
        a.guardar(partida(100)); a.guardar(partida(200)); a.guardar(null)
        assertEquals(Repositorio.Carga.NUEVA, a.leer().second)
    }
}
