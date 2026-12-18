package posadas.app.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import posadas.juego.Carrera

/** Lo que sube a Firebase de una carrera: lo que «lo ve la otra» no deja, no sale del móvil. */
class CompartirTest {
    private val completa = CarreraGuardada(
        Carrera("hc-1", 0, 1_800_000, 5000, 1800),
        detalle = Detalle(
            velocidad = listOf(Muestra(0, 3f)), pulso = listOf(Muestra(0, 140f)),
            vueltas = listOf(Tramo(0, 300, 1000f)), ruta = listOf(Punto(0, 40.4, -3.7)), pasos = 5000,
        ),
    )

    @Test fun porDefectoNoSalenNiPulsoNiRutaNiParciales() {
        val d = Nube.paraCompartir(completa, MisDatos()).detalle!!
        assertTrue(d.pulso.isEmpty()); assertTrue(d.ruta.isEmpty())
        assertTrue(d.velocidad.isEmpty()); assertTrue(d.vueltas.isEmpty())
        // Lo que no tiene casilla no sale: pasos, cadencia, desnivel, potencia, reloj…
        assertEquals(null, d.pasos)
        assertEquals(5000, Nube.paraCompartir(completa, MisDatos()).carrera.distanciaM)
    }

    @Test fun distanciaYTiempoOcultosNoViajan() {
        val c = Nube.paraCompartir(completa, MisDatos(compartirDistancia = false, compartirTiempo = false)).carrera
        assertEquals(0, c.distanciaM); assertEquals(0, c.tiempoMovS); assertEquals(c.inicio, c.fin)
    }

    @Test fun sinDistanciaNiTiempoTampocoViajanLosParciales() {
        // Lote 40: con las vueltas se podrían deducir la distancia y el tiempo ocultos.
        val d = Nube.paraCompartir(completa, MisDatos(compartirParciales = true, compartirDistancia = false)).detalle!!
        assertTrue(d.velocidad.isEmpty()); assertTrue(d.vueltas.isEmpty())
    }

    @Test fun loCompartidoSale() {
        val m = MisDatos(compartirParciales = true, compartirPulso = true, compartirRuta = true)
        val d = Nube.paraCompartir(completa, m).detalle!!
        assertEquals(1, d.pulso.size); assertEquals(1, d.velocidad.size); assertEquals(1, d.vueltas.size)
        // La ruta no sale nunca, aunque una partida antigua la tuviera encendida (aviso de privacidad).
        assertTrue(d.ruta.isEmpty())
    }

    @Test fun siNoLoVeElla_tampocoLoComparte() {
        // Apagado para mí («lo veo yo» no), aunque el de compartir siga encendido: no sale.
        val m = MisDatos(pulso = false, compartirPulso = true, ruta = false, compartirRuta = true)
        val d = Nube.paraCompartir(completa, m).detalle!!
        assertTrue(d.pulso.isEmpty()); assertTrue(d.ruta.isEmpty())
    }
}
