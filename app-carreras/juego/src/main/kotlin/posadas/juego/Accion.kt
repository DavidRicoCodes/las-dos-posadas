package posadas.juego

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Lo que hace la jugadora. Se serializa para la cola sin red (`accion_pendiente`).
 * Todas ocurren el día [EstadoPosada.hoy]; si no se pueden hacer, el motor devuelve el estado
 * intacto y el evento [Evento.Rechazada].
 */
@Serializable
sealed interface Accion {
    /** Vacía el tarro: 90 % a tus monedas y 10 % a la hucha. */
    @Serializable @SerialName("recoger")
    data object Recoger : Accion

    /** Instala a un huésped del banco en un cuarto libre: paga su 1.ª noche al doble. */
    @Serializable @SerialName("instalar")
    data class Instalar(val huesped: String, val habitacion: String) : Accion

    /**
     * Coloca un mueble (o un papel) en una habitación. Si hay uno en el almacén, sale de ahí; si
     * no, se compra. [hueco]: el hueco tocado; si está ocupado, lo que había vuelve al almacén.
     * Sin [hueco], va al primer hueco libre. Si cumple el deseo del huésped del cuarto, lo cumple.
     */
    @Serializable @SerialName("colocar")
    data class Colocar(val habitacion: String, val mueble: String, val hueco: Int? = null) : Accion

    /** Quita del cuarto el mueble del [hueco] (o el papel si [hueco] es null) y lo lleva al almacén. */
    @Serializable @SerialName("quitar")
    data class Quitar(val habitacion: String, val hueco: Int? = null) : Accion

    /** Compra un mueble del catálogo: va al almacén. */
    @Serializable @SerialName("comprar")
    data class Comprar(val mueble: String) : Accion

    /** Auditoría 7.1: deshace la última compra de la tienda si la pieza sigue sin estrenar en el almacén. */
    @Serializable @SerialName("devolver")
    data class Devolver(val mueble: String) : Accion

    /**
     * Cumple el deseo de un huésped residente con [mueble] (del almacén si lo hay; si no, comprándolo),
     * colocándolo en su cuarto. [hueco] como en [Colocar].
     */
    @Serializable @SerialName("cumplir_deseo")
    data class CumplirDeseo(val huesped: String, val mueble: String, val hueco: Int? = null) : Accion

    /**
     * Atiende al de paso: le presta [mueble] del almacén ([comprar] = false) o lo compra (se queda
     * en el almacén). Con [mueble] null: «no tengo nada» (se irá mañana con 8).
     */
    @Serializable @SerialName("atender_de_paso")
    data class AtenderDePaso(val mueble: String?, val comprar: Boolean = false, val huesped: String? = null) : Accion

    /** El de paso se queda en [habitacion], libre (hallazgo 3 del lote 20: la otra te acaba de abrir un cuarto). */
    @Serializable @SerialName("quedarse_de_paso")
    data class QuedarseDePaso(val habitacion: String, val huesped: String? = null) : Accion

    /** C4: compra una mejora del recibidor ([Recibidor.MEJORAS]). */
    @Serializable @SerialName("mejorar")
    data class Mejorar(val mejora: String) : Accion

    /** C5: pone una versión en un sitio de la fachada; si no es suya, la compra. */
    @Serializable @SerialName("fachada")
    data class PonerFachada(val pieza: String) : Accion

    /** C5: paga la obra de la siguiente etapa; se estrena mañana. */
    @Serializable @SerialName("ampliar")
    data object Ampliar : Accion

    /** Página «eliges estilo» pendiente. */
    @Serializable @SerialName("elegir_pagina")
    data class ElegirPagina(val estilo: Estilo) : Accion

    @Serializable @SerialName("comprar_ropa")
    data class ComprarRopa(val ropa: String) : Accion

    /** Pone [ropa] (o quita lo que hay en [parte] si es null). */
    @Serializable @SerialName("vestir")
    data class Vestir(val parte: Parte, val ropa: String?) : Accion

    @Serializable @SerialName("comprar_exterior")
    data class ComprarExterior(val pieza: String) : Accion

    /** Un regalo del buzón (el roscón de Melchora, un deseo regalado…): al almacén, con su postal. */
    @Serializable @SerialName("recibir_regalo")
    data class RecibirRegalo(val mueble: String, val de: String? = null) : Accion

    /** Cambios de la posadera (onboarding o ajustes). No cuesta nada. */
    @Serializable @SerialName("cambiar_posadera")
    data class CambiarPosadera(val posadera: Posadera) : Accion
}
