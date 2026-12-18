package posadas.juego

import kotlinx.serialization.Serializable

/*
 * El jardín del lazo (C3, `diseno-juego/jardin-c3.md`): una cuadrícula de 12 × 5 entre las dos botas,
 * de las dos, pagada con la hucha común. Aquí van las reglas puras; la app guarda el estado en la
 * partida y, con Firebase, en `jardin/main`.
 */

enum class PapelJardin { PRODUCTIVA, FUNCION, ENCANTO }

data class DisenoJardin(
    val id: String,
    val nombre: String,
    val papel: PapelJardin,
    /** 1 o 2 casillas de ancho. */
    val ancho: Int,
    val precio: Int,
    /** Lo que suma al encanto del jardín (las de encanto; las demás, poco). */
    val encanto: Int,
    /** Cómo se nombra en los avisos: «junto a la colmena». */
    val articulo: String,
) {
    /** Las productivas y las de función se compran una sola vez. */
    val unica: Boolean get() = papel != PapelJardin.ENCANTO
}

/** Una pieza puesta. [col] es la casilla de la izquierda; [fila] 0 es la del fondo. */
@Serializable
data class PiezaJardin(
    val n: Long,
    val id: String,
    val col: Int,
    val fila: Int,
    /** «mei» o «cristina»: quién la plantó. */
    val de: String,
    val dia: Int,
)

@Serializable
data class EstadoJardin(
    val piezas: List<PiezaJardin> = JardinReglas.INICIAL,
    /** Siguiente número de pieza. */
    val siguiente: Long = JardinReglas.INICIAL.size.toLong() + 1,
    /** Lote 30: día en que compraron el costurero de los ilustres; -1 mientras es un solar. */
    val costurero: Int = -1,
)

sealed interface Plantado {
    data class Hecho(val jardin: EstadoJardin, val huchaC: Long, val pieza: PiezaJardin?) : Plantado
    data class No(val porque: String) : Plantado
}

object JardinReglas {
    const val COLUMNAS = 12
    const val FILAS = 5

    val DISENOS: List<DisenoJardin> = listOf(
        DisenoJardin("colmena", "Colmena de paja", PapelJardin.PRODUCTIVA, 1, 150, 2, "la colmena"),
        DisenoJardin("limonero_grande", "Limonero del lazo", PapelJardin.PRODUCTIVA, 2, 250, 3, "el limonero"),
        DisenoJardin("gallinero", "Gallinero pequeño", PapelJardin.PRODUCTIVA, 2, 350, 2, "el gallinero"),
        DisenoJardin("pozo", "Pozo de los deseos", PapelJardin.PRODUCTIVA, 1, 450, 3, "el pozo"),
        DisenoJardin("buzon", "Buzón", PapelJardin.FUNCION, 1, 40, 1, "el buzón"),
        DisenoJardin("regadera", "Regadera", PapelJardin.FUNCION, 1, 60, 1, "la regadera"),
        DisenoJardin("farolillos", "Farolillos del jardín", PapelJardin.FUNCION, 2, 120, 3, "los farolillos"),
        DisenoJardin("banco_lazo", "Banco del lazo", PapelJardin.FUNCION, 2, 100, 2, "el banco"),
        DisenoJardin("camino_losas", "Camino de losas", PapelJardin.ENCANTO, 1, 20, 1, "el camino"),
        DisenoJardin("camino_grava", "Camino de grava", PapelJardin.ENCANTO, 1, 20, 1, "el camino"),
        DisenoJardin("pasarela", "Pasarela de madera", PapelJardin.ENCANTO, 1, 25, 1, "la pasarela"),
        DisenoJardin("valla", "Valla de madera", PapelJardin.ENCANTO, 1, 25, 1, "la valla"),
        DisenoJardin("seto", "Seto de boj", PapelJardin.ENCANTO, 1, 35, 2, "el seto"),
        DisenoJardin("lavanda_macizo", "Macizo de lavanda", PapelJardin.ENCANTO, 1, 40, 3, "la lavanda"),
        DisenoJardin("margaritas", "Margaritas", PapelJardin.ENCANTO, 1, 30, 2, "las margaritas"),
        DisenoJardin("girasoles", "Girasoles", PapelJardin.ENCANTO, 1, 45, 3, "los girasoles"),
        DisenoJardin("tomateras", "Tomateras", PapelJardin.ENCANTO, 1, 45, 3, "las tomateras"),
        DisenoJardin("calabazas", "Calabazas", PapelJardin.ENCANTO, 1, 40, 3, "las calabazas"),
        DisenoJardin("setas_jardin", "Corro de setas", PapelJardin.ENCANTO, 1, 35, 3, "las setas"),
        DisenoJardin("piedras_musgo", "Piedras con musgo", PapelJardin.ENCANTO, 1, 25, 2, "las piedras"),
        DisenoJardin("caseta_pajaros", "Caseta de pájaros", PapelJardin.ENCANTO, 1, 60, 4, "la caseta de pájaros"),
        DisenoJardin("fuente", "Fuente de los pájaros", PapelJardin.ENCANTO, 1, 90, 5, "la fuente"),
        DisenoJardin("espantapajaros", "Espantapájaros", PapelJardin.ENCANTO, 1, 70, 4, "el espantapájaros"),
        DisenoJardin("arco_rosas", "Arco de rosas", PapelJardin.ENCANTO, 2, 120, 7, "el arco de rosas"),
        DisenoJardin("columpio_arbol", "Columpio del árbol", PapelJardin.ENCANTO, 2, 150, 8, "el columpio"),
    )
    val DISENO: Map<String, DisenoJardin> = DISENOS.associateBy { it.id }

