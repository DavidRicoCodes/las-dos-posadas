package posadas.juego

/** Desglose de la felicidad de un huésped en su cuarto (GDD 3.5). */
data class Hojitas(
    /** +3 si el objeto de su último deseo sigue en el cuarto. */
    val loQuePidio: Int,
    /** Estilo (máx. 3) + gusto (máx. 2). */
    val loSuyo: Int,
    /** Luz, 3 muebles, ventana y rincón. */
    val comodidad: Int,
    /** «Se siente en casa», habitación con encanto y anfitrión. */
    val sorpresas: Int,
    /** Puntos totales (sin el suelo de contento). */
    val puntos: Int,
    val cara: Cara,
    /** Encanto del cuarto, 0-100 (cuartos v2; 0 con las reglas del script). */
    val encanto: Int = 0,
)

/** Una forma de cumplir un deseo, con la cara que pondría. [precio] 0 si sale del almacén. */
data class OpcionDeseo(val mueble: Mueble, val delAlmacen: Boolean, val precio: Int, val deSuEstilo: Boolean, val cara: Cara)

fun corazones(huesped: Huesped, config: GameConfig = GameConfig()): Int = corazonesDe(huesped.amistad, config)

fun hojitas(estado: EstadoPosada, huesped: String, config: GameConfig = GameConfig()): Hojitas? {
    val g = estado.huesped(huesped) ?: return null
    val hab = estado.habitacionDe(huesped) ?: return null
    return desglose(estado, g, hab, config)
}

fun puntos(estado: EstadoPosada, huesped: String, config: GameConfig = GameConfig()): Int? = hojitas(estado, huesped, config)?.puntos

fun cara(estado: EstadoPosada, huesped: String, config: GameConfig = GameConfig()): Cara? = hojitas(estado, huesped, config)?.cara

/** Lo que paga esta noche (céntimos); 0 si no tiene cuarto. */
fun tarifaC(estado: EstadoPosada, huesped: String, config: GameConfig = GameConfig()): Long {
    val g = estado.huesped(huesped) ?: return 0
    val hab = estado.habitacionDe(huesped) ?: return 0
    return tarifaDe(estado, g, hab, config)
}

fun ingresoDiarioC(estado: EstadoPosada, config: GameConfig = GameConfig()): Long =
    estado.residentes.sumOf { conMultiplicador(tarifaC(estado, it.id, config), estado, config) } + rentaJardinC(estado, config)

fun topeTarroC(estado: EstadoPosada, config: GameConfig = GameConfig()): Long = diasTarro(estado, config) * ingresoDiarioC(estado, config)

fun kmCordones(estado: EstadoPosada, config: GameConfig = GameConfig()): Double = estado.cordones.km(config)

fun siguienteOjal(estado: EstadoPosada): Ojal? = Contenido.OJALES.getOrNull(estado.cordones.ojal)

fun kmParaSiguienteOjal(estado: EstadoPosada, config: GameConfig = GameConfig()): Double? =
    siguienteOjal(estado)?.let { maxOf(0.0, it.km - kmCordones(estado, config)) }

/** Km que faltan para la siguiente habitación; 0 si la abre la 1.ª salida; null si ya están todas. */
fun kmParaSiguienteHabitacion(estado: EstadoPosada, config: GameConfig = GameConfig()): Double? {
    if (estado.habitaciones.size >= config.habitacionesMax) return null
    if (!estado.cordones.primeraSalida && config.habPrimeraSalida) return 0.0
    val o = Contenido.OJALES.drop(estado.cordones.ojal).firstOrNull { it.tipo == TipoOjal.HABITACION } ?: return null
    return maxOf(0.0, o.km - kmCordones(estado, config))
}

/** ¿Queda un cuarto libre que no esté prometido a alguien del banco? */
fun hayCuartoLibre(estado: EstadoPosada): Boolean =
    estado.habitaciones.count { it.huesped == null } > estado.banco.size

fun huecosLibres(estado: EstadoPosada, habitacion: String, config: GameConfig = GameConfig()): Int {
    val h = estado.habitacion(habitacion) ?: return 0
    if (config.cuartosV2) return GameConfig.SITIOS_HUECO.sumOf { huecosLibres(estado, habitacion, it, config) }
    return config.huecosDeNivel(h.nivel) - h.muebles.size
}

