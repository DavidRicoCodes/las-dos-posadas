package posadas.juego

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Auditoría 23: los premios guardados antes del 1 de febrero se entregan una sola vez al llegar (día 26). */
class FebreroTest {
    private val cfg = GameConfig()
    private fun inicial() = estadoInicial(HuespedInicial.COMUN, Jugadora(Posadera(estiloFavorito = Estilo.DULCE)), AzarSemilla("0"), 0, cfg).estado

    @Test fun losPremiosGuardadosLleganEnFebreroUnaVez() {
        val e0 = inicial().let { it.copy(cordones = it.cordones.copy(guardados = listOf("permiso:2", "ropa:2", "exterior:2", "invitacion:ilustre_cordon"))) }
        // El 31 de enero (día 25) aún no.
        val antes = alDia(e0, 25, AzarSemilla("x"), cfg)
        assertEquals(e0.cordones.guardados, antes.estado.cordones.guardados)
        // El 1 de febrero, sí: permiso, dos prendas, dos piezas de fachada. La invitación de Cándida se queda.
        val r = alDia(antes.estado, 26, AzarSemilla("x"), cfg)
        val c = r.estado.cordones
        assertEquals(listOf("invitacion:ilustre_cordon"), c.guardados)
        assertTrue(c.permiso >= 2)
        assertEquals(antes.estado.ropaDisponible.size + 2, r.estado.ropaDisponible.size)
        assertEquals(antes.estado.exteriorDisponible.size + 2, r.estado.exteriorDisponible.size)
        assertEquals(1, r.eventos.count { it is Evento.PremiosEntregados })
        // Al día siguiente no se vuelve a dar nada.
        val otra = alDia(r.estado, 27, AzarSemilla("x"), cfg)
        assertTrue(otra.eventos.none { it is Evento.PremiosEntregados })
        assertEquals(r.estado.ropaDisponible, otra.estado.ropaDisponible)
    }
}