    /** El jardín de partida, regalo de David: banco en medio, buzón, un camino hasta el banco y dos tramos de valla. */
    val INICIAL: List<PiezaJardin> = listOf(
        PiezaJardin(1, "banco_lazo", 5, 2, "regalo", 0),
        PiezaJardin(2, "buzon", 10, 1, "regalo", 0),
        PiezaJardin(3, "camino_losas", 6, 3, "regalo", 0),
        PiezaJardin(4, "camino_losas", 6, 4, "regalo", 0),
        PiezaJardin(5, "camino_losas", 5, 4, "regalo", 0),
        PiezaJardin(6, "valla", 0, 4, "regalo", 0),
        PiezaJardin(7, "valla", 1, 4, "regalo", 0),
    )

    fun ancho(id: String): Int = DISENO[id]?.ancho ?: 1

    /** La pieza que ocupa la casilla, si hay. */
    fun en(j: EstadoJardin, col: Int, fila: Int): PiezaJardin? =
        j.piezas.firstOrNull { it.fila == fila && col >= it.col && col < it.col + ancho(it.id) }

    /** ¿Cabe [id] con su casilla izquierda en ([col], [fila])? [ignorar]: la pieza que se está moviendo. */
    fun cabe(j: EstadoJardin, id: String, col: Int, fila: Int, ignorar: Long? = null): Boolean {
        val w = ancho(id)
        if (fila !in 0 until FILAS || col < 0 || col + w > COLUMNAS) return false
        return (col until col + w).all { c -> en(j, c, fila).let { it == null || it.n == ignorar } }
    }

    fun yaTiene(j: EstadoJardin, id: String): Boolean = j.piezas.any { it.id == id }

    /** Por qué no se puede plantar, o null si se puede. */
    fun motivo(j: EstadoJardin, huchaC: Long, id: String, col: Int, fila: Int): String? {
        val d = DISENO[id] ?: return "Esta pieza ya no está disponible."
        if (d.unica && yaTiene(j, id)) return "Ya tenéis ${d.articulo} en el jardín."
        if (huchaC < d.precio * 100L) return "Faltan ${d.precio - huchaC / 100} monedas en la hucha común."
        if (!cabe(j, id, col, fila)) return if (d.ancho == 2) "Ahí no cabe: necesita dos casillas libres." else "Esa casilla ya está ocupada."
        return null
    }

