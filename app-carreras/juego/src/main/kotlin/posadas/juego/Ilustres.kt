package posadas.juego

import java.time.Instant

/**
 * Lo que el motor no sabe de una carrera y hace falta para las pistas de los ilustres (GDD §3.7).
 * Lo rellena la app con los datos de las dos.
 */
data class ContextoIlustres(
    /** Ilustres que ya están en la posada de la otra: son únicos. */
    val vistosOtra: Set<String> = emptySet(),
    /** Las dos han salido hoy. */
    val diaDeLazo: Boolean = false,
    /** Hay un limonero en la posada de la otra o en el jardín del lazo. */
    val limoneroFuera: Boolean = false,
    /** Km de esta semana sumando esta carrera (null: se usa solo esta carrera). */
    val kmSemana: Double? = null,
    /** Pegatinas que he dejado en la puerta de la otra (Blasco). */
    val pegatinasDejadas: Int = 0,
    /** Días de lazo distintos de siempre, contando hoy si lo es (Rufina, Eusebio). */
    val diasDeLazo: Int = 0,
    /** Semanas distintas en que han salido las dos, contando esta (Anselmo, Trinidad). */
    val semanasDeLasDos: Int = 0,
    /** Km de esta semana sumando las dos y esta carrera (Mercedes); null: solo los míos. */
    val kmSemanaLasDos: Double? = null,
)

/** Hora de inicio de la carrera, en Madrid. */
private fun hora(c: Carrera): Int = Instant.ofEpochMilli(c.inicio).atZone(Dias.ZONA).hour

/** Mes (1-12) y día de la semana (1 lunes … 7 domingo) de la carrera, en Madrid. */
private fun mes(c: Carrera): Int = Instant.ofEpochMilli(c.inicio).atZone(Dias.ZONA).monthValue
private fun diaSemana(c: Carrera): Int = Instant.ofEpochMilli(c.inicio).atZone(Dias.ZONA).dayOfWeek.value

/** Los de temporada: si hay varias pistas cumplidas, primero el que solo puede venir en estos meses (lote 28). */
private val DE_TEMPORADA = setOf("rosario", "jacinta", "facundo", "trinidad")

/** Ids (sin teñido) de todo lo puesto en los cuartos. */
fun EstadoPosada.colocados(): Set<String> =
    habitaciones.flatMap { it.muebles + listOfNotNull(it.papel, it.suelo, it.vista) }.map(::base).toSet()

private fun EstadoPosada.tieneColocado(cond: (Mueble) -> Boolean): Boolean = colocados().any { id -> M[id]?.let(cond) == true }

/** ¿Se cumple la pista de [id] con esta carrera? */
fun pistaCumplida(e: EstadoPosada, id: String, c: Carrera, ctx: ContextoIlustres, config: GameConfig = GameConfig()): Boolean = when (id) {
    "bartolo" -> hora(c).let { it in config.horasAmanecer || it in config.horasAtardecer } &&
        e.tieneColocado { it.estilo == Estilo.NOCHE && it.gusto == Gusto.LUZ }
    "cayetano" -> c.tiempoMovS > config.calmaMinutos * 60 && c.km > 0 && c.tiempoMovS / 60.0 / c.km >= config.calmaRitmoMinKm &&
        e.tieneColocado { it.estilo == Estilo.BOSQUE && it.gusto == Gusto.PLANTAS }
    "nieves" -> (ctx.kmSemana ?: c.km) >= config.nievesKmSemana && "barreno" in e.colocados()
    "abu" -> ctx.diaDeLazo && ("limonero" in e.colocados() || ctx.limoneroFuera)
    "candida" -> "invitacion:ilustre_cordon" in e.cordones.guardados
    // Los 14 del lote 28 (ILUSTRES.md, «Índice de integración»).
    "felix" -> hora(c) in 16..19
    "ines" -> e.tieneColocado { it.estilo == Estilo.BOSQUE && it.gusto == Gusto.PLANTAS }
    "rosario" -> mes(c) in setOf(12, 1, 2) && diaSemana(c) == 6
    "blasco" -> ctx.pegatinasDejadas >= 3
    "rufina" -> ctx.diasDeLazo >= 4
    "gaspar" -> e.habitaciones.size >= 4
    "pilar" -> e.album.cartas.size >= 6
    "anselmo" -> ctx.semanasDeLasDos >= 6
    "mercedes" -> (ctx.kmSemanaLasDos ?: ctx.kmSemana ?: c.km) >= 9.0
    "jacinta" -> mes(c) in 3..5 && e.tieneColocado { it.sitio == Sitio.VENTANA }
    "leonor" -> e.cordones.kmPropios + e.cordones.kmOtra >= 100.0
    "facundo" -> mes(c) in 6..8 && e.silencio.recuerdos.distinct().size >= 4
    "trinidad" -> mes(c) in 9..11 && ctx.semanasDeLasDos >= 10
    "eusebio" -> ctx.diasDeLazo >= 10
    else -> false
}

