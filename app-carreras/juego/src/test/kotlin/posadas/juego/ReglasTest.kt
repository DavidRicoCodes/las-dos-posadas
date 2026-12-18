package posadas.juego

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Un test por regla y número de GDD 19.1. */
class ReglasTest {
    private val cfg = GameConfig.LEGADO
    private val azar = AzarSemilla("test")

    // Estos tests son de las reglas del script: las funciones del motor, con GameConfig.LEGADO por defecto.
    private fun estadoInicial(h: HuespedInicial, j: Jugadora = Jugadora(), az: Azar = AzarSemilla(), dia: Int = 0, config: GameConfig = cfg) = posadas.juego.estadoInicial(h, j, az, dia, config)
    private fun aplicar(e: EstadoPosada, a: Accion, az: Azar = AzarSemilla(), config: GameConfig = cfg) = posadas.juego.aplicar(e, a, az, config)
    private fun procesarCarrera(e: EstadoPosada, c: Carrera, kmOtra: Double, az: Azar, config: GameConfig = cfg) = posadas.juego.procesarCarrera(e, c, kmOtra, az, config)
    private fun pasarNoches(e: EstadoPosada, hasta: Int, az: Azar, config: GameConfig = cfg) = posadas.juego.pasarNoches(e, hasta, az, config)
    private fun actualizarKmOtra(e: EstadoPosada, km: Double, config: GameConfig = cfg) = posadas.juego.actualizarKmOtra(e, km, config)
    private fun caraSi(e: EstadoPosada, g: String, h: String, c: Cambio = Cambio.Ninguno, config: GameConfig = cfg) = posadas.juego.caraSi(e, g, h, c, config)
    private fun hojitas(e: EstadoPosada, g: String, config: GameConfig = cfg) = posadas.juego.hojitas(e, g, config)
    private fun cara(e: EstadoPosada, g: String, config: GameConfig = cfg) = posadas.juego.cara(e, g, config)
    private fun puntos(e: EstadoPosada, g: String, config: GameConfig = cfg) = posadas.juego.puntos(e, g, config)
    private fun tarifaC(e: EstadoPosada, g: String, config: GameConfig = cfg) = posadas.juego.tarifaC(e, g, config)
    private fun huecosLibres(e: EstadoPosada, h: String, config: GameConfig = cfg) = posadas.juego.huecosLibres(e, h, config)
    private fun opcionesDeseo(e: EstadoPosada, g: String, config: GameConfig = cfg) = posadas.juego.opcionesDeseo(e, g, config)

    // ------------------------------------------------------------------ ayudas
    private fun carrera(id: String, dia: Int, km: Double, minutos: Double = km * 6) =
        Carrera(id, Dias.mediodia(dia), Dias.mediodia(dia) + 3_600_000, Math.round(km * 1000).toInt(), Math.round(minutos * 60).toInt())

    private fun inicial(fav: Estilo = Estilo.DULCE, h: HuespedInicial = HuespedInicial.MELCHORA) =
        estadoInicial(h, Jugadora(Posadera(estiloFavorito = fav)), azar).estado

    /** Melchora instalada en h1, con su 1.er deseo. */
    private fun conMelchora(): EstadoPosada = aplicar(inicial(), Accion.Instalar("melchora", "h1")).estado

    private fun EstadoPosada.ok(a: Accion): EstadoPosada {
        val r = aplicar(this, a, azar)
        assertTrue(r.eventos.none { it is Evento.Rechazada }, "rechazada: ${r.eventos}")
        return r.estado
    }

    private fun EstadoPosada.g(id: String) = huesped(id)!!

    /** Un huésped de prueba residente en [hab]. */
    private fun EstadoPosada.conResidente(id: String, hab: String, estilo: Estilo, gusto: Gusto, amistad: Int = 0): EstadoPosada {
        val g = Huesped(id, "erizo", "Prueba", 0, estilo, gusto, "golosa", estado = EstadoHuesped.RESIDENTE, llegada = 0, esperaHasta = 99, amistad = amistad)
        val e = if (habitacion(hab) == null) copy(habitaciones = habitaciones + Habitacion(hab)) else this
        return e.copy(huespedes = e.huespedes + g).conHabitacion(e.habitacion(hab)!!.copy(huesped = id))
    }

