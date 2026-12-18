package posadas.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import posadas.app.datos.CarreraGuardada
import posadas.app.datos.MisDatos
import posadas.app.datos.Nube
import posadas.app.datos.Otra
import posadas.app.datos.Pasos
import posadas.app.datos.Sincronizar
import posadas.app.datos.Partida
import posadas.app.datos.Repositorio
import posadas.juego.Accion
import posadas.juego.AzarSemilla
import posadas.juego.Carrera
import posadas.juego.Destino
import posadas.juego.Dias
import posadas.juego.Evento
import posadas.juego.HuespedInicial
import posadas.juego.Jugadora
import posadas.juego.Posadera
import posadas.juego.Resultado
import posadas.juego.actualizarKmOtra
import posadas.juego.aplicar
import posadas.juego.estadoInicial
import posadas.juego.pasarNoches
import posadas.juego.procesarCarrera

class PosadaViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repositorio.de(app)
    val partida: StateFlow<Partida?> = repo.partida
    private val _eventos = MutableSharedFlow<List<Evento>>(extraBufferCapacity = 8)
    /** Lo que acaba de pasar, para animarlo (corazones, monedas, llegadas). */
    val eventos: SharedFlow<List<Evento>> = _eventos

    private val _cargada = kotlinx.coroutines.flow.MutableStateFlow(false)
    val cargada: StateFlow<Boolean> = _cargada
    /** Auditoría 3.4: si la partida de este móvil no se puede leer, no se ofrece empezar de nuevo. */
    val carga: StateFlow<posadas.app.datos.Repositorio.Carga> get() = repo.carga

    /** Vuelve a intentar leer la partida guardada. */
    fun recargar() { viewModelScope.launch { repo.cargar(); refrescar() } }

    init {
        viewModelScope.launch {
            repo.cargar(); _cargada.value = true
            refrescar()
        }
    }

    private fun azar(p: Partida) = AzarSemilla(if (p.soyMei) "mei" else "cristina")

    /** Aplica un paso del motor sobre la partida, guarda y emite sus eventos. */
    private fun paso(f: (Partida) -> Pair<Partida, List<Evento>>) {
        viewModelScope.launch {
            val ev = repo.avanzar { p ->
                if (p == null) null to emptyList() else {
                    val (nueva, ev) = runCatching { f(p) }.getOrElse { e -> p.copy(ultimoAviso = "No se ha podido guardar el cambio. Revisa cómo ha quedado antes de repetirlo.") to emptyList() }
                    val aviso = Avisos.texto(ev, nueva) ?: nueva.ultimoAviso
                    nueva.copy(ultimoAviso = aviso) to ev
                }
            }
            if (ev.isNotEmpty()) _eventos.emit(ev)
            sincronizarPronto()
        }
    }

    // --- Firebase ---------------------------------------------------------------------------

    private var pendiente: kotlinx.coroutines.Job? = null

    /** Tras un cambio, sube la posada a los pocos segundos (varios cambios seguidos, una subida). */
    private fun sincronizarPronto() {
        if (Nube.uid == null) return
        pendiente?.cancel()
        pendiente = viewModelScope.launch { kotlinx.coroutines.delay(4_000); sincronizarAhora() }
    }

    fun sincronizarYa() { pendiente?.cancel(); viewModelScope.launch { sincronizarAhora() } }

    private suspend fun sincronizarAhora() {
        val s = Nube.sincronizar(getApplication())
        if (s.eventos.isNotEmpty()) _eventos.emit(s.eventos)
        Avisos.social(s, repo.partida.value)?.let { texto -> repo.avanzar { p -> p?.copy(ultimoAviso = texto) to Unit } }
    }

    /** «Entrar con Google». Si ya tenía partida en la nube (móvil nuevo), la recupera. */
    suspend fun entrar(actividad: android.content.Context): Nube.Entrada {
        val r = Nube.entrar(actividad)
        if (r == Nube.Entrada.Dentro) {
            val rec = Nube.recuperar()
            // Sin partida aquí y sin poder mirar la nube: no se ofrece empezar de cero (podría haber una guardada).
            if (rec == Nube.Recuperacion.Fallo && repo.partida.value == null) return Nube.Entrada.SinComprobar
            repo.avanzar { p ->
                when {
                    // La de este móvil se queda; la sincronización compara con la nube antes de subir nada.
                    p != null -> p to Unit
                    rec is Nube.Recuperacion.Hay -> rec.partida.copy(ultimoAviso = "Tu posada estaba esperándote.") to Unit
                    else -> null to Unit
                }
            }
            if (repo.partida.value != null) sincronizarAhora()
        }
        return r
    }

    private fun Partida.con(r: Resultado) = copy(posada = r.estado, huchaC = huchaC + r.aHuchaC)

    fun empezar(soyMei: Boolean, posadera: Posadera) {
        viewModelScope.launch {
            val ev = repo.avanzar { _ ->
                val jug = Jugadora(posadera = posadera.copy(nombre = posadera.nombre.trim().ifBlank { if (soyMei) "Mei" else "Cristina" }), ropa = posadas.juego.ropaInicial(posadera))
                val r = estadoInicial(if (soyMei) HuespedInicial.MELCHORA else HuespedInicial.COMUN, jug, AzarSemilla(if (soyMei) "mei" else "cristina"), 0)
                val p = Partida(soyMei = soyMei, posada = r.estado, huchaC = r.aHuchaC, otra = Otra.nueva(soyMei))
                val quien = r.estado.banco.firstOrNull()?.nombre ?: "Alguien"
                p.copy(ultimoAviso = "Tu posada ha abierto. $quien espera en el banco: tócale para darle cuarto.") to r.eventos
            }
            _eventos.emit(ev)
            // Si ya ha corrido hoy antes de abrir el regalo, esa carrera también cuenta.
            val traidas = Sincronizar.importar(getApplication())
            if (traidas.isNotEmpty()) _eventos.emit(traidas)
            if (Nube.uid != null) {
                repo.avanzar { p -> p?.copy(nube = p.nube.copy(uid = Nube.uid)) to Unit }
                sincronizarAhora()
            }
        }
    }

    /** Pasa las noches que falten hasta hoy e importa carreras nuevas. Al abrir y al volver. */
    fun refrescar() {
        paso { p -> Pasos.alDia(p) }
        viewModelScope.launch {
            val ev = Sincronizar.importar(getApplication())
            if (ev.isNotEmpty()) _eventos.emit(ev)
            if (Nube.uid != null) sincronizarAhora()
        }
    }

    fun accion(a: Accion) = paso { p ->
        val r = aplicar(p.posada, a, azar(p))
        p.con(r) to r.eventos
    }

    /** Depuración: una carrera mía de [km] km a [minPorKm] min/km, hoy a las 19:00. */
    fun simularCarrera(km: Double, minPorKm: Double = 6.5) = if (!posadas.app.datos.Pruebas.activas) Unit else paso { p ->
        val hoy = Repositorio.diaDeHoy(p)
        val inicio = Dias.mediodia(hoy) + 7 * 3_600_000L + p.carreras.size * 60_000L
        val seg = (km * minPorKm * 60).toInt()
        val c = Carrera("sim-${hoy}-${p.carreras.size}", inicio, inicio + seg * 1000L, (km * 1000).toInt(), seg, "simulada")
        Pasos.carrera(p, c)
    }

    /** Depuración: la otra ha corrido [km] km (tus cordones suben un 25 %). */
    fun simularOtra(km: Double) = if (!posadas.app.datos.Pruebas.activas) Unit else paso { p ->
        if (p.nube.uid != null) return@paso p.copy(ultimoAviso = "Con la sesión abierta, la otra posada es la de verdad: no se simula.") to emptyList()
        val hoy = Repositorio.diaDeHoy(p)
        val (ella, suya) = Otra.corre(Otra.hastaHoy(otraDe(p), p.soyMei, hoy), p.soyMei, hoy, km, p.posada.cordones.kmPropios)
        val suyos = ella.cordones.kmPropios
        val r = actualizarKmOtra(p.posada, suyos)
        p.con(r).copy(kmOtra = suyos, otra = ella, carrerasOtra = p.carrerasOtra + suya) to r.eventos
    }

    /** La otra posada, creándola si la partida es de antes de las visitas. */
    private fun otraDe(p: Partida) = Pasos.otraDe(p)

    /** Asegura que existe la posada de la otra y que está al día (al entrar de visita). */
    fun prepararVisita() {
        if (Nube.uid != null) sincronizarYa() else paso { p -> p.copy(otra = Pasos.ellaHastaHoy(p, Repositorio.diaDeHoy(p))) to emptyList() }
    }

    /** Deja una pegatina en su puerta (con Firebase, por el buzón). Una de cada tipo al día. */
    fun dejarPegatina(tipo: String) = paso { p ->
        val hoy = Repositorio.diaDeHoy(p)
        if (p.pegatinas.any { it.dia == hoy && it.tipo == tipo }) p to emptyList()
        else p.copy(pegatinas = p.pegatinas + posadas.app.datos.PegatinaDejada(hoy, tipo)) to emptyList()
    }

    /** Depuración: adelanta un día (o [n]). */
    fun pasarDias(n: Int = 1) = if (!posadas.app.datos.Pruebas.activas) Unit else paso { p ->
        val q0 = p.copy(diasExtra = p.diasExtra + n)
        val q = q0.copy(otra = Pasos.ellaHastaHoy(q0, Repositorio.diaDeHoy(q0)))
        val r = posadas.juego.alDia(q.posada, Repositorio.diaDeHoy(q), azar(q))
        q.con(r) to r.eventos
    }

    /** Depuración: 500 monedas (y 300 en la hucha, si se juega sin sesión) para probar sin esperar noches. */
    fun regalarMonedas() = if (!posadas.app.datos.Pruebas.activas) Unit else paso { p ->
        p.copy(posada = p.posada.copy(monedasC = p.posada.monedasC + 50_000), huchaC = if (p.nube.uid == null) p.huchaC + 30_000 else p.huchaC) to emptyList()
    }

    /** Depuración (C5): la bota sube una etapa al momento, con su celebración, para ver el arte. */
    fun subirEtapa() = if (!posadas.app.datos.Pruebas.activas) Unit else paso { p ->
        val n = (p.posada.etapa % 5) + 1
        p.copy(posada = p.posada.copy(etapa = n, etapaDesde = p.posada.hoy, obra = null)) to listOf(posadas.juego.Evento.EtapaNueva(n))
    }

    fun cambiarMisDatos(m: MisDatos) = paso { p -> p.copy(misDatos = m) to emptyList() }

    /**
     * Cambia el jardín de las dos (C3). Con sesión, en una transacción de la nube con la hucha;
     * sin ella (partida local), aquí. [hecho] es el aviso si sale bien.
     */
    private fun jardin(hecho: String, op: (posadas.juego.EstadoJardin, Long) -> posadas.juego.Plantado) {
        if (Nube.uid != null) viewModelScope.launch {
            val r = Nube.cambiarJardin(getApplication(), op)
            repo.avanzar { p -> p?.copy(ultimoAviso = (r as? posadas.juego.Plantado.No)?.porque ?: hecho) to Unit }
        } else paso { p ->
            when (val r = op(p.jardin, p.huchaC)) {
                is posadas.juego.Plantado.Hecho -> p.copy(jardin = r.jardin, huchaC = r.huchaC, ultimoAviso = hecho)
                is posadas.juego.Plantado.No -> p.copy(ultimoAviso = r.porque)
            } to emptyList()
        }
    }

    fun plantar(id: String, col: Int, fila: Int) {
        val p = repo.partida.value ?: return
        val quien = if (p.soyMei) "mei" else "cristina"
        val dia = Repositorio.diaDeHoy(p)
        val d = posadas.juego.JardinReglas.DISENO[id] ?: return
        jardin("Has colocado ${d.nombre}. ${posadas.app.datos.Otra.nombre(p.soyMei)} lo verá al sincronizar.") { j, h ->
            posadas.juego.JardinReglas.plantar(j, h, id, col, fila, quien, dia)
        }
    }

    /** Lote 30: el costurero de los ilustres, con la hucha de las dos. */
    fun construirCosturero() {
        val p = repo.partida.value ?: return
        val dia = Repositorio.diaDeHoy(p)
        jardin("¡El costurero ya es vuestro! Los ilustres con 5 corazones se mudarán allí.") { j, h ->
            posadas.juego.JardinReglas.comprarCosturero(j, h, dia)
        }
    }

    fun moverEnJardin(n: Long, col: Int, fila: Int) = jardin("Movido. El jardín queda así para las dos.") { j, h ->
        posadas.juego.JardinReglas.mover(j, n, col, fila)?.let { posadas.juego.Plantado.Hecho(it, h, it.piezas.first { x -> x.n == n }) }
            ?: posadas.juego.Plantado.No("Elige un espacio libre para la pieza.")
    }

    fun reiniciar() { if (posadas.app.datos.Pruebas.activas) viewModelScope.launch { repo.avanzar { null to Unit } } }
}
