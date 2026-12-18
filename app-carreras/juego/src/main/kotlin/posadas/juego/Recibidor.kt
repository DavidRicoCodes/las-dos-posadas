package posadas.juego

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

/**
 * C4 y C5: las mejoras del recibidor (REVISION-1 §5, con los precios de `estudio-economia.md` §c) y las
 * etapas de la bota (§b), con sus estrellas (§d). Todo lo que dan se calcula aquí; los valores, en [GameConfig].
 */
object Recibidor {
    const val TINAJA = "tinaja"
    const val TINAJA_LAZO = "tinaja_lazo"
    const val MOSTRADOR = "mostrador"
    const val BUTACA = "butaca"
    const val BANCO_LARGO = "banco_largo"

    /** En el orden en que se enseñan. */
    val MEJORAS = listOf(TINAJA, TINAJA_LAZO, MOSTRADOR, BUTACA, BANCO_LARGO)

    fun precio(id: String, config: GameConfig): Int? = when (id) {
        TINAJA -> config.precioTinaja
        TINAJA_LAZO -> config.precioTinajaLazo
        MOSTRADOR -> config.precioMostrador
        BUTACA -> config.precioButaca
        BANCO_LARGO -> config.precioBancoLargo
        else -> null
    }

    /** Lo que falta para poder comprarla (sin contar el dinero), o null. */
    fun requisito(e: EstadoPosada, id: String, config: GameConfig): String? = when (id) {
        TINAJA_LAZO -> if (TINAJA !in e.mejoras) "Primero necesitas la tinaja." else null
        BUTACA -> if (e.habitaciones.size < config.butacaHabitaciones) "al abrir ${config.butacaHabitaciones} habitaciones" else null
        else -> null
    }
}

/** Nivel del tarro: 1 (el de siempre), 2 (tinaja) o 3 (tinaja con lazo). */
fun nivelTarro(e: EstadoPosada): Int = when {
    Recibidor.TINAJA_LAZO in e.mejoras -> 3
    Recibidor.TINAJA in e.mejoras -> 2
    else -> 1
}

/** Días de propinas que guarda el tarro: 3, 4 con la tinaja, 5 con el lazo. */
fun diasTarro(e: EstadoPosada, config: GameConfig = GameConfig()): Int = config.tarroDias + nivelTarro(e) - 1

/** Huéspedes de paso que caben en el recibidor. */
fun butacas(e: EstadoPosada): Int = if (Recibidor.BUTACA in e.mejoras) 2 else 1

/** Por cuánto se multiplica la primera noche al instalarse (×2; ×2,5 con el mostrador). */
fun factorPrimeraNoche(e: EstadoPosada, config: GameConfig = GameConfig()): Double =
    if (Recibidor.MOSTRADOR in e.mejoras) config.primeraNocheMostrador else config.propinaInstalarse.toDouble()

/**
 * Lo que se multiplican las tarifas de la noche: la etapa de la bota y el lazo de la tinaja, con tope
 * (`topeMultiplicador`) para que la economía siga clara.
 */
fun multiplicadorNoche(e: EstadoPosada, config: GameConfig = GameConfig()): Double {
    val etapa = config.etapaMultiplicador.getOrElse(e.etapa - 1) { 1.0 }
    val lazo = if (Recibidor.TINAJA_LAZO in e.mejoras) 1.0 + config.tarroLazoExtra else 1.0
    return min(etapa * lazo, config.topeMultiplicador)
}

internal fun conMultiplicador(c: Long, e: EstadoPosada, config: GameConfig): Long = (c * multiplicadorNoche(e, config)).roundToLong()

// ---------------------------------------------------------------- estrellas y etapas

/**
 * Puntos de la posada (0-100): un 70 % de la media de encanto de los cuartos abiertos y un 30 % de lo que
 * se ve desde fuera (mejoras del recibidor, piezas de la bota y el encanto del jardín de las dos).
 */
fun puntosPosada(e: EstadoPosada, config: GameConfig = GameConfig()): Int {
    val cuartos = e.habitaciones
    val media = if (cuartos.isEmpty()) 0.0 else cuartos.sumOf { encanto(e, it.id, config) }.toDouble() / cuartos.size
    val fuera = min(100, 15 * e.mejoras.size + 10 * e.exterior.size + 15 * Fachada.decorados(e) + e.encantoJardin / 5)
    return (0.7 * min(media, 100.0) + 0.3 * fuera).toInt()
}

/** Estrellas de la posada (1-5): no dan dinero, abren las etapas. */
fun estrellas(e: EstadoPosada, config: GameConfig = GameConfig()): Int {
    val p = puntosPosada(e, config)
    return 1 + config.estrellasUmbral.count { p >= it }
}

/** Las estrellas que cuentan para pedir la obra: las de ahora o las más altas que tuvo, la mayor. */
fun estrellasDePermiso(e: EstadoPosada, config: GameConfig = GameConfig()): Int = max(estrellas(e, config), e.estrellasAlcanzadas)

