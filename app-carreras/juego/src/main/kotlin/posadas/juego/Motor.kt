package posadas.juego

import kotlin.math.min

/** Quién llega en el onboarding (GDD 19.1): Melchora a Mei, un común a Cristina. */
enum class HuespedInicial { MELCHORA, COMUN }

/**
 * La posada recién abierta: 150 monedas, la habitación 1 y la página 1 del estilo favorito
 * (ojales de 0 km) y el huésped inicial sentado en el banco, para el tutorial de «elige su cuarto».
 */
fun estadoInicial(
    huespedInicial: HuespedInicial,
    jugadora: Jugadora = Jugadora(),
    azar: Azar = AzarSemilla(),
    dia: Int = 0,
    config: GameConfig = GameConfig(),
): Resultado {
    val ev = mutableListOf<Evento>()
    var e = EstadoPosada(
        hoy = dia,
        monedasC = config.bienvenida * 100L,
        tarro = Tarro(0, dia - 1),
        catalogo = Contenido.PAGINAS.getValue("basicos").filter { config.cuartosV2 || !Contenido.MUEBLE.getValue(it).v2 }.sorted(),
        paginas = listOf("basicos"),
        ropaDisponible = config.ropaInicial,
        jugadora = jugadora,
    )
    e = e.avanzarCordones(dia, config, ev)
    val g = when (huespedInicial) {
        HuespedInicial.MELCHORA -> Contenido.MELCHORA.let {
            Huesped(it.id, it.especie, it.nombre, 0, it.estilo, it.gusto, it.rasgo, ilustre = it.id, llegada = dia, esperaHasta = dia)
        }
        HuespedInicial.COMUN -> sortearHuesped("bienvenida", "bienvenida", null, e, dia, azar, config, config.especiesComunes.map { 1 })
    }
    ev += Evento.Llegada(g, Destino.BANCO)
    return Resultado(e.copy(huespedes = listOf(g)), ev)
}

private fun sortearHuesped(
    id: String, semilla: String, runId: String?, e: EstadoPosada, dia: Int, azar: Azar, config: GameConfig,
    pesos: List<Int>? = null, especies: List<String> = config.especiesComunes,
): Huesped {
    val k = "$semilla|huesped"
    val g = Huesped(
        id = id,
        especie = azar.elegir("$k|especie", especies, pesos),
        estilo = azar.elegir("$k|estilo", estilosDe(dia, config)),
        gusto = azar.elegir("$k|gusto", Gusto.entries),
        pelaje = azar.elegir("$k|pelaje", (0 until Contenido.PELAJES).toList()),
        nombre = azar.elegir("$k|nombre", Contenido.NOMBRES),
        rasgo = azar.elegir("$k|rasgo", Contenido.RASGOS),
        runId = runId,
        llegada = dia,
        esperaHasta = dia,
    )
    if (!config.huespedesUnicos) return g
    val s = Aspectos.sortear(k, g.especie, g.gusto, g.rasgo, azar, forzarRaro = e.sinRaro >= 5, primeraVez = g.especie !in e.album.especies)
    return g.copy(pelaje = s.pelaje, marca = s.marca, raro = s.raro, accesorios = s.accesorios)
}

/** Lleva la cuenta de llegadas sin raro para la garantía de la 6.ª. */
private fun EstadoPosada.contarRaro(g: Huesped): EstadoPosada = copy(sinRaro = if (g.raro != null) 0 else sinRaro + 1)

/**
 * Abrir la app el día [dia]: pasan las noches ya terminadas (hasta [dia] − 1) y la mañana de [dia].
 * La noche de hoy se cobra mañana. Así da igual entrar por la posada o por una carrera
 * (auditoría del lote 20, hallazgo 2).
 */
fun alDia(estado: EstadoPosada, dia: Int, azar: Azar, config: GameConfig = GameConfig()): Resultado {
    if (dia <= estado.hoy && dia - 1 <= estado.tarro.ultimaNoche) return Resultado(estado, emptyList())
    val ev = mutableListOf<Evento>()
    val (e, hucha) = ponerseAlDia(estado.guardarEstrellas(config), dia, azar, config, ev)
    return Resultado(e, ev, hucha)
}

