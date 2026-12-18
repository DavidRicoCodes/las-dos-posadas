package posadas.app.datos

import kotlinx.serialization.json.Json
import java.io.File

/**
 * La partida en disco (auditoría 3.4). Guarda de forma atómica y conserva la versión anterior buena: si la
 * actual no se puede leer, se abre esa. Si ninguna se puede leer, lo dice (ILEGIBLE) y aparta una copia,
 * en vez de parecer una instalación nueva.
 */
class ArchivoPartida(private val dir: File) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val archivo = File(dir, "partida.json")
    private val anterior = File(dir, "partida.anterior.json")

    private fun leer(f: File): Partida? = runCatching { json.decodeFromString(Partida.serializer(), f.readText()) }.getOrNull()

    fun leer(): Pair<Partida?, Repositorio.Carga> {
        if (!archivo.exists() && !anterior.exists()) return null to Repositorio.Carga.NUEVA
        val p = (if (archivo.exists()) leer(archivo) else null) ?: leer(anterior)
        if (p != null) return p to Repositorio.Carga.LISTA
        if (archivo.exists()) runCatching { archivo.copyTo(File(dir, "partida.ilegible.json"), overwrite = true) }
        return null to Repositorio.Carga.ILEGIBLE
    }

    /** Guarda [p]; la que había (si se podía leer) pasa a ser la anterior. Con null, empezar de cero (solo pruebas). */
    fun guardar(p: Partida?) {
        if (archivo.exists() && leer(archivo) != null) runCatching { archivo.copyTo(anterior, overwrite = true) }
        if (p != null) {
            val tmp = File(dir, "partida.tmp")
            tmp.writeText(json.encodeToString(Partida.serializer(), p))
            if (!tmp.renameTo(archivo)) { archivo.delete(); tmp.renameTo(archivo) }
        } else {
            // La copia se aparta para que no vuelva sola al abrir.
            archivo.delete()
            if (anterior.exists()) anterior.renameTo(File(dir, "partida.reiniciada.json"))
        }
    }

    fun copia(nombre: String, p: Partida) {
        runCatching { File(dir, nombre).writeText(json.encodeToString(Partida.serializer(), p)) }
    }
}
