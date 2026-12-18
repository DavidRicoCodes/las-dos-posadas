package posadas.juego

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Versión del motor; la app la enseña en depuración. */
fun version(): String = "juego-1"

/** `contenidoVersion` de los datos de este archivo (GDD 19.3). */
const val CONTENIDO_VERSION = 4

@Serializable
enum class Estilo {
    @SerialName("bosque") BOSQUE,
    @SerialName("huerta") HUERTA,
    @SerialName("dulce") DULCE,
    @SerialName("marinero") MARINERO,
    @SerialName("noche") NOCHE;

    val clave: String get() = name.lowercase()
}

@Serializable
enum class Gusto {
    @SerialName("luz") LUZ,
    @SerialName("textil") TEXTIL,
    @SerialName("plantas") PLANTAS,
    @SerialName("lectura") LECTURA,
    @SerialName("golosinas") GOLOSINAS;

    val clave: String get() = name.lowercase()
}

/**
 * Dónde va un mueble en el cuarto (cuartos v2, REVISION-1 §4.2). PAPEL, PISO y VISTA son capas: una por
 * cuarto, no ocupan hueco. Los demás son huecos con tipo; cuántos hay de cada uno depende del nivel.
 */
@Serializable
enum class Sitio {
    @SerialName("suelo") SUELO,
    @SerialName("pared") PARED,
    @SerialName("mesa") MESA,
    @SerialName("techo") TECHO,
    @SerialName("ventana") VENTANA,
    @SerialName("cama") CAMA,
    @SerialName("papel") PAPEL,
    @SerialName("piso") PISO,
    @SerialName("vista") VISTA;

    val esCapa: Boolean get() = this == PAPEL || this == PISO || this == VISTA
}

/** Hueco del cuerpo de la posadera para la ropa (en la v1 solo cabeza y cuello). */
@Serializable
enum class Parte {
    @SerialName("cabeza") CABEZA,
    @SerialName("cuello") CUELLO,
    @SerialName("cuerpo") CUERPO,
    @SerialName("espalda") ESPALDA,
}

/**
 * Un mueble del catálogo. [precio] en monedas enteras. [pagina] es la página del catálogo que lo
 * desbloquea («basicos», «bosque_1», «invierno_1»…). Los papeles no ocupan hueco.
 */
@Serializable
data class Mueble(
    val id: String,
    val nombre: String,
    val estilo: Estilo?,
    val gusto: Gusto?,
    val precio: Int,
    val pagina: String,
    val sitio: Sitio = if (id.startsWith("papel")) Sitio.PAPEL else Sitio.SUELO,
    /** Solo existe con los cuartos v2 (con `cuartosV2 = false` no entra en el catálogo). */
    val v2: Boolean = false,
) {
    val esPapel: Boolean get() = sitio == Sitio.PAPEL
    val esCapa: Boolean get() = sitio.esCapa
}

/** [origen]: «inicio» (a la venta desde el día 0), «ojal» (por orden, 2 por ojal de ropa), «invierno» (camino de las dos), «lazo», «sellos». */
@Serializable
data class Ropa(val id: String, val nombre: String, val precio: Int, val origen: String, val parte: Parte)

@Serializable
data class Exterior(val id: String, val nombre: String, val precio: Int)

@Serializable
enum class TipoOjal { HABITACION, PAGINA, ROPA, EXTERIOR, PERMISO, ESPECIE, INVITACION }

/**
 * Un ojal de tus cordones (GDD 4.6 y 19.1). [dato]: número de habitación, «favorito»/«elegir»,
 * cuántas prendas o piezas, nivel del permiso, cuántas especies o el id de la invitación.
 * [version] = 1 si su premio existe en la v1; 11 si antes del 1 de febrero se guarda
 * («llega en la próxima versión»).
 */
@Serializable
data class Ojal(val km: Int, val tipo: TipoOjal, val dato: String, val version: Int = 1)

/** Ilustre: huésped único con estilo y gusto fijos. */
@Serializable
data class Ilustre(val id: String, val nombre: String, val especie: String, val estilo: Estilo, val gusto: Gusto, val rasgo: String, val pista: String = "")

object Contenido {
    /** Sitio de cada mueble de la simulación (los que no salen aquí van al suelo). */
    private val SITIO: Map<String, Sitio> = mapOf(
        "lamparita" to Sitio.MESA, "maceta" to Sitio.MESA, "libros" to Sitio.MESA, "galletas" to Sitio.MESA,
        "farol_seta" to Sitio.MESA, "manta_hojas" to Sitio.CAMA, "estante_rama" to Sitio.PARED,
        "candil" to Sitio.MESA, "mantel" to Sitio.MESA, "nyoras" to Sitio.TECHO,
        "lampara_magdalena" to Sitio.TECHO, "tarta" to Sitio.MESA, "estante_caramelo" to Sitio.PARED,
        "farol_barco" to Sitio.TECHO, "caracola" to Sitio.VENTANA, "hamaca" to Sitio.CAMA,
        "vela" to Sitio.MESA, "leche_miel" to Sitio.MESA, "edredon" to Sitio.CAMA, "atlas" to Sitio.MESA,
        "roscon" to Sitio.MESA, "farol_nieve" to Sitio.VENTANA, "belen" to Sitio.MESA,
        "botijo" to Sitio.VENTANA, "azulejo" to Sitio.PARED, "globo" to Sitio.MESA,
        "farolillo_papel" to Sitio.TECHO, "planta_colgante" to Sitio.TECHO,
    )