    // ------------------------------------------------------------------ onboarding
    @Test fun bienvenida_150_monedas_hab1_y_pagina_favorita() {
        val e = inicial(Estilo.BOSQUE)
        assertEquals(15000, e.monedasC)
        assertEquals(listOf("h1"), e.habitaciones.map { it.id })
        assertTrue("bosque_1" in e.paginas && "farol_seta" in e.catalogo && "candil" !in e.catalogo)
        assertEquals(2, e.cordones.ojal)
    }

    @Test fun melchora_dulce_golosinas_pide_el_tarro_de_galletas() {
        val e = inicial()
        assertEquals(listOf("melchora"), e.banco.map { it.id })
        val m = e.g("melchora")
        assertEquals(Estilo.DULCE, m.estilo); assertEquals(Gusto.GOLOSINAS, m.gusto)
        val r = aplicar(e, Accion.Instalar("melchora", "h1"))
        assertEquals(Deseo.concreto("galletas"), r.estado.g("melchora").deseo)
        assertEquals(1200, r.estado.monedasC - e.monedasC) // 1.ª noche doble, a gusto
    }

    @Test fun cristina_recibe_un_comun() {
        val e = inicial(h = HuespedInicial.COMUN)
        val g = e.banco.single()
        assertNull(g.ilustre)
        assertTrue(g.especie in cfg.especiesComunes && g.estilo in cfg.estilosV1)
    }

    // ------------------------------------------------------------------ carreras
    @Test fun cuenta_con_1_km_o_10_minutos() {
        val e = inicial()
        assertTrue(procesarCarrera(e, carrera("a", 0, 0.8, 9.0), 0.0, azar).eventos.any { it is Evento.CarreraDescartada })
        val r = procesarCarrera(e, carrera("b", 0, 0.8, 11.0), 0.0, azar)
        assertEquals(0.8, r.estado.cordones.kmPropios, 1e-9)
        assertTrue(procesarCarrera(e, carrera("c", 0, 1.0, 7.0), 0.0, azar).eventos.any { it is Evento.Llegada })
    }

    @Test fun se_descarta_ritmo_de_menos_de_3_min_km() {
        val r = procesarCarrera(inicial(), carrera("a", 0, 5.0, 14.0), 0.0, azar)
        assertTrue(r.eventos.any { it is Evento.CarreraDescartada })
        assertEquals(0.0, r.estado.cordones.kmPropios)
    }

    @Test fun tope_8_km_por_carrera_y_10_por_dia() {
        var e = procesarCarrera(inicial(), carrera("a", 1, 12.0), 0.0, azar).estado
        assertEquals(8.0, e.cordones.kmPropios, 1e-9)
        e = procesarCarrera(e, carrera("b", 1, 5.0), 0.0, azar).estado
        assertEquals(10.0, e.cordones.kmPropios, 1e-9)
        e = procesarCarrera(e, carrera("c", 2, 3.0), 0.0, azar).estado
        assertEquals(13.0, e.cordones.kmPropios, 1e-9)
    }

    @Test fun solo_2_carreras_al_dia_traen_huesped() {
        var e = inicial()
        val llegadas = (1..3).sumOf { i ->
            val r = procesarCarrera(e, carrera("r$i", 1, 2.0), 0.0, azar)
            e = r.estado
            r.eventos.count { it is Evento.Llegada }
        }
        assertEquals(2, llegadas)
        assertEquals(4.0, e.cordones.kmPropios, 1e-9)
    }

    @Test fun nada_antes_del_6_de_enero_y_sin_duplicados() {
        val e = inicial()
        val antes = Carrera("x", Dias.mediodia(-1), Dias.mediodia(-1), 5000, 1800)
        assertTrue(procesarCarrera(e, antes, 0.0, azar).eventos.any { it is Evento.CarreraDescartada })
        val r = procesarCarrera(e, carrera("d", 0, 3.0), 0.0, azar)
        val r2 = procesarCarrera(r.estado, carrera("d", 0, 3.0), 0.0, azar)
        assertEquals(r.estado, r2.estado)
        assertTrue(r2.eventos.isEmpty())
    }

