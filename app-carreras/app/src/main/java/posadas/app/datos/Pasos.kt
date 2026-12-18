package posadas.app.datos

import posadas.juego.AzarSemilla
import posadas.juego.Carrera
import posadas.juego.EstadoPosada
import posadas.juego.Evento
import posadas.juego.Resultado
import posadas.juego.actualizarKmOtra
import posadas.juego.pasarNoches
import posadas.juego.procesarCarrera
import posadas.juego.colocados

/**
 * Los pasos de partida que comparten la pantalla y el worker de 15 minutos. Puros: reciben la
 * partida y devuelven la nueva con sus eventos. Se aplican siempre dentro de [Repositorio.avanzar].
 */
object Pasos {
    fun azar(p: Partida) = AzarSemilla(if (p.soyMei) "mei" else "cristina")
    fun Partida.con(r: Resultado) = copy(posada = r.estado, huchaC = huchaC + r.aHuchaC)
    fun otraDe(p: Partida) = p.otra ?: Otra.nueva(p.soyMei)

    /**
     * La posada de la otra puesta al día. Con sesión en Firebase es la de verdad y solo la cambia
     * ella (llega en `Nube.sincronizar`); sin sesión, se simula aquí.
     */
    fun ellaHastaHoy(p: Partida, hoy: Int): EstadoPosada? =
        if (p.nube.uid != null || !Pruebas.activas) p.otra else Otra.hastaHoy(otraDe(p), p.soyMei, hoy)

    /** La carrera con lo que trajo, para la pestaña Carreras. */
    fun guardada(c: Carrera, eventos: List<Evento>, ropa: List<String> = emptyList()): CarreraGuardada {
        val contada = eventos.filterIsInstance<Evento.CarreraContada>().firstOrNull()
        val llegada = eventos.filterIsInstance<Evento.Llegada>().firstOrNull()
        val fuera = eventos.filterIsInstance<Evento.CarreraDescartada>().firstOrNull()
        return CarreraGuardada(c, contada?.kmContados ?: 0.0, llegada?.huesped?.nombre, llegada?.huesped?.especie, llegada?.destino?.name?.lowercase(), fuera?.motivo, ropa = ropa)
    }

    /** Noches pendientes hasta hoy (la mía y la de la otra simulada). */
    fun alDia(p: Partida): Pair<Partida, List<Evento>> {
        val hoy = Repositorio.diaDeHoy(p)
        val q = p.copy(otra = ellaHastaHoy(p, hoy), posada = posadas.juego.conJardin(p.posada, p.jardin))
        val r = posadas.juego.alDia(q.posada, hoy, azar(q))
        val q2 = if (r.eventos.isEmpty() && r.estado == q.posada) q else q.con(r)
        // GDD §19.1 y hallazgo 8 del lote 20: al día siguiente del alta, Melchora le manda a Cristina
        // el roscón y una postal desde la posada de Mei. Un único envío.
        if (!p.soyMei && hoy >= 1 && q2.posada.album.postales.none { it.tipo == posadas.juego.TipoPostal.REGALO && it.huesped == "melchora" }) {
            val m = posadas.juego.aplicar(q2.posada, posadas.juego.Accion.RecibirRegalo("roscon", "melchora"), azar(q2))
            return q2.con(m) to r.eventos + m.eventos
        }
        return q2 to r.eventos
    }

    /** Lo que las pistas de los ilustres necesitan saber de las dos (GDD §3.7). */
    fun contextoIlustres(p: Partida, c: Carrera): posadas.juego.ContextoIlustres {
        val dia = posadas.juego.Dias.dia(c.inicio)
        val semana = posadas.juego.Dias.semana(dia)
        val ella = p.otra
        val kmSemana = p.carreras.filter { posadas.juego.Dias.semana(posadas.juego.Dias.dia(it.carrera.inicio)) == semana }.sumOf { it.carrera.km } + c.km
        return posadas.juego.ContextoIlustres(
            vistosOtra = ella?.let { posadas.juego.ilustresConocidos(it) }.orEmpty(),
            diaDeLazo = ella != null && dia in ella.silencio.salidas,
            limoneroFuera = (ella?.let { "limonero" in it.colocados() } ?: false) || p.jardin.piezas.any { it.id.startsWith("limonero") },
            kmSemana = kmSemana,
            // Lote 28: lo que piden los 14 nuevos, contando esta carrera.
            pegatinasDejadas = p.pegatinas.size,
            diasDeLazo = ella?.let { (p.posada.silencio.salidas + dia).toSet().intersect(it.silencio.salidas.toSet()).size } ?: 0,
            semanasDeLasDos = ella?.let { (p.posada.silencio.semanas + semana).toSet().intersect(it.silencio.semanas.toSet()).size } ?: 0,
            // Sus km de la semana, de sus carreras compartidas (si oculta la distancia, solo cuentan los míos).
            kmSemanaLasDos = kmSemana + p.carrerasOtra.filter { it.descartada == null && posadas.juego.Dias.semana(posadas.juego.Dias.dia(it.carrera.inicio)) == semana }.sumOf { it.carrera.km },
        )
    }

    /** Una carrera mía (de Health Connect o simulada). Repetida: no hace nada. */
    fun carrera(p: Partida, c: Carrera): Pair<Partida, List<Evento>> {
        if (p.carreras.any { it.carrera.id == c.id }) return p to emptyList()
        val r = procesarCarrera(p.posada, c, p.kmOtra, azar(p), ilustres = contextoIlustres(p, c))
        val g = guardada(c, r.eventos, p.posada.jugadora.ropa.puesta.values.toList())
        // Mis km le suman un cuarto a ella.
        val hoy = Repositorio.diaDeHoy(p)
        val ella = if (p.nube.uid != null || !Pruebas.activas) p.otra else actualizarKmOtra(otraDe(p).let { Otra.hastaHoy(it, p.soyMei, hoy) }, r.estado.cordones.kmPropios).estado
        return p.con(r).copy(carreras = p.carreras + g, otra = ella) to r.eventos
    }
}
