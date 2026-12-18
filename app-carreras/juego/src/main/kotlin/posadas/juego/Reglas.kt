package posadas.juego

import kotlin.math.min
import kotlin.math.round

/* Reglas internas de la v1 (GDD 19.1), traducidas de simulacion.py. */

internal val M: Map<String, Mueble> get() = Contenido.MUEBLE

/** Id del diseño sin teñido («farol_seta@1» → «farol_seta»). */
internal fun base(id: String): String = id.substringBefore('@')

// ---------------------------------------------------------------- copias cómodas

internal fun EstadoPosada.conHuesped(h: Huesped): EstadoPosada =
    if (dePaso?.huesped?.id == h.id) copy(dePaso = dePaso.copy(huesped = h))
    else if (dePasoDos?.huesped?.id == h.id) copy(dePasoDos = dePasoDos.copy(huesped = h))
    else copy(huespedes = huespedes.map { if (it.id == h.id) h else it })

internal fun EstadoPosada.conHabitacion(h: Habitacion): EstadoPosada =
    copy(habitaciones = habitaciones.map { if (it.id == h.id) h else it })

internal fun EstadoPosada.alAlmacen(id: String, n: Int = 1): EstadoPosada {
    val nuevo = (almacen[id] ?: 0) + n
    return copy(almacen = if (nuevo <= 0) almacen - id else (almacen + (id to nuevo)).toSortedMap())
}

internal fun EstadoPosada.pagar(monedas: Int, concepto: String, ev: MutableList<Evento>): EstadoPosada {
    ev += Evento.Pagado(concepto, monedas * 100L)
    return copy(monedasC = monedasC - monedas * 100L)
}

internal fun EstadoPosada.aColeccion(id: String): EstadoPosada =
    if (id in coleccion) this else copy(coleccion = (coleccion + id).sorted())

// ---------------------------------------------------------------- felicidad

internal fun corazonesDe(amistad: Int, config: GameConfig): Int = config.corazones.count { amistad >= it }

internal fun caraDePuntos(valor: Int, config: GameConfig): Cara = when {
    valor >= config.umbralEncantado -> Cara.ENCANTADO
    valor >= config.umbralContento -> Cara.CONTENTO
    else -> Cara.A_GUSTO
}

/** Con cuartos v2, encantado pide además un cuarto con encanto (REVISION-1 §3). */
internal fun caraConEncanto(valor: Int, encanto: Int, config: GameConfig): Cara {
    val c = caraDePuntos(valor, config)
    return if (config.cuartosV2 && c == Cara.ENCANTADO && encanto < config.encantoParaEncantado) Cara.CONTENTO else c
}

// ---------------------------------------------------------------- cuartos v2

internal fun sitioDe(id: String): Sitio = M[base(id)]?.sitio ?: Sitio.SUELO

/** Todo lo que hay en el cuarto (capas y muebles), sin el «@» de los regalos. */
internal fun enCuartoV2(h: Habitacion): Set<String> = (listOfNotNull(h.papel, h.suelo, h.vista) + h.muebles).map(::base).toSet()

/**
 * El cuarto tras poner [mueble] (en [hueco] si es del mismo sitio) y lo que sale de él. Con cuartos v2,
 * si su sitio está lleno sale el primero de ese sitio. Sin ellos, las reglas del script.
 */
internal fun habitacionTras(hab: Habitacion, mueble: String, hueco: Int?, config: GameConfig): Pair<Habitacion, String?> {
    val sitio = sitioDe(mueble)
    if (!config.cuartosV2) return when {
        sitio == Sitio.PAPEL -> hab.copy(papel = mueble) to hab.papel
        hueco != null && hueco < hab.muebles.size -> hab.copy(muebles = hab.muebles.mapIndexed { i, x -> if (i == hueco) mueble else x }) to hab.muebles[hueco]
        else -> hab.copy(muebles = hab.muebles + mueble) to null
    }
    return when (sitio) {
        Sitio.PAPEL -> hab.copy(papel = mueble) to hab.papel
        Sitio.PISO -> hab.copy(suelo = mueble) to hab.suelo
        Sitio.VISTA -> hab.copy(vista = mueble) to hab.vista
        else -> {
            val delSitio = hab.muebles.indices.filter { sitioDe(hab.muebles[it]) == sitio }
            val i = when {
                hueco != null && hueco in delSitio -> hueco
                delSitio.size < config.capacidad(sitio, hab.nivel) -> null
                else -> delSitio.first()
            }
            if (i == null) hab.copy(muebles = hab.muebles + mueble) to null
            else hab.copy(muebles = hab.muebles.mapIndexed { j, x -> if (j == i) mueble else x }) to hab.muebles[i]
        }
    }
}