    /** Capas y huecos nuevos de los cuartos v2 (REVISION-1 §4.2). */
    private val MUEBLES_V2: List<Mueble> = listOf(
        // Suelos (obra)
        Mueble("piso_tarima", "Tarima de pino", null, null, 40, "basicos", Sitio.PISO, true),
        Mueble("piso_musgo", "Alfombra de musgo", Estilo.BOSQUE, null, 90, "bosque_1", Sitio.PISO, true),
        Mueble("piso_barro", "Baldosa de barro", Estilo.HUERTA, null, 90, "huerta_1", Sitio.PISO, true),
        Mueble("piso_damero", "Damero rosa", Estilo.DULCE, null, 90, "dulce_1", Sitio.PISO, true),
        Mueble("piso_cubierta", "Tablones de cubierta", Estilo.MARINERO, null, 90, "marinero_1", Sitio.PISO, true),
        Mueble("piso_noche", "Moqueta azul noche", Estilo.NOCHE, null, 90, "noche_1", Sitio.PISO, true),
        // Ventanas con vista (obra)
        Mueble("vista_tejados", "Ventana a los tejados", null, null, 60, "basicos", Sitio.VISTA, true),
        Mueble("vista_pinar", "Ventana al pinar", Estilo.BOSQUE, null, 120, "bosque_2", Sitio.VISTA, true),
        Mueble("vista_huerta", "Ventana a la huerta", Estilo.HUERTA, null, 120, "huerta_2", Sitio.VISTA, true),
        Mueble("vista_pasteleria", "Ventana a la pastelería", Estilo.DULCE, null, 120, "dulce_2", Sitio.VISTA, true),
        Mueble("vista_mar", "Ventana al mar", Estilo.MARINERO, null, 120, "marinero_2", Sitio.VISTA, true),
        Mueble("vista_estrellas", "Ventana a las estrellas", Estilo.NOCHE, null, 120, "noche_2", Sitio.VISTA, true),
        // Camas, techo, pared y ventana
        Mueble("cama_hierro", "Cama de hierro", null, Gusto.TEXTIL, 50, "basicos", Sitio.CAMA, true),
        Mueble("colcha_ganchillo", "Colcha de ganchillo", Estilo.HUERTA, Gusto.TEXTIL, 90, "huerta_1", Sitio.CAMA, true),
        Mueble("cama_dosel", "Cama con dosel", Estilo.DULCE, Gusto.TEXTIL, 140, "dulce_2", Sitio.CAMA, true),
        Mueble("bombilla", "Bombilla con tulipa", null, Gusto.LUZ, 30, "basicos", Sitio.TECHO, true),
        Mueble("lampara_cesta", "Lámpara de cesta", Estilo.BOSQUE, Gusto.LUZ, 90, "bosque_2", Sitio.TECHO, true),
        Mueble("cuadro_flores", "Cuadro de flores secas", null, Gusto.PLANTAS, 35, "basicos", Sitio.PARED, true),
        Mueble("cortina_lino", "Cortina de lino", null, Gusto.TEXTIL, 35, "basicos", Sitio.VENTANA, true),
    )

