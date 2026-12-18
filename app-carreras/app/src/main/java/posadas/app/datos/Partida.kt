package posadas.app.datos

import kotlinx.serialization.Serializable
import posadas.juego.Carrera
import posadas.juego.EstadoPosada

/** Una carrera guardada con lo que trajo, para la pestaña Carreras. */
@Serializable
data class CarreraGuardada(
    val carrera: Carrera,
    val kmContados: Double = 0.0,
    val trajo: String? = null,        // nombre del huésped
    val especie: String? = null,
    val destino: String? = null,      // banco · de_paso · sigue
    /** Si el motor no la contó (p. ej., ritmo de coche o bici). No suma en los totales. */
    val descartada: String? = null,
    /** Lo demás que cuenta Health Connect (pulso, velocidad, parciales…); null si aún no se ha leído. */
    val detalle: Detalle? = null,
    /** Lote 32: la ropa que llevaba la posadera al salir (ids). Vacía en las de antes: la ficha enseña solo cifras. */
    val ropa: List<String> = emptyList(),
)

/**
 * Lo que Health Connect sabe de una carrera además de la distancia y el tiempo (REVISION-1 §6.1).
 * Los tiempos van en segundos desde el inicio de la sesión. Lo que Samsung no pase se queda vacío:
 * la ficha solo enseña lo que existe.
 */
@Serializable
data class Detalle(
    val titulo: String? = null,
    /** «Samsung Health · Galaxy Watch6», por ejemplo. */
    val origen: String? = null,
    /** m/s, reducida a ~240 muestras. */
    val velocidad: List<Muestra> = emptyList(),
    /** Pulsaciones por minuto, reducida a ~240 muestras. */
    val pulso: List<Muestra> = emptyList(),
    val pasos: Long? = null,
    /** Pasos por minuto, de media. */
    val cadencia: Int? = null,
    val desnivelM: Double? = null,
    val potenciaW: Int? = null,
    val vueltas: List<Tramo> = emptyList(),
    val pausas: List<Tramo> = emptyList(),
    val ruta: List<Punto> = emptyList(),
)

@Serializable
data class Muestra(val t: Int, val v: Float)

/** Un tramo [t0, t1] (s desde el inicio), con sus metros si los hay. */
@Serializable
data class Tramo(val t0: Int, val t1: Int, val m: Float? = null)

@Serializable
data class Punto(val t: Int, val la: Double, val lo: Double)

/**
 * GDD 8.2: por dato, «lo veo yo» y «lo ve la otra» (esta solo si la primera está encendida).
 * Calorías: siempre fuera, sin columna de compartir.
 */
@Serializable
data class MisDatos(
    val distancia: Boolean = true,
    val tiempo: Boolean = true,
    val ritmo: Boolean = false,
    /** Los parciales por km y la gráfica de cómo fue (sin el ritmo medio, que va aparte). */
    val parciales: Boolean = true,
    val compartirParciales: Boolean = false,
    val compartirDistancia: Boolean = true,
    val compartirTiempo: Boolean = true,
    val compartirRitmo: Boolean = false,
    /** El pulso se ve; compartirlo, solo si se enciende (REVISION-1, decisión P5). */
    val pulso: Boolean = true,
    val compartirPulso: Boolean = false,
    /** La ruta dice por dónde corres: por defecto no se comparte. */
    val ruta: Boolean = true,
    val compartirRuta: Boolean = false,
) {
    fun veDistancia(otra: Boolean) = distancia && (!otra || compartirDistancia)
    fun veTiempo(otra: Boolean) = tiempo && (!otra || compartirTiempo)
    fun veRitmo(otra: Boolean) = ritmo && (!otra || compartirRitmo)
    fun veParciales(otra: Boolean) = parciales && (!otra || compartirParciales)
    fun vePulso(otra: Boolean) = pulso && (!otra || compartirPulso)
    fun veRuta(otra: Boolean) = ruta && (!otra || compartirRuta)
}

