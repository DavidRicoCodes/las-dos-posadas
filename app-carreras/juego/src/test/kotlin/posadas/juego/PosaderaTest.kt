package posadas.juego

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Lote 27: la posadera a tu gusto. */
class PosaderaTest {
    @Test fun elComplementoNoEmpiezaTapado() {
        // La bufanda de cordón de serie va al cuello: con pañuelo o bufanda propios, empieza sin ella.
        assertNull(ropaInicial(Posadera(complemento = "panuelo")).puesta[Parte.CUELLO])
        assertNull(ropaInicial(Posadera(complemento = "bufanda")).puesta[Parte.CUELLO])
        // Con un detalle en la cabeza, o sin detalle, la ropa de serie se queda como estaba.
        assertEquals(RopaJugadora(), ropaInicial(Posadera(complemento = "flor")))
        assertEquals(RopaJugadora(), ropaInicial(Posadera()))
        // Lo que tiene en el armario no cambia: solo lo que lleva puesto.
        assertEquals(RopaJugadora().tiene, ropaInicial(Posadera(complemento = "panuelo")).tiene)
    }

    @Test fun todosLosComplementosTienenSitioSalvoLasGafas() {
        assertEquals(8, COMPLEMENTOS.size)
        assertTrue(COMPLEMENTOS.filter { parteComplemento(it) == null } == listOf("gafas"))
    }

    @Test fun unaPartidaAntiguaSeLeeIgual() {
        // Las partidas de antes del lote 27 no tienen complemento: se leen sin él.
        val vieja = """{"especie":"ardilla","pelaje":2,"nombre":"Cristina"}"""
        val p = Json { ignoreUnknownKeys = true }.decodeFromString(Posadera.serializer(), vieja)
        assertEquals(EspeciePosadera.ARDILLA, p.especie); assertNull(p.complemento)
        val nueva = Json.encodeToString(Posadera.serializer(), Posadera(EspeciePosadera.PANDA_ROJA, complemento = "boina", colorComplemento = 1))
        assertTrue("panda_roja" in nueva)
    }
}
