package posadas.juego

import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** Ensayos de la auditoría (sección 23) que se pueden comprobar en el motor. */
class EnsayosTest {
    private fun ms(t: LocalDateTime) = t.atZone(Dias.ZONA).toInstant().toEpochMilli()

    @Test fun lasDosPlantanEnLaMismaCasillaYSoloSeCobraUnaVez() {
        // Las dos leen el mismo jardín y la misma hucha; la transacción aplica una y vuelve a mirar para la otra.
        val j0 = EstadoJardin()
        val hucha = 50_000L
        val mei = JardinReglas.plantar(j0, hucha, "lavanda_macizo", 3, 2, "mei", 5)
        assertIs<Plantado.Hecho>(mei)
        val cris = JardinReglas.plantar(mei.jardin, mei.huchaC, "lavanda_macizo", 3, 2, "cristina", 5)
        assertIs<Plantado.No>(cris)
        assertEquals(j0.piezas.size + 1, mei.jardin.piezas.size)
    }

    @Test fun medianocheYCambioDeHoraDanFechasYSemanasCoherentes() {
        // Antes y después de medianoche: días consecutivos.
        val d1 = Dias.dia(ms(LocalDateTime.of(2027, 3, 27, 23, 59)))
        val d2 = Dias.dia(ms(LocalDateTime.of(2027, 3, 28, 0, 1)))
        assertEquals(d1 + 1, d2)
        // El 28 de marzo de 2027 se adelanta la hora (2:00 → 3:00): el día no se parte ni se repite.
        val antes = Dias.dia(ms(LocalDateTime.of(2027, 3, 28, 1, 59)))
        val despues = Dias.dia(ms(LocalDateTime.of(2027, 3, 28, 3, 0)))
        assertEquals(d2, antes); assertEquals(d2, despues)
        // El 31 de octubre se atrasa (3:00 → 2:00): la hora repetida sigue siendo el mismo día.
        val o1 = Dias.dia(ms(LocalDateTime.of(2027, 10, 31, 2, 30)))
        val o2 = Dias.dia(ms(LocalDateTime.of(2027, 10, 31, 23, 59)))
        assertEquals(o1, o2)
        // La semana cambia el lunes, no el domingo por la noche.
        val domingo = Dias.dia(java.time.LocalDate.of(2027, 1, 10))
        assertEquals(Dias.semana(domingo - 6), Dias.semana(domingo))
        assertEquals(false, Dias.semana(domingo) == Dias.semana(domingo + 1))
        // Y el 31 de enero / 1 de febrero son los días 25 y 26 (la v1.1).
        assertEquals(25, Dias.dia(java.time.LocalDate.of(2027, 1, 31)))
        assertEquals(GameConfig().diaV11, Dias.dia(java.time.LocalDate.of(2027, 2, 1)))
    }
}