/** La obra que cuesta poner [mueble] en [hab] (cambiar un suelo o una ventana que ya había). */
internal fun obraDe(hab: Habitacion, mueble: String, config: GameConfig): Int = when {
    !config.cuartosV2 -> 0
    sitioDe(mueble) == Sitio.PISO && hab.suelo != null -> config.costeObraPiso
    sitioDe(mueble) == Sitio.VISTA && hab.vista != null -> config.costeObraVista
    else -> 0
}

/**
 * Encanto del cuarto, 0-100 (REVISION-1 §3): 10 por cada capa (papel, suelo, ventana), 10 por la lámpara
 * de techo y 10 por la cama; 30 por los demás huecos llenos; 20 por la coherencia de estilo.
 */
fun encantoDe(h: Habitacion, config: GameConfig = GameConfig()): Int {
    var p = 10 * listOfNotNull(h.papel, h.suelo, h.vista).size
    val s = h.muebles.map(::sitioDe)
    if (Sitio.TECHO in s) p += 10
    if (Sitio.CAMA in s) p += 10
    val libres = listOf(Sitio.SUELO, Sitio.PARED, Sitio.MESA, Sitio.VENTANA)
    val cap = libres.sumOf { config.capacidad(it, h.nivel) }
    p += 30 * libres.sumOf { x -> min(s.count { it == x }, config.capacidad(x, h.nivel)) } / cap
    val estilos = (listOfNotNull(h.papel, h.suelo, h.vista) + h.muebles).mapNotNull { M[base(it)]?.estilo }
    if (estilos.size >= 2) p += 20 * estilos.groupingBy { it }.eachCount().values.max() / estilos.size
    return p.coerceAtMost(100)
}

/** ¿El cuarto ya tiene lo que pide un deseo de ambiente o de conjunto? */
internal fun satisface(h: Habitacion, deseo: Deseo): Boolean = when (deseo.tipo) {
    TipoDeseo.AMBIENTE -> deseo.gustos.all { gu -> h.muebles.any { M[base(it)]?.gusto == gu } } &&
        (deseo.estilo == null || h.muebles.any { M[base(it)]?.estilo == deseo.estilo && M[base(it)]?.gusto in deseo.gustos })
    TipoDeseo.CONJUNTO -> deseo.estilo != null && M[base(h.papel ?: "")]?.estilo == deseo.estilo &&
        M[base(h.suelo ?: "")]?.estilo == deseo.estilo && h.muebles.count { M[base(it)]?.estilo == deseo.estilo } >= 3
    else -> false
}

/** ¿Poner [m] (que deja el cuarto [antes] como [despues]) cumple el deseo? */
internal fun cumpleEn(estado: EstadoPosada, g: Huesped, deseo: Deseo, m: String, antes: Habitacion, despues: Habitacion): Boolean = when (deseo.tipo) {
    TipoDeseo.CONCRETO -> cumple(g, deseo, m, antes.muebles.map(::base).toSet())
    TipoDeseo.ABIERTO -> cumple(g, deseo, m, antes.muebles.map(::base).toSet()) && cumpleAbiertoV2(estado, deseo, m, antes)
    TipoDeseo.CAPA -> sitioDe(m) == deseo.sitio && (deseo.estilo == null || M[base(m)]?.estilo == deseo.estilo) &&
        base(m) !in enCuartoV2(antes)
    TipoDeseo.AMBIENTE, TipoDeseo.CONJUNTO -> satisface(despues, deseo) && !satisface(antes, deseo)
}

/** Lo que falta para un deseo de ambiente o de conjunto: (etiqueta, hecho). Vacío para los demás. */
fun progresoDeseo(estado: EstadoPosada, huesped: String): List<Pair<String, Boolean>> {
    val g = estado.huesped(huesped) ?: return emptyList()
    val d = g.deseo ?: return emptyList()
    val h = estado.habitacionDe(huesped) ?: return emptyList()
    return when (d.tipo) {
        TipoDeseo.AMBIENTE -> d.gustos.map { gu -> gu.clave to h.muebles.any { M[base(it)]?.gusto == gu } }
        TipoDeseo.CONJUNTO -> {
            val e = d.estilo
            listOf(
                "papel" to (M[base(h.papel ?: "")]?.estilo == e),
                "suelo" to (M[base(h.suelo ?: "")]?.estilo == e),
                "muebles:${min(3, h.muebles.count { M[base(it)]?.estilo == e })}/3" to (h.muebles.count { M[base(it)]?.estilo == e } >= 3),
            )
        }
        else -> emptyList()
    }
}

/** ¿Caben a la vez muebles de estos [gustos] del catálogo en un cuarto de [nivel]? */
private fun ambienteCabe(cat: List<String>, gustos: List<Gusto>, nivel: Int, config: GameConfig): Boolean {
    val sitios = gustos.map { gu -> cat.filter { M[it]?.gusto == gu && !sitioDe(it).esCapa }.map(::sitioDe).distinct() }
    fun probar(i: Int, usados: Map<Sitio, Int>): Boolean {
        if (i == sitios.size) return true
        return sitios[i].any { s -> (usados[s] ?: 0) < config.capacidad(s, nivel) && probar(i + 1, usados + (s to (usados[s] ?: 0) + 1)) }
    }
    return probar(0, emptyMap())
}