    /** Catálogo C2 (diseno-juego/catalogo-c2.md): las piezas nuevas con arte de los lotes 03-05. Precios provisionales (fase E). */
    private val MUEBLES_C2: List<Mueble> = listOf(
        // Bosque
        Mueble("guirnalda_bellotas", "Guirnalda de bellotas", Estilo.BOSQUE, Gusto.GOLOSINAS, 60, "bosque_1", Sitio.TECHO, true),
        Mueble("movil_hojas", "Móvil de hojas secas", Estilo.BOSQUE, Gusto.PLANTAS, 70, "bosque_1", Sitio.TECHO, true),
        Mueble("tapiz_bosque", "Tapiz del bosque", Estilo.BOSQUE, Gusto.TEXTIL, 90, "bosque_2", Sitio.PARED, true),
        Mueble("aplique_luciernagas", "Aplique de luciérnagas", Estilo.BOSQUE, Gusto.LUZ, 90, "bosque_2", Sitio.PARED, true),
        Mueble("cuadro_seta", "Cuadro de la seta", Estilo.BOSQUE, Gusto.PLANTAS, 70, "bosque_1", Sitio.PARED, true),
        Mueble("terrario_musgo", "Terrario de musgo", Estilo.BOSQUE, Gusto.PLANTAS, 80, "bosque_2", Sitio.VENTANA, true),
        Mueble("tarro_moras", "Tarro de moras", Estilo.BOSQUE, Gusto.GOLOSINAS, 50, "bosque_1", Sitio.VENTANA, true),
        Mueble("cortina_hojas", "Cortina de hojas", Estilo.BOSQUE, Gusto.TEXTIL, 70, "bosque_1", Sitio.VENTANA, true),
        Mueble("libro_setas", "Libro de setas", Estilo.BOSQUE, Gusto.LECTURA, 70, "bosque_1", Sitio.MESA, true),
        Mueble("bizcocho_castanas", "Bizcocho de castañas", Estilo.BOSQUE, Gusto.GOLOSINAS, 60, "bosque_2", Sitio.MESA, true),
        Mueble("tocon_cojin", "Tocón con cojín", Estilo.BOSQUE, Gusto.TEXTIL, 80, "bosque_2", Sitio.SUELO, true),
        Mueble("farol_tronco", "Farol de tronco", Estilo.BOSQUE, Gusto.LUZ, 110, "bosque_2", Sitio.SUELO, true),
        Mueble("papel_bellotas", "Papel de bellotas", Estilo.BOSQUE, null, 100, "bosque_2", Sitio.PAPEL, true),
        // Dulce
        Mueble("banderines_tela", "Banderines de tela", Estilo.DULCE, Gusto.TEXTIL, 60, "dulce_1", Sitio.TECHO, true),
        Mueble("pinata_fresa", "Piñata de fresa", Estilo.DULCE, Gusto.GOLOSINAS, 90, "dulce_2", Sitio.TECHO, true),
        Mueble("espejo_lazo", "Espejo con lazo", Estilo.DULCE, Gusto.LUZ, 90, "dulce_2", Sitio.PARED, true),
        Mueble("corona_azucar", "Corona de flores de azúcar", Estilo.DULCE, Gusto.PLANTAS, 70, "dulce_1", Sitio.PARED, true),
        Mueble("tarro_caramelos", "Tarro de caramelos", Estilo.DULCE, Gusto.GOLOSINAS, 50, "dulce_1", Sitio.VENTANA, true),
        Mueble("geranio_rosa", "Geranio rosa", Estilo.DULCE, Gusto.PLANTAS, 60, "dulce_1", Sitio.VENTANA, true),
        Mueble("visillo_encaje", "Visillo de encaje", Estilo.DULCE, Gusto.TEXTIL, 80, "dulce_2", Sitio.VENTANA, true),
        Mueble("recetario", "Recetario de la abuela", Estilo.DULCE, Gusto.LECTURA, 90, "dulce_2", Sitio.MESA, true),
        Mueble("papel_vichy", "Papel de vichy", Estilo.DULCE, null, 100, "dulce_2", Sitio.PAPEL, true),
        // Huerta
        Mueble("farol_forja", "Farol de forja", Estilo.HUERTA, Gusto.LUZ, 90, "huerta_2", Sitio.TECHO, true),
        Mueble("poleo_esparto", "Poleo en cesta de esparto", Estilo.HUERTA, Gusto.PLANTAS, 60, "huerta_1", Sitio.TECHO, true),
        Mueble("alacena_tarros", "Alacena de tarros", Estilo.HUERTA, Gusto.GOLOSINAS, 110, "huerta_2", Sitio.PARED, true),
        Mueble("calendario_huerta", "Calendario de la huerta", Estilo.HUERTA, Gusto.LECTURA, 60, "huerta_1", Sitio.PARED, true),
        Mueble("albahaca_lata", "Albahaca en lata", Estilo.HUERTA, Gusto.PLANTAS, 40, "huerta_1", Sitio.VENTANA, true),
        Mueble("cortina_ganchillo", "Cortina de ganchillo", Estilo.HUERTA, Gusto.TEXTIL, 80, "huerta_2", Sitio.VENTANA, true),
        Mueble("capazo_limones", "Capazo de limones", Estilo.HUERTA, Gusto.GOLOSINAS, 70, "huerta_1", Sitio.SUELO, true),
        Mueble("papel_azulejo", "Papel de azulejo de la huerta", Estilo.HUERTA, null, 100, "huerta_2", Sitio.PAPEL, true),
        Mueble("piso_hidraulica", "Baldosa hidráulica", Estilo.HUERTA, null, 90, "huerta_2", Sitio.PISO, true),
        // Marinero
        Mueble("lampara_medusa", "Lámpara medusa", Estilo.MARINERO, Gusto.LUZ, 90, "marinero_1", Sitio.TECHO, true),
        Mueble("red_conchas", "Red con conchas", Estilo.MARINERO, Gusto.TEXTIL, 80, "marinero_2", Sitio.TECHO, true),
        Mueble("barco_botella", "Barco en botella", Estilo.MARINERO, Gusto.LECTURA, 110, "marinero_2", Sitio.PARED, true),
        Mueble("ojo_buey", "Espejo ojo de buey", Estilo.MARINERO, Gusto.LUZ, 80, "marinero_1", Sitio.PARED, true),
        Mueble("algas_prensadas", "Algas prensadas", Estilo.MARINERO, Gusto.PLANTAS, 70, "marinero_1", Sitio.PARED, true),
        Mueble("caramelos_menta", "Bote de caramelos de menta", Estilo.MARINERO, Gusto.GOLOSINAS, 50, "marinero_1", Sitio.VENTANA, true),
        Mueble("catalejo", "Catalejo", Estilo.MARINERO, Gusto.LECTURA, 100, "marinero_2", Sitio.VENTANA, true),
        Mueble("lampara_faro", "Lámpara faro", Estilo.MARINERO, Gusto.LUZ, 80, "marinero_2", Sitio.MESA, true),
        Mueble("libro_nudos", "Libro de nudos", Estilo.MARINERO, Gusto.LECTURA, 70, "marinero_1", Sitio.MESA, true),
        Mueble("barquillos", "Cucurucho de barquillos", Estilo.MARINERO, Gusto.GOLOSINAS, 50, "marinero_1", Sitio.MESA, true),
        Mueble("baul_mantas", "Baúl de marinero con mantas", Estilo.MARINERO, Gusto.TEXTIL, 130, "marinero_2", Sitio.SUELO, true),
        Mueble("nasa_plantas", "Nasa con plantas", Estilo.MARINERO, Gusto.PLANTAS, 90, "marinero_2", Sitio.SUELO, true),
        Mueble("papel_olas", "Papel de olas", Estilo.MARINERO, null, 100, "marinero_2", Sitio.PAPEL, true),
        // Noche
        Mueble("luna_papel", "Luna de papel", Estilo.NOCHE, Gusto.LUZ, 80, "noche_1", Sitio.TECHO, true),
        Mueble("movil_estrellas", "Móvil de estrellas de fieltro", Estilo.NOCHE, Gusto.TEXTIL, 70, "noche_1", Sitio.TECHO, true),
        Mueble("farol_granadino", "Farol granadino", Estilo.NOCHE, Gusto.LUZ, 130, "noche_2", Sitio.TECHO, true),
        Mueble("mapa_constelaciones", "Mapa de constelaciones", Estilo.NOCHE, Gusto.LECTURA, 90, "noche_2", Sitio.PARED, true),
        Mueble("herbario_noche", "Herbario de la dama de noche", Estilo.NOCHE, Gusto.PLANTAS, 80, "noche_1", Sitio.PARED, true),
        Mueble("tapiz_luna", "Tapiz de luna", Estilo.NOCHE, Gusto.TEXTIL, 90, "noche_2", Sitio.PARED, true),
        Mueble("dama_noche", "Dama de noche en maceta", Estilo.NOCHE, Gusto.PLANTAS, 60, "noche_1", Sitio.VENTANA, true),
        Mueble("tarro_luciernagas", "Tarro de luciérnagas", Estilo.NOCHE, Gusto.LUZ, 70, "noche_1", Sitio.VENTANA, true),
        Mueble("telescopio", "Telescopio", Estilo.NOCHE, Gusto.LECTURA, 150, "noche_2", Sitio.SUELO, true),
        Mueble("puf_nube", "Puf de nube", Estilo.NOCHE, Gusto.TEXTIL, 90, "noche_1", Sitio.SUELO, true),
        Mueble("lavanda", "Lavanda en maceta", Estilo.NOCHE, Gusto.PLANTAS, 70, "noche_2", Sitio.SUELO, true),
        // Básicos
        Mueble("guirnalda_luces", "Guirnalda de luces", null, Gusto.LUZ, 35, "basicos", Sitio.TECHO, true),
        Mueble("espejo_redondo", "Espejo redondo", null, Gusto.LUZ, 35, "basicos", Sitio.PARED, true),
        Mueble("estante_sencillo", "Estante sencillo", null, Gusto.LECTURA, 40, "basicos", Sitio.PARED, true),
        Mueble("cactus", "Cactus en maceta", null, Gusto.PLANTAS, 25, "basicos", Sitio.VENTANA, true),
        Mueble("tarro_mermelada", "Tarro de mermelada", null, Gusto.GOLOSINAS, 25, "basicos", Sitio.VENTANA, true),
        Mueble("cesta_mimbre", "Cesta de mimbre con mantas", null, Gusto.TEXTIL, 40, "basicos", Sitio.SUELO, true),
        Mueble("colcha_retales", "Colcha de retales", null, Gusto.TEXTIL, 45, "basicos", Sitio.CAMA, true),
        Mueble("papel_tulipanes", "Papel de tulipanes", null, null, 60, "basicos", Sitio.PAPEL, true),
        Mueble("piso_esparto", "Estera de esparto", null, null, 50, "basicos", Sitio.PISO, true),
        // Temporada, lazo y viajero
        Mueble("corona_acebo", "Corona de acebo", null, Gusto.PLANTAS, 70, "invierno_1", Sitio.PARED, true),
        Mueble("zapatillas_reyes", "Zapatillas para los Reyes", Estilo.DULCE, Gusto.GOLOSINAS, 60, "invierno_1", Sitio.VENTANA, true),
        Mueble("arbol_luces", "Arbolito con luces", Estilo.BOSQUE, Gusto.LUZ, 120, "invierno_2", Sitio.SUELO, true),
        Mueble("foto_dos", "Foto de las dos", null, null, 100, "lazo", Sitio.PARED, true),
        Mueble("tazas_dos", "Dos tazas", null, null, 80, "lazo", Sitio.MESA, true),
        Mueble("banco_dos", "Banco para dos", null, null, 140, "lazo", Sitio.SUELO, true),
        Mueble("postales_tres", "Postales de tres ciudades", null, Gusto.LECTURA, 90, "viajero", Sitio.PARED, true),
        Mueble("farolillo_feria", "Farolillo de feria", null, Gusto.LUZ, 70, "viajero", Sitio.TECHO, true),
    )

