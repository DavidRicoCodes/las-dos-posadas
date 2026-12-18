package posadas.juego

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Reglas de los cuartos v2 (REVISION-1 §3 y §4.2): huecos con tipo, capas, obra, encanto y deseos nuevos. */
class CuartosTest {
    private val cfg = GameConfig()
    private val azar = AzarSemilla("cuartos")

    /** Melchora (dulce, golosinas) instalada en h1, con 1.000 monedas y todo el catálogo. */
    private fun conMelchora(): EstadoPosada {
        val e = estadoInicial(HuespedInicial.MELCHORA, Jugadora(), azar, 0, cfg).estado
        val r = aplicar(e, Accion.Instalar("melchora", "h1"), azar, cfg).estado
        return r.copy(monedasC = 100000, catalogo = Contenido.MUEBLES.filter { it.pagina != "ilustre" }.map { it.id }.sorted())
    }

    private fun EstadoPosada.hacer(a: Accion): EstadoPosada {
        val r = aplicar(this, a, azar, cfg)
        check(r.eventos.none { it is Evento.Rechazada }) { r.eventos.toString() }
        return r.estado
    }

    private fun EstadoPosada.conDeseo(d: Deseo) = copy(huespedes = huespedes.map { if (it.id == "melchora") it.copy(deseo = d, esperaHasta = 0) else it })

    @Test fun cada_mueble_va_a_su_sitio_y_si_esta_lleno_sale_el_primero() {
        var e = conMelchora()
        e = e.hacer(Accion.Colocar("h1", "lamparita"))
        e = e.hacer(Accion.Colocar("h1", "libros"))          // mesa: solo 1 en nivel 1
        val h = e.habitacion("h1")!!
        assertEquals(listOf("libros"), h.muebles)
        assertEquals(1, e.almacen["lamparita"])
        e = e.hacer(Accion.Colocar("h1", "bombilla"))        // techo: otro sitio, no sale nada
        e = e.hacer(Accion.Colocar("h1", "alfombra"))        // suelo
        assertEquals(setOf("libros", "bombilla", "alfombra"), e.habitacion("h1")!!.muebles.toSet())
        assertEquals(0, huecosLibres(e, "h1", Sitio.MESA, cfg))
        assertEquals(1, huecosLibres(e, "h1", Sitio.PARED, cfg))
    }

    @Test fun el_primer_suelo_no_paga_obra_y_cambiarlo_si() {
        var e = conMelchora()
        val antes = e.monedasC
        e = e.hacer(Accion.Colocar("h1", "piso_tarima"))
        assertEquals(antes - 4000, e.monedasC)
        assertEquals("piso_tarima", e.habitacion("h1")!!.suelo)
        assertEquals(60, obra(e, "h1", "piso_damero", cfg))
        val antes2 = e.monedasC
        e = e.hacer(Accion.Colocar("h1", "piso_damero"))
        assertEquals(antes2 - 9000 - 6000, e.monedasC)
        assertEquals(1, e.almacen["piso_tarima"])
    }

    @Test fun el_encanto_suma_capas_huecos_y_coherencia() {
        val vacio = Habitacion("h1")
        assertEquals(0, encantoDe(vacio, cfg))
        val dulce = Habitacion("h1", papel = "papel_dulce", suelo = "piso_damero", vista = "vista_pasteleria",
            muebles = listOf("lampara_magdalena", "cama_dosel", "tarta", "cojin_lazo", "estante_caramelo"))
        // 3 capas (30) + techo (10) + cama (10) + 3 de 4 huecos libres (22) + todo dulce (20)
        assertEquals(92, encantoDe(dulce, cfg))
        val mezcla = dulce.copy(suelo = "piso_musgo", vista = "vista_mar")
        assertTrue(encantoDe(mezcla, cfg) < encantoDe(dulce, cfg))
    }

    @Test fun encantado_pide_un_cuarto_con_encanto() {
        // Con muchos puntos pero el cuarto casi vacío, se queda en contento.
        var e = conMelchora().copy(huespedes = conMelchora().huespedes.map { it.copy(deseosCumplidos = 3, cumplido = "tarta") })
        e = e.hacer(Accion.Colocar("h1", "tarta"))
        e = e.hacer(Accion.Colocar("h1", "cojin_lazo"))
        e = e.hacer(Accion.Colocar("h1", "lampara_magdalena"))
        val hj = hojitas(e, "melchora", cfg)!!
        assertTrue(hj.puntos >= cfg.umbralEncantado, "puntos ${hj.puntos}")
        assertTrue(hj.encanto < cfg.encantoParaEncantado)
        assertEquals(Cara.CONTENTO, hj.cara)
        e = e.hacer(Accion.Colocar("h1", "papel_dulce")).hacer(Accion.Colocar("h1", "piso_damero")).hacer(Accion.Colocar("h1", "cama_dosel"))
        assertEquals(Cara.ENCANTADO, cara(e, "melchora", cfg))
    }

    @Test fun deseo_de_ambiente_se_cumple_al_completar_el_rincon() {
        var e = conMelchora().conDeseo(Deseo(TipoDeseo.AMBIENTE, gustos = listOf(Gusto.LUZ, Gusto.LECTURA), estilo = Estilo.DULCE))
        assertEquals(listOf("luz" to false, "lectura" to false), progresoDeseo(e, "melchora"))
        e = e.hacer(Accion.Colocar("h1", "lampara_magdalena"))
        assertNotNull(e.huesped("melchora")!!.deseo)
        assertTrue(opcionesDeseo(e, "melchora", cfg).any { it.mueble.id == "estante_caramelo" })
        e = e.hacer(Accion.Colocar("h1", "libros"))
        assertNull(e.huesped("melchora")!!.deseo)
    }

    @Test fun deseo_de_capa_pide_esa_capa_de_su_estilo() {
        var e = conMelchora().conDeseo(Deseo(TipoDeseo.CAPA, sitio = Sitio.PISO, estilo = Estilo.DULCE))
        assertEquals(listOf("piso_damero"), opcionesDeseo(e, "melchora", cfg).map { it.mueble.id })
        e = e.hacer(Accion.Colocar("h1", "piso_tarima"))
        assertNotNull(e.huesped("melchora")!!.deseo)
        e = e.hacer(Accion.CumplirDeseo("melchora", "piso_damero"))
        assertNull(e.huesped("melchora")!!.deseo)
    }

    @Test fun deseo_de_conjunto_pide_papel_suelo_y_tres_muebles() {
        var e = conMelchora().conDeseo(Deseo(TipoDeseo.CONJUNTO, estilo = Estilo.DULCE))
        for (m in listOf("papel_dulce", "piso_damero", "tarta", "cojin_lazo")) e = e.hacer(Accion.Colocar("h1", m))
        assertNotNull(e.huesped("melchora")!!.deseo)
        e = e.hacer(Accion.Colocar("h1", "lampara_magdalena"))
        assertNull(e.huesped("melchora")!!.deseo)
    }

    @Test fun las_capas_nuevas_no_existen_con_las_reglas_del_script() {
        val e = estadoInicial(HuespedInicial.MELCHORA, Jugadora(), azar, 0, GameConfig.LEGADO).estado
        assertFalse(e.catalogo.any { Contenido.MUEBLE.getValue(it).v2 })
        assertTrue(estadoInicial(HuespedInicial.MELCHORA, Jugadora(), azar, 0, cfg).estado.catalogo.contains("piso_tarima"))
    }
}