/** Un deseo de los cuartos v2 del tipo [tipo], o null si hoy no tiene sentido. */
private fun EstadoPosada.deseoV2(g: Huesped, tipo: TipoDeseo, cat: List<String>, azar: Azar, k: String, config: GameConfig): Deseo? {
    val h = habitacionDe(g.id) ?: return null
    val dentro = enCuartoV2(h)
    return when (tipo) {
        TipoDeseo.CAPA -> {
            val sitios = listOf(Sitio.PISO, Sitio.VISTA, Sitio.CAMA, Sitio.PAPEL).filter { s ->
                val actual = when (s) { Sitio.PISO -> h.suelo; Sitio.VISTA -> h.vista; Sitio.PAPEL -> h.papel; else -> h.muebles.firstOrNull { sitioDe(it) == Sitio.CAMA } }
                M[base(actual ?: "")]?.estilo != g.estilo && cat.any { sitioDe(it) == s && it !in dentro }
            }
            if (sitios.isEmpty()) return null
            val s = azar.elegir("$k|sitio", sitios)
            val deSuEstilo = cat.any { sitioDe(it) == s && M[it]?.estilo == g.estilo && it !in dentro }
            Deseo(TipoDeseo.CAPA, sitio = s, estilo = if (deSuEstilo) g.estilo else null)
        }
        TipoDeseo.AMBIENTE -> {
            val n = if (hoy >= config.diaAmbienteDeTres) 3 else 2
            val otros = Gusto.entries.filter { it != g.gusto }
            val combos = otros.flatMap { a -> otros.filter { it > a }.map { b -> listOf(a, b) } }
                .map { (listOf(g.gusto) + it).take(n).sorted() }.distinct()
                .filter { gs -> ambienteCabe(cat, gs, h.nivel, config) && !satisface(h, Deseo(TipoDeseo.AMBIENTE, gustos = gs)) }
            if (combos.isEmpty()) null else Deseo(TipoDeseo.AMBIENTE, gustos = azar.elegir("$k|ambiente", combos),
                estilo = g.estilo.takeIf { e -> cat.any { M[it]?.estilo == e && !sitioDe(it).esCapa } })
        }
        TipoDeseo.CONJUNTO -> {
            val e = g.estilo
            val d = Deseo(TipoDeseo.CONJUNTO, estilo = e)
            val ok = cat.any { sitioDe(it) == Sitio.PAPEL && M[it]?.estilo == e } && cat.any { sitioDe(it) == Sitio.PISO && M[it]?.estilo == e } &&
                cat.count { !sitioDe(it).esCapa && M[it]?.estilo == e } >= 3
            if (ok && !satisface(h, d)) d else null
        }
        else -> null
    }
}

/** +1 si quien duerme pared con pared es de casa (sin rasgos: llegan en la v1.1). */
internal fun vecindad(estado: EstadoPosada, hab: Habitacion, g: Huesped, config: GameConfig): Int {
    val i = estado.habitaciones.indexOfFirst { it.id == hab.id }
    if (i < 0) return 0
    val j = i xor 1
    val vid = estado.habitaciones.getOrNull(j)?.huesped ?: return 0
    if (vid == g.id) return 0
    val v = estado.huesped(vid) ?: return 0
    return if (corazonesDe(v.amistad, config) >= 5) config.bonusAnfitrion else 0
}

/** Las hojitas de [g] en [hab] con [muebles] y [papel] (por defecto, los del cuarto). */
internal fun desglose(
    estado: EstadoPosada, g: Huesped, hab: Habitacion, config: GameConfig,
    muebles: List<String> = hab.muebles, papel: String? = hab.papel,
): Hojitas {
    val h = hab.copy(muebles = muebles, papel = papel)
    val encanto = if (config.cuartosV2) encantoDe(h, config) else 0
    val comodidad = if (config.cuartosV2) encanto / 20 else (if (muebles.any { M[it]?.gusto == Gusto.LUZ }) 1 else 0) +
        (if (muebles.size >= 3) 1 else 0) + (hab.nivel - 1)
    var nEst = muebles.count { M[it]?.estilo == g.estilo }
    if (papel != null && M[papel]?.estilo == g.estilo) nEst += 1
    if (config.cuartosV2) nEst += listOfNotNull(h.suelo, h.vista).count { M[base(it)]?.estilo == g.estilo }
    val loSuyo = min(nEst, 3) + min(muebles.count { M[it]?.gusto == g.gusto }, 2)
    val s = if (config.cuartosV2) enCuartoV2(h) else muebles.map(::base).toSet()
    val conSet = if (Contenido.SETS.values.any { s.containsAll(it) }) 1 else 0
    val tiene = g.cumplido != null && g.cumplido in s
    val loQuePidio = if (tiene) config.ptsLoQuePidio else 0
    val casa = config.seSienteEnCasa.count { g.deseosCumplidos >= it }
    val sorpresas = conSet + casa + vecindad(estado, hab, g, config)
    val pts = comodidad + loSuyo + loQuePidio + sorpresas
    val valor = if (tiene && config.sueloLoQuePidio) maxOf(pts, config.umbralContento) else pts
    val cara = if (corazonesDe(g.amistad, config) >= 5) Cara.DE_CASA else caraConEncanto(valor, encanto, config)
    return Hojitas(loQuePidio, loSuyo, comodidad, sorpresas, pts, cara, encanto)
}

