package posadas.app.datos

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ElevationGainedRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.PowerRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.SpeedRecord
import androidx.health.connect.client.records.StepsCadenceRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.ExerciseSegment
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import posadas.juego.Carrera
import java.time.Duration
import java.time.Instant

/**
 * Lectura de carreras de Health Connect (GDD 19.3): sesiones de correr con su distancia.
 * Samsung Health escribe ahí si se activa su sincronización. No se escribe nada.
 */
object Salud {
    enum class Estado { NoDisponible, HayQueActualizar, SinPermiso, Lista }

    val PERMISOS = setOf(
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
    )
    /** Los de la ficha completa. No hacen falta para jugar: sin ellos la ficha enseña distancia y tiempo. */
    val PERMISOS_DETALLE = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(SpeedRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(StepsCadenceRecord::class),
        HealthPermission.getReadPermission(ElevationGainedRecord::class),
        HealthPermission.getReadPermission(PowerRecord::class),
    )
    /** Para que el worker lea con la app cerrada (Health Connect 1.1+, Android 15 o el módulo actualizado). */
    const val PERMISO_SEGUNDO_PLANO = HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND

    private val CORRER = setOf(ExerciseSessionRecord.EXERCISE_TYPE_RUNNING, ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL)

    /**
     * Los metros que caen dentro de la sesión. Lo normal es que Samsung escriba un registro con el
     * mismo inicio y fin que la sesión, o varios trozos dentro; si no, la parte proporcional.
     * Así una sesión que se solapa con otra no se queda con la distancia ajena.
     */
    fun metrosDentro(registros: List<DistanceRecord>, inicio: Instant, fin: Instant): Double {
        fun parte(r: DistanceRecord): Double {
            val total = Duration.between(r.startTime, r.endTime).toMillis().coerceAtLeast(1)
            val desde = maxOf(r.startTime, inicio)
            val hasta = minOf(r.endTime, fin)
            val dentro = Duration.between(desde, hasta).toMillis().coerceAtLeast(0)
            return dentro.toDouble() / total
        }
        // 1.º el registro que coincide con la sesión; 2.º los que caben enteros; 3.º la parte proporcional.
        val mismo = registros.filter {
            Duration.between(it.startTime, inicio).abs().seconds < 60 && Duration.between(it.endTime, fin).abs().seconds < 60
        }
        if (mismo.isNotEmpty()) return mismo.sumOf { it.distance.inMeters }
        val enteros = registros.filter { parte(it) >= .99 }
        return if (enteros.isNotEmpty()) enteros.sumOf { it.distance.inMeters }
        else registros.sumOf { it.distance.inMeters * parte(it) }
    }

    fun sdk(contexto: Context): Int = HealthConnectClient.getSdkStatus(contexto)

    suspend fun estado(contexto: Context): Estado = when (sdk(contexto)) {
        HealthConnectClient.SDK_UNAVAILABLE -> Estado.NoDisponible
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> Estado.HayQueActualizar
        else -> {
            val dados = runCatching { HealthConnectClient.getOrCreate(contexto).permissionController.getGrantedPermissions() }.getOrDefault(emptySet())
            if (dados.containsAll(PERMISOS)) Estado.Lista else Estado.SinPermiso
        }
    }

    /** ¿Falta alguno de los permisos de la ficha completa? (Con Health Connect listo.) */
    suspend fun faltaDetalle(contexto: Context): Boolean {
        if (sdk(contexto) != HealthConnectClient.SDK_AVAILABLE) return false
        val dados = runCatching { HealthConnectClient.getOrCreate(contexto).permissionController.getGrantedPermissions() }.getOrDefault(emptySet())
        return dados.containsAll(PERMISOS) && !dados.containsAll(PERMISOS_DETALLE)
    }

    /**
     * Los permisos que se piden al empezar: solo las sesiones y la distancia y, si el móvil lo admite, leer
     * en segundo plano. Los de la ficha completa ([PERMISOS_DETALLE]) se piden aparte y son opcionales.
     */
    suspend fun permisosBasicos(contexto: Context): Set<String> {
        if (sdk(contexto) != HealthConnectClient.SDK_AVAILABLE) return PERMISOS
        val cliente = HealthConnectClient.getOrCreate(contexto)
        val fondo = runCatching {
            cliente.features.getFeatureStatus(HealthConnectFeatures.FEATURE_READ_HEALTH_DATA_IN_BACKGROUND) == HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
        }.getOrDefault(false)
        return PERMISOS + if (fondo) setOf(PERMISO_SEGUNDO_PLANO) else emptySet()
    }

    /**
     * Carreras desde [desde]. [desfaseMs] mueve las fechas (solo en pruebas antes del 6 de enero:
     * ver [Sincronizar]). El id es `hc-<id del registro>`: así una carrera nunca se cuenta dos veces.
     */
    data class Leida(val carrera: Carrera, val detalle: Detalle?)

