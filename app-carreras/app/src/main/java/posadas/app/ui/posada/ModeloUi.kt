package posadas.app.ui.posada

/**
 * Lo que la escena necesita para dibujarse. Se construye a partir del estado del motor
 * (ver Mapeo.kt) y no sabe nada de reglas: solo pinta y avisa de toques.
 */
enum class Cara { AGusto, Contento, Encantado }

enum class Especie { Gata, Ardilla, Erizo, Liebre, Raton, Rana, Topo, Oveja, Pato, Petirrojo, Melchora, Zorro, Tejon, Nutria, Buho, Cabra, Cerdita, Tortuga, Caracol, Bartolo, Cayetano, Nieves, Abu, Candida,
    /** Posaderas del lote 27 (la gata y la ardilla ya estaban). */
    Perra, Zorra, Mapache, PandaRoja,
    /** Los 14 ilustres del lote 28. */
    Felix, Ines, Rosario, Blasco, Rufina, Gaspar, Pilar, Anselmo, Mercedes, Jacinta, Leonor, Facundo, Trinidad, Eusebio,
    /** La segunda tanda de vecinos (lote 36). */
    Ajolote, Tucan, Abeja, Burro }

/** Lo que hace único a un huésped (lote 19): marca o motivo raro, y lo que trae. */
data class AspectoUi(
    val marca: String? = null, val raro: String? = null, val accesorios: List<String> = emptyList(),
    /** Solo la posadera (lote 27): «flor-menta». Ya sin él si la ropa puesta lo tapa. */
    val complemento: String? = null,
)

data class DeseoUi(
    val texto: String,          // «una lamparita de pinza» / «algo para leer»
    val categoria: String?,     // luz, textil, plantas, lectura, golosinas (para el icono)
    val itemId: String?,        // si es concreto
)

data class HuespedUi(
    val id: String,
    val nombre: String,
    val especie: Especie,
    val pelaje: Int,
    val cara: Cara,
    val corazones: Int,
    val deseo: DeseoUi?,
    val semilla: Int = id.hashCode(),
    val aspecto: AspectoUi = AspectoUi(),
)

data class MuebleUi(val id: String, val nombre: String, val categoria: String, val estilo: String?)

data class CuartoUi(
    val id: String,              // h1..h6
    val abierto: Boolean,
    val nivel: Int,
    val huecos: Int,
    val muebles: List<MuebleUi>,
    val papel: MuebleUi?,
    val huesped: HuespedUi?,
    val kmParaAbrir: Double?,    // solo si está cerrado y es el siguiente
    val suelo: String? = null,   // capas de los cuartos v2
    val vista: String? = null,
    /** El cuarto del motor, para dibujarlo igual que de cerca (C1). */
    val hab: posadas.juego.Habitacion? = null,
)

data class PosaderaUi(val nombre: String, val especie: Especie, val pelaje: Int, val cara: Cara = Cara.Contento, val ropa: List<String> = emptyList(), val aspecto: AspectoUi = AspectoUi())

data class RecibidorUi(
    val banco: List<HuespedUi>,          // esperan cuarto
    val dePaso: HuespedUi?,              // en la butaca
    val tarroMonedas: Int,
    val tarroLleno: Float,               // 0..1
    /** C4: 1, 2 (tinaja) o 3 (tinaja con lazo). */
    val tarroNivel: Int = 1,
    val mejoras: Set<String> = emptySet(),
    /** C4: el segundo de paso (butaca doble) y quienes esperan en el banco largo. */
    val dePasoDos: HuespedUi? = null,
    val espera: List<HuespedUi> = emptyList(),
    /** El ilustre que espera cuarto en el sillón de la posadera (lote 25). */
    val sillon: HuespedUi? = null,
)

data class EscenaUi(
    val esMei: Boolean,                  // menta o lavanda
    val posadera: PosaderaUi,
    val cuartos: List<CuartoUi>,
    val recibidor: RecibidorUi,
    val otraEsMei: Boolean,
    /** Cuartos abiertos de la otra: su zapatilla pequeña solo enseña esos (GDD §98). */
    val otraCuartos: Int = 1,
    /** Lo comprado para la zapatilla por fuera: cordon_menta, cordon_lavanda, parche_limon, parche_estrella, puntera_cereza, veleta. */
    val exterior: List<String> = emptyList(),
    /** C5: etapa de la bota (1-5). */
    val etapa: Int = 1,
    /** C5: la bota está en obras (el andamio, hasta el estreno). */
    val obra: Boolean = false,
    /** C5: la versión puesta en cada sitio de la fachada, y la inicial del letrero. */
    val fachada: Map<posadas.juego.SitioFachada, String> = emptyMap(),
)
