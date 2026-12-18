package posadas.juego

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * El espejo de `posadas/{uid}` (GDD 19.2). Todo es inmutable: el motor devuelve copias.
 * Días: número de día desde el 6 de enero de 2027 (día 0), hora de España. Ver Dias.kt.
 * Monedas: en céntimos (Long). En pantalla, la parte entera.
 */

@Serializable
enum class Cara {
    @SerialName("a_gusto") A_GUSTO,
    @SerialName("contento") CONTENTO,
    @SerialName("encantado") ENCANTADO,
    /** 5 corazones: «de casa» (paga 2; sus escenas llegan en la v1.1). */
    @SerialName("de_casa") DE_CASA,
}

@Serializable
enum class EstadoHuesped {
    /** En el banco: tiene un cuarto libre reservado y espera a que le elijas uno. */
    @SerialName("banco") BANCO,
    @SerialName("residente") RESIDENTE,
}

@Serializable
enum class TipoDeseo {
    @SerialName("concreto") CONCRETO,
    @SerialName("abierto") ABIERTO,
    /** «Un suelo de musgo», «la ventana al mar»: una capa o la cama (cuartos v2). */
    @SerialName("capa") CAPA,
    /** «Un rincón de lectura»: varias cosas a la vez en el cuarto, una de cada gusto de [Deseo.gustos]. */
    @SerialName("ambiente") AMBIENTE,
    /** «Un cuarto todo de huerta»: papel y suelo de su estilo y 3 muebles más. */
    @SerialName("conjunto") CONJUNTO,
}

/** {tipo: concreto, item} | {tipo: abierto, gusto, estilo}. */
@Serializable
data class Deseo(
    val tipo: TipoDeseo,
    val item: String? = null,
    val gusto: Gusto? = null,
    val estilo: Estilo? = null,
    /** Para CAPA: qué capa o hueco (PISO, VISTA, PAPEL, CAMA). */
    val sitio: Sitio? = null,
    /** Para AMBIENTE: los gustos que tienen que estar a la vez en el cuarto. */
    val gustos: List<Gusto> = emptyList(),
) {
    companion object {
        fun concreto(item: String) = Deseo(TipoDeseo.CONCRETO, item = item)
        fun abierto(gusto: Gusto, estilo: Estilo) = Deseo(TipoDeseo.ABIERTO, gusto = gusto, estilo = estilo)
    }
}

@Serializable
data class Huesped(
    val id: String,
    val especie: String,
    val nombre: String,
    /** 0..2 (el raro, en la v1.1). */
    val pelaje: Int,
    val estilo: Estilo,
    val gusto: Gusto,
    /** Se sortea al llegar; se «enciende» en la v1.1. */
    val rasgo: String,
    /** Id del ilustre («melchora») o null si es común. */
    val ilustre: String? = null,
    val estado: EstadoHuesped = EstadoHuesped.BANCO,
    /** Día de llegada. */
    val llegada: Int,
    /** Carrera que lo trajo (null para el de la bienvenida). */
    val runId: String? = null,
    /** Puntos de amistad acumulados. */
    val amistad: Int = 0,
    /** Deseos pensados hasta ahora (el siguiente es el n.º n, desde 0). */
    val n: Int = 0,
    val deseo: Deseo? = null,
    /** No piensa un deseo nuevo antes de este día. */
    val esperaHasta: Int,
    /** Objeto de su último deseo cumplido: la hojita «Lo que pidió». */
    val cumplido: String? = null,
    val deseosCumplidos: Int = 0,
    /** Día en que llegó a 5 corazones. */
    val diaDeCasa: Int? = null,
    /** Lote 19: marca (antifaz, pecas…), motivo raro (estrellitas, motas, degradado) y accesorios. */
    val marca: String? = null,
    val raro: String? = null,
    val accesorios: List<String> = emptyList(),
)

@Serializable
data class Habitacion(
    /** «h1».. «h6». */
    val id: String,
    val nivel: Int = 1,
    val papel: String? = null,
    /** Suelo (cuartos v2). Cambiarlo es una obra. */
    val suelo: String? = null,
    /** Ventana con vista (cuartos v2). Cambiarla es una obra. */
    val vista: String? = null,
    /** Muebles en los huecos, en orden de hueco (sin nulos: el hueco i es muebles[i]). */
    val muebles: List<String> = emptyList(),
    val huesped: String? = null,
    /** Día en que la abrieron los km de la otra (auditoría del lote 20, hallazgo 6). Null: la abriste tú. */
    val deLaOtra: Int? = null,
)