    fun plantar(j: EstadoJardin, huchaC: Long, id: String, col: Int, fila: Int, quien: String, dia: Int): Plantado {
        motivo(j, huchaC, id, col, fila)?.let { return Plantado.No(it) }
        val d = DISENO.getValue(id)
        val p = PiezaJardin(j.siguiente, id, col, fila, quien, dia)
        return Plantado.Hecho(j.copy(piezas = j.piezas + p, siguiente = j.siguiente + 1), huchaC - d.precio * 100L, p)
    }

    /** Lote 30 y 34: el costurero de los ilustres, 450 de la hucha común. Las plantas siguientes son gratis. */
    const val PRECIO_COSTURERO = 450

    fun comprarCosturero(j: EstadoJardin, huchaC: Long, dia: Int): Plantado = when {
        j.costurero >= 0 -> Plantado.No("El costurero ya es vuestro.")
        huchaC < PRECIO_COSTURERO * 100L -> Plantado.No("Faltan ${PRECIO_COSTURERO - huchaC / 100} monedas en la hucha común.")
        else -> Plantado.Hecho(j.copy(costurero = dia), huchaC - PRECIO_COSTURERO * 100L, null)
    }

    /**
     * La planta del costurero según cuántos se han mudado (lote 30, NOTAS): 0 el solar; 1 hasta 5,
     * 2 hasta 10, 3 hasta 19 y 4, la torre, con los 20.
     */
    fun plantaCosturero(j: EstadoJardin, mudanzas: Int): Int = when {
        j.costurero < 0 -> 0
        mudanzas <= 5 -> 1
        mudanzas <= 10 -> 2
        mudanzas < 20 -> 3
        else -> 4
    }

    /** Mueve la pieza [n] a otra casilla. Gratis. Devuelve null si no cabe. */
    fun mover(j: EstadoJardin, n: Long, col: Int, fila: Int): EstadoJardin? {
        val p = j.piezas.firstOrNull { it.n == n } ?: return null
        if (!cabe(j, p.id, col, fila, ignorar = n)) return null
        return j.copy(piezas = j.piezas.map { if (it.n == n) it.copy(col = col, fila = fila) else it })
    }

    fun productivas(j: EstadoJardin): Int = j.piezas.count { DISENO[it.id]?.papel == PapelJardin.PRODUCTIVA }

    fun encanto(j: EstadoJardin): Int = j.piezas.sumOf { DISENO[it.id]?.encanto ?: 0 }

    /** La pieza más cercana a [p] (para el aviso «junto a…»), si hay alguna a 2 casillas o menos. */
    fun vecina(j: EstadoJardin, p: PiezaJardin): PiezaJardin? = j.piezas
        .filter { it.n != p.n && it.id != p.id }
        .minByOrNull { kotlin.math.abs(it.col - p.col) + kotlin.math.abs(it.fila - p.fila) * 2 }
        ?.takeIf { kotlin.math.abs(it.col - p.col) + kotlin.math.abs(it.fila - p.fila) <= 3 }
}

/** ¿Riega el jardín? Si la dueña ha corrido en los últimos 7 días. */
fun regado(estado: EstadoPosada, dia: Int = estado.hoy): Boolean =
    estado.carrerasDia.n > 0 && estado.carrerasDia.dia >= 0 && dia - estado.carrerasDia.dia < 7

/** Lo que da el jardín cada noche a este tarro, en céntimos. */
fun rentaJardinC(estado: EstadoPosada, config: GameConfig = GameConfig(), dia: Int = estado.hoy): Long {
    val base = estado.productivasJardin * config.jardinRentaC
    return if (regado(estado, dia)) Math.round(base * config.jardinRiego) else base
}

/** Lo pone la app cuando cambia el jardín (es de las dos, así que vive fuera de la posada). */
fun conJardin(estado: EstadoPosada, jardin: EstadoJardin): EstadoPosada {
    val p = JardinReglas.productivas(jardin)
    val en = JardinReglas.encanto(jardin)
    val c = jardin.costurero >= 0
    return if (p == estado.productivasJardin && en == estado.encantoJardin && c == estado.costureroAbierto) estado
    else estado.copy(productivasJardin = p, encantoJardin = en, costureroAbierto = c)
}