/** Pasa las noches anteriores a [dia] y la mañana de [dia]. */
private fun ponerseAlDia(estado: EstadoPosada, dia: Int, azar: Azar, config: GameConfig, ev: MutableList<Evento>): Pair<EstadoPosada, Long> {
    var e = estado
    var hucha = 0L
    if (dia - 1 > e.tarro.ultimaNoche) {
        val r = pasarNoches(e, dia - 1, azar, config)
        e = r.estado; ev += r.eventos; hucha = r.aHuchaC
    }
    e = e.amanecer(dia, config, ev)
    return e.copy(hoy = maxOf(e.hoy, dia)) to hucha
}

/**
 * Procesa una carrera nueva: valida, aplica topes, avanza los cordones (con [kmOtra], los km
 * contados de la otra) y trae a alguien (banco, de paso o sigue). Antes pasa las noches pendientes
 * de días anteriores y la mañana del día de la carrera.
 */
fun procesarCarrera(
    estado: EstadoPosada,
    carrera: Carrera,
    kmOtra: Double,
    azar: Azar,
    config: GameConfig = GameConfig(),
    especiesVistasOtra: Set<String> = emptySet(),
    ilustres: ContextoIlustres = ContextoIlustres(especiesVistasOtra.filter { it in Contenido.ILUSTRE }.toSet()),
): Resultado {
    if (carrera.id in estado.carrerasProcesadas) return Resultado(estado)
    return procesarCarreraGuardada(estado.guardarEstrellas(config), carrera, kmOtra, azar, config, especiesVistasOtra, ilustres)
}

private fun procesarCarreraGuardada(
    estado: EstadoPosada,
    carrera: Carrera,
    kmOtra: Double,
    azar: Azar,
    config: GameConfig,
    especiesVistasOtra: Set<String>,
    ilustres: ContextoIlustres,
): Resultado {
    val ev = mutableListOf<Evento>()
    val dia = Dias.dia(carrera.inicio)
    val procesada = (estado.carrerasProcesadas + carrera.id).takeLast(config.carrerasRecordadas)
    val km = carrera.km
    val motivo = when {
        dia < 0 -> "La posada cuenta las salidas desde el 6 de enero de 2027."
        km < config.kmMinCarrera && carrera.tiempoMovS < config.minutosMinCarrera * 60 -> "La salida registrada no alcanzó ni 1 km ni 10 minutos en movimiento."
        carrera.distanciaM > 0 && carrera.tiempoMovS > 0 && carrera.tiempoMovS / 60.0 / km < config.ritmoMinimoMinKm -> "El ritmo registrado es inferior a 3:00 min/km. Puedes revisar la sesión en tu app de ejercicio."
        else -> null
    }
    if (motivo != null) {
        ev += Evento.CarreraDescartada(carrera.id, motivo)
        return Resultado(estado.copy(carrerasProcesadas = procesada), ev)
    }
    var (e, hucha) = ponerseAlDia(estado, dia, azar, config, ev)
    e = e.copy(carrerasProcesadas = procesada)

    // Los topes se cuentan por la fecha de la actividad, también si la carrera llega días después.
    val cd = e.carrerasDias.firstOrNull { it.dia == dia } ?: e.carrerasDia.takeIf { it.dia == dia } ?: CarrerasDia(dia)
    if (cd.n >= config.carrerasMaxDia) {
        ev += Evento.CarreraContada(carrera.id, dia, 0.0, traeHuesped = false)
        return Resultado(e, ev, hucha)
    }
    val kmC = maxOf(0.0, min(min(km, config.kmMaxCarrera), config.kmMaxDia - cd.km))
    val kmAntes = e.cordones.km(config)
    // Tula mira la salida antes de que se apunte: si dormía, se despierta.
    e = e.despertarTula(dia, ev)
    e = e.copy(
        carrerasDia = if (dia >= e.carrerasDia.dia) CarrerasDia(dia, cd.n + 1, cd.km + kmC) else e.carrerasDia,
        carrerasDias = (e.carrerasDias.filter { it.dia != dia } + CarrerasDia(dia, cd.n + 1, cd.km + kmC))
            .sortedBy { it.dia }.takeLast(config.carrerasRecordadas),
        cordones = e.cordones.copy(kmPropios = e.cordones.kmPropios + kmC, kmOtra = kmOtra),
        silencio = e.silencio.copy(
            salidas = (e.silencio.salidas + dia).distinct().sorted(),
            semanas = (e.silencio.semanas + Dias.semana(dia)).distinct().sorted(),
        ),
    )
    ev += Evento.CarreraContada(carrera.id, dia, kmC, traeHuesped = true)
    // El camino de las dos, la habitación de la 1.ª salida y los cordones, ANTES de que llame a la puerta.
    e = e.avanzarCamino(config, ev)
    if (!e.cordones.primeraSalida) {
        e = e.copy(cordones = e.cordones.copy(primeraSalida = true))
        if (config.habPrimeraSalida) e = e.abrirHabitacion("primera salida", config, ev)
    }
    ev += Evento.CordonesAvanzan(kmAntes, e.cordones.km(config))
    e = e.avanzarCordones(dia, config, ev)

    // ¿Un ilustre? Si su pista se cumple y aún no ha venido. Sin cuarto ni sillón libre, viene un común.
    // Antes, las insignias de las pistas cumplidas (también las de ilustres que ya están en la otra posada).
    val llega = ilustreQueLlega(e, carrera, ilustres, config)
    e = e.encenderInsignias(carrera, ilustres, config, ev)
    llega?.takeIf { hayCuartoLibre(e) || e.sillon == null }?.let { il ->
        return Resultado(e.recibirIlustre(il, dia, ev), ev, hucha)
    }
    // ¿Quién llega? Una especie común; las que no están en el álbum pesan ×4.
    val especies = especiesPosibles(e, config, dia)
    val vistas = e.album.especies.toSet() + especiesVistasOtra
    val pesos = especies.map { if (it in vistas) 1 else config.pesoEspecieNueva }
    val g = sortearHuesped("g-${carrera.id}", carrera.id, carrera.id, e, dia, azar, config, pesos, especies)
    if (config.huespedesUnicos) e = e.contarRaro(g)
    // ¿Dónde se queda?
    e = when {
        hayCuartoLibre(e) -> {
            ev += Evento.Llegada(g, Destino.BANCO)
            e.copy(huespedes = e.huespedes + g)
        }
        e.dePaso == null -> {
            ev += Evento.Llegada(g, Destino.DE_PASO)
            e.copy(dePaso = DePaso(g, dia, g.gusto))
        }
        butacas(e) > 1 && e.dePasoDos == null -> {
            ev += Evento.Llegada(g, Destino.DE_PASO)
            e.copy(dePasoDos = DePaso(g, dia, g.gusto))
        }
        Recibidor.BANCO_LARGO in e.mejoras && e.espera.size < config.esperaMax -> {
            ev += Evento.Llegada(g, Destino.ESPERA)
            e.copy(espera = e.espera + Espera(g, dia))
        }
        else -> {
            ev += Evento.Llegada(g, Destino.SIGUE)
            val p = Postal(TipoPostal.SIGUE_VIAJE, dia, g.especie, g.id, g.nombre)
            ev += Evento.PostalNueva(p)
            e.copy(album = e.album.copy(postales = e.album.postales + p))
        }
    }
    return Resultado(e, ev, hucha)
}