/** Guarda las estrellas de ahora si son las más altas que ha tenido. */
internal fun EstadoPosada.guardarEstrellas(config: GameConfig): EstadoPosada {
    val n = estrellas(this, config)
    return if (n > estrellasAlcanzadas) copy(estrellasAlcanzadas = n) else this
}

/** Puntos que faltan para la siguiente estrella; null con 5. */
fun puntosParaEstrella(e: EstadoPosada, config: GameConfig = GameConfig()): Int? =
    config.estrellasUmbral.firstOrNull { puntosPosada(e, config) < it }?.let { it - puntosPosada(e, config) }

/** Lo que pide la siguiente etapa. [kmAyuda]: el requisito bajó un tercio por llevar mucho en esta. */
data class SiguienteEtapa(val etapa: Int, val km: Double, val estrellas: Int, val obra: Int, val kmAyuda: Boolean)

fun siguienteEtapa(e: EstadoPosada, config: GameConfig = GameConfig()): SiguienteEtapa? {
    val i = e.etapa // índice de la siguiente en las listas (etapa 2 → índice 1)
    if (i >= config.etapaKm.size) return null
    val ayuda = e.hoy - e.etapaDesde >= config.etapaAyudaDias
    val km = config.etapaKm[i] * (if (ayuda) config.etapaAyudaFactor else 1.0)
    return SiguienteEtapa(e.etapa + 1, km, config.etapaEstrellas[i], config.etapaObra[i], ayuda)
}

/** Lo que aún falta para pedir la obra (sin contar el dinero), o null si se puede. */
fun faltaParaEtapa(e: EstadoPosada, config: GameConfig = GameConfig()): String? {
    val s = siguienteEtapa(e, config) ?: return "ya es de cuento"
    if (e.obra != null) return "ya está en obras"
    val km = e.cordones.km(config)
    if (km < s.km) return "quedan ${String.format(java.util.Locale.ROOT, "%.1f", s.km - km).replace('.', ',')} km de cordón"
    if (estrellasDePermiso(e, config) < s.estrellas) return "se abre con ${s.estrellas} estrellas"
    return null
}

/** Por la mañana del día de estreno, la obra termina y la bota cambia. Idempotente. */
internal fun EstadoPosada.estrenarObra(dia: Int, ev: MutableList<Evento>): EstadoPosada {
    val o = obra ?: return this
    if (dia < o) return this
    ev += Evento.EtapaNueva(etapa + 1)
    return copy(etapa = etapa + 1, etapaDesde = dia, obra = null)
}

// ---------------------------------------------------------------- la butaca doble y el banco largo

/** El de paso con ese id (o el primero si es null), en cualquiera de las dos butacas. */
fun EstadoPosada.enButaca(id: String? = null): DePaso? =
    if (id == null || dePaso?.huesped?.id == id) dePaso else dePasoDos?.takeIf { it.huesped.id == id }

internal fun EstadoPosada.conButaca(id: String, dp: DePaso?): EstadoPosada =
    if (dePaso?.huesped?.id == id) copy(dePaso = dp) else copy(dePasoDos = dp)

/**
 * Por la mañana, tras despedir a los de paso: el segundo pasa a la primera butaca, quien espera en el
 * banco largo ocupa la butaca libre, y quien lleva [GameConfig.esperaNoches] noches sin sitio sigue su viaje.
 */
internal fun EstadoPosada.recolocarRecibidor(dia: Int, config: GameConfig, ev: MutableList<Evento>): EstadoPosada {
    var e = this
    if (e.dePaso == null && e.dePasoDos != null) e = e.copy(dePaso = e.dePasoDos, dePasoDos = null)
    while (e.espera.isNotEmpty() && (e.dePaso == null || (butacas(e) > 1 && e.dePasoDos == null))) {
        val w = e.espera.first()
        val dp = DePaso(w.huesped, dia, w.huesped.gusto)
        ev += Evento.DeLaEspera(w.huesped.id, Destino.DE_PASO)
        e = if (e.dePaso == null) e.copy(dePaso = dp, espera = e.espera.drop(1)) else e.copy(dePasoDos = dp, espera = e.espera.drop(1))
    }
    val (siguen, quedan) = e.espera.partition { dia >= it.desde + config.esperaNoches }
    for (w in siguen) {
        val p = Postal(TipoPostal.SIGUE_VIAJE, dia, w.huesped.especie, w.huesped.id, w.huesped.nombre)
        ev += Evento.Llegada(w.huesped, Destino.SIGUE)
        ev += Evento.PostalNueva(p)
        e = e.copy(album = e.album.copy(postales = e.album.postales + p))
    }
    return if (siguen.isEmpty()) e else e.copy(espera = quedan)
}

/** Al abrirse un cuarto, quien espera en el banco largo lo tiene reservado. */
internal fun EstadoPosada.esperaACuarto(ev: MutableList<Evento>): EstadoPosada {
    if (espera.isEmpty() || !hayCuartoLibre(this)) return this
    val w = espera.first()
    ev += Evento.DeLaEspera(w.huesped.id, Destino.BANCO)
    return copy(espera = espera.drop(1), huespedes = huespedes + w.huesped.copy(estado = EstadoHuesped.BANCO))
}