/** Las insignias de esta jugadora: las de las pistas cumplidas, las de quien vino a su posada y Melchora. */
fun insignias(e: EstadoPosada): Set<String> = (e.album.insignias + e.album.ilustres + "melchora").toSet()

/**
 * Las pistas que esta carrera cumple por primera vez para esta jugadora: se enciende su insignia. Si el
 * ilustre ya vino a la otra posada, no vuelve, pero ella también lo celebra (lote 30).
 */
internal fun EstadoPosada.encenderInsignias(c: Carrera, ctx: ContextoIlustres, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    if (!config.ilustres) return this
    val tengo = insignias(this)
    val nuevas = Contenido.ILUSTRES.map { it.id }.filter { it != "melchora" && it !in tengo && pistaCumplida(this, it, c, ctx, config) }
    if (nuevas.isEmpty()) return this
    // Lote 41: si el ilustre ya vive en la otra posada, su segunda insignia trae una postal para las dos.
    val dia = Dias.dia(c.inicio)
    val postales = nuevas.filter { it in ctx.vistosOtra }.mapNotNull { id ->
        ev += Evento.InsigniaTambien(id)
        Contenido.ILUSTRE[id]?.let { Postal(TipoPostal.INSIGNIA, dia, it.especie, id, it.nombre) }
    }
    return copy(album = album.copy(insignias = album.insignias + nuevas, postales = album.postales + postales))
}

/** Ilustres conocidos en las dos posadas. */
fun ilustresConocidos(e: EstadoPosada, ctx: ContextoIlustres = ContextoIlustres()): Set<String> =
    (e.album.ilustres + e.huespedes.mapNotNull { it.ilustre } + listOfNotNull(e.sillon?.ilustre) + ctx.vistosOtra).toSet()

/** El ilustre que trae esta carrera, si alguno cumple su pista y aún no ha venido. Cándida, la primera. */
internal fun ilustreQueLlega(e: EstadoPosada, c: Carrera, ctx: ContextoIlustres, config: GameConfig): Ilustre? {
    if (!config.ilustres) return null
    // Fase E: uno cada [GameConfig.diasEntreIlustres] días por posada, para que enero no se llene.
    if (Dias.dia(c.inicio) - e.ultimoIlustre < config.diasEntreIlustres) return null
    val conocidos = ilustresConocidos(e, ctx)
    val orden = Contenido.ILUSTRES.filter { it.id != "melchora" }.sortedBy { if (it.id == "candida") 0 else if (it.id in DE_TEMPORADA) 1 else 2 }
    return orden.firstOrNull { it.id !in conocidos && pistaCumplida(e, it.id, c, ctx, config) }
}

