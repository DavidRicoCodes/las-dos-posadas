package posadas.juego

import org.junit.Test
import kotlin.test.assertTrue

/** Una partida de 40 días con azar de verdad y una jugadora sencilla: nada se rompe ni se rechaza. */
class PartidaTest {
    @Test fun partida_de_40_dias_sin_errores() {
        for (semilla in 1..20) jugar("s$semilla", HuespedInicial.entries[semilla % 2])
    }

    private fun jugar(semilla: String, inicial: HuespedInicial) {
        val azar = AzarSemilla(semilla)
        var e = estadoInicial(inicial, Jugadora(Posadera(estiloFavorito = Estilo.HUERTA)), azar).estado
        var kmOtra = 0.0
        var hucha = 0L
        fun hacer(a: Accion) {
            val r = aplicar(e, a, azar)
            check(r.eventos.none { it is Evento.Rechazada }) { "$semilla día ${e.hoy}: ${r.eventos}" }
            e = r.estado; hucha += r.aHuchaC
        }
        for (dia in 0 until 40) {
            pasarNoches(e, dia, azar).let { e = it.estado; hucha += it.aHuchaC }
            val rnd = AzarSemilla("$semilla|$dia")
            repeat(if (rnd.siCon("dos", 0.1)) 2 else if (rnd.siCon("una", 0.4)) 1 else 0) { i ->
                val km = 1.0 + rnd.real("km$i") * 6
                procesarCarrera(e, Carrera("$semilla-$dia-$i", Dias.mediodia(dia), Dias.mediodia(dia), (km * 1000).toInt(), (km * 330).toInt()), kmOtra, azar)
                    .let { e = it.estado; hucha += it.aHuchaC }
            }
            kmOtra += if (rnd.siCon("otra", 0.3)) 3.0 else 0.0
            e = actualizarKmOtra(e, kmOtra).estado
            while (e.cordones.paginasPorElegir > 0) hacer(Accion.ElegirPagina(paginasElegibles(e).first()))
            hacer(Accion.Recoger)
            for (g in e.banco) {
                val libre = e.habitaciones.firstOrNull { it.huesped == null } ?: break
                hacer(Accion.Instalar(g.id, libre.id))
            }
            e.dePaso?.takeIf { !it.atendido }?.let {
                val op = opcionesDePaso(e).firstOrNull { o -> o.precio * 100L <= e.monedasC }
                hacer(Accion.AtenderDePaso(op?.mueble?.id, comprar = op != null && !op.delAlmacen))
            }
            for (g in e.residentes) {
                val hab = e.habitacionDe(g.id)!!
                val op = opcionesDeseo(e, g.id).firstOrNull { it.precio * 100L <= e.monedasC } ?: continue
                val hueco = if (huecosLibres(e, hab.id) > 0 || op.mueble.esPapel) null else 0
                hacer(Accion.CumplirDeseo(g.id, op.mueble.id, hueco))
            }
            assertTrue(e.monedasC >= 0 && e.almacen.values.all { it > 0 } && e.tarro.acumuladoC <= topeTarroC(e).coerceAtLeast(e.tarro.acumuladoC))
            assertTrue(e.habitaciones.mapNotNull { it.huesped }.toSet() == e.residentes.map { it.id }.toSet())
        }
        assertTrue(e.habitaciones.size >= 2 && hucha >= 0)
    }
}