/** Los km de la otra han cambiado: avanzan tus cordones (y el camino de las dos). */
fun actualizarKmOtra(estado: EstadoPosada, kmOtra: Double, config: GameConfig = GameConfig()): Resultado {
    if (kmOtra == estado.cordones.kmOtra) return Resultado(estado)
    val ev = mutableListOf<Evento>()
    val antes = estado.cordones.km(config)
    var e = estado.guardarEstrellas(config).copy(cordones = estado.cordones.copy(kmOtra = kmOtra))
    e = e.avanzarCamino(config, ev)
    ev += Evento.CordonesAvanzan(antes, e.cordones.km(config))
    e = e.avanzarCordones(e.hoy, config, ev)
    // Los cuartos que se abren aquí los han abierto los km de la otra: se anota en su puerta.
    val abiertas = ev.filterIsInstance<Evento.HabitacionAbierta>().map { it.habitacion }.toSet()
    if (abiertas.isNotEmpty()) {
        e = e.copy(habitaciones = e.habitaciones.map { if (it.id in abiertas) it.copy(deLaOtra = e.hoy) else it })
        ev.replaceAll { if (it is Evento.HabitacionAbierta) it.copy(porLaOtra = true) else it }
    }
    return Resultado(e, ev)
}

/**
 * Calcula cada día pendiente hasta [hastaDia] incluido: por la mañana se despide el de paso; por la
 * noche, tarifas al tarro (con tope y rebose a la hucha), amistad, corazones y deseos nuevos.
 */