/** Cara por puntos (sin «de casa»): la que fija la amistad de la noche y la tarifa de los de 1-4 ♥. */
internal fun caraPuntos(estado: EstadoPosada, g: Huesped, hab: Habitacion, config: GameConfig, muebles: List<String> = hab.muebles, papel: String? = hab.papel): Cara {
    val d = desglose(estado, g, hab, config, muebles, papel)
    val enCuarto = if (config.cuartosV2) enCuartoV2(hab.copy(muebles = muebles, papel = papel)) else muebles.map(::base).toSet()
    val tiene = g.cumplido != null && g.cumplido in enCuarto
    val valor = if (tiene && config.sueloLoQuePidio) maxOf(d.puntos, config.umbralContento) else d.puntos
    return caraConEncanto(valor, d.encanto, config)
}

internal fun tarifaDe(estado: EstadoPosada, g: Huesped, hab: Habitacion, config: GameConfig): Long =
    if (corazonesDe(g.amistad, config) >= 5) config.tarifaC(Cara.DE_CASA) else config.tarifaC(caraPuntos(estado, g, hab, config))

internal fun carasActuales(estado: EstadoPosada, config: GameConfig): Map<String, Cara> =
    estado.habitaciones.mapNotNull { h -> h.huesped?.let { id -> estado.huesped(id)?.let { id to desglose(estado, it, h, config).cara } } }.toMap()

internal fun difCaras(antes: Map<String, Cara>, despues: Map<String, Cara>): List<Evento> =
    despues.mapNotNull { (id, c) -> antes[id]?.takeIf { it != c }?.let { Evento.CaraCambia(id, it, c) } }

// ---------------------------------------------------------------- amistad y corazones

/** Suma amistad y emite los corazones que se alcanzan (postal a los 2, carta a los 3). */
internal fun EstadoPosada.sumarAmistad(id: String, delta: Int, dia: Int, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    val g = huesped(id) ?: return this
    val antes = corazonesDe(g.amistad, config)
    val g2 = g.copy(amistad = g.amistad + delta)
    var e = conHuesped(g2)
    val ilu = g.ilustre
    fun carta(n: Int) {
        if (e.album.cartas.any { it.huesped == g.id && it.numero == n }) return
        e = e.copy(album = e.album.copy(cartas = e.album.cartas + Carta(g.id, g.especie, g.nombre, dia, n, ilu)))
    }
    fun regalo(m: String) {
        if (!config.regalosCorazones) return
        e = e.alAlmacen(m).aColeccion(m)
        ev += Evento.RegaloDeCorazones(g.id, m)
    }
    for (c in (antes + 1)..corazonesDe(g2.amistad, config)) {
        // Los ilustres cuentan su historia en 5 cartas, una por corazón (GDD §3.9).
        if (ilu != null) carta(c)
        when (c) {
            2 -> {
                val p = Postal(TipoPostal.DOS_CORAZONES, dia, g.especie, g.id, g.nombre)
                e = e.copy(album = e.album.copy(postales = e.album.postales + p))
                ev += Evento.Corazones(id, c, if (ilu != null) "carta" else "postal")
            }
            3 -> {
                if (ilu == null) carta(3)
                // El ilustre regala su exclusivo; el primer común de cada especie, su recuerdo.
                if (ilu != null) Contenido.EXCLUSIVO[ilu]?.let { m -> if (m !in e.coleccion) regalo(m) }
                else if (g.especie !in e.silencio.recuerdos) {
                    e = e.copy(silencio = e.silencio.copy(recuerdos = e.silencio.recuerdos + g.especie))
                    Contenido.recuerdo(g.especie)?.let { regalo(it) }
                }
                ev += Evento.Corazones(id, c, "carta")
            }
            4 -> {
                e = e.copy(silencio = e.silencio.copy(antojos = e.silencio.antojos + g.id))
                ev += Evento.Corazones(id, c, if (ilu != null) "carta" else "guardado")
            }
            5 -> {
                if (ilu == null) carta(5)
                ev += Evento.Corazones(id, c, "carta")
            }
            else -> ev += Evento.Corazones(id, c, if (ilu != null) "carta" else "guardado")
        }
    }
    return e
}

// ---------------------------------------------------------------- deseos