    // ------------------------------------------------------------------ cordones y ojales
    @Test fun cordones_tus_km_mas_un_cuarto_de_los_de_la_otra() {
        val e = procesarCarrera(inicial(), carrera("a", 0, 4.0), 8.0, azar).estado
        assertEquals(6.0, kmCordones(e), 1e-9)
        assertEquals(3, e.habitaciones.size) // 1.ª salida (h2) y 6 km (h3)
    }

    @Test fun primera_salida_abre_la_habitacion_2_mida_lo_que_mida() {
        val r = procesarCarrera(inicial(), carrera("a", 0, 1.0), 0.0, azar)
        assertEquals(listOf("h1", "h2"), r.estado.habitaciones.map { it.id })
        // el cuarto ya es para él: va al banco
        assertEquals(Destino.BANCO, r.eventos.filterIsInstance<Evento.Llegada>().single().destino)
    }

    @Test fun tabla_de_ojales_de_la_v1() {
        var e = procesarCarrera(inicial(), carrera("a", 0, 1.0), 0.0, azar).estado
        fun hasta(km: Double): List<Evento> {
            val r = actualizarKmOtra(e, (km - e.cordones.kmPropios) / cfg.ayudaPareja)
            e = r.estado
            return r.eventos
        }
        hasta(6.0); assertEquals(3, e.habitaciones.size)
        assertTrue(hasta(10.0).any { it is Evento.PaginaParaElegir })
        assertEquals(listOf(Estilo.BOSQUE, Estilo.HUERTA), paginasElegibles(e))
        e = e.ok(Accion.ElegirPagina(Estilo.HUERTA)); assertTrue("candil" in e.catalogo)
        hasta(14.0); assertEquals(4, e.habitaciones.size)
        hasta(18.0); assertTrue("sombrero_paja" in e.ropaDisponible && "pañuelo_lunares" in e.ropaDisponible)
        hasta(22.0); assertEquals(1, e.cordones.paginasPorElegir)
        hasta(27.0); assertEquals(listOf("cordon_menta", "cordon_lavanda"), e.exteriorDisponible)
        hasta(32.0); assertEquals(5, e.habitaciones.size)
        assertTrue(hasta(38.0).any { it is Evento.PremioGuardado }) // «llega en la próxima versión»
        assertTrue("permiso:2" in e.cordones.guardados)
        hasta(70.0); assertEquals(6, e.habitaciones.size)
        assertNull(kmParaSiguienteHabitacion(e))
    }

    @Test fun km_para_la_siguiente_habitacion() {
        val e = procesarCarrera(inicial(), carrera("a", 0, 2.8), 0.0, azar).estado
        assertEquals(3.2, kmParaSiguienteHabitacion(e)!!, 1e-9)
        assertEquals(0.0, kmParaSiguienteHabitacion(inicial())!!)
    }

    // ------------------------------------------------------------------ llegadas
    @Test fun llegada_banco_de_paso_o_sigue() {
        var e = conMelchora()
        // 1.ª salida: abre h2, al banco
        var r = procesarCarrera(e, carrera("a", 1, 2.0), 0.0, azar); e = r.estado
        assertEquals(Destino.BANCO, r.eventos.filterIsInstance<Evento.Llegada>().single().destino)
        assertFalse(hayCuartoLibre(e)) // h2 reservado para el del banco
        r = procesarCarrera(e, carrera("b", 1, 1.5), 0.0, azar); e = r.estado
        assertEquals(Destino.DE_PASO, r.eventos.filterIsInstance<Evento.Llegada>().single().destino)
        r = procesarCarrera(e, carrera("c", 2, 1.0), 0.0, azar); e = r.estado
        assertEquals(Destino.SIGUE, r.eventos.filterIsInstance<Evento.Llegada>().single().destino)
        assertEquals(TipoPostal.SIGUE_VIAJE, e.album.postales.last().tipo)
    }

