package posadas.juego

import org.junit.Test
import kotlin.test.assertTrue

/**
 * Un año de la pareja «normal» (unas 4 salidas al mes de 2,5-5 km cada una) jugado con el motor de verdad,
 * con las reglas del script y con los cuartos v2 (REVISION-1 §3). Imprime las métricas del bucle de decorar:
 * qué parte de los deseos se cumple con lo que ya hay en el almacén y cuántos huéspedes están encantados.
 *
 * La jugadora simulada es la misma para las dos reglas: cumple cada deseo con lo más barato (almacén
 * primero); si no hay una pieza que lo cumpla sola (ambiente, conjunto), va poniendo la que más acerca;
 * y con más de [RESERVA] monedas rellena huecos con muebles del estilo de cada huésped.
 */
class BalanceTest {
    private val DIAS = 365
    private val SEMILLAS = 1..16
    private val RESERVA = 220

    class Medida {
        var deseos = 0
        var delAlmacen = 0
        val porTipo = mutableMapOf<TipoDeseo, Int>()
        val porTipoAlmacen = mutableMapOf<TipoDeseo, Int>()
        val encantados = mutableMapOf<String, Pair<Int, Int>>()
        var diasAhorro800 = 0
        var monedasFinMes = mutableListOf<Long>()
        var obras = 0
        var encantoMedio = mutableMapOf<String, Pair<Int, Int>>()
        /** Junio, residentes de 1-4 corazones: suma de hojitas (lo que pidió, lo suyo, comodidad, sorpresas) y cuántos. */
        val hojasJunio = IntArray(5)
        /** Días-huésped con un deseo visible sin cumplir al acabar el día, por tipo. */
        val atascos = mutableMapOf<String, Int>()
    }

    private fun mes(dia: Int) = when (dia) {
        in 0..25 -> "ene"; in 54..84 -> "mar"; in 146..175 -> "jun"; in 330..360 -> "dic"; else -> null
    }

    @Test fun balance_un_ano() {
        val legado = medir(GameConfig.LEGADO)
        val v2 = medir(GameConfig.SOLO_ARTE_V1)
        imprimir("Reglas del script", legado)
        imprimir("Cuartos v2", v2)
        assertTrue(v2.deseos > 0)
    }

    private fun imprimir(nombre: String, m: Medida) {
        val pct = { a: Int, b: Int -> if (b == 0) "-" else "${100 * a / b} %" }
        println("== $nombre (${SEMILLAS.count()} parejas, Mei) ==")
        println("Deseos cumplidos/año: ${m.deseos / SEMILLAS.count()} · con el almacén: ${pct(m.delAlmacen, m.deseos)}")
        println("Por tipo (y % con el almacén): " + m.porTipo.entries.joinToString { "${it.key.name.lowercase()} ${it.value / SEMILLAS.count()} (${pct(m.porTipoAlmacen[it.key] ?: 0, it.value)})" })
        println("Encantados: " + listOf("ene", "mar", "jun", "dic").joinToString { k -> m.encantados[k]?.let { "$k ${pct(it.first, it.second)}" } ?: "$k -" })
        println("Encanto medio de los cuartos ocupados: " + listOf("ene", "mar", "jun", "dic").joinToString { k -> m.encantoMedio[k]?.let { "$k ${if (it.second == 0) 0 else it.first / it.second}" } ?: "$k -" })
        val n = m.hojasJunio[4].coerceAtLeast(1)
        println("Junio, hojitas medias (1-4 ♥): lo que pidió %.1f · lo suyo %.1f · comodidad %.1f · sorpresas %.1f".format(
            m.hojasJunio[0].toDouble() / n, m.hojasJunio[1].toDouble() / n, m.hojasJunio[2].toDouble() / n, m.hojasJunio[3].toDouble() / n))
        println("Días-huésped con deseo pendiente: " + m.atascos.entries.sortedBy { -it.value }.joinToString { "${it.key} ${it.value / SEMILLAS.count()}" })
        println("Monedas a fin de mes (media): ${m.monedasFinMes.average().toInt()} · días con 800 o más: ${pct(m.diasAhorro800, DIAS * SEMILLAS.count())} · obras/año: ${m.obras / SEMILLAS.count()}")
    }

    private fun medir(config: GameConfig): Medida {
        val m = Medida()
        for (s in SEMILLAS) jugar("b$s", config, m)
        return m
    }

