package posadas.app.datos

import android.content.Context
import posadas.juego.Dias
import posadas.juego.Evento
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Trae las carreras nuevas de Health Connect a la partida. La usan la pantalla y el worker. */
object Sincronizar {
    /**
     * Antes del 6 de enero (o con días añadidos en pruebas) el día de juego no es el de verdad:
     * las carreras reales se mueven a «hoy en el juego» para poder probar. Con la app de verdad,
     * a partir del 6 de enero y sin días extra, el desfase es 0 y no se toca nada.
     */
    fun desfaseMs(p: Partida): Long {
        val real = LocalDate.now(Dias.ZONA)
        val juego = Dias.fecha(Repositorio.diaDeHoy(p))
        return ChronoUnit.DAYS.between(real, juego) * 86_400_000L
    }

    /** Importa y procesa. Devuelve los eventos (vacío si no hay nada nuevo o no hay permiso). */
    suspend fun importar(contexto: Context): List<Evento> {
        if (Salud.estado(contexto) != Salud.Estado.Lista) return emptyList()
        val repo = Repositorio.de(contexto)
        if (repo.partida.value == null) repo.cargar()
        val p0 = repo.partida.value ?: return emptyList()
        val desfase = desfaseMs(p0)
        // Con la app de verdad, desde el 6 de enero (GDD 19.3); en pruebas, los últimos 14 días.
        val desde = if (desfase == 0L) Dias.fecha(0).atStartOfDay(Dias.ZONA).toInstant()
        else java.time.Instant.now().minus(14, ChronoUnit.DAYS)
        val leidas = runCatching { Salud.carreras(contexto, desde, desfase) }
            .onFailure { android.util.Log.w("Posadas", "No se pudo leer Health Connect", it) }
            .getOrDefault(emptyList())
        val nuevas = leidas.filter { l -> p0.carreras.none { it.carrera.id == l.carrera.id } }
        android.util.Log.i("Posadas", "Health Connect: ${leidas.size} carreras leídas, ${nuevas.size} nuevas (desfase ${desfase / 86_400_000} días)")
        if (nuevas.isEmpty()) return emptyList()
        return repo.avanzar { p ->
            if (p == null) return@avanzar null to emptyList()
            var q: Partida = p
            val ev = mutableListOf<Evento>()
            for (l in nuevas) {
                val (r, e) = Pasos.carrera(q, l.carrera)
                q = r.copy(carreras = r.carreras.map { if (it.carrera.id == l.carrera.id) it.copy(detalle = l.detalle) else it })
                ev += e
            }
            q to ev
        }
    }

    /**
     * Lee el detalle de las carreras de Health Connect que no lo tienen (importadas antes de la
     * ficha completa o sin permiso entonces). Solo guarda las que traen algo.
     */
    suspend fun completarDetalles(contexto: Context) {
        val repo = Repositorio.de(contexto)
        val p0 = repo.partida.value ?: return
        val faltan = p0.carreras.filter { it.detalle == null && it.carrera.fuente == "health_connect" }
        if (faltan.isEmpty()) return
        val leidos = faltan.mapNotNull { c -> runCatching { Salud.detallePorId(contexto, c.carrera.id) }.getOrNull()?.let { c.carrera.id to it } }.toMap()
        if (leidos.isEmpty()) return
        repo.avanzar { p ->
            if (p == null) return@avanzar null to Unit
            p.copy(carreras = p.carreras.map { c -> leidos[c.carrera.id]?.takeIf { c.detalle == null }?.let { c.copy(detalle = it) } ?: c }) to Unit
        }
    }
}
