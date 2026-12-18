package posadas.juego

/**
 * Huéspedes que no se repiten (lote 19 de Astra): especie, pelaje, una marca o un motivo raro y
 * accesorios que delatan el gusto. Todo se sortea al llegar y se guarda en el [Huesped].
 */
enum class Zona { CABEZA, CARA, CUELLO, MANO, ESPALDA }

/** [pista]: la clave de un gusto, un rasgo o «viaje». */
data class Accesorio(val id: String, val pista: String, val zona: Zona, val dice: String)

object Aspectos {
    /** Especies del lote 19 y los km del cordón personal con que empiezan a llegar (se ajusta en la fase E). */
    val ESPECIES_POR_KM: List<Pair<Double, String>> = listOf(
        4.0 to "zorro", 9.0 to "nutria", 15.0 to "buho", 58.0 to "caracol",
    )

    /**
     * Lote 36 (ESPECIES.md): la segunda tanda abre por meses, para no cargar enero. Desde el día 1 del mes
     * llega si el cordón propio tiene esos km; a las cuatro semanas de abrir, llega igualmente.
     */
    val ESPECIES_POR_MES: List<Triple<Int, Double, String>> = listOf(
        Triple(2, 10.0, "tejon"), Triple(2, 18.0, "cerdita"), Triple(3, 14.0, "cabra"), Triple(3, 22.0, "tortuga"),
        Triple(4, 27.0, "ajolote"), Triple(4, 32.0, "abeja"), Triple(5, 38.0, "tucan"), Triple(6, 44.0, "burro"),
    )

    /** Las de la segunda tanda que ya pueden llegar el día [dia] con [km] en el cordón. */
    fun especiesDelMes(dia: Int, km: Double): List<String> {
        if (dia < 0) return emptyList()
        val f = Dias.fecha(dia)
        return ESPECIES_POR_MES.filter { (mes, k, _) ->
            val abre = java.time.LocalDate.of(2027, mes, 1)
            !f.isBefore(abre) && (km >= k || !f.isBefore(abre.plusWeeks(4)))
        }.map { it.third }
    }

    val MARCAS: List<String> = listOf("antifaz", "pecas", "calcetines", "babero", "ojo", "punta", "lunares", "rayas")
    val RAROS: List<String> = listOf("estrellitas", "motas", "degradado")
    /** El pelaje raro es el cuarto de cada especie. */
    const val PELAJE_RARO = 3

    val ACCESORIOS: List<Accesorio> = listOf(
        Accesorio("farol_mano", "luz", Zona.MANO, "Trae un farol"),
        Accesorio("vela_palmatoria", "luz", Zona.MANO, "Trae una vela"),
        Accesorio("diadema_luciernaga", "luz", Zona.CABEZA, "Lleva una luciérnaga en el pelo"),
        Accesorio("gorro_estrella", "luz", Zona.CABEZA, "Lleva un gorro de estrellas"),
        Accesorio("gorro_lana", "textil", Zona.CABEZA, "Lleva un gorro de lana"),
        Accesorio("bufanda_rayas", "textil", Zona.CUELLO, "Lleva una bufanda de rayas"),
        Accesorio("ovillo_agujas", "textil", Zona.MANO, "Trae un ovillo y agujas"),
        Accesorio("chal_ganchillo", "textil", Zona.CUELLO, "Lleva un chal de ganchillo"),
        Accesorio("flor_oreja", "plantas", Zona.CABEZA, "Lleva una flor en la oreja"),
        Accesorio("sombrero_flores", "plantas", Zona.CABEZA, "Lleva un sombrero con flores"),
        Accesorio("maceta_brazos", "plantas", Zona.MANO, "Trae una maceta en brazos"),
        Accesorio("corona_hojas", "plantas", Zona.CABEZA, "Lleva una corona de hojas"),
        Accesorio("gafas_redondas", "lectura", Zona.CARA, "Lleva gafas redondas"),
        Accesorio("libro_brazo", "lectura", Zona.MANO, "Trae un libro"),
        Accesorio("cartera_cuero", "lectura", Zona.MANO, "Trae una cartera de cuero"),
        Accesorio("pluma_oreja", "lectura", Zona.CABEZA, "Lleva una pluma en la oreja"),
        Accesorio("cesta_magdalenas", "golosinas", Zona.MANO, "Trae una cesta de magdalenas"),
        Accesorio("piruleta", "golosinas", Zona.MANO, "Trae una piruleta"),
        Accesorio("tarro_miel", "golosinas", Zona.MANO, "Trae un tarro de miel"),
        Accesorio("cuchara_palo", "golosinas", Zona.MANO, "Trae una cuchara de palo"),
        Accesorio("prismaticos", "ventanera", Zona.MANO, "Trae unos prismáticos"),
        Accesorio("carta_mano", "cotilla", Zona.MANO, "Trae una carta"),
        Accesorio("flautilla", "musical", Zona.MANO, "Trae una flautilla"),
        Accesorio("babero_cuadros", "golosa", Zona.CUELLO, "Lleva un babero de cuadros"),
        Accesorio("lupa", "coleccionista", Zona.MANO, "Trae una lupa"),
        Accesorio("lazo_grande", "presumida", Zona.CABEZA, "Lleva un lazo grande"),
        Accesorio("antifaz_dormir", "dormilona", Zona.CABEZA, "Lleva un antifaz de dormir"),
        Accesorio("martillo_madera", "manitas", Zona.MANO, "Trae un martillo de madera"),
        Accesorio("mochila", "viaje", Zona.ESPALDA, "Lleva mochila"),
        Accesorio("bolsa_tela", "viaje", Zona.ESPALDA, "Lleva una bolsa de tela"),
        Accesorio("sombrero_paja", "viaje", Zona.CABEZA, "Lleva un sombrero de paja"),
        Accesorio("paraguas", "viaje", Zona.MANO, "Trae un paraguas"),
    )
    val ACCESORIO: Map<String, Accesorio> = ACCESORIOS.associateBy { it.id }

