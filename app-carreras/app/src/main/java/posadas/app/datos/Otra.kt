package posadas.app.datos

import posadas.juego.Accion
import posadas.juego.Azar
import posadas.juego.AzarSemilla
import posadas.juego.Carrera
import posadas.juego.Dias
import posadas.juego.EspeciePosadera
import posadas.juego.EstadoPosada
import posadas.juego.HuespedInicial
import posadas.juego.Jugadora
import posadas.juego.Posadera
import posadas.juego.aplicar
import posadas.juego.estadoInicial
import posadas.juego.opcionesDePaso
import posadas.juego.opcionesDeseo
import posadas.juego.pasarNoches
import posadas.juego.procesarCarrera

/**
 * La otra, simulada en local para probar las visitas sin Firebase. Usa el motor de verdad y una
 * jugadora automática sencilla (coloca, cumple con lo más barato, recoge). Solo en depuración:
 * con Firebase, esto desaparece y se lee su posada real.
 */
object Otra {
    fun nombre(soyMei: Boolean) = if (soyMei) "Cristina" else "Mei"
    private fun azar(soyMei: Boolean): Azar = AzarSemilla(if (soyMei) "cristina" else "mei")

    fun nueva(soyMei: Boolean): EstadoPosada {
        val ellaEsMei = !soyMei
        val pos = if (ellaEsMei) Posadera(EspeciePosadera.GATA, pelaje = 1, nombre = nombre(soyMei), complemento = "flor")
            else Posadera(EspeciePosadera.ARDILLA, pelaje = 0, nombre = nombre(soyMei), complemento = "gafas", colorComplemento = 2)
        val jug = Jugadora(pos, ropa = posadas.juego.ropaInicial(pos))
        val r = estadoInicial(if (ellaEsMei) HuespedInicial.MELCHORA else HuespedInicial.COMUN, jug, azar(soyMei), 0)
        return juega(r.estado, soyMei)
    }

    /** Ella corre [km] el día [dia]; [misKm] son mis km contados (le suman un cuarto). */
    fun corre(e: EstadoPosada, soyMei: Boolean, dia: Int, km: Double, misKm: Double): Pair<EstadoPosada, CarreraGuardada> {
        val inicio = Dias.mediodia(dia) - 3 * 3_600_000L + e.carrerasProcesadas.size * 60_000L
        val seg = (km * 6.8 * 60).toInt()
        val c = Carrera("otra-$dia-${e.carrerasProcesadas.size}", inicio, inicio + seg * 1000L, (km * 1000).toInt(), seg, "simulada")
        val r = procesarCarrera(e, c, misKm, azar(soyMei))
        return juega(r.estado, soyMei) to Pasos.guardada(c, r.eventos)
    }

    fun hastaHoy(e: EstadoPosada, soyMei: Boolean, dia: Int): EstadoPosada =
        if (dia <= e.hoy && dia - 1 <= e.tarro.ultimaNoche) e else juega(posadas.juego.alDia(e, dia, azar(soyMei)).estado, soyMei)

    /** Una pasada de la jugadora automática. */
    private fun juega(inicial: EstadoPosada, soyMei: Boolean): EstadoPosada {
        var e = inicial
        val az = azar(soyMei)
        fun hacer(a: Accion) { e = aplicar(e, a, az).estado }
        if (e.tarro.acumuladoC > 0) hacer(Accion.Recoger)
        for (h in e.banco) {
            val libre = e.habitaciones.firstOrNull { it.huesped == null } ?: break
            hacer(Accion.Instalar(h.id, libre.id))
        }
        for (h in e.residentes.filter { it.deseo != null }) {
            val o = opcionesDeseo(e, h.id).minByOrNull { if (it.delAlmacen) 0 else it.precio } ?: continue
            if (o.delAlmacen || o.precio * 100L <= e.monedasC) hacer(Accion.CumplirDeseo(h.id, o.mueble.id))
        }
        e.dePaso?.takeIf { !it.atendido }?.let {
            val o = opcionesDePaso(e).firstOrNull { it.delAlmacen }
            hacer(Accion.AtenderDePaso(o?.mueble?.id, comprar = false))
        }
        return e
    }
}