    @Test fun las_especies_que_no_estan_en_el_album_pesan_x4() {
        val vistos = mutableListOf<Pair<Any?, Int>>()
        val espia = object : Azar by azar {
            override fun <T> elegir(clave: String, opciones: List<T>, pesos: List<Int>?): T {
                if (clave.endsWith("especie")) vistos += opciones.zip(pesos!!)
                return azar.elegir(clave, opciones, pesos)
            }
        }
        val e = inicial().copy(album = Album(especies = listOf("erizo")))
        procesarCarrera(e, carrera("a", 0, 2.0), 0.0, espia)
        assertEquals(1, vistos.toMap()["erizo"]); assertEquals(4, vistos.toMap()["liebre"])
    }

    @Test fun en_la_v1_solo_bosque_huerta_y_dulce() {
        var e = inicial()
        repeat(12) { i -> e = procesarCarrera(e, carrera("r$i", i, 1.5), 0.0, AzarSemilla("v1-$i")).estado }
        val estilos = (e.huespedes + listOfNotNull(e.dePaso?.huesped)).map { it.estilo }.toSet()
        assertTrue(cfg.estilosV1.containsAll(estilos))
    }

    // ------------------------------------------------------------------ instalarse
    @Test fun instalarse_paga_la_primera_noche_doble_12_17_22() {
        val e0 = inicial().copy(monedasC = 0)
        assertEquals(1200, aplicar(e0, Accion.Instalar("melchora", "h1")).estado.monedasC)
        // contento: 5 puntos (luz, 3 muebles, 3 de su estilo dulce)
        val e1 = e0.conHabitacion(e0.habitacion("h1")!!.copy(muebles = listOf("lampara_magdalena", "cojin_lazo", "galletas")))
        assertEquals(1700, aplicar(e1, Accion.Instalar("melchora", "h1")).estado.monedasC)
        // encantado: comodidad 4 + estilo 3 + gusto 2 + encanto 1 + se siente en casa 1 = 11
        val e2 = e0.conHabitacion(Habitacion("h1", nivel = 3, papel = "papel_dulce", muebles = listOf("lampara_magdalena", "cojin_lazo", "tarta", "galletas", "roscon")))
            .let { it.conHuesped(it.huesped("melchora")!!.copy(deseosCumplidos = 1)) }
        assertEquals(Cara.ENCANTADO, caraSi(e2, "melchora", "h1"))
        assertEquals(2200, aplicar(e2, Accion.Instalar("melchora", "h1")).estado.monedasC)
    }

    @Test fun elige_su_cuarto_con_la_cara_de_cada_uno() {
        val e = inicial()
        val e2 = e.copy(habitaciones = e.habitaciones + Habitacion("h2", muebles = listOf("lampara_magdalena", "cojin_lazo", "galletas")))
        assertEquals(Cara.A_GUSTO, caraSi(e2, "melchora", "h1"))
        assertEquals(Cara.CONTENTO, caraSi(e2, "melchora", "h2"))
    }

    // ------------------------------------------------------------------ de paso
    @Test fun de_paso_cumplido_20_y_se_va_a_la_manana_siguiente() {
        var e = conMelchora().let { it.copy(dePaso = DePaso(it.g("melchora").copy(id = "p", gusto = Gusto.LUZ), 3, Gusto.LUZ), hoy = 3, tarro = Tarro(0, 2)) }
        e = e.alAlmacen("lamparita")
        e = e.ok(Accion.AtenderDePaso("lamparita"))
        assertEquals(1, e.almacen["lamparita"]) // prestado: vuelve
        val r = pasarNoches(e, 3, azar)
        assertNotNull(r.estado.dePaso) // aún esta noche
        val r2 = pasarNoches(r.estado, 4, azar)
        assertNull(r2.estado.dePaso)
        assertEquals(2000L, r2.eventos.filterIsInstance<Evento.DePasoSeVa>().single().propinaC)
        assertEquals(TipoPostal.DE_PASO, r2.estado.album.postales.last().tipo)
    }

