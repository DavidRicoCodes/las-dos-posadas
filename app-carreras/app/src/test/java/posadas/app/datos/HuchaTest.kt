package posadas.app.datos

import org.junit.Assert.assertEquals
import org.junit.Test

/** Auditoría 3.5: una aportación a la hucha se aplica una sola vez, aunque se reintente. */
class HuchaTest {
    @Test fun reintentarLaMismaAportacionNoLaSumaDosVeces() {
        val a = AportacionHucha("a1", 300, 1_300)
        val tras = AportacionHucha.boteTras(5_000, null, a)
        assertEquals(5_300L, tras)
        // Se confirmó en la nube, pero el móvil se cortó antes de apuntarlo: el reintento lleva el mismo id.
        assertEquals(5_300L, AportacionHucha.boteTras(tras, "a1", a))
    }

    @Test fun laHuchaLocalCuadraTrasElCorte() {
        // Hucha sincronizada 1 000; recoge el tarro (+300 → 1 300); se envía; la nube queda en 5 300 (con lo de la otra).
        val a = AportacionHucha("a1", 300, 1_300)
        // Al reintentar, la nube ya tenía la aportación: 5 300. Aquí no ha cambiado nada más.
        assertEquals(5_300L, AportacionHucha.huchaLocal(5_300, 1_300, a, 1_300))
        // Si mientras tanto se recogió otro tarro (+50), se conserva para la siguiente.
        assertEquals(5_350L, AportacionHucha.huchaLocal(5_300, 1_350, a, 1_350))
    }
}