internal fun claveDeseo(g: Huesped, n: Int) = "${g.id}|deseo|$n"

/** Piensa el deseo n.º g.n (GDD 19.1; `nuevo_deseo` del script, sin rasgos ni bloqueados). */
internal fun EstadoPosada.nuevoDeseo(g: Huesped, azar: Azar, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    val cat = catalogo.filter { '@' !in it && M[it] != null && (M[it]!!.gusto != null || M[it]!!.estilo != null) }
    val n = g.n
    val k = claveDeseo(g, n)
    if (config.cuartosV2 && n >= 2) {
        val tipos = config.pesosDeseo.filter { (t, _) ->
            when (t) { TipoDeseo.CAPA -> hoy >= config.diaDeseoCapa; TipoDeseo.AMBIENTE -> hoy >= config.diaDeseoAmbiente; TipoDeseo.CONJUNTO -> hoy >= config.diaDeseoConjunto; else -> true }
        }.flatMap { (t, w) -> List(w) { t } }
        val tipo = azar.elegir("$k|tipo", tipos)
        deseoV2(g, tipo, cat.filter { !M[it]!!.v2 || config.cuartosV2 }, azar, k, config)?.let { d ->
            ev += Evento.DeseoNuevo(g.id, d)
            return conHuesped(g.copy(n = n + 1, deseo = d))
        }
    }
    val catSinCapas = if (config.cuartosV2) cat.filter { M[it]!!.gusto != null && !sitioDe(it).esCapa } else cat
    val deseo = if (n % 2 == 1) {
        val dentro = if (config.cuartosV2) habitacionDe(g.id)?.muebles?.map(::base)?.toSet() ?: emptySet() else emptySet()
        val conOpcion = if (config.cuartosV2) Gusto.entries.filter { gu -> catSinCapas.any { M[it]!!.gusto == gu && it !in dentro } } else Gusto.entries
        var gusto = if (n == 1 || azar.siCon("$k|propio", config.probGustoPropio)) g.gusto
        else azar.elegir("$k|gusto", Gusto.entries)
        if (config.cuartosV2 && gusto !in conOpcion && conOpcion.isNotEmpty()) gusto = if (g.gusto in conOpcion) g.gusto else conOpcion.first()
        Deseo.abierto(gusto, g.estilo)
    } else if (config.cuartosV2 && n >= 2) {
        // Algo que aún no tienes guardado: si no, el almacén lo resuelve todo (REVISION-1 §3).
        val enCuarto = habitacionDe(g.id)?.let(::enCuartoV2) ?: emptySet()
        val cat = catSinCapas.filter { it !in enCuarto }
        val nuevos = cat.filter { (almacen[it] ?: 0) == 0 }
        val op = nuevos.filter { M[it]!!.estilo == g.estilo || M[it]!!.gusto == g.gusto }.ifEmpty { nuevos }.ifEmpty { cat }.ifEmpty { catSinCapas }
        Deseo.concreto(azar.elegir("$k|item", op))
    } else {
        val enCuarto = habitacionDe(g.id)?.muebles?.map(::base)?.toSet() ?: emptySet()
        val cat = catSinCapas
        var op = when (n) {
            0 -> cat.filter { M[it]!!.gusto == g.gusto && M[it]!!.precio <= config.precioPrimerDeseo }
            2 -> cat.filter { M[it]!!.estilo == g.estilo }
            4 -> cat.filter { M[it]!!.estilo == g.estilo }.sortedWith(compareBy({ -M[it]!!.precio }, { it })).take(2)
            else -> cat.filter { M[it]!!.estilo == g.estilo || M[it]!!.gusto == g.gusto }
        }.filter { it !in enCuarto }
        if (op.isEmpty()) op = cat.filter { M[it]!!.gusto == g.gusto && it !in enCuarto }.ifEmpty { cat }
        Deseo.concreto(azar.elegir("$k|item", op))
    }
    ev += Evento.DeseoNuevo(g.id, deseo)
    return conHuesped(g.copy(n = n + 1, deseo = deseo))
}

/** ¿[m] cumple el deseo de [g] (antes de colocarlo en su cuarto)? */
internal fun cumple(g: Huesped, deseo: Deseo, m: String, enCuarto: Set<String>): Boolean = when (deseo.tipo) {
    TipoDeseo.CONCRETO -> base(m) == deseo.item && base(m) !in enCuarto
    TipoDeseo.ABIERTO -> M[m]?.gusto == deseo.gusto && base(m) !in enCuarto
    else -> false
}

/** Con cuartos v2 el deseo abierto pide su estilo si existe algo así en el catálogo (si no, vale la categoría). */
internal fun cumpleAbiertoV2(estado: EstadoPosada, deseo: Deseo, m: String, antes: Habitacion): Boolean {
    if (M[base(m)]?.estilo == deseo.estilo) return true
    val dentro = antes.muebles.map(::base).toSet()
    return estado.catalogo.none { M[it]?.gusto == deseo.gusto && M[it]?.estilo == deseo.estilo && it !in dentro }
}

