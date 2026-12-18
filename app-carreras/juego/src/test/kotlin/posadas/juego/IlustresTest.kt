package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** C5: ilustres de pista, el sillón y las cartas de 5 corazones de los comunes. */
class IlustresTest {
    private val cfg = GameConfig()
    private fun azar(s: String = "i") = AzarSemilla(s)
    private fun inicial() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), azar("0"), 0, cfg).estado
        .let { it.copy(cordones = it.cordones.copy(primeraSalida = true)) }

    /** El primer cuarto con [mueble] puesto. */
    private fun conMueble(e: EstadoPosada, mueble: String): EstadoPosada {
        val h = e.habitaciones.first()
        return e.copy(habitaciones = e.habitaciones.map { if (it.id == h.id) it.copy(muebles = it.muebles + mueble) else it })
    }

    /** Carrera del día [dia] a la hora [hora] de Madrid. */
    private fun carrera(id: String, dia: Int, hora: Int, km: Double, min: Int): Carrera {
        val t = Dias.INICIO.plusDays(dia.toLong()).atTime(hora, 15).atZone(Dias.ZONA).toInstant().toEpochMilli()
        return Carrera(id, t, t + min * 60_000L, (km * 1000).toInt(), min * 60)
    }

    private fun Resultado.trae(id: String) = eventos.any { it is Evento.IlustreLlega && it.ilustre == id }

    @Test fun bartoloVieneAlAtardecerSiHayLuzDeNoche() {
        val luz = M.values.first { it.estilo == Estilo.NOCHE && it.gusto == Gusto.LUZ }.id
        val e = conMueble(inicial(), luz)
        val r = procesarCarrera(e, carrera("a", 1, 18, 3.0, 25), 0.0, azar(), cfg)
        assertTrue(r.trae("bartolo"))
        assertTrue("bartolo" in r.estado.album.ilustres)
        // A mediodía no viene, y sin la luz tampoco.
        assertTrue(procesarCarrera(e, carrera("b", 1, 13, 3.0, 25), 0.0, azar(), cfg).eventos.none { it is Evento.IlustreLlega })
        assertTrue(!procesarCarrera(inicial(), carrera("c", 1, 18, 3.0, 25), 0.0, azar(), cfg).trae("bartolo"))
        // Si ya está en la otra posada, no se repite.
        val ctx = ContextoIlustres(vistosOtra = setOf("bartolo"))
        assertTrue(!procesarCarrera(e, carrera("d", 1, 18, 3.0, 25), 0.0, azar(), cfg, ilustres = ctx).trae("bartolo"))
    }

    @Test fun cayetanoNievesYAbu() {
        val planta = M.values.first { it.estilo == Estilo.BOSQUE && it.gusto == Gusto.PLANTAS }.id
        assertTrue(procesarCarrera(conMueble(inicial(), planta), carrera("a", 1, 12, 3.0, 26), 0.0, azar(), cfg).trae("cayetano"))
        assertTrue(procesarCarrera(conMueble(inicial(), "barreno"), carrera("b", 1, 12, 2.0, 15), 0.0, azar(), cfg,
            ilustres = ContextoIlustres(kmSemana = 5.5)).trae("nieves"))
        assertTrue(procesarCarrera(inicial(), carrera("c", 1, 12, 2.0, 15), 0.0, azar(), cfg,
            ilustres = ContextoIlustres(diaDeLazo = true, limoneroFuera = true)).trae("abu"))
    }

    @Test fun sinCuartoEsperaEnElSillonYEntraAlAbrirse() {
        var e = inicial()
        e = aplicar(e, Accion.Instalar(e.banco.first().id, e.habitaciones.first { it.huesped == null }.id), azar(), cfg).estado
        val cerrada = cfg.copy(habitacionesMax = e.habitaciones.size)
        val r = procesarCarrera(e, carrera("a", 1, 12, 2.0, 15), 0.0, azar(), cerrada,
            ilustres = ContextoIlustres(diaDeLazo = true, limoneroFuera = true))
        val s = assertNotNull(r.estado.sillon)
        assertEquals("abu", s.ilustre)
        assertNull(r.estado.dePaso)
        // Cuando se abre un cuarto, es suyo.
        val abierto = actualizarKmOtra(r.estado, 400.0, cfg).estado
        assertNull(abierto.sillon)
        assertTrue(abierto.banco.any { it.id == "abu" })
    }

    @Test fun losComunesEscribenALos3YALos5YDejanSuRecuerdo() {
        val e = inicial()
        val g = e.banco.first()
        val e2 = e.sumarAmistad(g.id, 95, 0, cfg, mutableListOf())
        assertEquals(listOf(3, 5), e2.album.cartas.filter { it.huesped == g.id }.map { it.numero })
        Contenido.recuerdo(g.especie)?.let { assertEquals(1, e2.almacen[it]) }
    }

    // --- Los 14 del lote 28 y las insignias del lote 30 ---

    @Test fun felixVienePorLaTarde() {
        assertTrue(procesarCarrera(inicial(), carrera("a", 1, 17, 3.0, 25), 0.0, azar(), cfg).trae("felix"))
        assertTrue(!procesarCarrera(inicial(), carrera("b", 1, 10, 3.0, 25), 0.0, azar(), cfg).trae("felix"))
    }

    @Test fun rosarioUnSabadoDeInviernoYAntesQueLosDemas() {
        // El día 3 es el sábado 9 de enero de 2027. A las 17 también valdría Félix: gana la de temporada.
        assertEquals(6, Dias.INICIO.plusDays(3).dayOfWeek.value)
        assertTrue(procesarCarrera(inicial(), carrera("a", 3, 17, 3.0, 25), 0.0, azar(), cfg).trae("rosario"))
        assertTrue(!procesarCarrera(inicial(), carrera("b", 4, 10, 3.0, 25), 0.0, azar(), cfg).trae("rosario"))
    }

    @Test fun comoMuchoUnIlustrePorSemana() {
        // Fase E: Rosario llega el sábado 9; el domingo 10, aunque Félix cumpla su pista, aún no toca.
        val r = procesarCarrera(inicial(), carrera("a", 3, 17, 3.0, 25), 0.0, azar(), cfg)
        assertTrue(r.trae("rosario"))
        assertTrue(!procesarCarrera(r.estado, carrera("b", 4, 17, 3.0, 25), 0.0, azar(), cfg).trae("felix"))
        assertTrue(procesarCarrera(r.estado, carrera("c", 10, 17, 3.0, 25), 0.0, azar(), cfg).trae("felix"))
    }

    @Test fun lasPistasDeLasDos() {
        val km = { ctx: ContextoIlustres, id: String -> procesarCarrera(inicial(), carrera("x$id", 1, 10, 3.0, 25), 0.0, azar(), cfg, ilustres = ctx).trae(id) }
        assertTrue(km(ContextoIlustres(diasDeLazo = 4), "rufina"))
        assertTrue(km(ContextoIlustres(semanasDeLasDos = 6), "anselmo"))
        assertTrue(km(ContextoIlustres(kmSemanaLasDos = 9.5), "mercedes"))
        assertTrue(km(ContextoIlustres(pegatinasDejadas = 3), "blasco"))
        assertTrue(!km(ContextoIlustres(diasDeLazo = 3), "rufina"))
        // Leonor: cien km entre las dos. (Con tantos km se abren cuartos y llega antes Gaspar: cuenta su insignia.)
        assertTrue("leonor" in insignias(procesarCarrera(inicial(), carrera("l", 1, 10, 3.0, 25), 98.0, azar(), cfg).estado))
    }

    @Test fun siYaEstaConLaOtraSeEnciendeTuInsigniaYNoVuelve() {
        val ctx = ContextoIlustres(vistosOtra = setOf("felix"))
        val r = procesarCarrera(inicial(), carrera("a", 1, 17, 3.0, 25), 0.0, azar(), cfg, ilustres = ctx)
        assertTrue(!r.trae("felix"))
        assertTrue(r.eventos.any { it is Evento.InsigniaTambien && it.ilustre == "felix" })
        assertTrue("felix" in insignias(r.estado))
        // Una segunda tarde ya no repite la insignia.
        val r2 = procesarCarrera(r.estado, carrera("b", 2, 17, 3.0, 25), 0.0, azar(), cfg, ilustres = ctx)
        assertTrue(r2.eventos.none { it is Evento.InsigniaTambien })
    }

    @Test fun quienVieneATuPosadaTambienEsTuInsignia() {
        val r = procesarCarrera(inicial(), carrera("a", 1, 17, 3.0, 25), 0.0, azar(), cfg)
        assertTrue("felix" in insignias(r.estado) && "melchora" in insignias(r.estado))
        assertTrue(r.eventos.none { it is Evento.InsigniaTambien })
    }

    @Test fun cadaIlustreTieneSuRegaloYSusCartas() {
        assertEquals(20, Contenido.ILUSTRES.size)
        for (il in Contenido.ILUSTRES) {
            val x = assertNotNull(Contenido.EXCLUSIVO[il.id], il.id)
            assertNotNull(M[x], x)
        }
    }

    private fun tieneFelix(e: EstadoPosada) = e.huespedes.any { it.ilustre == "felix" } || e.sillon?.ilustre == "felix"

    @Test fun unIlustreEnLasDosPosadasSeQuedaEnUnaSola() {
        // Auditoría 3.3: sin conexión, las dos corren por la tarde y a las dos les llega Félix.
        val mei = procesarCarrera(inicial(), carrera("m", 1, 17, 3.0, 25), 0.0, azar(), cfg).estado
        val cris = procesarCarrera(inicial(), carrera("c", 2, 17, 3.0, 25), 0.0, azar(), cfg).estado
        assertTrue(tieneFelix(mei) && tieneFelix(cris))
        // Lo recibió antes Mei: se queda con ella; Cristina libera su sitio. Da igual quién sincronice primero.
        val enMei = resolverIlustresRepetidos(mei, cris, soyMei = true)
        val enCris = resolverIlustresRepetidos(cris, mei, soyMei = false)
        assertTrue(tieneFelix(enMei.estado))
        assertTrue(!tieneFelix(enCris.estado) && enCris.estado.habitaciones.none { it.huesped == "felix" })
        // Las dos conservan la insignia y reciben una postal cada una.
        assertTrue("felix" in insignias(enMei.estado) && "felix" in insignias(enCris.estado))
        for (r in listOf(enMei, enCris)) assertEquals(1, r.estado.album.postales.count { it.tipo == TipoPostal.PISTA_COMPARTIDA && it.huesped == "felix" })
        // Repetirlo no cambia nada ni duplica la postal.
        val otraVez = resolverIlustresRepetidos(enMei.estado, enCris.estado, soyMei = true)
        assertTrue(otraVez.eventos.isEmpty())
        assertEquals(enMei.estado, otraVez.estado)
    }

    @Test fun aIgualDiaSeQuedaEnLaDeMeiYSiYaSeMudoNoHayDosVentanas() {
        val a = procesarCarrera(inicial(), carrera("m", 1, 17, 3.0, 25), 0.0, azar(), cfg).estado
        val b = procesarCarrera(inicial(), carrera("c", 1, 18, 3.0, 25), 0.0, azar(), cfg).estado
        assertTrue(tieneFelix(resolverIlustresRepetidos(a, b, soyMei = true).estado))
        assertTrue(!tieneFelix(resolverIlustresRepetidos(b, a, soyMei = false).estado))
        // Si en una ya se había mudado al costurero, esa va primero: la otra lo libera.
        val mudado = a.copy(huespedes = a.huespedes.filter { it.ilustre != "felix" }, sillon = a.sillon?.takeIf { it.ilustre != "felix" }, habitaciones = a.habitaciones.map { if (it.huesped == "felix") it.copy(huesped = null) else it },
            album = a.album.copy(mudados = listOf("felix")))
        val r = resolverIlustresRepetidos(b, mudado, soyMei = false)
        assertTrue(!tieneFelix(r.estado) && "felix" !in r.estado.album.mudados)
    }
}