/** Huecos libres de [sitio] (cuartos v2). Para una capa: 1 si está vacía. */
fun huecosLibres(estado: EstadoPosada, habitacion: String, sitio: Sitio, config: GameConfig = GameConfig()): Int {
    val h = estado.habitacion(habitacion) ?: return 0
    return when (sitio) {
        Sitio.PAPEL -> if (h.papel == null) 1 else 0
        Sitio.PISO -> if (h.suelo == null) 1 else 0
        Sitio.VISTA -> if (h.vista == null) 1 else 0
        else -> maxOf(0, config.capacidad(sitio, h.nivel) - h.muebles.count { sitioDe(it) == sitio })
    }
}

/** Lo que costaría la obra de poner [mueble] en [habitacion] (0 si no hay obra). */
fun obra(estado: EstadoPosada, habitacion: String, mueble: String, config: GameConfig = GameConfig()): Int =
    estado.habitacion(habitacion)?.let { obraDe(it, mueble, config) } ?: 0

/** Encanto (0-100) de un cuarto. */
fun encanto(estado: EstadoPosada, habitacion: String, config: GameConfig = GameConfig()): Int =
    estado.habitacion(habitacion)?.let { encantoDe(it, config) } ?: 0

/** Cómo quedaría [habitacion] al poner [mueble] (en [hueco], si es del mismo sitio), y lo que saldría de ella. */
fun cuartoSi(estado: EstadoPosada, habitacion: String, mueble: String, hueco: Int?, config: GameConfig = GameConfig()): Pair<Habitacion, String?>? =
    estado.habitacion(habitacion)?.let { habitacionTras(it, mueble, hueco, config) }

/** El sitio de un mueble del cuarto (sin el «@» de los regalos). */
fun sitioDeMueble(id: String): Sitio = sitioDe(id)

fun catalogoMuebles(estado: EstadoPosada): List<Mueble> = estado.catalogo.mapNotNull { M[it] }

fun comprables(estado: EstadoPosada): List<Mueble> = catalogoMuebles(estado).filter { it.precio * 100L <= estado.monedasC }

fun ropaDisponible(estado: EstadoPosada, config: GameConfig = GameConfig()): List<Ropa> =
    estado.ropaDisponible.mapNotNull { Contenido.ROPA_POR_ID[it] }

fun exteriorDisponible(estado: EstadoPosada): List<Exterior> = estado.exteriorDisponible.mapNotNull { Contenido.EXTERIOR_POR_ID[it] }

/** Estilos que se pueden elegir ahora en la hoja «elige página». */
fun paginasElegibles(estado: EstadoPosada, config: GameConfig = GameConfig()): List<Estilo> =
    estilosDe(estado.hoy, config).filter { paginaDe(estado, it, config) != null }

/** Lo que cumpliría el deseo de [huesped]: primero el almacén, luego la tienda (por precio). */
fun opcionesDeseo(estado: EstadoPosada, huesped: String, config: GameConfig = GameConfig()): List<OpcionDeseo> {
    val g = estado.huesped(huesped) ?: return emptyList()
    val deseo = g.deseo ?: return emptyList()
    val hab = estado.habitacionDe(huesped) ?: return emptyList()
    val enCuarto = hab.muebles.map(::base).toSet()
    fun op(id: String, alm: Boolean): OpcionDeseo {
        val m = M.getValue(id)
        val cara = caraConCumplido(estado, g, hab, id, config)
        val deSuEstilo = when (deseo.tipo) {
            TipoDeseo.ABIERTO -> m.estilo == deseo.estilo
            TipoDeseo.CONCRETO -> false
            TipoDeseo.CAPA -> deseo.estilo != null
            else -> true
        }
        return OpcionDeseo(m, alm, (if (alm) 0 else m.precio) + obraDe(hab, id, config), deSuEstilo, cara)
    }
    fun sirve(id: String) = if (config.cuartosV2) cumpleEn(estado, g, deseo, id, hab, habitacionTras(hab, id, null, config).first) else cumple(g, deseo, id, enCuarto)
    val alm = estado.almacen.filter { it.value > 0 && M[base(it.key)] != null && sirve(it.key) }.keys.sorted().map { op(it, true) }
    val tienda = estado.catalogo.filter { '@' !in it && it !in estado.almacen.keys && sirve(it) }
        .sortedWith(compareBy({ M.getValue(it).precio }, { it })).map { op(it, false) }
    return alm + tienda
}

/** Cara tras colocar [m] y cumplir el deseo con él (lo que pidió y se siente en casa incluidos). */
private fun caraConCumplido(estado: EstadoPosada, g: Huesped, hab: Habitacion, m: String, config: GameConfig): Cara {
    val g2 = g.copy(cumplido = base(m), deseosCumplidos = g.deseosCumplidos + 1, deseo = null)
    val e2 = estado.conHuesped(g2)
    return if (M[m]?.esPapel == true) caraSi(e2, g.id, hab.id, Cambio.Poner(m), config)
    else caraSi(e2, g.id, hab.id, Cambio.Poner(m), config)
}