    private fun jugar(semilla: String, config: GameConfig, m: Medida) {
        val azar = AzarSemilla(semilla)
        var e = estadoInicial(HuespedInicial.MELCHORA, Jugadora(Posadera(estiloFavorito = Estilo.HUERTA)), azar, 0, config).estado
        var kmOtra = 0.0
        fun hacer(a: Accion): Boolean {
            val r = aplicar(e, a, azar, config)
            if (r.eventos.any { it is Evento.Rechazada }) return false
            val cumplidos = r.eventos.filterIsInstance<Evento.DeseoCumplido>()
            if (cumplidos.isNotEmpty()) {
                val col = r.eventos.filterIsInstance<Evento.Colocado>().lastOrNull()
                val tipo = e.huesped(cumplidos.first().huesped)?.deseo?.tipo
                m.deseos += cumplidos.size
                if (col?.delAlmacen == true) m.delAlmacen += cumplidos.size
                if (tipo != null) m.porTipo[tipo] = (m.porTipo[tipo] ?: 0) + 1
                if (tipo != null && col?.delAlmacen == true) m.porTipoAlmacen[tipo] = (m.porTipoAlmacen[tipo] ?: 0) + 1
            }
            m.obras += r.eventos.count { it is Evento.Pagado && it.concepto == "obra" }
            e = r.estado
            return true
        }
        for (dia in 0 until DIAS) {
            e = pasarNoches(e, dia, azar, config).estado
            val rnd = AzarSemilla("$semilla|$dia")
            if (rnd.siCon("sale", 4.0 / 30)) {
                val km = 2.5 + rnd.real("km") * 2.5
                e = procesarCarrera(e, Carrera("$semilla-$dia", Dias.mediodia(dia), Dias.mediodia(dia), (km * 1000).toInt(), (km * 360).toInt()), kmOtra, azar, config).estado
            }
            if (rnd.siCon("otra", 4.0 / 30)) kmOtra += 2.5 + rnd.real("kmo") * 2.5
            e = actualizarKmOtra(e, kmOtra, config).estado
            while (e.cordones.paginasPorElegir > 0) {
                val el = paginasElegibles(e, config)
                if (el.isEmpty() || !hacer(Accion.ElegirPagina(el.first()))) break
            }
            hacer(Accion.Recoger)
            for (g in e.banco) {
                val libres = e.habitaciones.filter { it.huesped == null }
                if (libres.isEmpty()) break
                hacer(Accion.Instalar(g.id, libres.maxBy { caraSi(e, g.id, it.id, Cambio.Ninguno, config).ordinal }.id))
            }
            e.dePaso?.takeIf { !it.atendido }?.let {
                val op = opcionesDePaso(e).firstOrNull { o -> o.precio * 100L <= e.monedasC }
                hacer(Accion.AtenderDePaso(op?.mueble?.id, comprar = op != null && !op.delAlmacen))
            }
            for (g0 in e.residentes) cumplirDeseo(g0.id, config, { e }, ::hacer)
            decorar(config, { e }, ::hacer)
            // métricas del día
            mes(dia)?.let { k ->
                val res = e.residentes.filter { corazones(it, config) < 5 }
                val enc = res.count { cara(e, it.id, config) == Cara.ENCANTADO }
                val (a, b) = m.encantados[k] ?: (0 to 0)
                m.encantados[k] = (a + enc) to (b + res.size)
                val ocupadas = e.habitaciones.filter { it.huesped != null }
                val (c, d) = m.encantoMedio[k] ?: (0 to 0)
                m.encantoMedio[k] = (c + ocupadas.sumOf { encantoDe(it, config) }) to (d + ocupadas.size)
                if (k == "jun") res.forEach { g -> hojitas(e, g.id, config)?.let { hj ->
                    m.hojasJunio[0] += hj.loQuePidio; m.hojasJunio[1] += hj.loSuyo; m.hojasJunio[2] += hj.comodidad; m.hojasJunio[3] += hj.sorpresas; m.hojasJunio[4]++ } }
            }
            for (g in e.residentes) if (deseoVisible(g, e.hoy) && g.deseo != null) {
                val d = g.deseo!!
                val clave = d.tipo.name.lowercase() + when (d.tipo) {
                    TipoDeseo.CAPA -> ":" + d.sitio!!.name.lowercase(); TipoDeseo.AMBIENTE -> ":" + d.gustos.size; else -> ""
                } + if (opcionesDeseo(e, g.id, config).isEmpty()) "(sin opción)" else "(caro)"
                m.atascos[clave] = (m.atascos[clave] ?: 0) + 1
            }
            if (e.monedasC >= 80000) m.diasAhorro800++
            if (dia % 30 == 29) m.monedasFinMes += e.monedas
        }
    }

