package posadas.app.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import posadas.juego.Carrera
import posadas.juego.Dias

class AnalisisTest {
    private fun guardada(dia: Int, metros: Int, seg: Int, d: Detalle? = null, id: String = "c$dia") =
        CarreraGuardada(Carrera(id, Dias.mediodia(dia), Dias.mediodia(dia) + seg * 1000L, metros, seg), detalle = d)

    /** Velocidad constante [v] m/s, una muestra por segundo, durante [seg] segundos desde [t0]. */
    private fun constante(v: Float, seg: Int, t0: Int = 0) = List(seg + 1) { Muestra(t0 + it, v) }

    @Test fun parcialesConVelocidadConstante() {
        val p = Analisis.parciales(5100, Detalle(velocidad = constante(3f, 1700)))
        assertEquals(6, p.size)
        p.take(5).forEach { assertEquals(1000, it.metros); assertEquals(333.0, it.seg.toDouble(), 1.5) }
        assertEquals(100, p.last().metros)
        assertEquals(33.0, p.last().seg.toDouble(), 1.5)
    }

    @Test fun lasPausasNoSumanTiempo() {
        // 600 s a 2 m/s, una pausa de 2 minutos sin muestras y otros 400 s.
        val v = constante(2f, 600) + constante(2f, 400, t0 = 720)
        val p = Analisis.parciales(2000, Detalle(velocidad = v))
        assertEquals(2, p.size)
        assertEquals(500.0, p[0].seg.toDouble(), 2.0)
        assertEquals(500.0, p[1].seg.toDouble(), 2.0)
    }

    @Test fun sinDatosNoHayParciales() {
        assertTrue(Analisis.parciales(5000, null).isEmpty())
        assertTrue(Analisis.parciales(5000, Detalle()).isEmpty())
    }

    @Test fun parcialesPorVueltas() {
        val d = Detalle(vueltas = listOf(Tramo(0, 300, 1000f), Tramo(300, 590, 1000f)))
        assertEquals(listOf(300, 290), Analisis.parciales(2000, d).map { it.seg })
    }

    @Test fun zonasDePulso() {
        val z = Analisis.zonas(List(101) { Muestra(it, 150f) }, 200)
        assertEquals(100, z[2])
        assertEquals(100, z.sum())
    }

    @Test fun mejorKmEntreVariasCarreras() {
        // Un km a 4 m/s (250 s) dentro de una carrera de 3 km.
        val v = constante(3f, 333) + constante(4f, 250, t0 = 334) + constante(3f, 333, t0 = 585)
        val rapida = guardada(1, 3000, 918, Detalle(velocidad = v))
        val tranquila = guardada(3, 3000, 1200)
        val r = Analisis.records(listOf(rapida, tranquila))
        assertEquals("c1", r.km1!!.carrera.carrera.id)
        assertTrue(r.km1!!.seg in 245..262)
        assertNull(r.km5)
    }

    @Test fun kmPorSemanaLlevaDoceSemanas() {
        val c = listOf(guardada(0, 3000, 1100), guardada(2, 2000, 700))
        val s = Analisis.kmPorSemana(c, Dias.fecha(3))
        assertEquals(12, s.size)
        assertEquals(5.0, s.last().second, 0.01)
    }

    @Test fun reducirDejaComoMucho240() {
        val r = Analisis.reducir(constante(3f, 3000))
        assertTrue(r.size <= 240)
        assertEquals(3f, r[100].v, 0.001f)
    }
}
