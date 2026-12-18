package posadas.app.datos

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import posadas.juego.Dias

/**
 * Una sola puerta de escritura (GDD 19.3): [avanzar] lee la partida, deja que el motor calcule y
 * guarda el resultado de forma atómica. Hoy es un archivo JSON; mañana, una transacción de Firestore.
 */
class Repositorio private constructor(contexto: Context) {
    private val disco = ArchivoPartida(contexto.filesDir)
    private val cerrojo = Mutex()
    private val _partida = MutableStateFlow<Partida?>(null)
    val partida: StateFlow<Partida?> = _partida

    /** Cómo fue la última carga: no es lo mismo no tener partida que no poder leerla. */
    enum class Carga { NUEVA, LISTA, ILEGIBLE }
    private val _carga = MutableStateFlow(Carga.NUEVA)
    val carga: StateFlow<Carga> = _carga

    suspend fun cargar() = withContext(Dispatchers.IO) {
        val (p, c) = disco.leer()
        _partida.value = p?.let { it.copy(posada = posadas.juego.conJardin(posadas.juego.ponerAlDia(it.posada), it.jardin)) }
        _carga.value = c
    }

    /** Guarda aparte una partida (p. ej., la de la nube antes de sustituirla). No toca la actual. */
    suspend fun guardarCopia(nombre: String, p: Partida) = withContext(Dispatchers.IO) { disco.copia(nombre, p) }

    /** Aplica [cambio] y guarda. Devuelve lo que devuelva el cambio (los eventos, normalmente). */
    suspend fun <T> avanzar(cambio: (Partida?) -> Pair<Partida?, T>): T = cerrojo.withLock {
        withContext(Dispatchers.IO) {
            // Con la partida ilegible no se escribe nada: se espera a que se pueda leer (o a recuperarla).
            if (_carga.value == Carga.ILEGIBLE) return@withContext cambio(null).second
            val (nueva0, salida) = cambio(_partida.value)
            val nueva = nueva0?.let { it.copy(posada = posadas.juego.conJardin(it.posada, it.jardin)) }
            disco.guardar(nueva)
            _carga.value = if (nueva != null) Carga.LISTA else Carga.NUEVA
            _partida.value = nueva
            salida
        }
    }

    companion object {
        @Volatile private var unico: Repositorio? = null

        /** Uno solo por proceso: la pantalla y el worker comparten el cerrojo. */
        fun de(contexto: Context): Repositorio = unico ?: synchronized(this) {
            unico ?: Repositorio(contexto.applicationContext).also { unico = it }
        }

        /** Día de juego de hoy: antes del 6 de enero cuenta como el día 0. */
        fun diaDeHoy(p: Partida?): Int = maxOf(0, Dias.dia(System.currentTimeMillis())) + (if (Pruebas.activas) p?.diasExtra ?: 0 else 0)
    }
}