internal fun deseoVisible(g: Huesped, hoy: Int) = g.deseo != null && hoy >= g.esperaHasta

internal fun EstadoPosada.cumplirDeseo(g0: Huesped, m: String, dia: Int, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    val deseo = g0.deseo ?: return this
    val deSuEstilo = when (deseo.tipo) {
        TipoDeseo.ABIERTO -> M[m]?.estilo == deseo.estilo
        TipoDeseo.CAPA -> deseo.estilo != null
        TipoDeseo.AMBIENTE, TipoDeseo.CONJUNTO -> true
        TipoDeseo.CONCRETO -> false
    }
    val deCasa = corazonesDe(g0.amistad, config) >= 5
    val propina: Int
    val amistad: Int
    val espera: Int
    if (deCasa) {
        propina = config.caprichoPropina; amistad = 0; espera = config.caprichoEspera
    } else {
        amistad = if (deSuEstilo) config.ptsDeseoEstilo else config.ptsDeseo
        propina = if (deSuEstilo) config.propinaDeseoEstilo else config.propinaDeseo
        espera = if (g0.n <= 2) config.esperaDeseoRapida else config.esperaDeseo
    }
    ev += Evento.DeseoCumplido(g0.id, m, deSuEstilo, propina * 100L, amistad, deCasa)
    var e = conHuesped(g0.copy(deseosCumplidos = g0.deseosCumplidos + 1, cumplido = base(m), deseo = null, esperaHasta = dia + espera))
        .copy(monedasC = monedasC + propina * 100L)
    if (amistad > 0) e = e.sumarAmistad(g0.id, amistad, dia, config, ev)
    return e
}

// ---------------------------------------------------------------- catálogo, cordones y camino

internal fun EstadoPosada.desbloquearPagina(pag: String, ev: MutableList<Evento>, config: GameConfig): EstadoPosada {
    if (pag in paginas) return this
    val ids = Contenido.PAGINAS[pag]?.filter { config.cuartosV2 || !M.getValue(it).v2 } ?: return this
    ev += Evento.PaginaDesbloqueada(pag)
    return copy(paginas = paginas + pag, catalogo = (catalogo + ids.filter { it !in catalogo }).sorted())
}

internal fun estilosDe(dia: Int, config: GameConfig): List<Estilo> = if (dia >= config.diaV11) Estilo.entries else config.estilosV1

/** Página que daría elegir [estilo] hoy, o null. */
internal fun paginaDe(estado: EstadoPosada, estilo: Estilo, config: GameConfig): String? {
    if (estilo !in estilosDe(estado.hoy, config)) return null
    val sufijos = if (estado.hoy >= config.diaV11) listOf("_1", "_2") else listOf("_1")
    return sufijos.map { estilo.clave + it }.firstOrNull { it !in estado.paginas && it in Contenido.PAGINAS }
}

internal fun EstadoPosada.abrirHabitacion(motivo: String, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    if (habitaciones.size >= config.habitacionesMax) return this
    val h = Habitacion(Contenido.idHabitacion(habitaciones.size))
    ev += Evento.HabitacionAbierta(h.id, motivo)
    return copy(habitaciones = habitaciones + h).sillonACuarto(ev).esperaACuarto(ev)
}

internal fun EstadoPosada.guardar(premio: String, ev: MutableList<Evento>): EstadoPosada {
    ev += Evento.PremioGuardado(premio)
    return copy(cordones = cordones.copy(guardados = cordones.guardados + premio))
}

internal fun EstadoPosada.avanzarCordones(dia: Int, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    var e = this
    val km = e.cordones.km(config)
    while (e.cordones.ojal < Contenido.OJALES.size && km >= Contenido.OJALES[e.cordones.ojal].km) {
        val i = e.cordones.ojal
        val o = Contenido.OJALES[i]
        e = e.copy(cordones = e.cordones.copy(ojal = i + 1))
        ev += Evento.OjalAlcanzado(i, o)
        if (o.version > 1 && dia < config.diaV11 && o.tipo != TipoOjal.HABITACION) {
            e = e.guardar(if (o.tipo == TipoOjal.PAGINA) "pagina" else "${o.tipo.name.lowercase()}:${o.dato}", ev)
            continue
        }
        e = when (o.tipo) {
            TipoOjal.HABITACION -> e.abrirHabitacion("cordones", config, ev)
            TipoOjal.PAGINA -> if (o.dato == "favorito") e.desbloquearPagina(e.jugadora.posadera.estiloFavorito.clave + "_1", ev, config)
            else if (paginasElegibles(e, config).size > e.cordones.paginasPorElegir) {
                val n = e.cordones.paginasPorElegir + 1
                ev += Evento.PaginaParaElegir(n)
                e.copy(cordones = e.cordones.copy(paginasPorElegir = n))
            } else e.guardar("pagina", ev)
            TipoOjal.ROPA -> {
                val nuevas = Contenido.ROPA.filter { it.origen == "ojal" && it.id !in e.ropaDisponible }.take(o.dato.toInt())
                nuevas.forEach { ev += Evento.RopaDisponible(it.id) }
                e.copy(ropaDisponible = e.ropaDisponible + nuevas.map { it.id })
            }
            TipoOjal.EXTERIOR -> {
                val nuevas = Contenido.EXTERIOR.filter { it.id !in e.exteriorDisponible }.take(o.dato.toInt())
                nuevas.forEach { ev += Evento.ExteriorDisponible(it.id) }
                e.copy(exteriorDisponible = e.exteriorDisponible + nuevas.map { it.id })
            }
            TipoOjal.PERMISO -> e.copy(cordones = e.cordones.copy(permiso = maxOf(e.cordones.permiso, o.dato.toInt())))
            TipoOjal.ESPECIE, TipoOjal.INVITACION -> e.guardar("${o.tipo.name.lowercase()}:${o.dato}", ev)
        }
    }
    return e
}

