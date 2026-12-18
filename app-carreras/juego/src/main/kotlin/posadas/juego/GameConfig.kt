package posadas.juego

import kotlinx.serialization.Serializable

/**
 * Todos los números de la v1, con los valores de `simulacion.py` (GameConfig). Las monedas, en
 * monedas enteras (el estado las guarda en céntimos). Se fusiona con `config/game` con [conCambios].
 */
@Serializable
data class GameConfig(
    // --- Carreras ---
    val kmMaxCarrera: Double = 8.0,
    val kmMaxDia: Double = 10.0,
    val carrerasMaxDia: Int = 2,
    val kmMinCarrera: Double = 1.0,
    val minutosMinCarrera: Int = 10,
    /** Se descarta si el ritmo medio es más rápido que esto (min/km). */
    val ritmoMinimoMinKm: Double = 3.0,
    val ayudaPareja: Double = 0.25,
    val habPrimeraSalida: Boolean = true,

    // --- Tarifas y felicidad ---
    val tarifaBase: Int = 6,
    val multAGusto: Double = 1.0,
    val multContento: Double = 1.4,
    val multEncantado: Double = 1.8,
    val umbralContento: Int = 5,
    val umbralEncantado: Int = 11,
    val ptsLoQuePidio: Int = 3,
    /** Con lo que pidió en el cuarto, como mínimo contento. */
    val sueloLoQuePidio: Boolean = true,
    val tarroDias: Int = 3,
    val reboseAHucha: Boolean = true,
    val propinaInstalarse: Int = 2,
    val propinaDeseo: Int = 25,
    val propinaDeseoEstilo: Int = 40,

    // --- De paso ---
    val propinaDePasoOk: Int = 20,
    val propinaDePasoEstilo: Int = 30,
    val propinaDePaso: Int = 8,
    val dePasoPistaDesde: Int = 26,

    // --- Amistad ---
    val ptsDiaAGusto: Int = 1,
    val ptsDiaContento: Int = 2,
    val ptsDiaEncantado: Int = 3,
    val ptsDeseo: Int = 5,
    val ptsDeseoEstilo: Int = 8,
    /** Puntos acumulados para 1, 2, 3, 4 y 5 corazones. */
    val corazones: List<Int> = listOf(0, 12, 30, 55, 90),
    val tarifaDeCasa: Int = 2,
    val bonusAnfitrion: Int = 1,
    val esperaDeseo: Int = 5,
    val esperaDeseoRapida: Int = 1,
    val caprichoDesde: Int = 26,
    val caprichoEspera: Int = 10,
    /** Lote 30: días que un ilustre se queda tras sus 5 corazones antes de mudarse al costurero. */
    val diasHastaMudanza: Int = 3,
    /** Fase E: como mucho un ilustre nuevo por posada en estos días (en el ensayo del 34 llamaban 10 en enero). */
    val diasEntreIlustres: Int = 7,
    val caprichoPropina: Int = 10,
    /** «Se siente en casa»: +1 por cada umbral de deseos cumplidos alcanzado. */
    val seSienteEnCasa: List<Int> = listOf(1, 3),
    val huchaPorcentaje: Double = 0.10,
    /** Lo que da cada pieza productiva del jardín a cada tarro por noche (C3), y el ×1,5 si está regado. */
    val jardinRentaC: Long = 100,
    val jardinRiego: Double = 1.5,

    // --- Deseos ---
    /** El 1.er deseo: algo de su gusto de este precio o menos. */
    val precioPrimerDeseo: Int = 90,
    /** Deseo abierto a partir del 4.º: su gusto con esta probabilidad; si no, una categoría al azar. */
    val probGustoPropio: Double = 0.5,

    // --- Posada ---
    val habitacionesMax: Int = 6,
    /** Huecos de mueble por nivel de habitación (1, 2, 3). */
    val huecos: List<Int> = listOf(3, 4, 5),
    val costeMejora2: Int = 200,
    val costeMejora3: Int = 450,

    // --- C4: mejoras del recibidor (REVISION-1 §5; precios del estudio de economía §c) ---
    val precioTinaja: Int = 250,
    val precioTinajaLazo: Int = 500,
    val precioMostrador: Int = 350,
    val precioButaca: Int = 400,
    val precioBancoLargo: Int = 200,
    /** Habitaciones abiertas que pide la butaca doble. */
    val butacaHabitaciones: Int = 4,
    /** Lo que suma el lazo de la tinaja a las tarifas de la noche. */
    val tarroLazoExtra: Double = 0.05,
    val primeraNocheMostrador: Double = 2.5,
    /** Sitios del banco largo para quien llega sin cuarto, y noches que espera antes de seguir su viaje. */
    val esperaMax: Int = 2,
    val esperaNoches: Int = 2,

    // --- C5: ilustres de pista (GDD §3.7) ---
    val ilustres: Boolean = true,
    /** A los 3 corazones: el exclusivo del ilustre o el recuerdo de la especie (lote 13). */
    val regalosCorazones: Boolean = true,
    /** Horas de Madrid que cuentan como amanecer y atardecer (Bartolo). */
    val horasAmanecer: List<Int> = (6..9).toList(),
    val horasAtardecer: List<Int> = (17..21).toList(),
    /** Cayetano: más de tantos minutos y a ritmo de paseo (min/km o más). */
    val calmaMinutos: Int = 20,
    val calmaRitmoMinKm: Double = 7.5,
    /** Nieves: km en una semana. */
    val nievesKmSemana: Double = 5.0,

    // --- C5: la bota crece (estudio de economía §b y §d). Índice 0 = etapa 1. ---
    val etapaKm: List<Double> = listOf(0.0, 20.0, 60.0, 100.0, 160.0),
    val etapaEstrellas: List<Int> = listOf(0, 2, 3, 4, 5),
    val etapaObra: List<Int> = listOf(0, 250, 500, 900, 1500),
    val etapaMultiplicador: List<Double> = listOf(1.0, 1.03, 1.06, 1.10, 1.15),
    /** El total de multiplicadores de la noche (etapa × lazo) nunca pasa de aquí. */
    val topeMultiplicador: Double = 1.15,
    /** Puntos de la posada para 2, 3, 4 y 5 estrellas. */
    val estrellasUmbral: List<Int> = listOf(32, 48, 62, 76),
    /** Tras tantos días en una etapa, los km de la siguiente bajan un tercio. */
    val etapaAyudaDias: Int = 70,
    val etapaAyudaFactor: Double = 2.0 / 3.0,
    val bienvenida: Int = 150,
    /** Ropa a la venta desde el día 0 (el script: la de origen «inicio»). */
    val ropaInicial: List<String> = Contenido.ROPA.filter { it.origen == "inicio" }.map { it.id },

    // --- Cuartos v2 (REVISION-1 §3 y §4.2) ---
    /** Huecos con tipo, capas (suelo y ventana), encanto y deseos de cuarto, ambiente y conjunto. Con false, las reglas de simulacion.py. */
    val cuartosV2: Boolean = true,
    /** Encanto (0-100) que hace falta para estar encantado. */
    val encantoParaEncantado: Int = 50,
    /** Obra al cambiar un suelo o una ventana que ya estaba (el primero no paga obra). */
    val costeObraPiso: Int = 60,
    val costeObraVista: Int = 120,
    /** Desde qué día llegan los deseos de capa, de ambiente y de conjunto. */
    val diaDeseoCapa: Int = 7,
    val diaDeseoAmbiente: Int = 14,
    val diaDeseoConjunto: Int = 45,
    /** Desde qué día los deseos de ambiente piden 3 cosas en vez de 2. */
    val diaAmbienteDeTres: Int = 90,
    /** Peso de cada tipo de deseo (a partir del segundo deseo de cada huésped). */
    val pesosDeseo: Map<TipoDeseo, Int> = mapOf(
        TipoDeseo.CONCRETO to 2, TipoDeseo.ABIERTO to 2, TipoDeseo.CAPA to 2, TipoDeseo.AMBIENTE to 3, TipoDeseo.CONJUNTO to 1,
    ),

    // --- Versiones y contenido ---
    /** Día de la v1.1 (1 de febrero de 2027). Antes, los ojales de versión 11 se guardan. */
    val diaV11: Int = 26,
    val estilosV1: List<Estilo> = listOf(Estilo.BOSQUE, Estilo.HUERTA, Estilo.DULCE),
    /** Especies comunes. El script incluye el topo; el arte de la v1 (GDD 19.7), no. */
    val especiesComunes: List<String> = Contenido.ESPECIES_INICIO,
    /** Peso de una especie que aún no está en el álbum (las vistas pesan 1). */
    val pesoEspecieNueva: Int = 4,
    /** Lote 19: aspecto sorteado (marca, raro y accesorios) y las 8 especies nuevas por km. */
    val huespedesUnicos: Boolean = true,
    /**
     * Camino de las dos (km de las dos en la temporada): el script lo da desde el día 0 (petirrojo,
     * páginas de invierno, corona y orejeras). El GDD 19.1 lo deja en silencio hasta la v1.1.
     */
    val caminoTemporada: Boolean = true,
    val caminoUmbrales: List<Int> = listOf(2, 6, 12, 25, 45, 75),
    /** Carreras recientes que el motor recuerda para no procesar dos veces la misma. */
    val carrerasRecordadas: Int = 60,
) {
    fun huecosDeNivel(nivel: Int): Int =
        if (cuartosV2) SITIOS_HUECO.sumOf { capacidad(it, nivel) } else huecos[(nivel - 1).coerceIn(0, huecos.lastIndex)]

    /** Huecos de [sitio] en un cuarto de [nivel] (cuartos v2). Las capas tienen 1. */
    fun capacidad(sitio: Sitio, nivel: Int): Int = when (sitio) {
        Sitio.SUELO, Sitio.PARED -> if (nivel >= 2) 2 else 1
        Sitio.MESA, Sitio.VENTANA -> if (nivel >= 3) 2 else 1
        else -> 1
    }

    fun ptsDia(cara: Cara): Int = when (cara) {
        Cara.A_GUSTO -> ptsDiaAGusto
        Cara.CONTENTO -> ptsDiaContento
        Cara.ENCANTADO -> ptsDiaEncantado
        Cara.DE_CASA -> ptsDiaAGusto
    }

    /** Tarifa por noche de una cara, en céntimos. */
    fun tarifaC(cara: Cara): Long = when (cara) {
        Cara.A_GUSTO -> centimos(tarifaBase * multAGusto)
        Cara.CONTENTO -> centimos(tarifaBase * multContento)
        Cara.ENCANTADO -> centimos(tarifaBase * multEncantado)
        Cara.DE_CASA -> tarifaDeCasa * 100L
    }

    /**
     * Sobrescribe con `config/game` de Firestore. Las claves son las de `simulacion.py`
     * (TARIFA_BASE, UMBRAL_ENCANTADO…). Las que no conoce se ignoran.
     */
    fun conCambios(cambios: Map<String, Any?>): GameConfig {
        var c = this
        for ((k, v) in cambios) {
            val n = v as? Number ?: (v as? String)?.toDoubleOrNull()
            val b = v as? Boolean
            c = when (k) {
                "KM_MAX_CARRERA" -> n?.let { c.copy(kmMaxCarrera = it.toDouble()) }
                "KM_MAX_DIA" -> n?.let { c.copy(kmMaxDia = it.toDouble()) }
                "CARRERAS_MAX_DIA" -> n?.let { c.copy(carrerasMaxDia = it.toInt()) }
                "KM_MIN_CARRERA" -> n?.let { c.copy(kmMinCarrera = it.toDouble()) }
                "AYUDA_PAREJA" -> n?.let { c.copy(ayudaPareja = it.toDouble()) }
                "HAB_PRIMERA_SALIDA" -> b?.let { c.copy(habPrimeraSalida = it) }
                "TARIFA_BASE" -> n?.let { c.copy(tarifaBase = it.toInt()) }
                "UMBRAL_CONTENTO" -> n?.let { c.copy(umbralContento = it.toInt()) }
                "UMBRAL_ENCANTADO" -> n?.let { c.copy(umbralEncantado = it.toInt()) }
                "PTS_LO_QUE_PIDIO" -> n?.let { c.copy(ptsLoQuePidio = it.toInt()) }
                "TARRO_DIAS" -> n?.let { c.copy(tarroDias = it.toInt()) }
                "REBOSE_A_HUCHA" -> b?.let { c.copy(reboseAHucha = it) }
                "PROPINA_INSTALARSE" -> n?.let { c.copy(propinaInstalarse = it.toInt()) }
                "PROPINA_DESEO" -> n?.let { c.copy(propinaDeseo = it.toInt()) }
                "PROPINA_DESEO_ESTILO" -> n?.let { c.copy(propinaDeseoEstilo = it.toInt()) }
                "PROPINA_DE_PASO_OK" -> n?.let { c.copy(propinaDePasoOk = it.toInt()) }
                "PROPINA_DE_PASO_ESTILO" -> n?.let { c.copy(propinaDePasoEstilo = it.toInt()) }
                "PROPINA_DE_PASO" -> n?.let { c.copy(propinaDePaso = it.toInt()) }
                "DE_PASO_PISTA_DESDE" -> n?.let { c.copy(dePasoPistaDesde = it.toInt()) }
                "PTS_DESEO" -> n?.let { c.copy(ptsDeseo = it.toInt()) }
                "PTS_DESEO_ESTILO" -> n?.let { c.copy(ptsDeseoEstilo = it.toInt()) }
                "TARIFA_DE_CASA" -> n?.let { c.copy(tarifaDeCasa = it.toInt()) }
                "BONUS_ANFITRION" -> n?.let { c.copy(bonusAnfitrion = it.toInt()) }
                "ESPERA_DESEO" -> n?.let { c.copy(esperaDeseo = it.toInt()) }
                "ESPERA_DESEO_RAPIDA" -> n?.let { c.copy(esperaDeseoRapida = it.toInt()) }
                "CAPRICHO_DESDE" -> n?.let { c.copy(caprichoDesde = it.toInt()) }
                "CAPRICHO_ESPERA" -> n?.let { c.copy(caprichoEspera = it.toInt()) }
                "CAPRICHO_PROPINA" -> n?.let { c.copy(caprichoPropina = it.toInt()) }
                "HUCHA_PORCENTAJE" -> n?.let { c.copy(huchaPorcentaje = it.toDouble()) }
                "JARDIN_RENTA_C" -> n?.let { c.copy(jardinRentaC = it.toLong()) }
                "JARDIN_RIEGO" -> n?.let { c.copy(jardinRiego = it.toDouble()) }
                "HABITACIONES_MAX" -> n?.let { c.copy(habitacionesMax = it.toInt()) }
                "DIA_V11" -> n?.let { c.copy(diaV11 = it.toInt()) }
                "CAMINO_TEMPORADA" -> b?.let { c.copy(caminoTemporada = it) }
                else -> null
            } ?: c
        }
        return c
    }

    companion object {
        /** Los huecos con tipo, en el orden en que se enseñan. */
        val SITIOS_HUECO = listOf(Sitio.CAMA, Sitio.TECHO, Sitio.PARED, Sitio.VENTANA, Sitio.MESA, Sitio.SUELO)

        /** Las reglas del script (sin cuartos v2): las de los tests de paridad. */
        val LEGADO = GameConfig(cuartosV2 = false, regalosCorazones = false, ilustres = false)

        /**
         * La v1 tal como la dibuja el GDD (19.1 y 19.7): 4 especies comunes (sin topo) y el camino
         * de las dos en silencio. Los tests de paridad usan los valores por defecto (los del script).
         */
        val SOLO_ARTE_V1 = GameConfig(
            especiesComunes = listOf("erizo", "liebre", "raton", "rana"),
            caminoTemporada = false,
            ropaInicial = listOf("bufanda_cordon", "diadema_flor", "gorro_lana", "corona_reyes"),
        )
    }
}

/** Monedas (con decimales) a céntimos, redondeando. */
fun centimos(monedas: Double): Long = Math.round(monedas * 100.0)