    suspend fun carreras(contexto: Context, desde: Instant, desfaseMs: Long = 0): List<Leida> {
        val cliente = HealthConnectClient.getOrCreate(contexto)
        val propia = contexto.packageName
        val sesiones = cliente.readRecords(
            ReadRecordsRequest(ExerciseSessionRecord::class, timeRangeFilter = TimeRangeFilter.after(desde)),
        ).records.filter { it.exerciseType in CORRER && it.metadata.dataOrigin.packageName != propia }
        return sesiones.mapNotNull { s ->
            // La distancia de la misma app dentro de la sesión (Samsung puede escribirla en trozos).
            val metros = runCatching {
                cliente.readRecords(
                    ReadRecordsRequest(
                        DistanceRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(s.startTime, s.endTime),
                        dataOriginFilter = setOf(s.metadata.dataOrigin),
                    ),
                ).records.let { metrosDentro(it, s.startTime, s.endTime) }
            }.onFailure { Log.w("Posadas", "No se pudo leer la distancia", it) }.getOrNull()
            if (metros == null || metros < 100) return@mapNotNull null
            // Tiempo en movimiento: la sesión menos sus pausas, si Samsung las escribe.
            val pausas = s.segments.filter { it.segmentType == ExerciseSegment.EXERCISE_SEGMENT_TYPE_PAUSE }
                .sumOf { Duration.between(it.startTime, it.endTime).seconds }
            val total = Duration.between(s.startTime, s.endTime).seconds
            val c = Carrera(
                id = "hc-${s.metadata.id}",
                inicio = s.startTime.toEpochMilli() + desfaseMs,
                fin = s.endTime.toEpochMilli() + desfaseMs,
                distanciaM = metros.toInt(),
                tiempoMovS = (total - pausas).coerceAtLeast(1).toInt(),
                fuente = "health_connect",
            )
            Leida(c, detalle(cliente, s))
        }.sortedBy { it.carrera.inicio }
    }

    /** El detalle de una carrera ya guardada (id `hc-…`), para las que se importaron antes de la ficha completa. */
    suspend fun detallePorId(contexto: Context, id: String): Detalle? {
        if (!id.startsWith("hc-") || sdk(contexto) != HealthConnectClient.SDK_AVAILABLE) return null
        val cliente = HealthConnectClient.getOrCreate(contexto)
        val s = runCatching { cliente.readRecord(ExerciseSessionRecord::class, id.removePrefix("hc-")).record }.getOrNull() ?: return null
        return detalle(cliente, s)
    }

    /**
     * Pulso, velocidad, pasos, cadencia, desnivel y potencia de la misma app dentro de la sesión,
     * más sus vueltas y pausas. La ruta no se lee. Lo que falle o falte se queda vacío.
     */
    private suspend fun detalle(cliente: HealthConnectClient, s: ExerciseSessionRecord): Detalle {
        val t0 = s.startTime
        fun seg(i: Instant) = Duration.between(t0, i).seconds.toInt()
        suspend fun <T : Record> leer(tipo: kotlin.reflect.KClass<T>): List<T> = runCatching {
            cliente.readRecords(
                ReadRecordsRequest(tipo, timeRangeFilter = TimeRangeFilter.between(s.startTime, s.endTime), dataOriginFilter = setOf(s.metadata.dataOrigin)),
            ).records
        }.onFailure { Log.i("Posadas", "Sin ${tipo.simpleName}: ${it.message}") }.getOrDefault(emptyList())

        val pulso = leer(HeartRateRecord::class).flatMap { r -> r.samples.map { Muestra(seg(it.time), it.beatsPerMinute.toFloat()) } }.sortedBy { it.t }
        val velocidad = leer(SpeedRecord::class).flatMap { r -> r.samples.map { Muestra(seg(it.time), it.speed.inMetersPerSecond.toFloat()) } }.sortedBy { it.t }
        val pasos = leer(StepsRecord::class).sumOf { it.count }.takeIf { it > 0 }
        val cadencia = leer(StepsCadenceRecord::class).flatMap { r -> r.samples.map { it.rate } }.takeIf { it.isNotEmpty() }?.average()?.toInt()
        val desnivel = leer(ElevationGainedRecord::class).sumOf { it.elevation.inMeters }.takeIf { it > 0.5 }
        val potencia = leer(PowerRecord::class).flatMap { r -> r.samples.map { it.power.inWatts } }.takeIf { it.isNotEmpty() }?.average()?.toInt()
        val app = when (s.metadata.dataOrigin.packageName) {
            "com.sec.android.app.shealth" -> "Samsung Health"
            else -> null
        }
        val disp = s.metadata.device?.let { d -> listOfNotNull(d.manufacturer?.replaceFirstChar { it.uppercase() }.takeIf { d.model == null }, d.model).joinToString(" ") }?.takeIf { it.isNotBlank() }
        return Detalle(
            titulo = s.title?.takeIf { it.isNotBlank() },
            origen = listOfNotNull(app, disp).joinToString(" · ").takeIf { it.isNotBlank() },
            velocidad = Analisis.reducir(velocidad, 600),
            pulso = Analisis.reducir(pulso),
            pasos = pasos,
            cadencia = cadencia,
            desnivelM = desnivel,
            potenciaW = potencia,
            vueltas = s.laps.map { Tramo(seg(it.startTime), seg(it.endTime), it.length?.inMeters?.toFloat()) },
            pausas = s.segments.filter { it.segmentType == ExerciseSegment.EXERCISE_SEGMENT_TYPE_PAUSE }.map { Tramo(seg(it.startTime), seg(it.endTime)) },
            // La ruta no se lee nunca: dice por dónde corres (aviso de privacidad).
            ruta = emptyList(),
        )
    }
}
