package posadas.juego

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Destino {
    /** Hay cuarto: se sienta en el banco («elige su cuarto»). */
    @SerialName("banco") BANCO,
    /** No hay cuarto: huésped de paso en el recibidor. */
    @SerialName("paso") DE_PASO,
    /** Recibidor ocupado: deja su postal en el mostrador y sigue su viaje. */
    @SerialName("sigue") SIGUE,
    /** Sin cuarto ni butaca: espera en el banco largo (C4). */
    @SerialName("espera") ESPERA,
    /** Ilustre sin cuarto: espera en el sillón de la posadera. */
    @SerialName("sillon") SILLON,
}

/** Lo que la interfaz anima. Vienen en orden. Las monedas, en céntimos. */
@Serializable
sealed interface Evento {
    // --- Carreras y cordones ---
    @Serializable @SerialName("carrera_contada")
    data class CarreraContada(val runId: String, val dia: Int, val kmContados: Double, val traeHuesped: Boolean) : Evento

    @Serializable @SerialName("carrera_descartada")
    data class CarreraDescartada(val runId: String, val motivo: String) : Evento

    @Serializable @SerialName("cordones")
    data class CordonesAvanzan(val kmAntes: Double, val kmAhora: Double) : Evento

    @Serializable @SerialName("ojal")
    data class OjalAlcanzado(val indice: Int, val ojal: Ojal) : Evento

    @Serializable @SerialName("habitacion_abierta")
    data class HabitacionAbierta(val habitacion: String, val motivo: String, val porLaOtra: Boolean = false) : Evento

    @Serializable @SerialName("pagina")
    data class PaginaDesbloqueada(val pagina: String) : Evento

    /** Hay que enseñar la hoja «elige página». */
    @Serializable @SerialName("pagina_para_elegir")
    data class PaginaParaElegir(val pendientes: Int) : Evento

    @Serializable @SerialName("ropa_disponible")
    data class RopaDisponible(val ropa: String) : Evento

    @Serializable @SerialName("exterior_disponible")
    data class ExteriorDisponible(val pieza: String) : Evento

    /** «Llega en la próxima versión» (se guarda). */
    @Serializable @SerialName("premio_guardado")
    data class PremioGuardado(val premio: String) : Evento

    /** Auditoría 7.1: se deshizo la última compra (vuelven las monedas). */
    @Serializable @SerialName("devuelto")
    data class Devuelto(val mueble: String, val monedasC: Long) : Evento

    /** Auditoría 23: al llegar febrero (v1.1) se entregan los premios de ojal que estaban guardados. */
    @Serializable @SerialName("premios_entregados")
    data class PremiosEntregados(val premios: List<String>) : Evento

    /** Premio del camino de las dos (0..5). */
    @Serializable @SerialName("camino")
    data class CaminoTemporada(val indice: Int, val premio: String) : Evento

    // --- Huéspedes ---
    @Serializable @SerialName("llegada")
    data class Llegada(val huesped: Huesped, val destino: Destino) : Evento

    @Serializable @SerialName("instalado")
    data class Instalado(val huesped: String, val habitacion: String, val cara: Cara, val propinaC: Long) : Evento

    @Serializable @SerialName("deseo_nuevo")
    data class DeseoNuevo(val huesped: String, val deseo: Deseo) : Evento

    @Serializable @SerialName("deseo_cumplido")
    data class DeseoCumplido(val huesped: String, val mueble: String, val deSuEstilo: Boolean, val propinaC: Long, val amistad: Int, val capricho: Boolean) : Evento

    @Serializable @SerialName("cara")
    data class CaraCambia(val huesped: String, val antes: Cara, val ahora: Cara) : Evento

    /** Sube de corazón. [premio]: «postal» (2), «carta» (3), «guardado» (4 y 5, escenas en la v1.1). */
    @Serializable @SerialName("corazones")
    data class Corazones(val huesped: String, val corazones: Int, val premio: String) : Evento

    @Serializable @SerialName("de_casa")
    data class DeCasa(val huesped: String) : Evento

    @Serializable @SerialName("de_paso_atendido")
    data class DePasoAtendido(val huesped: String, val mueble: String?, val resultado: Int) : Evento
    /** El de paso se queda a vivir en un cuarto libre: cobra su propina si ya estaba atendido, sin postal de despedida. */
    data class DePasoSeQueda(val huesped: String, val habitacion: String, val propinaC: Long) : Evento

