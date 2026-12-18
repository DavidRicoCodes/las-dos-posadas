package posadas.juego

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Paridad con simulacion.py (GDD 19.3). Cada traza de `resources/trazas` es una partida de 26 días de
 * las dos posadas, generada con `juego/herramientas/simulacion_traza.py`. Se reproduce cada posada por
 * separado: las carreras y llegadas (con el azar guionizado desde la traza), los deseos sorteados, los km
 * de la otra y las decisiones de la jugadora (recoger, instalar, colocar, pagar, atender), en el orden
 * del día del script (mañana, carreras, cordones, noche, abrir la app). Al final de cada día se compara
 * el estado: monedas y tarro (±0,01), km de cordones, ojal, habitaciones, banco, de paso, almacén,
 * catálogo, ropa y, por huésped, cuarto, puntos, corazones, cara, deseo, lo que pidió y muebles.
 */
class ParidadTest {
    private val config = GameConfig.LEGADO

    companion object {
        /** Deseos abiertos que el motor paga como «de su estilo» y el script no (ver API.md). */
        val corregidos = mutableListOf<String>()
    }

    @Test fun normal1() = reproducir("normal-1")
    @Test fun normal2() = reproducir("normal-2")
    @Test fun normal3() = reproducir("normal-3")
    @Test fun normal4() = reproducir("normal-4")
    @Test fun normal5() = reproducir("normal-5")
    @Test fun flojo2() = reproducir("flojo-2")
    @Test fun animado1() = reproducir("animado-1")
    @Test fun animado3() = reproducir("animado-3")

    private fun reproducir(nombre: String) {
        val txt = javaClass.getResource("/trazas/$nombre.json")!!.readText(Charsets.UTF_8)
        val eventos = Json.parseToJsonElement(txt).jsonObject["eventos"]!!.jsonArray.map { it.jsonObject }
        val errores = mutableListOf<String>()
        for (posada in listOf("Mei", "Cristina")) {
            Reproduccion(nombre, posada, eventos.filter { it.s("posada") == posada }, errores).correr()
        }
        println("$nombre: deseos «de su estilo» corregidos: ${corregidos.count { it.startsWith(nombre) }}")
        if (errores.isNotEmpty()) fail("$nombre: ${errores.size} diferencias\n" + errores.take(25).joinToString("\n"))
    }

