package posadas.juego

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * La fachada decorable (estudio de economía, tabla de etapas): cada etapa abre un sitio nuevo de la bota.
 * Se ve desde la posada de la otra y suma a las estrellas, que abren la etapa siguiente.
 */
@Serializable
enum class SitioFachada(val etapa: Int, val nombre: String) {
    @SerialName("jardineras") JARDINERAS(2, "Las jardineras"),
    @SerialName("toldo") TOLDO(3, "El toldo y el letrero"),
    @SerialName("ventana") VENTANA(4, "La ventana redonda"),
    @SerialName("banderines") BANDERINES(5, "Los banderines"),
}

/** Una versión de un sitio. La de precio 0 es la que trae la etapa. */
data class PiezaFachada(val id: String, val sitio: SitioFachada, val nombre: String, val precio: Int)

object Fachada {
    val PIEZAS: List<PiezaFachada> = listOf(
        PiezaFachada("jardinera_geranios", SitioFachada.JARDINERAS, "Geranios y violetas", 0),
        PiezaFachada("jardinera_claveles", SitioFachada.JARDINERAS, "Claveles reventones", 90),
        PiezaFachada("jardinera_margaritas", SitioFachada.JARDINERAS, "Margaritas", 90),
        PiezaFachada("jardinera_lavanda", SitioFachada.JARDINERAS, "Lavanda y romero", 90),
        PiezaFachada("jardinera_azahar", SitioFachada.JARDINERAS, "Azahar", 130),
        PiezaFachada("toldo_cereza", SitioFachada.TOLDO, "Toldo de cereza", 0),
        PiezaFachada("toldo_cielo", SitioFachada.TOLDO, "Toldo de cielo", 150),
        PiezaFachada("toldo_naranja", SitioFachada.TOLDO, "Toldo de naranja", 150),
        PiezaFachada("toldo_huerta", SitioFachada.TOLDO, "Toldo de huerta", 150),
        PiezaFachada("ventana_cielo", SitioFachada.VENTANA, "Cristal de cielo", 0),
        PiezaFachada("ventana_ambar", SitioFachada.VENTANA, "Vidriera de ámbar", 210),
        PiezaFachada("ventana_rosa", SitioFachada.VENTANA, "Vidriera de rosa", 210),
        PiezaFachada("ventana_menta", SitioFachada.VENTANA, "Vidriera de menta", 210),
        PiezaFachada("banderines_dos", SitioFachada.BANDERINES, "Los colores de las dos", 0),
        PiezaFachada("banderines_feria", SitioFachada.BANDERINES, "De feria: cereza y nata", 270),
        PiezaFachada("banderines_miel", SitioFachada.BANDERINES, "Miel y cielo", 270),
        PiezaFachada("banderines_huerta", SitioFachada.BANDERINES, "Naranja y hoja", 270),
    )
    val PIEZA: Map<String, PiezaFachada> = PIEZAS.associateBy { it.id }

    fun deSitio(s: SitioFachada) = PIEZAS.filter { it.sitio == s }
    fun porDefecto(s: SitioFachada) = deSitio(s).first { it.precio == 0 }

    /** La versión puesta en cada sitio abierto (la de la etapa si no se ha elegido otra). */
    fun puesta(e: EstadoPosada, s: SitioFachada): PiezaFachada? =
        if (e.etapa < s.etapa) null else e.fachada[s]?.let { PIEZA[it] } ?: porDefecto(s)

    /** ¿Ya es suya? Las de la etapa vienen con ella. */
    fun tiene(e: EstadoPosada, id: String) = PIEZA[id]?.precio == 0 || id in e.fachadaTiene

    /** Sitios con una versión elegida distinta de la de serie: es lo que suma a las estrellas. */
    fun decorados(e: EstadoPosada): Int = SitioFachada.entries.count { s -> puesta(e, s)?.let { it.precio > 0 } == true }

    fun motivo(e: EstadoPosada, id: String): String? {
        val p = PIEZA[id] ?: return "Esta versión ya no está disponible. Vuelve a abrir la fachada."
        return when {
            e.etapa < p.sitio.etapa -> "llega con la etapa ${p.sitio.etapa}"
            puesta(e, p.sitio)?.id == id -> "ya está puesta"
            tiene(e, id) -> null
            e.monedasC < p.precio * 100L -> "te faltan ${p.precio - e.monedasC / 100} monedas para ponerla"
            else -> null
        }
    }
}

/** Pone [id] en su sitio; si no es suya, la paga antes. */
internal fun EstadoPosada.ponerFachada(id: String, ev: MutableList<Evento>): EstadoPosada {
    val p = Fachada.PIEZA.getValue(id)
    var e = this
    if (!Fachada.tiene(e, id)) e = e.pagar(p.precio, "fachada:$id", ev).copy(fachadaTiene = e.fachadaTiene + id)
    ev += Evento.FachadaPuesta(id)
    return e.copy(fachada = e.fachada + (p.sitio to id))
}