@Serializable
data class Tarro(
    val acumuladoC: Long = 0,
    /** Última noche calculada (día). */
    val ultimaNoche: Int = -1,
)

@Serializable
data class Cordones(
    /** Tus km contados. */
    val kmPropios: Double = 0.0,
    /** Km contados de la otra (los últimos que se le pasaron al motor). */
    val kmOtra: Double = 0.0,
    /** Ojales ya alcanzados (índice del siguiente en [Contenido.OJALES]). */
    val ojal: Int = 0,
    /** Ya hubo una 1.ª salida (abrió su habitación). */
    val primeraSalida: Boolean = false,
    /** Premios de ojal guardados hasta la v1.1: «permiso:2», «ropa:jersey_ochos», «pagina», «especie:oveja»… */
    val guardados: List<String> = emptyList(),
    /** Páginas «eliges estilo» alcanzadas y aún sin elegir. */
    val paginasPorElegir: Int = 0,
    /** Nivel del permiso de obra (v1.1). */
    val permiso: Int = 1,
    /** Premios del camino de las dos ya entregados (0..6). */
    val camino: Int = 0,
) {
    fun km(config: GameConfig): Double = kmPropios + config.ayudaPareja * kmOtra
}

/** El huésped de paso del recibidor. [resultado]: 0 sin cumplir (8), 1 con la categoría (20), 2 y su estilo (30). */
@Serializable
data class DePaso(
    val huesped: Huesped,
    val llegada: Int,
    val gusto: Gusto,
    val atendido: Boolean = false,
    val atendidoDia: Int? = null,
    val resultado: Int = 0,
    val prestado: String? = null,
)

/** Quien espera en el banco largo desde el día [desde]. */
@Serializable
data class Espera(val huesped: Huesped, val desde: Int)

@Serializable
enum class TipoPostal {
    @SerialName("de_paso") DE_PASO,
    @SerialName("sigue_viaje") SIGUE_VIAJE,
    @SerialName("dos_corazones") DOS_CORAZONES,
    @SerialName("regalo") REGALO,
    /** Lote 32 y GDD 3.8: Tula se ha despertado con tu salida. */
    @SerialName("tula") TULA,
    /** Lote 41: la segunda insignia de un ilustre que ya vive en la otra posada. */
    @SerialName("insignia") INSIGNIA,
    /** Lote 44: las dos cumplieron la misma pista sin saberlo. Una en cada álbum. */
    @SerialName("pista_compartida") PISTA_COMPARTIDA,
}

@Serializable
data class Postal(val tipo: TipoPostal, val dia: Int, val especie: String, val huesped: String? = null, val nombre: String? = null)

@Serializable
data class Carta(
    val huesped: String, val especie: String, val nombre: String, val dia: Int,
    /** Qué carta es: la de 3 o la de 5 corazones de un común, o la 1-5 de un ilustre. */
    val numero: Int = 3,
    val ilustre: String? = null,
)

/** Álbum básico (lo que en Firestore va a `posadas/{uid}/album`, aquí resumido). */
@Serializable
data class Album(
    /** Especies que se han instalado en esta posada. */
    val especies: List<String> = emptyList(),
    val postales: List<Postal> = emptyList(),
    val cartas: List<Carta> = emptyList(),
    /** Ilustres que han llegado a esta posada. */
    val ilustres: List<String> = emptyList(),
    /**
     * Insignias de la residencia (lote 30): ilustres cuya pista ha cumplido esta jugadora, haya venido
     * a su posada o a la de la otra. Melchora la tienen las dos desde el principio.
     */
    val insignias: List<String> = emptyList(),
    /** Ilustres de esta posada que ya se han mudado al costurero, en orden de mudanza. */
    val mudados: List<String> = emptyList(),
)

