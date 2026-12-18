package posadas.app.datos

import posadas.juego.Dias
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Cuentas de la pestaña Carreras (REVISION-1 §6.2), sin Android: parciales por km, zonas de pulso,
 * récords y km por semana. Todo en positivo y contra una misma.
 */
object Analisis {
    /** Un hueco mayor que este entre dos muestras es una pausa: no suma tiempo. */
    private const val HUECO_S = 15

    /** Reduce [m] a como mucho [max] muestras, haciendo la media por tramos de tiempo. */
    fun reducir(m: List<Muestra>, max: Int = 240): List<Muestra> {
        if (m.size <= max) return m
        val t0 = m.first().t
        val ancho = (m.last().t - t0 + 1).toDouble() / max
        return m.groupBy { ((it.t - t0) / ancho).toInt().coerceAtMost(max - 1) }.toSortedMap().map { (_, g) ->
            Muestra(g.sumOf { it.t }.div(g.size), g.map { it.v }.average().toFloat())
        }
    }

    /** Un km (o el resto, al final): su número, los segundos en movimiento y los metros (1000 salvo el último). */
    data class Parcial(val km: Int, val seg: Int, val metros: Int)

    /** Pares (segundos en movimiento, metros) acumulados. Vacío si no hay con qué. */
    private fun curva(metrosTotal: Int, d: Detalle?): List<Pair<Double, Double>> {
        if (d == null) return emptyList()
        val puntos = mutableListOf(0.0 to 0.0)
        if (d.velocidad.size >= 10) {
            var t = 0.0; var x = 0.0
            for (i in 1 until d.velocidad.size) {
                val a = d.velocidad[i - 1]; val b = d.velocidad[i]
                val dt = (b.t - a.t).toDouble()
                if (dt <= 0 || dt > HUECO_S) continue
                t += dt; x += (a.v + b.v) / 2 * dt
                puntos += t to x
            }
        } else if (d.ruta.size >= 10) {
            var t = 0.0; var x = 0.0
            for (i in 1 until d.ruta.size) {
                val a = d.ruta[i - 1]; val b = d.ruta[i]
                val dt = (b.t - a.t).toDouble()
                if (dt <= 0 || dt > HUECO_S) continue
                t += dt; x += metros(a, b)
                puntos += t to x
            }
        } else return emptyList()
        val medido = puntos.last().second
        if (medido < 200) return emptyList()
        // La distancia buena es la de la sesión: la curva solo reparte el tiempo.
        val k = metrosTotal / medido
        return puntos.map { (t, x) -> t to x * k }
    }

    /** Los parciales por km, por la velocidad o la ruta; si no, por las vueltas con metros. */
    fun parciales(metrosTotal: Int, d: Detalle?): List<Parcial> {
        val c = curva(metrosTotal, d)
        if (c.isEmpty()) {
            val v = d?.vueltas.orEmpty().filter { (it.m ?: 0f) > 50f }
            return v.mapIndexed { i, l -> Parcial(i + 1, l.t1 - l.t0, l.m!!.roundToInt()) }
        }
        val out = mutableListOf<Parcial>()
        var anterior = 0.0
        var km = 1
        var j = 1
        while (km * 1000.0 <= metrosTotal + 0.5) {
            val meta = km * 1000.0
            while (j < c.size && c[j].second < meta) j++
            if (j >= c.size) break
            val (t1, x1) = c[j - 1]; val (t2, x2) = c[j]
            val t = if (x2 > x1) t1 + (t2 - t1) * (meta - x1) / (x2 - x1) else t2
            out += Parcial(km, (t - anterior).roundToInt(), 1000)
            anterior = t; km++
        }
        val resto = metrosTotal - (km - 1) * 1000
        if (resto >= 100) out += Parcial(km, (c.last().first - anterior).roundToInt(), resto)
        return out
    }