/**
 * Todo lo que la app guarda en local mientras no hay Firebase. Cuando llegue Firestore,
 * [posada] irá a `posadas/{uid}`, [huchaC] a `pairs/main.hucha` y [kmOtra] saldrá de las
 * carreras de la otra.
 */
@Serializable
data class Partida(
    val soyMei: Boolean,
    val posada: EstadoPosada,
    val carreras: List<CarreraGuardada> = emptyList(),
    val kmOtra: Double = 0.0,
    val huchaC: Long = 0,
    /** Días añadidos a mano (depuración) para jugar antes del 6 de enero o adelantar el tiempo. */
    val diasExtra: Int = 0,
    val misDatos: MisDatos = MisDatos(),
    /** Sus carreras y lo que ella comparte (con Firebase llegan por el buzón). */
    val carrerasOtra: List<CarreraGuardada> = emptyList(),
    val datosOtra: MisDatos = MisDatos(),
    val ultimoAviso: String? = null,
    /**
     * La posada de la otra. Hasta que llegue Firebase, se simula aquí con el mismo motor y una
     * jugadora automática (ver Otra.kt). Con Firebase será una lectura de `posadas/{uidOtra}`.
     */
    val otra: EstadoPosada? = null,
    /** Pegatinas dejadas en su puerta: (día, tipo). Con Firebase van por el buzón. */
    val pegatinas: List<PegatinaDejada> = emptyList(),
    /** Las que ella ha dejado en la mía. */
    val pegatinasRecibidas: List<PegatinaDejada> = emptyList(),
    val nube: EnNube = EnNube(),
    /** El jardín del lazo, de las dos (C3). Con Firebase, su verdad está en `jardin/main`. */
    val jardin: posadas.juego.EstadoJardin = posadas.juego.EstadoJardin(),
)

/**
 * Lo que la partida sabe de Firebase (ver `Nube.kt`). Sin [uid], se juega en local y la otra se
 * simula; con [otraUid], su posada, sus carreras y su hucha son las de verdad.
 */
@Serializable
data class EnNube(
    val uid: String? = null,
    val otraUid: String? = null,
    /** Id de carrera → huella de lo que se subió (si cambia lo que se comparte, se vuelve a subir). */
    val subidas: Map<String, Int> = emptyMap(),
    /** La hucha tal como quedó en la última sincronización: lo que cambie desde aquí se suma allí. */
    val huchaSincronizadaC: Long = 0,
    val pegatinasEnviadas: Set<String> = emptySet(),
    /** Las carreras suyas de las que ya se ha avisado. */
    val avisadas: Set<String> = emptySet(),
    /** Las piezas del jardín de las que ya se sabe (para avisar solo de las nuevas de la otra). */
    val jardinVisto: Set<Long> = emptySet(),
    /** Auditoría 3.5: la aportación a la hucha enviada y aún sin confirmar aquí. Se reenvía con el mismo id. */
    val aportacion: AportacionHucha? = null,
) {
    val conectada: Boolean get() = uid != null && otraUid != null
}

/**
 * Una aportación a la hucha común con identidad: [id] estable para los reintentos, [deltaC] lo que suma
 * (o resta) y [localTrasC] la hucha de este móvil que representa. La nube apunta el último id de cada una.
 */
@kotlinx.serialization.Serializable
data class AportacionHucha(val id: String, val deltaC: Long, val localTrasC: Long) {
    companion object {
        /** El bote tras aplicarla, sabiendo el último id aplicado: si ya se aplicó, no se vuelve a sumar. */
        fun boteTras(bote: Long, ultimaAplicada: String?, a: AportacionHucha?): Long =
            if (a == null || a.id == ultimaAplicada) bote else bote + a.deltaC

        /** La hucha local tras confirmar: la de la nube más lo que haya cambiado aquí desde que se preparó. */
        fun huchaLocal(huchaNube: Long, huchaAhora: Long, a: AportacionHucha?, huchaAlPreparar: Long): Long =
            huchaNube + (huchaAhora - (a?.localTrasC ?: huchaAlPreparar))
    }
}

@Serializable
data class PegatinaDejada(val dia: Int, val tipo: String)
