package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** C4 (mejoras del recibidor) y C5 (la bota crece). */
class RecibidorTest {
    private val cfg0 = GameConfig()
    private fun azar(s: String = "r") = AzarSemilla(s)
    private fun inicial() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), azar("i"), 0, cfg0).estado

    /** Posada sin cuartos libres (y sin poder abrir más), con monedas de sobra. */
    private fun llena(): Pair<EstadoPosada, GameConfig> {
        var e = inicial()
        val g = e.banco.first()
        e = aplicar(e, Accion.Instalar(g.id, e.habitaciones.first { it.huesped == null }.id), azar(), cfg0).estado
        val cfg = cfg0.copy(habitacionesMax = e.habitaciones.size)
        return e.copy(monedasC = 500_000, cordones = e.cordones.copy(primeraSalida = true)) to cfg
    }

    private fun carrera(n: Int, dia: Int) = Carrera("c$n", Dias.mediodia(dia), Dias.mediodia(dia), 2500, 900)

    @Test fun laTinajaGuardaMasDias() {
        val (e, cfg) = llena()
        assertEquals(3, diasTarro(e, cfg))
        val t2 = aplicar(e, Accion.Mejorar(Recibidor.TINAJA), azar(), cfg).estado
        assertEquals(4, diasTarro(t2, cfg))
        assertEquals("Primero necesitas la tinaja.", motivoRechazo(e, Accion.Mejorar(Recibidor.TINAJA_LAZO), cfg))
        val t3 = aplicar(t2, Accion.Mejorar(Recibidor.TINAJA_LAZO), azar(), cfg).estado
        assertEquals(5, diasTarro(t3, cfg))
        assertEquals(3, nivelTarro(t3))
        // El lazo sube las tarifas de la noche un 5 %.
        assertTrue(ingresoDiarioC(t3, cfg) > ingresoDiarioC(e, cfg))
        assertEquals("La mejora ya está instalada en el recibidor.", motivoRechazo(t3, Accion.Mejorar(Recibidor.TINAJA), cfg))
    }

    @Test fun elMostradorPagaMasLaPrimeraNoche() {
        val e = inicial().copy(monedasC = 100_000)
        val g = e.banco.first()
        val hab = e.habitaciones.first { it.huesped == null }.id
        val sin = aplicar(e, Accion.Instalar(g.id, hab), azar(), cfg0).eventos.filterIsInstance<Evento.Instalado>().single()
        val conM = aplicar(e, Accion.Mejorar(Recibidor.MOSTRADOR), azar(), cfg0).estado
        val con = aplicar(conM, Accion.Instalar(g.id, hab), azar(), cfg0).eventos.filterIsInstance<Evento.Instalado>().single()
        assertTrue(con.propinaC > sin.propinaC, "${con.propinaC} > ${sin.propinaC}")
    }

    @Test fun butacaDobleYBancoLargo() {
        val (e0, cfg) = llena()
        // La butaca doble pide 4 cuartos; aquí se la regalamos para probarla.
        var e = e0.copy(mejoras = listOf(Recibidor.BUTACA, Recibidor.BANCO_LARGO))
        e = procesarCarrera(e, carrera(1, 1), 0.0, azar("a"), cfg).estado
        e = procesarCarrera(e, carrera(2, 1), 0.0, azar("b"), cfg).estado
        val dos = assertNotNull(e.dePasoDos)
        assertNotNull(e.dePaso)
        // El tercero (al día siguiente: hay tope de llegadas por día) espera en el banco largo.
        val r3 = procesarCarrera(e, carrera(3, 2), 0.0, azar("c"), cfg)
        assertTrue(r3.eventos.any { it is Evento.Llegada && it.destino == Destino.ESPERA })
        e = r3.estado
        assertEquals(1, e.espera.size)
        val esperando = e.espera.first().huesped.id
        // Se puede atender al segundo por su id.
        e = aplicar(e, Accion.AtenderDePaso(null, huesped = dos.huesped.id), azar(), cfg).estado
        assertTrue(e.dePasoDos!!.atendido)
        assertTrue(!e.dePaso!!.atendido)
        // Mañana se van y quien esperaba ocupa una butaca.
        val m = alDia(e, 3, azar(), cfg)
        assertTrue(m.eventos.any { it is Evento.DeLaEspera && it.huesped == esperando && it.destino == Destino.DE_PASO })
        assertTrue(m.estado.espera.isEmpty())
        assertTrue(listOfNotNull(m.estado.dePaso, m.estado.dePasoDos).any { it.huesped.id == esperando })
    }

    @Test fun quienEsperaSigueSuViajeOTomaElCuartoQueSeAbre() {
        val (e0, cfg) = llena()
        var e = e0.copy(mejoras = listOf(Recibidor.BANCO_LARGO))
        e = procesarCarrera(e, carrera(1, 1), 0.0, azar("a"), cfg).estado // a la butaca
        e = procesarCarrera(e, carrera(2, 1), 0.0, azar("b"), cfg).estado // al banco largo
        val w = e.espera.single().huesped
        // Si se abre un cuarto, es suyo.
        val abierto = actualizarKmOtra(e, 400.0, cfg.copy(habitacionesMax = 6))
        assertTrue(abierto.estado.banco.any { it.id == w.id })
        assertTrue(abierto.estado.espera.isEmpty())
        // Si no, a las dos noches sigue su viaje con su postal (el de la butaca sigue ahí: no se fue).
        val tarde = alDia(e.copy(dePaso = e.dePaso!!.copy(llegada = 50)), 3, azar(), cfg)
        assertTrue(tarde.estado.espera.isEmpty())
        assertTrue(tarde.estado.album.postales.any { it.huesped == w.id && it.tipo == TipoPostal.SIGUE_VIAJE })
    }

    @Test fun laBotaCreceConKmEstrellasYObra() {
        val (e0, cfg) = llena()
        assertEquals(1, e0.etapa)
        assertTrue(faltaParaEtapa(e0, cfg)!!.startsWith("quedan"))
        // Con km pero sin estrellas.
        val conKm = e0.copy(cordones = e0.cordones.copy(kmPropios = 25.0))
        if (estrellas(conKm, cfg) < 2) assertEquals("se abre con 2 estrellas", motivoRechazo(conKm, Accion.Ampliar, cfg))
        // Con estrellas (umbral a 0 para la prueba): obra hoy, estreno mañana.
        val cfgFacil = cfg.copy(estrellasUmbral = listOf(0, 0, 0, 0))
        assertNull(motivoRechazo(conKm, Accion.Ampliar, cfgFacil))
        val r = aplicar(conKm, Accion.Ampliar, azar(), cfgFacil)
        assertEquals(conKm.hoy + 1, r.estado.obra)
        assertEquals(conKm.monedasC - 25_000, r.estado.monedasC)
        assertEquals("ya está en obras", motivoRechazo(r.estado, Accion.Ampliar, cfgFacil))
        val m = alDia(r.estado, conKm.hoy + 1, azar(), cfgFacil)
        assertEquals(2, m.estado.etapa)
        assertNull(m.estado.obra)
        assertTrue(m.eventos.any { it == Evento.EtapaNueva(2) })
        // La etapa 2 multiplica las tarifas de la noche.
        assertTrue(ingresoDiarioC(m.estado, cfgFacil) >= ingresoDiarioC(conKm, cfgFacil))
        assertEquals(1.03, multiplicadorNoche(m.estado, cfgFacil), 1e-9)
    }

    /**
     * Auditoría del lote 20, hallazgo 1: un cuarto nuevo y vacío baja la media de encanto, pero no quita
     * la obra que ya estaba ganada. Se prueba con los dos caminos: los km de la otra y una carrera mía.
     */
    @Test fun unCuartoVacioNoQuitaLaObraGanada() {
        val (lleno, cfg) = llena()
        // Un papel en el único cuarto: media 10. El umbral de la 2.ª estrella, justo en esos puntos.
        val e0 = lleno.copy(
            habitaciones = lleno.habitaciones.map { it.copy(papel = "papel_noche") },
            cordones = lleno.cordones.copy(kmPropios = 31.0),
        )
        val p = puntosPosada(e0, cfg)
        assertTrue(p > 0)
        val c = cfg.copy(estrellasUmbral = listOf(p, 101, 101, 101), habitacionesMax = 6)
        assertEquals(2, estrellas(e0, c))
        assertNull(faltaParaEtapa(e0, c))

        // La otra suma km y se abre un cuarto vacío: la media baja, la obra sigue.
        val porLaOtra = actualizarKmOtra(e0, 400.0, c)
        assertTrue(porLaOtra.eventos.any { it is Evento.HabitacionAbierta })
        assertEquals(1, estrellas(porLaOtra.estado, c))
        assertEquals(2, estrellasDePermiso(porLaOtra.estado, c))
        assertNull(faltaParaEtapa(porLaOtra.estado, c))
        assertNull(motivoRechazo(porLaOtra.estado, Accion.Ampliar, c))

        // Lo mismo si el cuarto lo abre una carrera mía (31 → 32 km, como en la auditoría).
        val porMi = procesarCarrera(e0, carrera(9, e0.hoy), 400.0, azar("m"), c)
        assertTrue(estrellasDePermiso(porMi.estado, c) >= 2)
        assertNull(faltaParaEtapa(porMi.estado, c))

        // Sin haberlas tenido nunca, no hay permiso.
        val nunca = e0.copy(habitaciones = e0.habitaciones.map { it.copy(papel = null) })
        assertEquals("se abre con 2 estrellas", faltaParaEtapa(nunca, c))
    }

    @Test fun elMultiplicadorTieneTope() {
        val e = inicial().copy(etapa = 5, mejoras = listOf(Recibidor.TINAJA, Recibidor.TINAJA_LAZO))
        assertEquals(cfg0.topeMultiplicador, multiplicadorNoche(e, cfg0), 1e-9)
    }

    @Test fun conMuchoTiempoEnUnaEtapaPideMenosKm() {
        val e = inicial()
        assertEquals(20.0, siguienteEtapa(e, cfg0)!!.km, 1e-9)
        val tarde = e.copy(hoy = 80)
        val s = siguienteEtapa(tarde, cfg0)!!
        assertTrue(s.kmAyuda)
        assertEquals(20.0 * 2 / 3, s.km, 1e-9)
    }
}