    /** Segundos en cada una de las 5 zonas de pulso (por debajo del 60 %, 60-70, 70-80, 80-90, 90 % o más de [maximo]). */
    fun zonas(pulso: List<Muestra>, maximo: Int): IntArray {
        val z = IntArray(5)
        for (i in 1 until pulso.size) {
            val dt = pulso[i].t - pulso[i - 1].t
            if (dt <= 0 || dt > HUECO_S * 2) continue
            val f = pulso[i].v / maximo
            val k = when { f < .6f -> 0; f < .7f -> 1; f < .8f -> 2; f < .9f -> 3; else -> 4 }
            z[k] += dt
        }
        return z
    }

    fun pulsoMedio(p: List<Muestra>): Int? = if (p.isEmpty()) null else p.map { it.v }.average().roundToInt()
    fun pulsoMaximo(p: List<Muestra>): Int? = p.maxOfOrNull { it.v }?.roundToInt()

    /** El máximo de referencia para las zonas: el más alto visto en sus carreras, y nunca menos de 185. */
    fun maximoDeReferencia(carreras: List<CarreraGuardada>): Int =
        maxOf(185, carreras.mapNotNull { it.detalle?.pulso?.let(::pulsoMaximo) }.maxOrNull() ?: 0)

    /**
     * Los segundos del tramo de [metros] más rápido dentro de la carrera, por sus parciales
     * (km enteros seguidos). Sin parciales, el ritmo medio. null si la carrera es más corta.
     */
    fun mejorTramo(c: CarreraGuardada, metros: Int): Int? {
        val car = c.carrera
        if (car.distanciaM < metros - 20) return null
        val n = metros / 1000
        val p = parciales(car.distanciaM, c.detalle).filter { it.metros == 1000 }
        if (p.size >= n) return p.windowed(n).minOf { w -> w.sumOf { it.seg } }
        return (car.tiempoMovS * metros.toDouble() / car.distanciaM).roundToInt()
    }

    data class Record(val carrera: CarreraGuardada, val seg: Int)

    data class Records(
        val larga: CarreraGuardada?,
        val km1: Record?,
        val km5: Record?,
        val km10: Record?,
        /** El lunes de la semana con más salidas y cuántas fueron. */
        val semana: Pair<LocalDate, Int>?,
    )

    fun records(carreras: List<CarreraGuardada>): Records {
        fun mejor(m: Int) = carreras.mapNotNull { c -> mejorTramo(c, m)?.let { Record(c, it) } }.minByOrNull { it.seg }
        val semanas = carreras.groupBy { lunes(fecha(it)) }.mapValues { it.value.size }
        val sem = semanas.maxWithOrNull(compareBy<Map.Entry<LocalDate, Int>> { it.value }.thenBy { it.key })
        return Records(
            larga = carreras.maxByOrNull { it.carrera.distanciaM },
            km1 = mejor(1000), km5 = mejor(5000), km10 = mejor(10000),
            semana = sem?.let { it.key to it.value },
        )
    }

    fun fecha(c: CarreraGuardada): LocalDate = Dias.fecha(Dias.dia(c.carrera.inicio))
    fun lunes(d: LocalDate): LocalDate = d.with(DayOfWeek.MONDAY)

    /** Km de cada una de las últimas [n] semanas (de lunes a domingo), la más antigua primero. */
    fun kmPorSemana(carreras: List<CarreraGuardada>, hoy: LocalDate, n: Int = 12): List<Pair<LocalDate, Double>> {
        val esta = lunes(hoy)
        val porSemana = carreras.groupBy { lunes(fecha(it)) }.mapValues { e -> e.value.sumOf { it.carrera.km } }
        return (n - 1 downTo 0).map { i -> esta.minusWeeks(i.toLong()).let { it to (porSemana[it] ?: 0.0) } }
    }

    /** Metros entre dos puntos (haversine). */
    fun metros(a: Punto, b: Punto): Double {
        val r = 6_371_000.0
        val f1 = Math.toRadians(a.la); val f2 = Math.toRadians(b.la)
        val df = f2 - f1; val dl = Math.toRadians(b.lo - a.lo)
        val h = sin(df / 2).let { it * it } + cos(f1) * cos(f2) * sin(dl / 2).let { it * it }
        return 2 * r * asin(min(1.0, sqrt(h)))
    }
}