    private inner class Reproduccion(val traza: String, val posada: String, val ev: List<JsonObject>, val errores: MutableList<String>) {
        val ids = mutableMapOf<Int, String>()          // id de la simulación → id del motor
        val gustos = mutableMapOf<Int, String>()
        val guion = AzarGuion(porDefecto = AzarSemilla("paridad"))
        lateinit var e: EstadoPosada
        var nCarrera = 0
        val paginasPendientes = ArrayDeque<String>()

        fun err(dia: Int, msg: String) { errores += "[$posada día $dia] $msg" }

        fun correr() {
            preparar()
            var i = 0
            while (i < ev.size) {
                val x = ev[i]
                val dia = x.i("dia")
                when (x.s("tipo")) {
                    "carrera" -> {
                        val llega = ev[i + 1]
                        check(llega.s("tipo") == "llega")
                        val km = x.d("km")
                        val c = Carrera(runId(x), Dias.mediodia(dia), Dias.mediodia(dia) + 1_800_000, (km * 1000).roundToInt(), (km * 360).roundToInt(), "simulada")
                        val r = procesarCarrera(e, c, x.d("km_otra"), guion, config)
                        tragar(r, dia)
                        val ll = r.eventos.filterIsInstance<Evento.Llegada>().singleOrNull()
                        val destino = mapOf("banco" to Destino.BANCO, "de_paso" to Destino.DE_PASO, "sigue_viaje" to Destino.SIGUE)[llega.s("destino")]
                        if (ll?.destino != destino) err(dia, "llegada: motor ${ll?.destino}, script ${llega.s("destino")}")
                        val contada = r.eventos.filterIsInstance<Evento.CarreraContada>().single().kmContados
                        if (abs(contada - x.d("km_contados")) > 1e-9) err(dia, "km contados $contada vs ${x.d("km_contados")}")
                        i++
                    }
                    "elige_pagina" -> paginasPendientes += x.s("pagina")
                    "cordones" -> {
                        // Las páginas que la jugadora elige con estos cordones van antes de la noche.
                        while (ev.getOrNull(i + 1)?.s("tipo") == "elige_pagina") paginasPendientes += ev[++i].s("pagina")
                        tragar(actualizarKmOtra(e, x.d("km_otra"), config), dia)
                        tragar(pasarNoches(e, dia, guion, config), dia)
                    }
                    "recoger" -> {
                        if (abs(e.tarro.acumuladoC / 100.0 - x.d("tarro")) > 0.011) err(dia, "tarro al recoger ${e.tarro.acumuladoC} vs ${x.d("tarro")}")
                        hacer(Accion.Recoger, dia)
                    }
                    "instalarse" -> {
                        val r = hacer(Accion.Instalar(ids.getValue(x.i("huesped")), Contenido.idHabitacion(x.i("hab"))), dia)
                        val p = r.eventos.filterIsInstance<Evento.Instalado>().singleOrNull()?.propinaC
                        if (p != x.i("propina") * 100L) err(dia, "propina de instalarse $p vs ${x.i("propina")}")
                    }
                    "de_paso_atendido" -> hacer(Accion.AtenderDePaso(x.sn("item"), x.b("compra")), dia)
                    "colocar" -> {
                        val habId = Contenido.idHabitacion(x.i("hab"))
                        val item = x.s("item")
                        var j = i + 1
                        var hueco: Int? = null
                        if (ev.getOrNull(j)?.s("tipo") == "sale") {
                            val sale = ev[j]
                            if (!sale.b("papel")) hueco = e.habitacion(habId)!!.muebles.indexOf(sale.s("item"))
                            j++
                        }
                        val cumplido = ev.getOrNull(j)?.takeIf { it.s("tipo") == "deseo_cumplido" && it.s("item") == item }
                        val r = if (cumplido != null) hacer(Accion.CumplirDeseo(ids.getValue(cumplido.i("huesped")), item, hueco), dia)
                        else hacer(Accion.Colocar(habId, item, hueco), dia)
                        val col = r.eventos.filterIsInstance<Evento.Colocado>().singleOrNull()
                        if (col != null && col.delAlmacen != x.b("del_almacen")) err(dia, "colocar $item: del almacén ${col.delAlmacen}")
                        val dc = r.eventos.filterIsInstance<Evento.DeseoCumplido>()
                        if (cumplido == null && dc.isNotEmpty()) err(dia, "colocar $item cumple un deseo que el script no cumplió")
                        val hecho = dc.singleOrNull()
                        if (cumplido != null && hecho != null && hecho.deSuEstilo && !cumplido.b("de_su_estilo")) {
                            // Diferencia conocida (API.md): el script solo paga «de su estilo» si la eligió POR su
                            // estilo; el motor, siempre que la pieza lo sea. Se corrige para seguir comparando.
                            corregidos += "$traza $posada día $dia ${hecho.mueble}"
                            e = e.copy(monedasC = e.monedasC - (config.propinaDeseoEstilo - config.propinaDeseo) * 100L)
                            val g = e.huesped(hecho.huesped)!!
                            e = e.conHuesped(g.copy(amistad = g.amistad - (config.ptsDeseoEstilo - config.ptsDeseo)))
                        } else if (cumplido != null && hecho?.propinaC != cumplido.i("propina") * 100L) err(dia, "propina de deseo ${hecho?.propinaC} vs ${cumplido.i("propina")}")
                    }
                    "pagar" -> when (x.s("motivo")) {
                        "ropa" -> hacer(Accion.ComprarRopa(x.s("item").removePrefix("ropa:")), dia)
                        "coleccion" -> hacer(Accion.Comprar(x.s("item")), dia)
                        "exterior" -> hacer(Accion.ComprarExterior(x.s("item").removePrefix("ext:")), dia)
                        "deseos", "decoracion", "de paso" -> {}
                        else -> err(dia, "pago sin reproducir: $x")
                    }
                    "estado" -> comparar(x, dia)
                    "llega", "deseo", "deseo_cumplido", "sale", "de_paso_se_despide", "inicio", "inicial" -> {}
                    else -> err(dia, "evento sin reproducir: ${x.s("tipo")}")
                }
                i++
            }
            assertTrue(guion.sinGuion.none { it.endsWith("|item") || it.endsWith("|especie") }, "sorteos sin guion: ${guion.sinGuion}")
        }

        fun runId(x: JsonObject): String = "$posada-${x.i("dia")}-${nCarrera}"

        /** Prepara el guion (llegadas y deseos) y el estado inicial. */
        fun preparar() {
            val inicio = ev.first { it.s("tipo") == "inicio" }
            val ini = ev.first { it.s("tipo") == "inicial" }
            val estilo = Estilo.valueOf(inicio.s("estilo_fav").uppercase())
            val melchora = ini.sn("ilustre") == "melchora"
            ids[ini.i("huesped")] = if (melchora) "melchora" else "bienvenida"
            gustos[ini.i("huesped")] = ini.s("gusto")
            if (!melchora) guionHuesped("bienvenida", ini)
            var n = 0
            for ((k, x) in ev.withIndex()) {
                if (x.s("tipo") != "carrera") continue
                val run = "$posada-${x.i("dia")}-${n++}"
                val ll = ev[k + 1]
                ids[ll.i("huesped")] = "g-$run"
                gustos[ll.i("huesped")] = ll.s("gusto")
                guionHuesped(run, ll)
            }
            for (x in ev.filter { it.s("tipo") == "deseo" }) {
                val id = ids.getValue(x.i("huesped"))
                val n2 = x.i("n")
                val d = x["deseo"]!!.jsonObject
                val k = "$id|deseo|$n2"
                if (d.s("tipo") == "concreto") guion.poner("$k|item", d.s("item"))
                else {
                    val propio = d.s("gusto") == gustos.getValue(x.i("huesped"))
                    guion.poner("$k|propio", propio)
                    if (!propio) guion.poner("$k|gusto", Gusto.valueOf(d.s("gusto").uppercase()))
                }
            }
            val r = estadoInicial(
                if (melchora) HuespedInicial.MELCHORA else HuespedInicial.COMUN,
                Jugadora(Posadera(estiloFavorito = estilo)), guion, 0, config,
            )
            e = r.estado
        }

        fun guionHuesped(semilla: String, x: JsonObject) {
            val k = "$semilla|huesped"
            guion.poner("$k|especie", x.s("especie"))
            guion.poner("$k|estilo", Estilo.valueOf(x.s("estilo").uppercase()))
            guion.poner("$k|gusto", Gusto.valueOf(x.s("gusto").uppercase()))
            guion.poner("$k|rasgo", x.s("rasgo"))
        }

        fun tragar(r: Resultado, dia: Int) {
            e = r.estado
            r.eventos.filterIsInstance<Evento.CarreraContada>().forEach { _ -> nCarrera++ }
            while (paginasPendientes.isNotEmpty()) {
                val pag = paginasPendientes.removeFirst()
                hacer(Accion.ElegirPagina(Estilo.valueOf(pag.substringBefore('_').uppercase())), dia)
            }
        }

        fun hacer(a: Accion, dia: Int): Resultado {
            val r = aplicar(e, a, guion, config)
            r.eventos.filterIsInstance<Evento.Rechazada>().forEach { err(dia, "rechazada $a: ${it.motivo}") }
            e = r.estado
            return r
        }

        fun comparar(x: JsonObject, dia: Int) {
            fun dif(que: String, motor: Any?, script: Any?) { if (motor != script) err(dia, "$que: motor $motor, script $script") }
            if (abs(e.monedasC / 100.0 - x.d("monedas")) > 0.011) dif("monedas", e.monedasC / 100.0, x.d("monedas"))
            if (abs(e.tarro.acumuladoC / 100.0 - x.d("tarro")) > 0.011) dif("tarro", e.tarro.acumuladoC / 100.0, x.d("tarro"))
            if (abs(e.cordones.km(config) - x.d("km_cordones")) > 0.001) dif("km cordones", e.cordones.km(config), x.d("km_cordones"))
            dif("ojal", e.cordones.ojal, x.i("ojal"))
            dif("habitaciones", e.habitaciones.map { it.nivel }, x["habitaciones"]!!.jsonArray.map { it.jsonPrimitive.int })
            dif("banco", e.banco.map { it.id }, x["banco"]!!.jsonArray.map { ids[it.jsonPrimitive.int] })
            dif("de paso", e.dePaso?.huesped?.id, x["de_paso"]?.takeIf { it != JsonNull }?.let { ids[it.jsonPrimitive.int] })
            dif("almacén", e.almacen, x["almacen"]!!.jsonObject.mapValues { it.value.jsonPrimitive.int })
            dif("catálogo", e.catalogo, x["catalogo"]!!.jsonArray.map { it.jsonPrimitive.content })
            dif("ropa", e.jugadora.ropa.tiene.sorted(), x["ropa"]!!.jsonArray.map { it.jsonPrimitive.content })
            // Diferencia conocida: la ropa del ojal de 44 km se guarda hasta la v1.1 (GDD 4.6); el script la pone a la venta.
            val nGuardada = e.cordones.guardados.filter { it.startsWith("ropa:") }.sumOf { it.removePrefix("ropa:").toInt() }
            val guardada = Contenido.ROPA.filter { it.origen == "ojal" && it.id !in e.ropaDisponible }.take(nGuardada).map { it.id }
            dif("ropa a la venta", (e.ropaDisponible + guardada).sorted(), x["ropa_disp"]!!.jsonArray.map { it.jsonPrimitive.content })
            val hs = x["huespedes"]!!.jsonArray.map { it.jsonObject }
            dif("residentes", e.residentes.map { it.id }.sorted(), hs.map { ids.getValue(it.i("id")) }.sorted())
            for (h in hs) {
                val id = ids.getValue(h.i("id"))
                val g = e.huesped(id) ?: continue
                val hab = e.habitacionDe(id)
                val p = "$id"
                dif("$p cuarto", hab?.id, Contenido.idHabitacion(h.i("hab")))
                dif("$p amistad", g.amistad, h.i("pts"))
                dif("$p corazones", corazones(g, config), h.i("corazones"))
                dif("$p cara", cara(e, id, config)?.name?.lowercase(), h.s("cara"))
                dif("$p deseo", g.deseo?.let { deseoJson(it) }, h["deseo"]?.takeIf { it != JsonNull }?.let { deseoJson(it) })
                dif("$p cumplido", g.cumplido, h.sn("cumplido"))
                dif("$p muebles", hab?.muebles?.sorted(), h["muebles"]!!.jsonArray.map { it.jsonPrimitive.content }.sorted())
                dif("$p papel", hab?.papel, h.sn("papel"))
                dif("$p n", g.n, h.i("n"))
                dif("$p deseos cumplidos", g.deseosCumplidos, h.i("deseos_cumplidos"))
                dif("$p espera", g.esperaHasta, h.i("espera_hasta"))
            }
        }

        fun deseoJson(d: Deseo) = listOfNotNull(d.tipo.name.lowercase(), d.item, d.gusto?.clave, d.estilo?.clave)
        fun deseoJson(j: JsonElement): List<String> {
            val o = j.jsonObject
            return listOfNotNull(o.s("tipo"), o.sn("item"), o.sn("gusto"), o.sn("estilo"))
        }
    }
}

private fun JsonObject.s(k: String) = this[k]!!.jsonPrimitive.content
private fun JsonObject.sn(k: String) = this[k]?.takeIf { it != JsonNull }?.jsonPrimitive?.content
private fun JsonObject.i(k: String) = this[k]!!.jsonPrimitive.int
private fun JsonObject.d(k: String) = this[k]!!.jsonPrimitive.double
private fun JsonObject.b(k: String) = this[k]!!.jsonPrimitive.boolean