fun pasarNoches(estado: EstadoPosada, hastaDia: Int, azar: Azar, config: GameConfig = GameConfig()): Resultado {
    val ev = mutableListOf<Evento>()
    var e = estado
    var hucha = 0L
    for (d in (estado.tarro.ultimaNoche + 1)..hastaDia) {
        e = e.amanecer(d, config, ev).copy(hoy = maxOf(e.hoy, d))
        val n = e.noche(d, azar, config, ev)
        e = n.estado
        hucha += n.aHuchaC
    }
    return Resultado(e.copy(hoy = maxOf(e.hoy, hastaDia)), ev, hucha)
}

/** Aplica una acción de la jugadora el día [EstadoPosada.hoy]. */
fun aplicar(estado: EstadoPosada, accion: Accion, azar: Azar = AzarSemilla(), config: GameConfig = GameConfig()): Resultado {
    motivoRechazo(estado, accion, config)?.let { return Resultado(estado, listOf(Evento.Rechazada(accion, it))) }
    val ev = mutableListOf<Evento>()
    val carasAntes = carasActuales(estado, config)
    val hoy = estado.hoy
    var hucha = 0L
    var e = estado
    when (accion) {
        Accion.Recoger -> {
            val t = e.tarro.acumuladoC
            hucha = Math.round(t * config.huchaPorcentaje)
            ev += Evento.Recogido(t, t - hucha, hucha)
            e = e.copy(monedasC = e.monedasC + t - hucha, tarro = e.tarro.copy(acumuladoC = 0))
        }
        is Accion.Instalar -> {
            val hab = e.habitacion(accion.habitacion)!!.copy(huesped = accion.huesped)
            val g = e.huesped(accion.huesped)!!.copy(estado = EstadoHuesped.RESIDENTE)
            e = e.conHabitacion(hab).conHuesped(g)
            val cara = caraPuntos(e, g, hab, config)
            val propina = propinaInstalarseC(tarifaDe(e, g, hab, config), factorPrimeraNoche(e, config))
            e = e.copy(monedasC = e.monedasC + propina)
            if (g.especie !in e.album.especies) e = e.copy(album = e.album.copy(especies = e.album.especies + g.especie))
            ev += Evento.Instalado(g.id, hab.id, cara, propina)
            // La primera carta de un ilustre llega al darle cuarto (con 0 de amistad ya tiene 1 corazón).
            if (g.ilustre != null && config.regalosCorazones && e.album.cartas.none { it.huesped == g.id && it.numero == 1 }) {
                e = e.copy(album = e.album.copy(cartas = e.album.cartas + Carta(g.id, g.especie, g.nombre, hoy, 1, g.ilustre)))
            }
            if (g.deseo == null && corazonesDe(g.amistad, config) < 5) e = e.nuevoDeseo(g, azar, config, ev)
        }
        is Accion.Colocar -> e = colocar(e, accion.habitacion, accion.mueble, accion.hueco, true, config, ev)
        is Accion.CumplirDeseo -> {
            val hab = e.habitacionDe(accion.huesped)!!
            e = colocar(e, hab.id, accion.mueble, accion.hueco, true, config, ev)
        }
        is Accion.Quitar -> {
            val hab = e.habitacion(accion.habitacion)!!
            val m: String
            val nueva = if (accion.hueco == null) {
                m = hab.papel!!; hab.copy(papel = null)
            } else {
                m = hab.muebles[accion.hueco]; hab.copy(muebles = hab.muebles.filterIndexed { i, _ -> i != accion.hueco })
            }
            ev += Evento.Quitado(hab.id, m)
            e = e.conHabitacion(nueva).alAlmacen(m)
        }
        is Accion.Comprar -> {
            val m = M.getValue(accion.mueble)
            val nueva = m.id !in e.coleccion
            e = e.pagar(m.precio, m.id, ev).alAlmacen(m.id).aColeccion(m.id)
            ev += Evento.AlAlmacen(m.id)
            e = e.copy(ultimaCompra = UltimaCompra(m.id, m.precio, nueva))
        }
        is Accion.Devolver -> {
            val u = e.ultimaCompra!!
            e = e.copy(monedasC = e.monedasC + u.precio * 100L, ultimaCompra = null).alAlmacen(u.mueble, -1)
            if (u.nueva) e = e.copy(coleccion = e.coleccion - u.mueble)
            ev += Evento.Devuelto(u.mueble, u.precio * 100L)
        }
        is Accion.AtenderDePaso -> {
            val dp = e.enButaca(accion.huesped)!!
            var resultado = 0
            if (accion.mueble != null) {
                val m = M.getValue(accion.mueble)
                if (accion.comprar) e = e.pagar(m.precio, m.id, ev).alAlmacen(m.id).aColeccion(m.id)
                resultado = if (hoy >= config.dePasoPistaDesde && m.estilo == dp.huesped.estilo) 2 else 1
            }
            ev += Evento.DePasoAtendido(dp.huesped.id, accion.mueble, resultado)
            e = e.conButaca(dp.huesped.id, dp.copy(atendido = true, atendidoDia = hoy, resultado = resultado, prestado = accion.mueble))
        }
        is Accion.QuedarseDePaso -> {
            // Pasa del banco de la entrada a residente, como al instalar. Si ya lo habías atendido,
            // cobra hoy la propina que dejaría al irse; no hay postal porque no se va.
            val dp = e.enButaca(accion.huesped)!!
            val propinaDePaso = if (!dp.atendido) 0L else 100L * when (dp.resultado) { 2 -> config.propinaDePasoEstilo; 1 -> config.propinaDePasoOk; else -> config.propinaDePaso }
            val g = dp.huesped.copy(estado = EstadoHuesped.RESIDENTE, deseo = null)
            val hab = e.habitacion(accion.habitacion)!!.copy(huesped = g.id)
            e = e.conButaca(dp.huesped.id, null).copy(huespedes = e.huespedes + g, monedasC = e.monedasC + propinaDePaso).conHabitacion(hab)
            if (e.dePaso == null && e.dePasoDos != null) e = e.copy(dePaso = e.dePasoDos, dePasoDos = null)
            val cara = caraPuntos(e, g, hab, config)
            val propina = propinaInstalarseC(tarifaDe(e, g, hab, config), factorPrimeraNoche(e, config))
            e = e.copy(monedasC = e.monedasC + propina)
            if (g.especie !in e.album.especies) e = e.copy(album = e.album.copy(especies = e.album.especies + g.especie))
            ev += Evento.DePasoSeQueda(g.id, hab.id, propinaDePaso)
            ev += Evento.Instalado(g.id, hab.id, cara, propina)
            if (corazonesDe(g.amistad, config) < 5) e = e.nuevoDeseo(g, azar, config, ev)
        }
        is Accion.ElegirPagina -> {
            e = e.desbloquearPagina(paginaDe(e, accion.estilo, config)!!, ev, config)
            e = e.copy(cordones = e.cordones.copy(paginasPorElegir = e.cordones.paginasPorElegir - 1))
        }
        is Accion.ComprarRopa -> {
            val r = Contenido.ROPA_POR_ID.getValue(accion.ropa)
            e = e.pagar(r.precio, "ropa:${r.id}", ev)
            e = e.copy(jugadora = e.jugadora.copy(ropa = e.jugadora.ropa.copy(tiene = e.jugadora.ropa.tiene + r.id)))
            ev += Evento.RopaComprada(r.id)
        }
        is Accion.Vestir -> {
            val ropa = e.jugadora.ropa
            val puesta = if (accion.ropa == null) ropa.puesta - accion.parte else ropa.puesta + (accion.parte to accion.ropa)
            e = e.copy(jugadora = e.jugadora.copy(ropa = ropa.copy(puesta = puesta)))
            ev += Evento.Vestida(accion.parte, accion.ropa)
        }
        is Accion.ComprarExterior -> {
            val p = Contenido.EXTERIOR_POR_ID.getValue(accion.pieza)
            e = e.pagar(p.precio, "exterior:${p.id}", ev).copy(exterior = e.exterior + p.id)
        }
        is Accion.RecibirRegalo -> {
            val m = M.getValue(accion.mueble)
            val p = Postal(TipoPostal.REGALO, hoy, accion.de ?: "", accion.de)
            e = e.alAlmacen(m.id).copy(album = e.album.copy(postales = e.album.postales + p))
            ev += Evento.AlAlmacen(m.id)
            ev += Evento.PostalNueva(p)
        }
        is Accion.CambiarPosadera -> e = e.copy(jugadora = e.jugadora.copy(posadera = accion.posadera))
        is Accion.Mejorar -> {
            e = e.pagar(Recibidor.precio(accion.mejora, config)!!, "mejora:${accion.mejora}", ev).copy(mejoras = e.mejoras + accion.mejora)
            ev += Evento.MejoraHecha(accion.mejora)
            // La butaca doble o el banco largo pueden recibir ya a quien espera.
            e = e.recolocarRecibidor(hoy, config, ev)
        }
        is Accion.PonerFachada -> e = e.ponerFachada(accion.pieza, ev)
        Accion.Ampliar -> {
            val s = siguienteEtapa(e, config)!!
            e = e.pagar(s.obra, "obra:etapa${s.etapa}", ev).copy(obra = hoy + 1)
            ev += Evento.ObraEmpieza(s.etapa, hoy + 1)
        }
    }
    // Solo se puede deshacer justo después de comprar: cualquier otra acción la olvida.
    if (accion !is Accion.Comprar && e.ultimaCompra != null) e = e.copy(ultimaCompra = null)
    ev += difCaras(carasAntes, carasActuales(e, config))
    return Resultado(e.guardarEstrellas(config), ev, hucha)
}