    @Test fun de_paso_sin_atender_8_tras_su_segunda_noche_y_comprar_queda_en_almacen() {
        val base = conMelchora().let { it.copy(dePaso = DePaso(it.g("melchora").copy(id = "p"), 3, Gusto.LECTURA), hoy = 3, tarro = Tarro(0, 2)) }
        val r = pasarNoches(base, 5, azar)
        assertEquals(800L, r.eventos.filterIsInstance<Evento.DePasoSeVa>().single().propinaC)
        val comprado = base.ok(Accion.AtenderDePaso("libros", comprar = true))
        assertEquals(1, comprado.almacen["libros"])
        assertEquals(base.monedasC - 3000, comprado.monedasC)
        assertTrue(aplicar(base, Accion.AtenderDePaso("cojin", comprar = true)).eventos.any { it is Evento.Rechazada })
    }

    // ------------------------------------------------------------------ deseos
    @Test fun secuencia_de_deseos_y_esperas() {
        var e = conMelchora().copy(monedasC = 1_000_000)
        assertEquals(Deseo.concreto("galletas"), e.g("melchora").deseo)
        e = e.ok(Accion.CumplirDeseo("melchora", "galletas"))
        assertEquals(1, e.g("melchora").esperaHasta) // el 2.º, al día siguiente
        e = pasarNoches(e, 1, azar).estado
        assertEquals(Deseo.abierto(Gusto.GOLOSINAS, Estilo.DULCE), e.g("melchora").deseo)
        e = e.ok(Accion.RecibirRegalo("roscon")).ok(Accion.CumplirDeseo("melchora", "roscon")) // del almacén
        assertEquals(2, e.g("melchora").esperaHasta)
        e = pasarNoches(e, 2, azar).estado
        val d3 = e.g("melchora").deseo!!
        assertEquals(TipoDeseo.CONCRETO, d3.tipo)
        assertEquals(Estilo.DULCE, M.getValue(d3.item!!).estilo)
        assertFalse(d3.item in e.habitacion("h1")!!.muebles)
        e = e.ok(Accion.CumplirDeseo("melchora", d3.item!!, hueco = 0))
        assertEquals(2 + cfg.esperaDeseo, e.g("melchora").esperaHasta) // los demás, 5 días
        e = pasarNoches(e, 6, azar).estado
        assertNull(e.g("melchora").deseo)
        e = pasarNoches(e, 7, azar).estado
        assertEquals(TipoDeseo.ABIERTO, e.g("melchora").deseo!!.tipo)
    }

    @Test fun el_primer_deseo_es_de_su_gusto_y_de_90_o_menos() {
        val e = inicial(Estilo.BOSQUE).conResidente("x", "h1", Estilo.HUERTA, Gusto.LUZ)
        val g = e.g("x").copy(n = 0, deseo = null)
        val ev = mutableListOf<Evento>()
        val e2 = e.nuevoDeseo(g, AzarSemilla("1"), cfg, ev)
        val m = M.getValue(e2.g("x").deseo!!.item!!)
        assertEquals(Gusto.LUZ, m.gusto); assertTrue(m.precio <= 90)
    }

    @Test fun el_quinto_deseo_es_una_de_las_2_piezas_mas_caras_de_su_estilo() {
        val e = inicial(Estilo.DULCE).conResidente("x", "h1", Estilo.DULCE, Gusto.TEXTIL)
        val ev = mutableListOf<Evento>()
        val e2 = e.nuevoDeseo(e.g("x").copy(n = 4), AzarSemilla("5"), cfg, ev)
        assertTrue(e2.g("x").deseo!!.item in setOf("papel_dulce", "lampara_magdalena"))
    }