    // (id, nombre, estilo, gusto, precio, página) — igual que MUEBLES de simulacion.py
    val MUEBLES: List<Mueble> = listOf(
        Mueble("lamparita", "Lamparita de pinza", null, Gusto.LUZ, 30, "basicos"),
        Mueble("cojin", "Cojín de retales", null, Gusto.TEXTIL, 25, "basicos"),
        Mueble("maceta", "Maceta de barro", null, Gusto.PLANTAS, 30, "basicos"),
        Mueble("libros", "Pila de libros", null, Gusto.LECTURA, 30, "basicos"),
        Mueble("galletas", "Tarro de galletas", null, Gusto.GOLOSINAS, 30, "basicos"),
        Mueble("alfombra", "Alfombra redonda", null, Gusto.TEXTIL, 45, "basicos"),
        Mueble("farol_seta", "Farolillo de seta", Estilo.BOSQUE, Gusto.LUZ, 70, "bosque_1"),
        Mueble("manta_hojas", "Manta de hojas", Estilo.BOSQUE, Gusto.TEXTIL, 80, "bosque_1"),
        Mueble("papel_bosque", "Papel de helechos", Estilo.BOSQUE, null, 100, "bosque_1"),
        Mueble("helecho", "Helecho en tocón", Estilo.BOSQUE, Gusto.PLANTAS, 90, "bosque_2"),
        Mueble("estante_rama", "Estantería de rama", Estilo.BOSQUE, Gusto.LECTURA, 140, "bosque_2"),
        Mueble("candil", "Candil de aceite", Estilo.HUERTA, Gusto.LUZ, 70, "huerta_1"),
        Mueble("mantel", "Mantel de cuadros", Estilo.HUERTA, Gusto.TEXTIL, 60, "huerta_1"),
        Mueble("papel_huerta", "Papel de limones", Estilo.HUERTA, null, 100, "huerta_1"),
        Mueble("limonero", "Limonero en maceta", Estilo.HUERTA, Gusto.PLANTAS, 120, "huerta_2"),
        Mueble("nyoras", "Ristra de ñoras", Estilo.HUERTA, Gusto.GOLOSINAS, 50, "huerta_2"),
        Mueble("lampara_magdalena", "Lámpara magdalena", Estilo.DULCE, Gusto.LUZ, 90, "dulce_1"),
        Mueble("cojin_lazo", "Cojín con lazo", Estilo.DULCE, Gusto.TEXTIL, 70, "dulce_1"),
        Mueble("papel_dulce", "Papel de fresas", Estilo.DULCE, null, 100, "dulce_1"),
        Mueble("tarta", "Tarta de tres pisos", Estilo.DULCE, Gusto.GOLOSINAS, 80, "dulce_2"),
        Mueble("estante_caramelo", "Estantería de caramelo", Estilo.DULCE, Gusto.LECTURA, 150, "dulce_2"),
        Mueble("farol_barco", "Farol de barca", Estilo.MARINERO, Gusto.LUZ, 90, "marinero_1"),
        Mueble("caracola", "Maceta caracola", Estilo.MARINERO, Gusto.PLANTAS, 60, "marinero_1"),
        Mueble("papel_marinero", "Papel de rayas", Estilo.MARINERO, null, 100, "marinero_1"),
        Mueble("hamaca", "Hamaca de red", Estilo.MARINERO, Gusto.TEXTIL, 140, "marinero_2"),
        Mueble("barreno", "Barreño de baño", Estilo.MARINERO, null, 160, "marinero_2"),
        Mueble("vela", "Vela en palmatoria", Estilo.NOCHE, Gusto.LUZ, 50, "noche_1"),
        Mueble("leche_miel", "Leche con miel", Estilo.NOCHE, Gusto.GOLOSINAS, 60, "noche_1"),
        Mueble("papel_noche", "Papel de estrellas", Estilo.NOCHE, null, 100, "noche_1"),
        Mueble("edredon", "Edredón de estrellas", Estilo.NOCHE, Gusto.TEXTIL, 130, "noche_2"),
        Mueble("atlas", "Atlas del cielo", Estilo.NOCHE, Gusto.LECTURA, 110, "noche_2"),
        Mueble("roscon", "Roscón de Reyes", Estilo.DULCE, Gusto.GOLOSINAS, 70, "invierno_1"),
        Mueble("camilla", "Mesa camilla con brasero", Estilo.HUERTA, Gusto.TEXTIL, 150, "invierno_1"),
        Mueble("farol_nieve", "Farolillo de nieve", Estilo.NOCHE, Gusto.LUZ, 90, "invierno_2"),
        Mueble("belen", "Belén de barro", Estilo.HUERTA, Gusto.LECTURA, 180, "invierno_2"),
        Mueble("botijo", "Botijo", Estilo.HUERTA, null, 80, "lazo"),
        Mueble("azulejo", "Azulejo de la Fuensanta", Estilo.HUERTA, null, 80, "lazo"),
        Mueble("columpio_mini", "Columpio de dos", Estilo.DULCE, null, 160, "lazo"),
        Mueble("maleta_cuadro", "Maleta-mesilla", null, Gusto.LECTURA, 90, "viajero"),
        Mueble("globo", "Globo terráqueo", null, Gusto.LECTURA, 120, "viajero"),
        Mueble("farolillo_papel", "Farolillo de papel", null, Gusto.LUZ, 70, "viajero"),
        Mueble("planta_colgante", "Planta colgante", null, Gusto.PLANTAS, 80, "viajero"),
        // Exclusivo de Melchora (GDD 19.7). No está en la simulación ni en ninguna página: sin regla aún.
        Mueble("alfombra_oriente", "Alfombra de Oriente", Estilo.DULCE, Gusto.TEXTIL, 0, "ilustre"),
        // Exclusivos de los ilustres de pista (lote 13): los regalan a los 3 corazones; no se venden.
        Mueble("reloj_cuco", "Reloj de cuco nocturno", Estilo.NOCHE, Gusto.LECTURA, 0, "ilustre", Sitio.PARED, true),
        Mueble("concha_maceta", "Concha-maceta", Estilo.BOSQUE, Gusto.PLANTAS, 0, "ilustre", Sitio.VENTANA, true),
        Mueble("flotador_rayas", "Flotador de rayas", Estilo.MARINERO, Gusto.GOLOSINAS, 0, "ilustre", Sitio.PARED, true),
        Mueble("veleta_abubilla", "Veleta de abubilla", Estilo.HUERTA, Gusto.LUZ, 0, "ilustre", Sitio.TECHO, true),
        Mueble("buzon_campanario", "Buzón de campanario", Estilo.MARINERO, Gusto.LECTURA, 0, "ilustre", Sitio.MESA, true),
        // Los de los 14 ilustres del lote 28 (arte en el lote 29).
        Mueble("farol_dedal", "Farol de dedal", Estilo.NOCHE, Gusto.LUZ, 0, "ilustre", Sitio.TECHO, true),
        Mueble("helecho_prensado", "Helecho prensado", Estilo.BOSQUE, Gusto.PLANTAS, 0, "ilustre", Sitio.PARED, true),
        Mueble("manoplas_mar", "Manoplas de mar", Estilo.MARINERO, Gusto.TEXTIL, 0, "ilustre", Sitio.PARED, true),
        Mueble("atril_pregon", "Atril de pregones", Estilo.HUERTA, Gusto.LECTURA, 0, "ilustre", Sitio.MESA, true),
        Mueble("banco_tronco", "Banco de tronco", Estilo.BOSQUE, Gusto.TEXTIL, 0, "ilustre", Sitio.SUELO, true),
        Mueble("tomatera_alta", "Tomatera de caña", Estilo.HUERTA, Gusto.PLANTAS, 0, "ilustre", Sitio.VENTANA, true),
        Mueble("tarro_rosquillas", "Tarro de rosquillas", Estilo.DULCE, Gusto.GOLOSINAS, 0, "ilustre", Sitio.MESA, true),
        Mueble("abanico_real", "Abanico de gala", Estilo.NOCHE, Gusto.TEXTIL, 0, "ilustre", Sitio.PARED, true),
        Mueble("faro_loza", "Faro de loza", Estilo.MARINERO, Gusto.LUZ, 0, "ilustre", Sitio.SUELO, true),
        Mueble("movil_alas", "Móvil de alas", Estilo.HUERTA, Gusto.PLANTAS, 0, "ilustre", Sitio.TECHO, true),
        Mueble("libro_olas", "Libro de olas", Estilo.MARINERO, Gusto.LECTURA, 0, "ilustre", Sitio.MESA, true),
        Mueble("caramelera_ocho", "Caramelera de ocho brazos", Estilo.DULCE, Gusto.GOLOSINAS, 0, "ilustre", Sitio.SUELO, true),
        Mueble("tapiz_hojarasca", "Tapiz de hojarasca", Estilo.BOSQUE, Gusto.TEXTIL, 0, "ilustre", Sitio.PARED, true),
        Mueble("luna_cuna", "Luna de cuna", Estilo.NOCHE, Gusto.LUZ, 0, "ilustre", Sitio.TECHO, true),
        // Recuerdos de especie (lote 13): el primer huésped de cada especie que llega a 3 corazones deja el suyo.
        Mueble("recuerdo_erizo", "Castaña con su erizo", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_liebre", "Zanahoria de madera", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_raton", "Dedal con una flor", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_rana", "Nenúfar en un tarro", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_topo", "Gafitas redondas", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_oveja", "Ovillo con agujas", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_pato", "Barquito de papel", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_petirrojo", "Nido con un huevo azul", null, null, 0, "recuerdo", Sitio.MESA, true),
        // Lote 36: los recuerdos de la segunda tanda de vecinos.
        Mueble("recuerdo_tejon", "Cuaderno de hojas", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_cabra", "Cencerro de la siesta", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_cerdita", "Hucha de botones", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_tortuga", "Lámpara de guijarro", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_ajolote", "Flor de estanque", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_tucan", "Pluma de marcar", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_abeja", "Miel de azahar", null, null, 0, "recuerdo", Sitio.MESA, true),
        Mueble("recuerdo_burro", "Capazo de rábanos", null, null, 0, "recuerdo", Sitio.MESA, true),
    ).map { m -> SITIO[m.id]?.let { m.copy(sitio = it) } ?: m } + MUEBLES_V2 + MUEBLES_C2

    val MUEBLE: Map<String, Mueble> = MUEBLES.associateBy { it.id }

    /** Ids de cada página, en el orden de la tabla. */
    val PAGINAS: Map<String, List<String>> = MUEBLES.groupBy({ it.pagina }, { it.id })

    /** Sets de «habitación con encanto» (3 piezas del mismo estilo en el cuarto). */
    val SETS: Map<Estilo, Set<String>> = mapOf(
        Estilo.BOSQUE to setOf("farol_seta", "manta_hojas", "helecho"),
        Estilo.HUERTA to setOf("mantel", "limonero", "nyoras"),
        Estilo.DULCE to setOf("lampara_magdalena", "cojin_lazo", "tarta"),
        Estilo.MARINERO to setOf("farol_barco", "caracola", "hamaca"),
        Estilo.NOCHE to setOf("vela", "edredon", "atlas"),
    )

    /** ROPA de simulacion.py (mismo orden: el de los ojales importa). */
    val ROPA: List<Ropa> = listOf(
        Ropa("delantal", "Delantal", 0, "inicio", Parte.CUERPO),
        Ropa("bufanda_cordon", "Bufanda de cordón", 0, "inicio", Parte.CUELLO),
        Ropa("diadema_flor", "Diadema de flor", 60, "inicio", Parte.CABEZA),
        Ropa("gorro_lana", "Gorro de lana", 80, "inicio", Parte.CABEZA),
        Ropa("chubasquero", "Chubasquero", 120, "inicio", Parte.CUERPO),
        Ropa("zapatillas_mini", "Zapatillas mini", 90, "inicio", Parte.CUERPO),
        Ropa("sombrero_paja", "Sombrero de paja", 90, "ojal", Parte.CABEZA),
        Ropa("pañuelo_lunares", "Pañuelo de lunares", 70, "ojal", Parte.CUELLO),
        Ropa("jersey_ochos", "Jersey de ochos", 140, "ojal", Parte.CUERPO),
        Ropa("peto_huerta", "Peto de huerta", 130, "ojal", Parte.CUERPO),
        Ropa("capa_noche", "Capa de noche", 180, "ojal", Parte.ESPALDA),
        Ropa("mochila_seta", "Mochila-seta", 110, "ojal", Parte.ESPALDA),
        Ropa("rebeca", "Rebeca", 120, "ojal", Parte.CUERPO),
        Ropa("gorra_correr", "Gorra de correr", 80, "ojal", Parte.CABEZA),
        Ropa("corona_reyes", "Corona de Reyes", 100, "invierno", Parte.CABEZA),
        Ropa("orejeras", "Orejeras", 90, "invierno", Parte.CABEZA),
        Ropa("bufandas_gemelas", "Bufandas gemelas", 120, "lazo", Parte.CUELLO),
        Ropa("chapa_sello", "Chapa de sello", 60, "sellos", Parte.CUELLO),
        Ropa("calcetines_rayas", "Calcetines de rayas", 70, "sellos", Parte.CUERPO),
        Ropa("cinta_pelo", "Cinta del pelo", 60, "sellos", Parte.CABEZA),
        Ropa("chaleco_reflectante", "Chaleco reflectante", 110, "sellos", Parte.CUERPO),
        Ropa("gorro_pompon", "Gorro de pompón", 90, "sellos", Parte.CABEZA),
        Ropa("capa_lluvia", "Capa de lluvia", 130, "sellos", Parte.ESPALDA),
    )
    val ROPA_POR_ID: Map<String, Ropa> = ROPA.associateBy { it.id }

    val EXTERIOR: List<Exterior> = listOf(
        Exterior("cordon_menta", "Cordones menta", 80),
        Exterior("cordon_lavanda", "Cordones lavanda", 80),
        Exterior("parche_limon", "Parche de limón", 120),
        Exterior("parche_estrella", "Parche de estrella", 120),
        Exterior("puntera_cereza", "Puntera de cereza", 150),
        Exterior("veleta", "Veleta", 200),
    )
    val EXTERIOR_POR_ID: Map<String, Exterior> = EXTERIOR.associateBy { it.id }

    /** Tabla de ojales (GDD 4.6 / 19.1, números de simulacion.py). La habitación de la 1.ª salida no está aquí. */
    val OJALES: List<Ojal> = listOf(
        Ojal(0, TipoOjal.HABITACION, "1"),
        Ojal(0, TipoOjal.PAGINA, "favorito"),
        Ojal(6, TipoOjal.HABITACION, "3"),
        Ojal(10, TipoOjal.PAGINA, "elegir"),
        Ojal(14, TipoOjal.HABITACION, "4"),
        Ojal(18, TipoOjal.ROPA, "2"),
        Ojal(22, TipoOjal.PAGINA, "elegir"),
        Ojal(27, TipoOjal.EXTERIOR, "2"),
        Ojal(32, TipoOjal.HABITACION, "5"),
        Ojal(38, TipoOjal.PERMISO, "2", version = 11),
        Ojal(44, TipoOjal.ROPA, "2", version = 11),
        Ojal(50, TipoOjal.PAGINA, "elegir", version = 11),
        Ojal(56, TipoOjal.ESPECIE, "1", version = 11),
        Ojal(63, TipoOjal.PAGINA, "elegir", version = 11),
        Ojal(70, TipoOjal.HABITACION, "6"),
        Ojal(78, TipoOjal.PAGINA, "elegir", version = 11),
        Ojal(86, TipoOjal.ROPA, "2", version = 11),
        Ojal(95, TipoOjal.PAGINA, "elegir", version = 11),
        Ojal(105, TipoOjal.EXTERIOR, "2", version = 11),
        Ojal(115, TipoOjal.PAGINA, "elegir", version = 11),
        Ojal(125, TipoOjal.PERMISO, "3", version = 11),
        Ojal(136, TipoOjal.ESPECIE, "1", version = 11),
        Ojal(148, TipoOjal.PAGINA, "elegir", version = 11),
        Ojal(160, TipoOjal.ROPA, "2", version = 11),
        Ojal(173, TipoOjal.PAGINA, "elegir", version = 11),
        Ojal(187, TipoOjal.EXTERIOR, "2", version = 11),
        Ojal(200, TipoOjal.INVITACION, "ilustre_cordon", version = 11),
    )

    /** Especies comunes de simulacion.py (ESPECIES_INICIO). Ojo: el GDD 19.7 solo dibuja 4 (sin topo). */
    val ESPECIES_INICIO: List<String> = listOf("erizo", "liebre", "raton", "rana", "topo")
    val ESPECIES_OJAL: List<String> = listOf("oveja", "pato")
    /** Especie del camino de las dos de invierno (premio 2 del camino). */
    const val ESPECIE_INVIERNO = "petirrojo"

    /** Pelajes por especie (1 de 3; el raro llega en la v1.1). */
    const val PELAJES = 3

    /** Nombres para los comunes (provisionales: cambiarlos aquí no rompe nada). */
    val NOMBRES: List<String> = listOf(
        "Lola", "Remedios", "Fermín", "Leandro", "Encarna",
        "Matías", "Pilarín", "Benito", "Celia", "Damián", "Fuensanta", "Ginés", "Herminia",
        "Isidro", "Lucio", "Maruja", "Nicasio", "Olvido", "Pascual", "Ramona",
        "Severino", "Trini", "Ulises", "Valentina", "Paquita", "Cosme",
    )

    val RASGOS: List<String> = listOf("ventanera", "cotilla", "musical", "golosa", "coleccionista", "presumida", "dormilona", "manitas")

    val MELCHORA = Ilustre("melchora", "Melchora", "camella", Estilo.DULCE, Gusto.GOLOSINAS, "golosa", "Llega el día de Reyes a la posada de Mei.")

    /** Los ilustres (GDD §3.7). Su especie es su id (salvo Melchora): cada uno tiene su dibujo. */
    val ILUSTRES: List<Ilustre> = listOf(
        MELCHORA,
        Ilustre("bartolo", "Bartolo", "bartolo", Estilo.NOCHE, Gusto.LECTURA, "ventanera", "Viene si alguna sale al amanecer o al atardecer y hay una luz de estilo noche en su posada."),
        Ilustre("cayetano", "Cayetano", "cayetano", Estilo.BOSQUE, Gusto.PLANTAS, "dormilona", "Viene con quien sale con calma, más de 20 minutos a ritmo de paseo, y tiene una planta de bosque en casa."),
        Ilustre("nieves", "Nieves", "nieves", Estilo.MARINERO, Gusto.GOLOSINAS, "golosa", "Viene si alguien suma 5 km en una semana y tiene un barreño de baño."),
        Ilustre("abu", "Abu", "abu", Estilo.HUERTA, Gusto.LUZ, "musical", "Viene un día de lazo si hay un limonero en alguna posada."),
        Ilustre("candida", "Cándida", "candida", Estilo.MARINERO, Gusto.LECTURA, "cotilla", "La trae la invitación del ojal de los 200 km."),
        // Los 14 del lote 28 (ILUSTRES.md): su pista es la frase que dicen; la regla está en Ilustres.kt.
        Ilustre("felix", "Félix", "felix", Estilo.NOCHE, Gusto.LUZ, "ventanera", "Sal una tarde, entre las cuatro y las ocho, y déjame ver cómo se enciende el cielo."),
        Ilustre("ines", "Inés", "ines", Estilo.BOSQUE, Gusto.PLANTAS, "coleccionista", "Pon una planta de bosque en un cuarto y vendré a ponerle nombre."),
        Ilustre("rosario", "Rosario", "rosario", Estilo.MARINERO, Gusto.TEXTIL, "dormilona", "En invierno, sal un sábado a estrenar mis manoplas."),
        Ilustre("blasco", "Blasco", "blasco", Estilo.HUERTA, Gusto.LECTURA, "cotilla", "Déjale tres pegatinas a tu amiga y saldré a pregonarlo."),
        Ilustre("rufina", "Rufina", "rufina", Estilo.BOSQUE, Gusto.TEXTIL, "manitas", "Cuando guardéis cuatro días de lazo, os haré un banco."),
        Ilustre("gaspar", "Gaspar", "gaspar", Estilo.HUERTA, Gusto.PLANTAS, "ventanera", "Abre el cuarto de la cuarta llave y me asomaré a la huerta."),
        Ilustre("pilar", "Pilar", "pilar", Estilo.DULCE, Gusto.GOLOSINAS, "coleccionista", "Guarda media docena de cartas y te contaré qué olía a vainilla."),
        Ilustre("anselmo", "Anselmo", "anselmo", Estilo.NOCHE, Gusto.TEXTIL, "presumida", "Salid las dos en seis semanas distintas, cada una cuando le venga bien."),
        Ilustre("mercedes", "Mercedes", "mercedes", Estilo.MARINERO, Gusto.LUZ, "manitas", "Juntad nueve kilómetros en una semana y encenderé el faro."),
        Ilustre("jacinta", "Jacinta", "jacinta", Estilo.HUERTA, Gusto.PLANTAS, "presumida", "En primavera, sal cuando haya una maceta o un adorno en el alféizar."),
        Ilustre("leonor", "Leonor", "leonor", Estilo.MARINERO, Gusto.LECTURA, "musical", "Cuando entre las dos llevéis un centenar de kilómetros, os cantaré el final."),
        Ilustre("facundo", "Facundo", "facundo", Estilo.DULCE, Gusto.GOLOSINAS, "coleccionista", "En verano, sal cuando ya guardes recuerdos de cuatro especies distintas."),
        Ilustre("trinidad", "Trinidad", "trinidad", Estilo.BOSQUE, Gusto.TEXTIL, "manitas", "En otoño, sal cuando ya tengáis diez semanas en que hayáis corrido las dos."),
        Ilustre("eusebio", "Eusebio", "eusebio", Estilo.NOCHE, Gusto.LUZ, "dormilona", "Anudad diez días de lazo, con todas las pausas que os apetezcan."),
    )
    val ILUSTRE: Map<String, Ilustre> = ILUSTRES.associateBy { it.id }

    /** Lo que regala cada ilustre a los 3 corazones. */
    val EXCLUSIVO: Map<String, String> = mapOf(
        "melchora" to "alfombra_oriente", "bartolo" to "reloj_cuco", "cayetano" to "concha_maceta",
        "nieves" to "flotador_rayas", "abu" to "veleta_abubilla", "candida" to "buzon_campanario",
        "felix" to "farol_dedal",
        "ines" to "helecho_prensado",
        "rosario" to "manoplas_mar",
        "blasco" to "atril_pregon",
        "rufina" to "banco_tronco",
        "gaspar" to "tomatera_alta",
        "pilar" to "tarro_rosquillas",
        "anselmo" to "abanico_real",
        "mercedes" to "faro_loza",
        "jacinta" to "movil_alas",
        "leonor" to "libro_olas",
        "facundo" to "caramelera_ocho",
        "trinidad" to "tapiz_hojarasca",
        "eusebio" to "luna_cuna",
    )

    /** El recuerdo de cada especie común (si lo tiene). */
    fun recuerdo(especie: String): String? = "recuerdo_$especie".takeIf { it in MUEBLE }

    /** Habitaciones: «h1».. «h6». Pared con pared: h1-h2, h3-h4, h5-h6. */
    fun idHabitacion(indice: Int): String = "h${indice + 1}"
}
