package posadas.probador

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ElevationGainedRecord
import androidx.health.connect.client.records.ExerciseLap
import androidx.health.connect.client.records.ExerciseRoute
import androidx.health.connect.client.records.ExerciseSegment
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.SpeedRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.units.Length
import androidx.health.connect.client.units.Velocity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.runBlocking
import java.time.Instant
import java.time.ZoneOffset

/**
 * `adb shell am start -n es.rmagos.probador/posadas.probador.Escribir --ef km 3.2 --ei min 21 --ei haceMin 10`
 * escribe una carrera que terminó hace [haceMin] minutos. Con `--ez bici true`, una de bici (no debe contar).
 * Con `--ez completa true`, además pulso, velocidad, pasos, desnivel, vueltas por km, una pausa de
 * un minuto a mitad y una ruta en lazo, como haría un Galaxy Watch.
 */
class Escribir : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val km = intent.getFloatExtra("km", 3.2f).toDouble()
        val min = intent.getIntExtra("min", 21)
        val hace = intent.getIntExtra("haceMin", 10)
        val tipo = if (intent.getBooleanExtra("bici", false)) ExerciseSessionRecord.EXERCISE_TYPE_BIKING else ExerciseSessionRecord.EXERCISE_TYPE_RUNNING
        val fin = Instant.now().minusSeconds(hace * 60L)
        val inicio = fin.minusSeconds(min * 60L)
        val off = ZoneOffset.ofHours(1)
        Thread {
            val r = runCatching {
                runBlocking {
                    val registros = if (intent.getBooleanExtra("completa", false)) completa(inicio, fin, km, tipo)
                    else listOf(
                        ExerciseSessionRecord(inicio, off, fin, off, Metadata.manualEntry(), tipo, title = "Carrera de prueba"),
                        DistanceRecord(inicio, off, fin, off, Length.kilometers(km), Metadata.manualEntry()),
                    )
                    HealthConnectClient.getOrCreate(this@Escribir).insertRecords(registros).recordIdsList
                }
            }
            Log.i("Probador", "escrita: ${r.getOrNull()} ${r.exceptionOrNull() ?: ""}")
            finish()
        }.start()
    }

    /** Una carrera con todo, con una pausa de 60 s en la mitad. Ritmo que empieza suave y acaba más ágil. */
    private fun completa(inicio: Instant, fin: Instant, km: Double, tipo: Int): List<androidx.health.connect.client.records.Record> {
        val off = ZoneOffset.ofHours(1)
        val total = java.time.Duration.between(inicio, fin).seconds
        val pausa0 = inicio.plusSeconds(total / 2); val pausa1 = pausa0.plusSeconds(60)
        val mov = total - 60
        fun enPausa(t: Instant) = !t.isBefore(pausa0) && t.isBefore(pausa1)
        // Velocidad: de 0,92 a 1,08 de la media, con un vaivén suave.
        val media = km * 1000 / mov
        val vel = mutableListOf<SpeedRecord.Sample>()
        val pulso = mutableListOf<HeartRateRecord.Sample>()
        var s = 0L
        while (s < total) {
            val t = inicio.plusSeconds(s)
            if (!enPausa(t)) {
                val f = s.toDouble() / total
                vel += SpeedRecord.Sample(t, Velocity.metersPerSecond(media * (0.92 + 0.16 * f + 0.04 * sin(s / 47.0))))
                pulso += HeartRateRecord.Sample(t, (118 + 52 * f + 6 * sin(s / 31.0)).toLong())
            }
            s += 5
        }
        // Una vuelta por km entero, repartiendo el tiempo en movimiento por igual (aprox.).
        val kms = km.toInt()
        val vueltas = (0 until kms).map { i ->
            ExerciseLap(inicio.plusSeconds((total * i / km).toLong()), inicio.plusSeconds((total * (i + 1) / km).toLong() - 1), Length.meters(1000.0))
        }.filter { it.endTime.isBefore(fin) && !(it.startTime.isBefore(pausa1) && it.endTime.isAfter(pausa0)) }
        // Un lazo de unos km/π de diámetro alrededor de un parque.
        val radio = km * 1000 / (2 * PI)
        val ruta = (0 until total step 5).map { k ->
            val a = 2 * PI * k / total
            ExerciseRoute.Location(
                inicio.plusSeconds(k),
                40.4153 + radio * sin(a) / 111_320.0,
                -3.6844 + radio * (1 - cos(a)) / (111_320.0 * cos(40.4153 * PI / 180)),
            )
        }.filter { !enPausa(it.time) }
        return listOf(
            ExerciseSessionRecord(
                inicio, off, fin, off, Metadata.manualEntry(), tipo, title = "Carrera de prueba",
                segments = listOf(
                    ExerciseSegment(inicio, pausa0, ExerciseSegment.EXERCISE_SEGMENT_TYPE_RUNNING),
                    ExerciseSegment(pausa0, pausa1, ExerciseSegment.EXERCISE_SEGMENT_TYPE_PAUSE),
                    ExerciseSegment(pausa1, fin, ExerciseSegment.EXERCISE_SEGMENT_TYPE_RUNNING),
                ),
                laps = vueltas,
                exerciseRoute = ExerciseRoute(ruta),
            ),
            DistanceRecord(inicio, off, fin, off, Length.kilometers(km), Metadata.manualEntry()),
            SpeedRecord(inicio, off, fin, off, vel, Metadata.manualEntry()),
            HeartRateRecord(inicio, off, fin, off, pulso, Metadata.manualEntry()),
            StepsRecord(inicio, off, fin, off, (mov * 2.7).toLong(), Metadata.manualEntry()),
            ElevationGainedRecord(inicio, off, fin, off, Length.meters(38.0), Metadata.manualEntry()),
        )
    }
}