/** Contadores en silencio (se entregan con la v1.1). */
@Serializable
data class Silencio(
    /** Semanas ISO con salida: «2027-W02». */
    val semanas: List<String> = emptyList(),
    /** Primer 3 ♥ de cada especie. */
    val recuerdos: List<String> = emptyList(),
    /** Días con salida (para Tula). */
    val salidas: List<Int> = emptyList(),
    /** Huéspedes que han llegado a 4 ♥ (antojo, v1.1). */
    val antojos: List<String> = emptyList(),
)

/** Carreras del día en curso, para los topes. */
@Serializable
data class CarrerasDia(val dia: Int = -1, val n: Int = 0, val km: Double = 0.0)

@Serializable
enum class EspeciePosadera {
    @SerialName("gata") GATA, @SerialName("ardilla") ARDILLA,
    // Lote 27: la posadera a tu gusto.
    @SerialName("perra") PERRA, @SerialName("zorra") ZORRA, @SerialName("mapache") MAPACHE, @SerialName("panda_roja") PANDA_ROJA,
}

@Serializable
data class Posadera(
    val especie: EspeciePosadera = EspeciePosadera.GATA,
    val pelaje: Int = 0,
    val marca: String? = null,
    val nombre: String = "",
    val frase: Int = 0,
    val estiloFavorito: Estilo = Estilo.DULCE,
    /** Lote 27: el detalle que lleva siempre ([COMPLEMENTOS]) y su color (0 corazón, 1 menta, 2 lavanda). */
    val complemento: String? = null,
    val colorComplemento: Int = 0,
)

/** Lote 27: los complementos de la posadera, en el orden del tocador. */
val COMPLEMENTOS: List<String> = listOf("panuelo", "lazo", "gafas", "flor", "boina", "delantal", "bufanda", "diadema")

/** Dónde va el complemento: la ropa puesta en esa parte lo tapa mientras la lleva. Las gafas no chocan con nada. */
fun parteComplemento(id: String?): Parte? = when (id) {
    "panuelo", "bufanda" -> Parte.CUELLO
    "delantal" -> Parte.CUERPO
    "lazo", "flor", "boina", "diadema" -> Parte.CABEZA
    else -> null
}

/** La ropa con la que empieza, sin tapar el complemento que eligió en el tocador. */
fun ropaInicial(p: Posadera): RopaJugadora {
    val r = RopaJugadora()
    val parte = parteComplemento(p.complemento) ?: return r
    return r.copy(puesta = r.puesta - parte)
}

@Serializable
data class RopaJugadora(
    val tiene: List<String> = listOf("delantal", "bufanda_cordon"),
    val puesta: Map<Parte, String> = mapOf(Parte.CUELLO to "bufanda_cordon"),
)

/** Lo de `users/{uid}` que necesita el motor. El repositorio lo guarda aparte de la posada. */
@Serializable
data class Jugadora(
    val posadera: Posadera = Posadera(),
    val ropa: RopaJugadora = RopaJugadora(),
)