    @Test fun cumplir_25_y_5_y_abierto_de_su_estilo_40_y_8() {
        val e = conMelchora().copy(monedasC = 100_000)
        val e1 = e.ok(Accion.CumplirDeseo("melchora", "galletas"))
        assertEquals(e.monedasC - 3000 + 2500, e1.monedasC)
        assertEquals(5, e1.g("melchora").amistad)
        assertEquals("galletas", e1.g("melchora").cumplido)
        val ab = e1.conHuesped(e1.g("melchora").copy(deseo = Deseo.abierto(Gusto.LUZ, Estilo.DULCE), esperaHasta = 0))
        val e2 = ab.ok(Accion.CumplirDeseo("melchora", "lampara_magdalena"))
        assertEquals(ab.monedasC - 9000 + 4000, e2.monedasC)
        assertEquals(13, e2.g("melchora").amistad)
        val e3 = ab.ok(Accion.CumplirDeseo("melchora", "lamparita"))
        assertEquals(ab.monedasC - 3000 + 2500, e3.monedasC)
    }

    @Test fun colocar_lo_que_pidio_cumple_el_deseo() {
        val e = conMelchora().ok(Accion.Colocar("h1", "galletas"))
        assertNull(e.g("melchora").deseo)
        assertEquals(1, e.g("melchora").deseosCumplidos)
    }

    // ------------------------------------------------------------------ felicidad
    @Test fun lo_que_pidio_3_puntos_y_como_minimo_contento() {
        val e = conMelchora().ok(Accion.Colocar("h1", "galletas"))
        val h = hojitas(e, "melchora")!!
        assertEquals(3, h.loQuePidio)
        assertEquals(Cara.CONTENTO, h.cara) // 3 + gusto 1 + casa 1 = 5
        val sin = e.ok(Accion.Quitar("h1", 0))
        assertEquals(Cara.A_GUSTO, cara(sin, "melchora"))
        // el suelo: aunque tuviera menos de 5 puntos, con lo que pidió es contento
        val pocos = e.conHuesped(e.g("melchora").copy(deseosCumplidos = 0, gusto = Gusto.LUZ))
        assertEquals(3, puntos(pocos, "melchora"))
        assertEquals(Cara.CONTENTO, cara(pocos, "melchora"))
    }

    @Test fun lo_suyo_estilo_max_3_y_gusto_max_2() {
        val e = inicial().conResidente("x", "h1", Estilo.DULCE, Gusto.GOLOSINAS)
            .let { it.conHabitacion(Habitacion("h1", nivel = 3, papel = "papel_dulce", muebles = listOf("cojin_lazo", "tarta", "roscon", "galletas"), huesped = "x")) }
        assertEquals(3 + 2, hojitas(e, "x")!!.loSuyo)
    }

    @Test fun comodidad_luz_y_3_muebles_y_se_siente_en_casa_1_y_3() {
        var e = inicial().conResidente("x", "h1", Estilo.BOSQUE, Gusto.LECTURA)
        e = e.conHabitacion(e.habitacion("h1")!!.copy(muebles = listOf("lamparita", "cojin", "maceta")))
        assertEquals(2, hojitas(e, "x")!!.comodidad)
        assertEquals(0, hojitas(e, "x")!!.sorpresas)
        e = e.conHuesped(e.g("x").copy(deseosCumplidos = 1))
        assertEquals(1, hojitas(e, "x")!!.sorpresas)
        e = e.conHuesped(e.g("x").copy(deseosCumplidos = 3))
        assertEquals(2, hojitas(e, "x")!!.sorpresas)
    }

    @Test fun caras_y_tarifas_6_8_4_10_8_y_amistad_1_2_3() {
        assertEquals(600, cfg.tarifaC(Cara.A_GUSTO)); assertEquals(840, cfg.tarifaC(Cara.CONTENTO)); assertEquals(1080, cfg.tarifaC(Cara.ENCANTADO))
        assertEquals(Cara.A_GUSTO, caraDePuntos(4, cfg)); assertEquals(Cara.CONTENTO, caraDePuntos(5, cfg))
        assertEquals(Cara.CONTENTO, caraDePuntos(10, cfg)); assertEquals(Cara.ENCANTADO, caraDePuntos(11, cfg))
        val e = conMelchora()
        val r = pasarNoches(e, 0, azar)
        assertEquals(600, r.estado.tarro.acumuladoC)
        assertEquals(1, r.estado.g("melchora").amistad)
        val c = e.ok(Accion.CumplirDeseo("melchora", "galletas"))
        val r2 = pasarNoches(c, 0, azar)
        assertEquals(840, r2.estado.tarro.acumuladoC)
        assertEquals(5 + 2, r2.estado.g("melchora").amistad)
    }

