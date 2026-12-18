package posadas.juego

import java.security.MessageDigest

/**
 * El azar del motor. Cada sorteo lleva una [clave] estable («<runId>|huesped|especie»,
 * «<huespedId>|deseo|3|item»…), así que el mismo estado y las mismas carreras dan siempre lo mismo.
 */
interface Azar {
    /** Uno de [opciones] (no vacía). Con [pesos], proporcional a ellos. */
    fun <T> elegir(clave: String, opciones: List<T>, pesos: List<Int>? = null): T

    /** true con probabilidad [p]. */
    fun siCon(clave: String, p: Double): Boolean
}

/** Determinista: SHA-256 de «<semilla>|<clave>». La semilla suele ser el uid de la dueña. */
class AzarSemilla(private val semilla: String = "") : Azar {
    /** Real uniforme en [0, 1) a partir de la clave. */
    fun real(clave: String): Double {
        val h = MessageDigest.getInstance("SHA-256").digest("$semilla|$clave".toByteArray(Charsets.UTF_8))
        var x = 0L
        for (i in 0 until 7) x = (x shl 8) or (h[i].toLong() and 0xff)
        return (x ushr 3).toDouble() / (1L shl 53).toDouble()
    }

    override fun <T> elegir(clave: String, opciones: List<T>, pesos: List<Int>?): T {
        require(opciones.isNotEmpty()) { "Sin opciones para $clave" }
        val w = pesos ?: List(opciones.size) { 1 }
        val total = w.sum()
        var r = (real(clave) * total).toInt().coerceAtMost(total - 1)
        for (i in opciones.indices) {
            if (r < w[i]) return opciones[i]
            r -= w[i]
        }
        return opciones.last()
    }

    override fun siCon(clave: String, p: Double): Boolean = real(clave) < p
}

/**
 * Azar guionizado para los tests: [respuestas] por clave exacta. Para [elegir], la respuesta debe
 * estar entre las opciones (si no, falla: así se detecta que el motor ofrecía otra cosa). Sin
 * respuesta, usa [porDefecto] (por defecto, [AzarSemilla] con semilla «guion»).
 */
class AzarGuion(
    respuestas: Map<String, Any> = emptyMap(),
    private val porDefecto: Azar = AzarSemilla("guion"),
) : Azar {
    private val respuestas = respuestas.toMutableMap()
    /** Claves que el motor pidió y no estaban en el guion. */
    val sinGuion = mutableListOf<String>()

    fun poner(clave: String, valor: Any): AzarGuion = apply { respuestas[clave] = valor }

    override fun <T> elegir(clave: String, opciones: List<T>, pesos: List<Int>?): T {
        val r = respuestas[clave] ?: return porDefecto.elegir(clave, opciones, pesos).also { sinGuion += clave }
        return opciones.firstOrNull { it == r }
            ?: throw IllegalStateException("Guion: «$r» no está entre las opciones de $clave: $opciones")
    }

    override fun siCon(clave: String, p: Double): Boolean {
        val r = respuestas[clave] ?: return porDefecto.siCon(clave, p).also { sinGuion += clave }
        return r as Boolean
    }
}
