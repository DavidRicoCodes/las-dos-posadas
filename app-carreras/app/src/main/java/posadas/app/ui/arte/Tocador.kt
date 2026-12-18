/*
 * GENERADO a mano desde diseno-juego/arte/lote-27/PELAJES.md (el tocador de Astra).
 */
package posadas.app.ui.arte

import posadas.app.ui.posada.Especie
import posadas.juego.EspeciePosadera

/** Un pelaje de posadera: id del archivo de su marca, nombre en el tocador, base, sombra y color de la marca. */
data class PelajePosadera(val id: String, val nombre: String, val base: Long, val sombra: Long, val marca: Long)

/** Una especie de posadera del lote 27, en el orden del tocador. */
data class EspecieTocador(val juego: EspeciePosadera, val especie: Especie, val nombre: String, val pelajes: List<PelajePosadera>)

val TOCADOR: List<EspecieTocador> = listOf(
    EspecieTocador(EspeciePosadera.GATA, Especie.Gata, "Gata", listOf(
        PelajePosadera("crema", "Crema", 0xFFF6E3C3, 0xFFD5BFA7, 0xFFFFF5E3),
        PelajePosadera("tigre", "Naranja atigrada", 0xFFFFB574, 0xFFDD9A67, 0xFF995743),
        PelajePosadera("gris", "Gris", 0xFFBCADA6, 0xFFA69490, 0xFFFFF5E3),
        PelajePosadera("carey", "Carey", 0xFFC4874D, 0xFFAD7548, 0xFF795054),
        PelajePosadera("calcetines", "Con calcetines", 0xFFFFF5E3, 0xFFDDCEC1, 0xFF796069),
        PelajePosadera("siamesa", "Siamesa", 0xFFFCE0B8, 0xFFDABD9F, 0xFF997576),
    )),
    EspecieTocador(EspeciePosadera.PERRA, Especie.Perra, "Perra", listOf(
        PelajePosadera("canela", "Canela", 0xFFEBB574, 0xFFCC9A67, 0xFFFFF5E3),
        PelajePosadera("trufa", "Trufa", 0xFFC4874D, 0xFFAD7548, 0xFF995743),
        PelajePosadera("nieve", "Nieve", 0xFFFFF5E3, 0xFFDDCEC1, 0xFFFFF5E3),
        PelajePosadera("pinto", "Pinta", 0xFFF6E3C3, 0xFFD5BFA7, 0xFF795054),
        PelajePosadera("tinta", "Tinta", 0xFF96818A, 0xFF887079, 0xFFFFF5E3),
        PelajePosadera("nube", "Nube", 0xFFD4C6F0, 0xFFBAA8CC, 0xFF997576),
    )),
    EspecieTocador(EspeciePosadera.ZORRA, Especie.Zorra, "Zorra", listOf(
        PelajePosadera("miel", "Miel", 0xFFFFB574, 0xFFDD9A67, 0xFFFFF5E3),
        PelajePosadera("fuego", "Fuego", 0xFFE99764, 0xFFCB825A, 0xFF995743),
        PelajePosadera("escarcha", "Escarcha", 0xFFFFF5E3, 0xFFDDCEC1, 0xFFFFF5E3),
        PelajePosadera("zarza", "Zarza", 0xFFC4874D, 0xFFAD7548, 0xFF795054),
        PelajePosadera("moras", "Moras", 0xFF997576, 0xFF8A6669, 0xFFFFF5E3),
        PelajePosadera("duna", "Duna", 0xFFEBB574, 0xFFCC9A67, 0xFF997576),
    )),
    EspecieTocador(EspeciePosadera.MAPACHE, Especie.Mapache, "Mapache", listOf(
        PelajePosadera("niebla", "Niebla", 0xFFB7ACB2, 0xFFA2939A, 0xFFFFF5E3),
        PelajePosadera("avellana", "Avellana", 0xFFB79884, 0xFFA28374, 0xFF995743),
        PelajePosadera("luna", "Luna", 0xFFFFF5E3, 0xFFDDCEC1, 0xFFFFF5E3),
        PelajePosadera("jaspe", "Jaspe", 0xFF96818A, 0xFF887079, 0xFF795054),
        PelajePosadera("carbon", "Carbón", 0xFFA29288, 0xFF917E78, 0xFFFFF5E3),
        PelajePosadera("humo", "Humo", 0xFFF6E3C3, 0xFFD5BFA7, 0xFF997576),
    )),
    EspecieTocador(EspeciePosadera.PANDA_ROJA, Especie.PandaRoja, "Panda roja", listOf(
        PelajePosadera("cobre", "Cobre", 0xFFC4874D, 0xFFAD7548, 0xFFFFF5E3),
        PelajePosadera("granada", "Granada", 0xFFAB6247, 0xFF995743, 0xFF995743),
        PelajePosadera("albaricoque", "Albaricoque", 0xFFFFB574, 0xFFDD9A67, 0xFFFFF5E3),
        PelajePosadera("canela", "Canela", 0xFFEBB574, 0xFFCC9A67, 0xFF795054),
        PelajePosadera("cereza", "Cereza", 0xFFCB825A, 0xFFB27152, 0xFFFFF5E3),
        PelajePosadera("ciruela", "Ciruela", 0xFFB79884, 0xFFA28374, 0xFF997576),
    )),
    EspecieTocador(EspeciePosadera.ARDILLA, Especie.Ardilla, "Ardilla", listOf(
        PelajePosadera("panela", "Panela", 0xFFEBB574, 0xFFCC9A67, 0xFFFFF5E3),
        PelajePosadera("ocre", "Ocre", 0xFFC4874D, 0xFFAD7548, 0xFF995743),
        PelajePosadera("ceniza", "Ceniza", 0xFFB6A69D, 0xFFA18E89, 0xFFFFF5E3),
        PelajePosadera("nuez", "Nuez", 0xFFFFB574, 0xFFDD9A67, 0xFF795054),
        PelajePosadera("mora", "Mora", 0xFF997576, 0xFF8A6669, 0xFFFFF5E3),
        PelajePosadera("trigo", "Trigo", 0xFFF6E3C3, 0xFFD5BFA7, 0xFF997576),
    )),
)

/** Los pelajes de cada especie de posadera. */
val PELAJES_POSADERA: Map<Especie, List<PelajePosadera>> = TOCADOR.associate { it.especie to it.pelajes }

fun especieTocador(e: EspeciePosadera): EspecieTocador = TOCADOR.first { it.juego == e }

/** Los complementos con su nombre (posadas.juego.COMPLEMENTOS) y los tres colores de cada uno. */
val NOMBRE_COMPLEMENTO: Map<String, String> = mapOf(
    "panuelo" to "Pañuelo", "lazo" to "Lazo", "gafas" to "Gafas redondas", "flor" to "Flor",
    "boina" to "Boina", "delantal" to "Delantal", "bufanda" to "Bufanda", "diadema" to "Diadema de hojas",
)
val COLORES_COMPLEMENTO: List<String> = listOf("corazon", "menta", "lavanda")
