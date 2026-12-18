package posadas.juego

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.IsoFields

/**
 * Una carrera (`runs/{runId}`). [inicio] y [fin] en milisegundos epoch. [fuente]: «health_connect»
 * (o «simulada» en depuración).
 */
@Serializable
data class Carrera(
    val id: String,
    val inicio: Long,
    val fin: Long,
    val distanciaM: Int,
    val tiempoMovS: Int,
    val fuente: String = "health_connect",
) {
    val km: Double get() = distanciaM / 1000.0
}

/** Días del juego: el día 0 es el 6 de enero de 2027, hora de España. */
object Dias {
    val INICIO: LocalDate = LocalDate.of(2027, 1, 6)
    val ZONA: ZoneId = ZoneId.of("Europe/Madrid")

    fun dia(fecha: LocalDate): Int = ChronoUnit.DAYS.between(INICIO, fecha).toInt()
    fun dia(epochMs: Long): Int = dia(Instant.ofEpochMilli(epochMs).atZone(ZONA).toLocalDate())
    fun fecha(dia: Int): LocalDate = INICIO.plusDays(dia.toLong())

    /** «2027-01-12». */
    fun texto(dia: Int): String = fecha(dia).toString()

    /** Semana ISO: «2027-W02». */
    fun semana(dia: Int): String {
        val f = fecha(dia)
        return "%d-W%02d".format(f.get(IsoFields.WEEK_BASED_YEAR), f.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR))
    }

    /** Milisegundos epoch de las 12:00 de ese día en España (útil para carreras de prueba). */
    fun mediodia(dia: Int): Long = fecha(dia).atTime(12, 0).atZone(ZONA).toInstant().toEpochMilli()
}