    /** El primero de cada gusto, el que mejor se lee, para la primera visita de una especie. */
    private val CLARO = mapOf("luz" to "farol_mano", "textil" to "ovillo_agujas", "plantas" to "maceta_brazos", "lectura" to "libro_brazo", "golosinas" to "piruleta")

    private val SIN_CABEZA = setOf("caracol", "cabra", "liebre", "raton", "rana", "pato", "petirrojo", "buho")
    private val SIN_ESPALDA = setOf("zorro", "tortuga", "caracol")
    private val SIN_CUELLO = setOf("tortuga", "caracol")
    private val PAREJAS = setOf(
        setOf(Zona.CABEZA, Zona.MANO), setOf(Zona.CABEZA, Zona.CUELLO), setOf(Zona.CARA, Zona.MANO), setOf(Zona.CARA, Zona.ESPALDA),
    )

    /** Si [especie] puede llevar [a] (orejas, cuernos, antenas, caparazón…). */
    fun cabe(especie: String, a: Accesorio): Boolean = when {
        a.zona == Zona.CABEZA && especie in SIN_CABEZA -> false
        a.id == "paraguas" && especie in SIN_CABEZA -> false
        a.zona == Zona.ESPALDA && especie in SIN_ESPALDA -> false
        a.zona == Zona.CUELLO && especie in SIN_CUELLO -> false
        else -> true
    }

    /** Si dos accesorios van juntos: una pieza por zona, en las parejas que Astra ha probado. */
    fun juntos(a: Accesorio, b: Accesorio): Boolean {
        if (setOf(a.zona, b.zona) !in PAREJAS) return false
        val ids = setOf(a.id, b.id)
        if ("paraguas" in ids) return false
        if ("gafas_redondas" in ids && ids.any { it in setOf("lupa", "cuchara_palo", "piruleta") }) return false
        return true
    }

    /** Si la marca se ve en [especie] con esos accesorios. */
    fun marcaVale(especie: String, marca: String, accesorios: List<Accesorio>): Boolean = when {
        especie == "caracol" && marca in setOf("calcetines", "lunares", "babero") -> false
        especie == "tortuga" && marca in setOf("lunares", "babero") -> false
        especie in setOf("tejon", "erizo", "buho") && marca in setOf("ojo", "antifaz", "pecas") -> false
        especie == "cerdita" && marca == "pecas" -> false
        marca in setOf("punta", "rayas") && accesorios.any { it.zona == Zona.CABEZA } -> false
        marca == "babero" && accesorios.any { it.zona == Zona.CUELLO } -> false
        else -> true
    }

    class Sorteo(val pelaje: Int, val marca: String?, val raro: String?, val accesorios: List<String>)

    /**
     * Sortea el aspecto con la clave [k]. [forzarRaro]: la garantía del GDD §3.1 (un raro como tarde en la
     * 6.ª llegada). [primeraVez]: la especie no está aún en el álbum, así que el accesorio es el más claro.
     */
    fun sortear(k: String, especie: String, gusto: Gusto, rasgo: String, azar: Azar, forzarRaro: Boolean, primeraVez: Boolean): Sorteo {
        val raro = forzarRaro || azar.siCon("$k|raro", 0.05)
        val delGusto = ACCESORIOS.filter { it.pista == gusto.clave && cabe(especie, it) }
        val principal = (if (primeraVez) ACCESORIO[CLARO[gusto.clave]]?.takeIf { cabe(especie, it) } else null)
            ?: delGusto.takeIf { it.isNotEmpty() }?.let { azar.elegir("$k|accesorio", it) }
        val lista = listOfNotNull(principal).toMutableList()
        if (principal != null && azar.siCon("$k|segundo", 0.25)) {
            val otros = ACCESORIOS.filter { (it.pista == rasgo || it.pista == "viaje") && cabe(especie, it) && juntos(principal, it) }
            if (otros.isNotEmpty()) lista += azar.elegir("$k|segundo_cual", otros)
        }
        val pelaje = if (raro) PELAJE_RARO else azar.elegir("$k|pelaje", (0 until Contenido.PELAJES).toList())
        val marca = if (raro) null else MARCAS.filter { marcaVale(especie, it, lista) }.takeIf { it.isNotEmpty() }?.let { azar.elegir("$k|marca", it) }
        val motivo = if (raro) azar.elegir("$k|motivo", RAROS) else null
        return Sorteo(pelaje, marca, motivo, lista.map { it.id })
    }
}