/** Para el deseo rápido del de paso: lo del almacén (prestar) y lo de la tienda (comprar) de su categoría. */
fun opcionesDePaso(estado: EstadoPosada, huesped: String? = null): List<OpcionDeseo> {
    val dp = estado.enButaca(huesped) ?: return emptyList()
    fun op(id: String, alm: Boolean) = M.getValue(id).let {
        OpcionDeseo(it, alm, if (alm) 0 else it.precio, it.estilo == dp.huesped.estilo, Cara.CONTENTO)
    }
    val alm = estado.almacen.filter { it.value > 0 && M[it.key]?.gusto == dp.gusto }.keys.sorted().map { op(it, true) }
    val tienda = estado.catalogo.filter { '@' !in it && M[it]?.gusto == dp.gusto }
        .sortedWith(compareBy({ M.getValue(it).precio }, { it })).map { op(it, false) }
    return alm + tienda
}

/** ¿Se puede hacer? null si sí; si no, el motivo. */
fun motivoRechazo(estado: EstadoPosada, accion: Accion, config: GameConfig = GameConfig()): String? {
    val e = estado
    fun cuesta(precio: Int) = if (precio * 100L > e.monedasC) "Te faltan ${precio - e.monedasC / 100} monedas." else null
    fun colocable(habId: String, mueble: String, hueco: Int?): String? {
        val hab = e.habitacion(habId) ?: return "Esta habitación ya no está disponible. Vuelve a la posada."
        val m = M[mueble] ?: return "Esta pieza no está disponible. Elige otra en el catálogo."
        val obra = obraDe(hab, mueble, config)
        if ((e.almacen[mueble] ?: 0) <= 0) {
            if (mueble !in e.catalogo) return "Esta pieza aún no aparece en tu catálogo."
            cuesta(m.precio + obra)?.let { return it }
        } else if (obra > 0) cuesta(obra)?.let { return it }
        if (config.cuartosV2) return null
        if (!m.esPapel && (hueco == null || hueco >= hab.muebles.size) && hab.muebles.size >= config.huecosDeNivel(hab.nivel))
            return "Toca la pieza que quieras sustituir."
        return null
    }
    return when (accion) {
        Accion.Recoger -> null
        is Accion.Instalar -> {
            val g = e.huesped(accion.huesped)
            val hab = e.habitacion(accion.habitacion)
            when {
                g == null || g.estado != EstadoHuesped.BANCO -> "Esta visita ya no está en el banco. Busca su ficha en Huéspedes."
                hab == null -> "Elige otra habitación en la posada."
                hab.huesped != null -> "Ese cuarto ya tiene huésped. Elige uno libre."
                else -> null
            }
        }
        is Accion.Colocar -> colocable(accion.habitacion, accion.mueble, accion.hueco)
        is Accion.CumplirDeseo -> {
            val g = e.huesped(accion.huesped)
            val hab = e.habitacionDe(accion.huesped)
            when {
                g == null || hab == null -> "Esta visita ya no está en ese cuarto."
                !deseoVisible(g, e.hoy) -> "Ahora mismo no hay un deseo a la vista."
                M[accion.mueble] == null -> "Esta pieza ya no está disponible."
                config.cuartosV2 && !cumpleEn(e, g, g.deseo!!, accion.mueble, hab, habitacionTras(hab, accion.mueble, accion.hueco, config).first) -> "Esta combinación aún no cumple el deseo. Revisa lo que falta."
                !config.cuartosV2 && !cumple(g, g.deseo!!, accion.mueble, hab.muebles.map(::base).toSet()) -> "Busca una pieza que coincida con el deseo."
                else -> colocable(hab.id, accion.mueble, accion.hueco)
            }
        }
        is Accion.Quitar -> {
            val hab = e.habitacion(accion.habitacion)
            when {
                hab == null -> "Vuelve a elegir habitación."
                accion.hueco == null && hab.papel == null -> "Esta pared ya está sin papel pintado."
                accion.hueco != null && accion.hueco !in hab.muebles.indices -> "Elige una pieza para guardarla en el almacén."
                else -> null
            }
        }
        is Accion.Devolver -> when {
            e.ultimaCompra?.mueble != accion.mueble -> "Solo se puede deshacer la última compra."
            (e.almacen[accion.mueble] ?: 0) < 1 -> "Ya la has puesto en un cuarto: quítala antes si quieres devolverla."
            else -> null
        }
        is Accion.Comprar -> when {
            M[accion.mueble] == null -> "Esta pieza ya no está disponible en la tienda."
            accion.mueble !in e.catalogo -> "Esta pieza todavía no está en tu catálogo."
            else -> cuesta(M.getValue(accion.mueble).precio)
        }
        is Accion.QuedarseDePaso -> {
            val hab = e.habitacion(accion.habitacion)
            when {
                e.enButaca(accion.huesped) == null -> "Esta visita ya no está en la butaca."
                hab == null -> "Elige un cuarto disponible."
                hab.huesped != null -> "Este cuarto ya tiene huésped. Puedes elegir otro."
                else -> null
            }
        }
        is Accion.AtenderDePaso -> {
            val dp = e.enButaca(accion.huesped)
            val m = accion.mueble?.let { M[it] }
            when {
                dp == null -> "Esta visita ya ha dejado la butaca."
                dp.atendido -> "Ya has atendido a esta visita."
                accion.mueble == null -> null
                m == null -> "Esa pieza no está disponible."
                m.gusto != dp.gusto -> "Busca una pieza que coincida con su gusto."
                accion.comprar -> if (m.id !in e.catalogo) "La pieza aún no aparece en tu catálogo." else cuesta(m.precio)
                (e.almacen[m.id] ?: 0) <= 0 -> "No hay una unidad libre en el almacén."
                else -> null
            }
        }
        is Accion.ElegirPagina -> when {
            e.cordones.paginasPorElegir <= 0 -> "Ya has elegido todas las páginas disponibles."
            paginaDe(e, accion.estilo, config) == null -> "No quedan páginas de ese estilo. Prueba otro."
            else -> null
        }
        is Accion.ComprarRopa -> {
            val r = Contenido.ROPA_POR_ID[accion.ropa]
            when {
                r == null -> "Esta prenda ya no está disponible."
                accion.ropa !in e.ropaDisponible -> "Esta prenda se consigue más adelante."
                accion.ropa in e.jugadora.ropa.tiene -> "Ya está en tu armario."
                else -> cuesta(r.precio)
            }
        }
        is Accion.Vestir -> {
            val r = accion.ropa?.let { Contenido.ROPA_POR_ID[it] }
            when {
                accion.ropa == null -> null
                r == null -> "Vuelve al armario para elegir otra prenda."
                accion.ropa !in e.jugadora.ropa.tiene -> "La estás probando. Aún no está en tu armario."
                r.parte != accion.parte -> "Elige una prenda para esa parte del conjunto."
                else -> null
            }
        }
        is Accion.ComprarExterior -> {
            val p = Contenido.EXTERIOR_POR_ID[accion.pieza]
            when {
                p == null -> "Esta pieza de la bota no está disponible."
                accion.pieza !in e.exteriorDisponible -> "Se abre con un nuevo ojal del cordón."
                accion.pieza in e.exterior -> "Ya la tienes en la decoración exterior."
                else -> cuesta(p.precio)
            }
        }
        is Accion.RecibirRegalo -> if (M[accion.mueble] == null) "No podemos abrir este regalo. Vuelve a la posada y revisa el buzón." else null
        is Accion.CambiarPosadera -> null
        is Accion.Mejorar -> {
            val precio = Recibidor.precio(accion.mejora, config)
            when {
                precio == null -> "Esta mejora del recibidor ya no está disponible."
                accion.mejora in e.mejoras -> "La mejora ya está instalada en el recibidor."
                else -> Recibidor.requisito(e, accion.mejora, config) ?: cuesta(precio)
            }
        }
        is Accion.PonerFachada -> Fachada.motivo(e, accion.pieza)
        Accion.Ampliar -> faltaParaEtapa(e, config) ?: cuesta(siguienteEtapa(e, config)!!.obra)
    }
}

/**
 * Pone al día una partida guardada con contenido de antes: con los cuartos v2, mete en el catálogo
 * las piezas nuevas de las páginas que ya tenía (y de los básicos). No quita nada.
 */
fun ponerAlDia(estado: EstadoPosada, config: GameConfig = GameConfig()): EstadoPosada {
    if (estado.contenido >= CONTENIDO_VERSION) return estado
    var e = estado
    if (config.cuartosV2) {
        val nuevas = (listOf("basicos") + e.paginas).flatMap { Contenido.PAGINAS[it].orEmpty() }
            .filter { M.getValue(it).v2 && it !in e.catalogo }
        e = e.copy(catalogo = (e.catalogo + nuevas).distinct().sorted())
    }
    return e.copy(contenido = CONTENIDO_VERSION)
}