/**
 * Auditoría 23 («Premios de febrero»): desde el día de la v1.1, lo guardado de los ojales se entrega una
 * sola vez (sale de la lista al entregarse). La invitación de Cándida la gasta ella al llegar; la especie
 * no tiene aún dónde aplicarse y sigue guardada (PENDIENTES). Una página sin estilos por elegir espera.
 */
internal fun EstadoPosada.entregarGuardados(dia: Int, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    if (dia < config.diaV11 || cordones.guardados.isEmpty()) return this
    var e = this
    val entregados = mutableListOf<String>()
    val quedan = mutableListOf<String>()
    for (g in cordones.guardados) {
        val (tipo, dato) = g.substringBefore(":") to g.substringAfter(":", "")
        when (tipo) {
            "permiso" -> e = e.copy(cordones = e.cordones.copy(permiso = maxOf(e.cordones.permiso, dato.toIntOrNull() ?: 0)))
            "ropa" -> {
                val nuevas = Contenido.ROPA.filter { it.origen == "ojal" && it.id !in e.ropaDisponible }.take(dato.toIntOrNull() ?: 0)
                nuevas.forEach { ev += Evento.RopaDisponible(it.id) }
                e = e.copy(ropaDisponible = e.ropaDisponible + nuevas.map { it.id })
            }
            "exterior" -> {
                val nuevas = Contenido.EXTERIOR.filter { it.id !in e.exteriorDisponible }.take(dato.toIntOrNull() ?: 0)
                nuevas.forEach { ev += Evento.ExteriorDisponible(it.id) }
                e = e.copy(exteriorDisponible = e.exteriorDisponible + nuevas.map { it.id })
            }
            "pagina" -> if (paginasElegibles(e, config).size > e.cordones.paginasPorElegir) {
                val n = e.cordones.paginasPorElegir + 1
                ev += Evento.PaginaParaElegir(n)
                e = e.copy(cordones = e.cordones.copy(paginasPorElegir = n))
            } else { quedan += g; continue }
            else -> { quedan += g; continue }
        }
        entregados += g
    }
    if (entregados.isEmpty()) return this
    ev += Evento.PremiosEntregados(entregados)
    return e.copy(cordones = e.cordones.copy(guardados = quedan))
}

/** Camino de las dos de invierno (en la v1 todos los km son de invierno). */
internal fun EstadoPosada.avanzarCamino(config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    if (!config.caminoTemporada) return this
    var e = this
    val km = e.cordones.kmPropios + e.cordones.kmOtra
    while (e.cordones.camino < config.caminoUmbrales.size && km >= config.caminoUmbrales[e.cordones.camino]) {
        val i = e.cordones.camino
        e = e.copy(cordones = e.cordones.copy(camino = i + 1))
        val premio = when (i) {
            0, 3 -> Contenido.ROPA.firstOrNull { it.origen == "invierno" && it.id !in e.ropaDisponible }?.let {
                ev += Evento.RopaDisponible(it.id)
                e = e.copy(ropaDisponible = e.ropaDisponible + it.id)
                "ropa:${it.id}"
            } ?: "ropa"
            1 -> "especie:${Contenido.ESPECIE_INVIERNO}"
            2 -> { e = e.desbloquearPagina("invierno_1", ev, config); "pagina:invierno_1" }
            4 -> { e = e.desbloquearPagina("invierno_2", ev, config); "pagina:invierno_2" }
            else -> "ilustre"
        }
        ev += Evento.CaminoTemporada(i, premio)
    }
    return e
}