@Serializable
data class EstadoPosada(
    /** Versión del documento: +1 en cada transacción (la sube el repositorio). */
    val v: Int = 0,
    val contenido: Int = CONTENIDO_VERSION,
    /** Último día que el motor ha visto (noches, carreras). Las acciones ocurren este día. */
    val hoy: Int = 0,
    val monedasC: Long = 0,
    /** Auditoría 7.1: la última compra de la tienda, para poder deshacerla. Otra acción la olvida. */
    val ultimaCompra: UltimaCompra? = null,
    val tarro: Tarro = Tarro(),
    val cordones: Cordones = Cordones(),
    /** Ids de muebles desbloqueados, ordenados. */
    val catalogo: List<String> = emptyList(),
    /** Páginas desbloqueadas. */
    val paginas: List<String> = emptyList(),
    /** Muebles sin colocar: id → cuántos. */
    val almacen: Map<String, Int> = emptyMap(),
    /** Diseños de los que ya se ha comprado un ejemplar. */
    val coleccion: List<String> = emptyList(),
    /** Exterior de la zapatilla comprado. */
    val exterior: List<String> = emptyList(),
    /** Ropa a la venta (la de inicio, la de los ojales y la del camino). La comprada está en [jugadora]. */
    val ropaDisponible: List<String> = emptyList(),
    /** Exterior a la venta (colores de los cordones del ojal de 27 km). */
    val exteriorDisponible: List<String> = emptyList(),
    val habitaciones: List<Habitacion> = emptyList(),
    /** Huéspedes en el banco o residentes, en orden de llegada. */
    val huespedes: List<Huesped> = emptyList(),
    val dePaso: DePaso? = null,
    val album: Album = Album(),
    val silencio: Silencio = Silencio(),
    /** Llegadas seguidas sin un raro (GDD §3.1: como tarde, la 6.ª lo es). */
    val sinRaro: Int = 0,
    val carrerasDia: CarrerasDia = CarrerasDia(),
    /** Auditoría 3.2: el recuento de los últimos días, por fecha de la actividad (para las carreras atrasadas). */
    val carrerasDias: List<CarrerasDia> = emptyList(),
    /** Últimas carreras procesadas (para ignorar duplicados). */
    val carrerasProcesadas: List<String> = emptyList(),
    val jugadora: Jugadora = Jugadora(),
    /** Piezas productivas del jardín del lazo (lo pone la app con [conJardin]): cada una da al tarro cada noche. */
    val productivasJardin: Int = 0,
    /** Encanto del jardín de las dos (lo pone la app con [conJardin]): cuenta para las estrellas. */
    val encantoJardin: Int = 0,
    /** Lote 30: ¿ya tienen el costurero? Lo pone la app con [conJardin]. Sin él, nadie se muda. */
    val costureroAbierto: Boolean = false,
    /** Fase E: el día en que llegó el último ilustre (para espaciarlos). */
    val ultimoIlustre: Int = -999,
    /** C4: mejoras del recibidor compradas ([Recibidor.MEJORAS]). */
    val mejoras: List<String> = emptyList(),
    /** C4: el segundo huésped de paso (butaca doble). */
    val dePasoDos: DePaso? = null,
    /** C4: quienes esperan en el banco largo sin cuarto ni butaca. */
    val espera: List<Espera> = emptyList(),
    /** C5: etapa de la bota (1-5), el día en que se estrenó y, si está en obras, el día del estreno. */
    val etapa: Int = 1,
    val etapaDesde: Int = 0,
    val obra: Int? = null,
    /**
     * Las estrellas más altas que ha tenido la posada. El permiso de obra se guarda al alcanzarlas:
     * abrir un cuarto vacío baja la media, pero no quita una obra ya ganada (auditoría del lote 20, hallazgo 1).
     */
    val estrellasAlcanzadas: Int = 1,
    /** El ilustre que llegó sin cuarto: espera en el sillón de la posadera (nunca es de paso). */
    val sillon: Huesped? = null,
    /** C5: la fachada decorable. La versión elegida en cada sitio y las que ya son suyas. */
    val fachada: Map<SitioFachada, String> = emptyMap(),
    val fachadaTiene: List<String> = emptyList(),
) {
    val monedas: Long get() = monedasC / 100
    val banco: List<Huesped> get() = huespedes.filter { it.estado == EstadoHuesped.BANCO }
    val residentes: List<Huesped> get() = huespedes.filter { it.estado == EstadoHuesped.RESIDENTE }
    fun huesped(id: String): Huesped? = huespedes.firstOrNull { it.id == id } ?: dePaso?.huesped?.takeIf { it.id == id }
        ?: dePasoDos?.huesped?.takeIf { it.id == id } ?: espera.firstOrNull { it.huesped.id == id }?.huesped
        ?: sillon?.takeIf { it.id == id }
    fun habitacion(id: String): Habitacion? = habitaciones.firstOrNull { it.id == id }
    fun habitacionDe(huespedId: String): Habitacion? = habitaciones.firstOrNull { it.huesped == huespedId }
}

/** Lo que devuelve cada función del motor. [aHuchaC]: céntimos que van a `pairs/main.hucha`. */
data class Resultado(
    val estado: EstadoPosada,
    val eventos: List<Evento> = emptyList(),
    val aHuchaC: Long = 0,
)

/** La última compra de la tienda: qué, cuánto costó y si era la primera vez que se tenía (para el álbum). */
@Serializable
data class UltimaCompra(val mueble: String, val precio: Int, val nueva: Boolean)