/** Recibe al ilustre: al banco si hay cuarto; si no, al sillón de la posadera. Nunca de paso. */
internal fun EstadoPosada.recibirIlustre(il: Ilustre, dia: Int, ev: MutableList<Evento>): EstadoPosada {
    val g = Huesped(il.id, il.especie, il.nombre, 0, il.estilo, il.gusto, il.rasgo, ilustre = il.id, llegada = dia, esperaHasta = dia)
    var e = copy(album = album.copy(ilustres = album.ilustres + il.id), ultimoIlustre = dia)
    if (il.id == "candida") e = e.copy(cordones = e.cordones.copy(guardados = e.cordones.guardados - "invitacion:ilustre_cordon"))
    val destino = if (hayCuartoLibre(e)) Destino.BANCO else Destino.SILLON
    ev += Evento.IlustreLlega(il.id, destino)
    ev += Evento.Llegada(g, destino)
    return if (destino == Destino.BANCO) e.copy(huespedes = e.huespedes + g) else e.copy(sillon = g)
}

/** Al abrirse un cuarto, el ilustre del sillón es el primero en tenerlo. */
internal fun EstadoPosada.sillonACuarto(ev: MutableList<Evento>): EstadoPosada {
    val g = sillon ?: return this
    if (!hayCuartoLibre(this)) return this
    ev += Evento.DeLaEspera(g.id, Destino.BANCO)
    return copy(sillon = null, huespedes = huespedes + g.copy(estado = EstadoHuesped.BANCO))
}


/**
 * Auditoría 3.3: si un ilustre está a la vez en las dos posadas (llegó a las dos sin conexión), se queda en la que lo
 * recibió antes (a igual día, en la de Mei). La otra libera su sitio sin perder la insignia, las cartas ni los
 * regalos. Las dos reciben una postal que reconoce el hallazgo de las dos. Lo calculan igual los dos móviles, y se
 * puede repetir sin efecto: la postal sale una sola vez por ilustre.
 */
fun resolverIlustresRepetidos(mia: EstadoPosada, suya: EstadoPosada, soyMei: Boolean): Resultado {
    // Cuándo lo recibió cada una: su día de llegada si sigue en la posada; −1 si ya se mudó al costurero.
    fun cuando(e: EstadoPosada, id: String): Int? =
        (e.huespedes.firstOrNull { it.ilustre == id } ?: e.sillon?.takeIf { it.ilustre == id })?.llegada
            ?: (-1).takeIf { id in e.album.mudados }
    val ev = mutableListOf<Evento>()
    var e = mia
    for (il in Contenido.ILUSTRES) {
        if (il.id == "melchora") continue
        val yo = cuando(e, il.id) ?: continue
        val ella = cuando(suya, il.id) ?: continue
        val pierdo = ella < yo || (ella == yo && !soyMei)
        val postal = e.album.postales.none { it.tipo == TipoPostal.PISTA_COMPARTIDA && it.huesped == il.id }
        if (pierdo) {
            val hab = e.habitaciones.firstOrNull { it.huesped == il.id }?.id
            e = e.copy(
                huespedes = e.huespedes.filter { it.ilustre != il.id },
                habitaciones = e.habitaciones.map { if (it.huesped == il.id) it.copy(huesped = null) else it },
                sillon = e.sillon?.takeIf { it.ilustre != il.id },
                album = e.album.copy(
                    mudados = e.album.mudados - il.id,
                    insignias = (e.album.insignias + il.id).distinct(),
                ),
            )
            ev += Evento.IlustreCompartido(il.id, il.nombre, seQueda = false, habitacion = hab)
        } else if (postal) {
            ev += Evento.IlustreCompartido(il.id, il.nombre, seQueda = true)
        }
        if (postal) e = e.copy(album = e.album.copy(postales = e.album.postales + Postal(TipoPostal.PISTA_COMPARTIDA, maxOf(yo, ella, 0), il.especie, il.id, il.nombre)))
    }
    return Resultado(e, ev)
}