/** Coloca [mueble] (del almacén o comprándolo) y, si cumple el deseo visible del huésped del cuarto, lo cumple. */
private fun colocar(estado: EstadoPosada, habId: String, mueble: String, hueco: Int?, cumplir: Boolean, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    var e = estado
    val hab = e.habitacion(habId)!!
    val enCuartoAntes = hab.muebles.map(::base).toSet()
    val delAlmacen = (e.almacen[mueble] ?: 0) > 0
    if (delAlmacen) e = e.alAlmacen(mueble, -1)
    else {
        val m = M.getValue(mueble)
        e = e.pagar(m.precio, m.id, ev).aColeccion(m.id)
    }
    val obra = obraDe(hab, mueble, config)
    if (obra > 0) e = e.pagar(obra, "obra", ev)
    val (nueva, sale) = habitacionTras(hab, mueble, hueco, config)
    e = e.conHabitacion(nueva)
    if (sale != null) e = e.alAlmacen(sale)
    ev += Evento.Colocado(habId, mueble, delAlmacen, sale)
    val g = hab.huesped?.let { e.huesped(it) }
    val cumpleDeseo = g?.deseo?.let { d -> if (config.cuartosV2) cumpleEn(e, g, d, mueble, hab, nueva) else cumple(g, d, mueble, enCuartoAntes) } ?: false
    if (cumplir && g != null && deseoVisible(g, e.hoy) && cumpleDeseo) {
        e = e.cumplirDeseo(g, mueble, e.hoy, config, ev)
    }
    return e
}