    // ------------------------------------------------------------------ noche y tarro
    @Test fun el_tarro_guarda_3_dias_y_lo_que_rebosa_va_a_la_hucha() {
        val e = conMelchora()
        val r = pasarNoches(e, 4, azar) // 5 noches a gusto
        assertEquals(1800, r.estado.tarro.acumuladoC)
        assertEquals(1200, r.aHuchaC)
        assertEquals(2, r.eventos.count { it is Evento.TarroRebosa })
    }

    @Test fun recoger_90_para_ti_y_10_a_la_hucha() {
        val e = pasarNoches(conMelchora(), 2, azar).estado
        val r = aplicar(e, Accion.Recoger)
        assertEquals(e.monedasC + 1620, r.estado.monedasC)
        assertEquals(180, r.aHuchaC)
        assertEquals(0, r.estado.tarro.acumuladoC)
    }

    @Test fun pasar_noches_dos_veces_no_cobra_dos_veces() {
        val r = pasarNoches(conMelchora(), 3, azar)
        assertEquals(r.estado, pasarNoches(r.estado, 3, azar).estado)
    }

    @Test fun corazones_de_un_ilustre_una_carta_por_corazon_y_su_exclusivo() {
        val e = conMelchora()
        val cfg = GameConfig.LEGADO.copy(regalosCorazones = true)
        val ev = mutableListOf<Evento>()
        val e2 = e.sumarAmistad("melchora", 30, 0, cfg, ev)
        assertEquals(listOf(2, 3), ev.filterIsInstance<Evento.Corazones>().map { it.corazones })
        // Melchora cuenta su historia: carta 2 y carta 3 (la 1 llega con el primer corazón).
        assertEquals(listOf(2, 3), e2.album.cartas.map { it.numero })
        assertTrue(e2.album.cartas.all { it.ilustre == "melchora" })
        assertEquals(TipoPostal.DOS_CORAZONES, e2.album.postales.single().tipo)
        // A los 3 regala su alfombra; los ilustres no dejan recuerdo de especie.
        assertEquals(1, e2.almacen["alfombra_oriente"])
        assertTrue(e2.silencio.recuerdos.isEmpty())
        val ev2 = mutableListOf<Evento>()
        val e3 = e2.sumarAmistad("melchora", 60, 0, cfg, ev2)
        assertEquals(listOf("carta", "carta"), ev2.filterIsInstance<Evento.Corazones>().map { it.premio })
        assertEquals(listOf(2, 3, 4, 5), e3.album.cartas.map { it.numero })
    }

    @Test fun de_casa_paga_2() {
        val e = conMelchora().let { it.conHuesped(it.g("melchora").copy(amistad = 90)) }
        assertEquals(Cara.DE_CASA, cara(e, "melchora"))
        assertEquals(200, tarifaC(e, "melchora"))
        val r = pasarNoches(e, 0, azar)
        assertTrue(r.eventos.any { it is Evento.DeCasa })
    }

    // ------------------------------------------------------------------ tienda, almacén, decorar, ropa
    @Test fun comprar_lleva_al_almacen() {
        val e = inicial().ok(Accion.Comprar("cojin_lazo"))
        assertEquals(1, e.almacen["cojin_lazo"]); assertEquals(15000 - 7000, e.monedasC)
        assertTrue(aplicar(e, Accion.Comprar("farol_seta")).eventos.any { it is Evento.Rechazada }) // no desbloqueado
    }