    @Serializable @SerialName("de_paso_se_va")
    data class DePasoSeVa(val huesped: String, val propinaC: Long, val postal: Postal) : Evento

    // --- Dinero ---
    /** Una noche: lo que entra al tarro. */
    @Serializable @SerialName("noche")
    data class Noche(val dia: Int, val ingresoC: Long, val tarroC: Long) : Evento

    @Serializable @SerialName("tarro_rebosa")
    data class TarroRebosa(val dia: Int, val aHuchaC: Long) : Evento

    @Serializable @SerialName("recogido")
    data class Recogido(val totalC: Long, val paraTiC: Long, val aHuchaC: Long) : Evento

    @Serializable @SerialName("pagado")
    data class Pagado(val concepto: String, val costeC: Long) : Evento

    // --- Cosas ---
    @Serializable @SerialName("colocado")
    data class Colocado(val habitacion: String, val mueble: String, val delAlmacen: Boolean, val vuelveAlAlmacen: String?) : Evento

    @Serializable @SerialName("quitado")
    data class Quitado(val habitacion: String, val mueble: String) : Evento

    @Serializable @SerialName("al_almacen")
    data class AlAlmacen(val mueble: String) : Evento

    @Serializable @SerialName("ropa_comprada")
    data class RopaComprada(val ropa: String) : Evento

    @Serializable @SerialName("vestida")
    data class Vestida(val parte: Parte, val ropa: String?) : Evento

    @Serializable @SerialName("postal")
    data class PostalNueva(val postal: Postal) : Evento

    @Serializable @SerialName("carta")
    data class CartaNueva(val carta: Carta) : Evento

    // --- C5: ilustres y recuerdos ---
    /** Ha llegado un ilustre porque se cumplió su pista. */
    @Serializable @SerialName("ilustre")
    data class IlustreLlega(val ilustre: String, val destino: Destino) : Evento

    /**
     * Has cumplido la pista de un ilustre que ya vino a la posada de la otra: tu insignia también se
     * enciende (lote 30). No vuelve a llegar.
     */
    /**
     * Auditoría 3.3: el mismo ilustre llegó a las dos posadas sin conexión. [seQueda]: aquí sigue su estancia;
     * si no, se queda en la otra y aquí se libera su sitio ([habitacion], si tenía cuarto). Las dos conservan la insignia.
     */
    @Serializable @SerialName("ilustre_compartido")
    data class IlustreCompartido(val ilustre: String, val nombre: String, val seQueda: Boolean, val habitacion: String? = null) : Evento

    /** GDD 3.8: Tula dormía en el lazo y esta salida la despierta. [siesta]: la de agosto, sin condición. */
    @Serializable @SerialName("tula")
    data class TulaDespierta(val siesta: Boolean) : Evento

    /** Lote 30 y 32: un ilustre se lleva su maleta al costurero y deja libre su cuarto. */
    @Serializable @SerialName("mudanza")
    data class Mudanza(val ilustre: String, val nombre: String, val habitacion: String) : Evento

    @Serializable @SerialName("insignia")
    data class InsigniaTambien(val ilustre: String) : Evento

    /** Regalo a los 3 corazones: el exclusivo de un ilustre o el recuerdo de una especie. */
    @Serializable @SerialName("regalo_corazones")
    data class RegaloDeCorazones(val huesped: String, val mueble: String) : Evento

    // --- C4 y C5 ---
    @Serializable @SerialName("mejora")
    data class MejoraHecha(val mejora: String) : Evento

    /** Una versión nueva en la fachada. */
    @Serializable @SerialName("fachada")
    data class FachadaPuesta(val pieza: String) : Evento

    /** Quien esperaba en el banco largo pasa a la butaca ([Destino.DE_PASO]) o a un cuarto ([Destino.BANCO]). */
    @Serializable @SerialName("de_la_espera")
    data class DeLaEspera(val huesped: String, val destino: Destino) : Evento

    @Serializable @SerialName("obra")
    data class ObraEmpieza(val etapa: Int, val estreno: Int) : Evento

    @Serializable @SerialName("etapa")
    data class EtapaNueva(val etapa: Int) : Evento

    /** La acción no se pudo hacer; el estado no cambia. */
    @Serializable @SerialName("rechazada")
    data class Rechazada(val accion: Accion, val motivo: String) : Evento
}