/** Un cambio hipotético en un cuarto, para «pasaría a contento». */
sealed interface Cambio {
    data object Ninguno : Cambio
    /** Sin [hueco] y con el cuarto lleno, se supone que sale el mueble que menos le aporta. */
    data class Poner(val mueble: String, val hueco: Int? = null) : Cambio
    /** Sin [hueco], se quita el papel. */
    data class Quitar(val hueco: Int?) : Cambio
}

/** La cara que pondría [huesped] en [habitacion] con [cambio] (también para elegir cuarto). */
fun caraSi(
    estado: EstadoPosada,
    huesped: String,
    habitacion: String,
    cambio: Cambio = Cambio.Ninguno,
    config: GameConfig = GameConfig(),
): Cara {
    val g = estado.huesped(huesped) ?: error("No hay huésped $huesped")
    val hab = estado.habitacion(habitacion) ?: error("No hay habitación $habitacion")
    fun c(muebles: List<String>, papel: String?) = desglose(estado, g, hab, config, muebles, papel).cara
    if (config.cuartosV2 && cambio is Cambio.Poner) {
        val h = habitacionTras(hab, cambio.mueble, cambio.hueco, config).first
        return desglose(estado, g, h, config).cara
    }
    return when (cambio) {
        Cambio.Ninguno -> c(hab.muebles, hab.papel)
        is Cambio.Quitar -> if (cambio.hueco == null) c(hab.muebles, null) else c(hab.muebles.filterIndexed { i, _ -> i != cambio.hueco }, hab.papel)
        is Cambio.Poner -> when {
            M[cambio.mueble]?.esPapel == true -> c(hab.muebles, cambio.mueble)
            cambio.hueco != null && cambio.hueco < hab.muebles.size ->
                c(hab.muebles.mapIndexed { i, x -> if (i == cambio.hueco) cambio.mueble else x }, hab.papel)
            hab.muebles.size < config.huecosDeNivel(hab.nivel) -> c(hab.muebles + cambio.mueble, hab.papel)
            else -> hab.muebles.indices.map { i -> c(hab.muebles.mapIndexed { j, x -> if (j == i) cambio.mueble else x }, hab.papel) }.maxBy { it.ordinal }
        }
    }
}