    @Test fun decorar_con_3_huecos_en_nivel_1_y_el_papel_aparte() {
        var e = inicial().copy(monedasC = 100_000)
        listOf("cojin", "maceta", "libros").forEach { e = e.ok(Accion.Colocar("h1", it)) }
        assertEquals(0, huecosLibres(e, "h1"))
        assertTrue(aplicar(e, Accion.Colocar("h1", "lamparita")).eventos.any { it is Evento.Rechazada })
        e = e.ok(Accion.Colocar("h1", "lamparita", hueco = 1))
        assertEquals(listOf("cojin", "lamparita", "libros"), e.habitacion("h1")!!.muebles)
        assertEquals(1, e.almacen["maceta"])
        e = e.ok(Accion.Colocar("h1", "papel_dulce"))
        assertEquals("papel_dulce", e.habitacion("h1")!!.papel)
        e = e.ok(Accion.Colocar("h1", "maceta", hueco = 0)) // del almacén, gratis
        assertNull(e.almacen["maceta"]); assertEquals(1, e.almacen["cojin"])
        assertEquals(4, cfg.huecosDeNivel(2)); assertEquals(5, cfg.huecosDeNivel(3))
    }

    @Test fun pasaria_a_contento_en_vivo() {
        val e = conMelchora()
        assertEquals(Cara.A_GUSTO, caraSi(e, "melchora", "h1"))
        val op = opcionesDeseo(e, "melchora")
        assertEquals("galletas", op.first().mueble.id)
        assertEquals(Cara.CONTENTO, op.first().cara)
    }

    @Test fun ropa_con_precios_y_vestir() {
        var e = inicial()
        e = e.ok(Accion.ComprarRopa("diadema_flor"))
        assertEquals(15000 - 6000, e.monedasC)
        assertTrue(aplicar(e, Accion.ComprarRopa("sombrero_paja")).eventos.any { it is Evento.Rechazada }) // desde el ojal de 18 km
        e = e.ok(Accion.Vestir(Parte.CABEZA, "diadema_flor"))
        assertEquals("diadema_flor", e.jugadora.ropa.puesta[Parte.CABEZA])
        assertTrue(aplicar(e, Accion.Vestir(Parte.CUELLO, "diadema_flor")).eventos.any { it is Evento.Rechazada })
        assertEquals(90, Contenido.ROPA_POR_ID.getValue("sombrero_paja").precio)
        assertEquals(70, Contenido.ROPA_POR_ID.getValue("pañuelo_lunares").precio)
    }

    @Test fun regalo_del_buzon_al_almacen() {
        val e = inicial(h = HuespedInicial.COMUN).ok(Accion.RecibirRegalo("roscon", "melchora"))
        assertEquals(1, e.almacen["roscon"])
        assertEquals(TipoPostal.REGALO, e.album.postales.single().tipo)
    }

    @Test fun contadores_en_silencio() {
        var e = inicial()
        e = procesarCarrera(e, carrera("a", 0, 2.0), 0.0, azar).estado
        e = procesarCarrera(e, carrera("b", 7, 2.0), 0.0, azar).estado
        assertEquals(listOf(0, 7), e.silencio.salidas)
        assertEquals(listOf("2027-W01", "2027-W02"), e.silencio.semanas)
    }

    @Test fun el_estado_se_serializa_ida_y_vuelta() {
        var e = conMelchora()
        e = procesarCarrera(e, carrera("a", 1, 3.0), 0.0, azar).estado
        val json = Json.encodeToString(e)
        assertEquals(e, Json.decodeFromString<EstadoPosada>(json))
        val a: Accion = Accion.Colocar("h1", "galletas", 0)
        assertEquals(a, Json.decodeFromString<Accion>(Json.encodeToString(a)))
    }

    @Test fun el_azar_con_semilla_es_determinista() {
        val a = AzarSemilla("u")
        assertEquals(a.elegir("x|especie", listOf(1, 2, 3, 4)), AzarSemilla("u").elegir("x|especie", listOf(1, 2, 3, 4)))
        val n = (0 until 4000).count { AzarSemilla("u").siCon("k$it", 0.25) }
        assertTrue(n in 850..1150, "$n")
        val r1 = procesarCarrera(inicial(), carrera("a", 0, 2.0), 0.0, AzarSemilla("s"))
        val r2 = procesarCarrera(inicial(), carrera("a", 0, 2.0), 0.0, AzarSemilla("s"))
        assertEquals(r1.estado, r2.estado)
    }
}