    /** Cumple el deseo de [id] con una pieza, o da un paso hacia él (ambiente y conjunto). */
    private fun cumplirDeseo(id: String, config: GameConfig, e: () -> EstadoPosada, hacer: (Accion) -> Boolean) {
        val g = e().huesped(id) ?: return
        if (!deseoVisible(g, e().hoy)) return
        val op = opcionesDeseo(e(), id, config).firstOrNull { it.precio * 100L <= e().monedasC }
        if (op != null) {
            val hab = e().habitacionDe(id)!!
            val hueco = if (config.cuartosV2 || op.mueble.esPapel || huecosLibres(e(), hab.id, config) > 0) null
            else hab.muebles.indices.minBy { i -> if (M[base(hab.muebles[i])]?.estilo == g.estilo) 1 else 0 }
            hacer(Accion.CumplirDeseo(id, op.mueble.id, hueco)); return
        }
        val d = g.deseo!!
        if (d.tipo != TipoDeseo.AMBIENTE && d.tipo != TipoDeseo.CONJUNTO) return
        repeat(4) {
            val est = e()
            val hab = est.habitacionDe(id) ?: return
            val gd = est.huesped(id)?.deseo ?: return
            fun progreso(h: Habitacion) = when (gd.tipo) {
                TipoDeseo.AMBIENTE -> gd.gustos.count { gu -> h.muebles.any { M[base(it)]?.gusto == gu } }
                else -> (if (M[base(h.papel ?: "")]?.estilo == gd.estilo) 1 else 0) + (if (M[base(h.suelo ?: "")]?.estilo == gd.estilo) 1 else 0) +
                    minOf(3, h.muebles.count { M[base(it)]?.estilo == gd.estilo })
            }
            val ahora = progreso(hab)
            val candidatos = (est.almacen.filter { it.value > 0 }.keys.map { it to 0 } +
                est.catalogo.filter { '@' !in it && it !in est.almacen.keys }.map { it to M.getValue(it).precio })
                .filter { M[base(it.first)] != null }
                .map { (mid, precio) -> Triple(mid, precio + obraDe(hab, mid, config), progreso(habitacionTras(hab, mid, null, config).first)) }
                .filter { it.third > ahora && it.second * 100L <= est.monedasC }
                .sortedWith(compareBy({ -it.third }, { it.second }))
            val c = candidatos.firstOrNull() ?: return
            hacer(Accion.Colocar(hab.id, c.first))
            if (e().huesped(id)?.deseo == null) return
        }
    }

    /** Rellena huecos vacíos: primero con el almacén; con más de [RESERVA] monedas, comprando del estilo del huésped. */
    private fun decorar(config: GameConfig, e: () -> EstadoPosada, hacer: (Accion) -> Boolean) {
        for (hab0 in e().habitaciones) {
            val g = hab0.huesped?.let { e().huesped(it) } ?: continue
            repeat(6) {
                val est = e()
                val hab = est.habitacion(hab0.id)!!
                if (huecosLibres(est, hab.id, config) <= 0 && hab.papel != null) return@repeat
                fun cabe(mid: String): Boolean {
                    val mm = M[base(mid)] ?: return false
                    if (!config.cuartosV2) return if (mm.esPapel) hab.papel == null else huecosLibres(est, hab.id, config) > 0
                    return if (mm.esCapa) huecosLibres(est, hab.id, mm.sitio, config) > 0 else huecosLibres(est, hab.id, mm.sitio, config) > 0
                }
                val delAlmacen = est.almacen.filter { it.value > 0 && cabe(it.key) }.keys.sortedBy { if (M[base(it)]?.estilo == g.estilo) 0 else 1 }.firstOrNull()
                val compra = if (est.monedas > RESERVA) est.catalogo.filter { '@' !in it && cabe(it) && M.getValue(it).estilo == g.estilo }
                    .minByOrNull { M.getValue(it).precio }?.takeIf { M.getValue(it).precio <= est.monedas - RESERVA } else null
                val mid = delAlmacen ?: compra
                if (mid == null) {
                    // Con monedas de sobra, cambia una pieza que no es de su estilo por una que sí (una al día por cuarto).
                    if (it > 0 || est.monedas <= RESERVA + 60) return
                    val fuera = hab.muebles.indices.firstOrNull { i -> M[base(hab.muebles[i])]?.estilo != g.estilo } ?: return
                    val sitio = M[base(hab.muebles[fuera])]?.sitio
                    val nuevo = est.catalogo.filter { c -> '@' !in c && M.getValue(c).estilo == g.estilo && !M.getValue(c).esCapa &&
                        (!config.cuartosV2 || M.getValue(c).sitio == sitio) && base(c) !in hab.muebles.map(::base) }
                        .minByOrNull { c -> M.getValue(c).precio }?.takeIf { c -> M.getValue(c).precio <= est.monedas - RESERVA } ?: return
                    hacer(Accion.Colocar(hab.id, nuevo, fuera))
                    return
                }
                if (!hacer(Accion.Colocar(hab.id, mid))) return
            }
        }
    }
}