internal fun especiesPosibles(estado: EstadoPosada, config: GameConfig, dia: Int = -1): List<String> =
    config.especiesComunes + (if (config.caminoTemporada && estado.cordones.camino >= 2) listOf(Contenido.ESPECIE_INVIERNO) else emptyList()) +
        (if (config.huespedesUnicos) Aspectos.ESPECIES_POR_KM.filter { (km, _) -> estado.cordones.km(config) >= km }.map { it.second } +
            Aspectos.especiesDelMes(dia, estado.cordones.km(config)) else emptyList())

// ---------------------------------------------------------------- el día: mañana y noche

/** Por la mañana se despide el de paso (al día siguiente de atenderlo o tras su 2.ª noche). */
internal fun EstadoPosada.amanecer(dia: Int, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    var e = estrenarObra(dia, ev).entregarGuardados(dia, config, ev)
    for (dp in listOfNotNull(e.dePaso, e.dePasoDos)) {
        val toca = (dp.atendido && dia > (dp.atendidoDia ?: dia)) || dia >= dp.llegada + 2
        if (!toca) continue
        val propina = when (dp.resultado) { 2 -> config.propinaDePasoEstilo; 1 -> config.propinaDePasoOk; else -> config.propinaDePaso }
        val postal = Postal(TipoPostal.DE_PASO, dia, dp.huesped.especie, dp.huesped.id, dp.huesped.nombre)
        ev += Evento.DePasoSeVa(dp.huesped.id, propina * 100L, postal)
        e = e.conButaca(dp.huesped.id, null).copy(monedasC = e.monedasC + propina * 100L, album = e.album.copy(postales = e.album.postales + postal))
    }
    e = e.mudanzas(dia, config, ev)
    return e.recolocarRecibidor(dia, config, ev)
}

/**
 * Lote 30: el ilustre que lleva [GameConfig.diasHastaMudanza] días con 5 corazones se muda al costurero,
 * si ya lo tienen. Deja el cuarto libre y sigue siendo suyo en el álbum (cartas, insignia, regalo).
 */
internal fun EstadoPosada.mudanzas(dia: Int, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    if (!costureroAbierto) return this
    var e = this
    for (g in huespedes) {
        val il = g.ilustre ?: continue
        val desde = g.diaDeCasa ?: continue
        if (dia < desde + config.diasHastaMudanza || il in e.album.mudados) continue
        val hab = e.habitacionDe(g.id) ?: continue
        e = e.copy(
            huespedes = e.huespedes.filter { it.id != g.id },
            habitaciones = e.habitaciones.map { if (it.id == hab.id) it.copy(huesped = null) else it },
            album = e.album.copy(mudados = e.album.mudados + il),
        )
        ev += Evento.Mudanza(il, g.nombre, hab.id)
    }
    return e
}

internal class Noche(val estado: EstadoPosada, val aHuchaC: Long)

internal fun EstadoPosada.noche(dia: Int, azar: Azar, config: GameConfig, ev: MutableList<Evento>): Noche {
    var e = this
    var ing = 0L
    for (g0 in residentes) {
        val hab = e.habitacionDe(g0.id) ?: continue
        val g = e.huesped(g0.id)!!
        val cara = caraPuntos(e, g, hab, config)
        ing += conMultiplicador(tarifaDe(e, g, hab, config), e, config)
        e = e.sumarAmistad(g.id, config.ptsDia(cara), dia, config, ev)
        var g2 = e.huesped(g.id)!!
        if (corazonesDe(g2.amistad, config) >= 5) {
            if (g2.diaDeCasa == null) {
                g2 = g2.copy(diaDeCasa = dia, esperaHasta = if (g2.deseo == null) maxOf(g2.esperaHasta, dia + config.caprichoEspera) else g2.esperaHasta)
                e = e.conHuesped(g2)
                ev += Evento.DeCasa(g2.id)
            }
            if (dia >= config.caprichoDesde && g2.deseo == null && dia >= g2.esperaHasta) e = e.nuevoDeseo(g2, azar, config, ev)
        } else if (g2.deseo == null && dia >= g2.esperaHasta) {
            e = e.nuevoDeseo(g2, azar, config, ev)
        }
    }
    // El jardín del lazo: sus piezas productivas pagan a los dos tarros (C3), más si está regado.
    ing += rentaJardinC(e, config, dia)
    val tope = diasTarro(e, config) * ing
    val antes = e.tarro.acumuladoC
    val ahora = min(antes + ing, maxOf(tope, antes))
    val rebose = ing - (ahora - antes)
    e = e.copy(tarro = Tarro(ahora, dia))
    ev += Evento.Noche(dia, ing, ahora)
    var aHucha = 0L
    if (rebose > 0) {
        if (config.reboseAHucha) aHucha = rebose
        ev += Evento.TarroRebosa(dia, aHucha)
    }
    return Noche(e, aHucha)
}

/** Propina de instalarse: el doble de la tarifa de su cara, en monedas enteras (12, 17 o 22). */
internal fun propinaInstalarseC(tarifaC: Long, factor: Double): Long =
    round(factor * tarifaC / 100.0).toLong() * 100L
