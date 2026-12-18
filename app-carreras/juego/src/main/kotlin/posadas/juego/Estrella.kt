package posadas.juego

/**
 * Lote 45 · «La estrella que falta». Prueba sobre una copia de la posada cada cambio permitido (piezas del
 * almacén, compras de la tienda, versiones de la fachada, piezas exteriores y mejoras del recibidor), recalcula
 * los puntos completos tras el cambio (media de cuartos, exterior, topes y redondeo al final) y elige el más
 * barato que alcanza la estrella. Solo examina cambios sueltos: por eso la app titula «La opción más barata en
 * un cambio». El jardín es gasto común y no entra en la recomendación personal.
 */
data class CambioEstrella(
    val tipo: Tipo,
    val id: String,
    val nombre: String,
    /** Cuarto donde se pone (solo muebles). */
    val habitacion: String?,
    /** Monedas propias que cuesta (0 si ya es tuya). */
    val coste: Int,
    /** Puntos que suma, calculados sobre la posada entera después del cambio. */
    val ganancia: Int,
    /** Lo que saldría del cuarto al almacén, si algo. */
    val sale: String? = null,
    /** Quitaría algo que un huésped desea o tiene cumplido: se prefiere no tocarlo. */
    val tocaDeseo: Boolean = false,
) {
    enum class Tipo { MUEBLE, FACHADA, EXTERIOR, MEJORA }
    val accionesNecesarias: List<Accion>
        get() = when (tipo) {
            Tipo.MUEBLE -> (if (coste > 0) listOf(Accion.Comprar(id)) else emptyList()) + Accion.Colocar(habitacion!!, id)
            Tipo.FACHADA -> listOf(Accion.PonerFachada(id))
            Tipo.EXTERIOR -> listOf(Accion.ComprarExterior(id))
            Tipo.MEJORA -> listOf(Accion.Mejorar(id))
        }
}

data class PlanEstrella(
    val puntos: Int,
    val objetivo: Int,
    /** La estrella que se busca (2-5). */
    val estrella: Int,
    /** Todos los cambios que suman algo, del mejor al peor. */
    val cambios: List<CambioEstrella>,
    /** El más barato que llega; si ninguno llega, el que más acerca por moneda. */
    val mejor: CambioEstrella?,
    val alcanza: Boolean,
) {
    val faltan: Int get() = objetivo - puntos
}

/** Null si ya tiene cinco estrellas. */
fun planEstrella(e: EstadoPosada, config: GameConfig = GameConfig()): PlanEstrella? {
    val puntos = puntosPosada(e, config)
    val objetivo = config.estrellasUmbral.firstOrNull { puntos < it } ?: return null
    val estrella = estrellas(e, config) + 1
    // La copia tiene dinero de sobra: se mide el efecto, y el saldo se enseña aparte.
    val rica = e.copy(monedasC = Long.MAX_VALUE / 4)
    val cambios = mutableListOf<CambioEstrella>()
    fun gana(tras: EstadoPosada) = puntosPosada(tras, config) - puntos

    val deseados = e.huespedes.mapNotNull { h -> h.deseo?.let { e.habitacionDe(h.id)?.id } }.toSet()
    val candidatos = (e.almacen.filterValues { it > 0 }.keys + e.catalogo).distinct().mapNotNull { M[base(it)] }.distinctBy { it.id }
    for (h in e.habitaciones) {
        for (m in candidatos) {
            val tras = cuartoSi(e, h.id, m.id, null, config) ?: continue
            if (tras.first == h) continue
            val e2 = e.copy(habitaciones = e.habitaciones.map { if (it.id == h.id) tras.first else it })
            val g = gana(e2)
            if (g <= 0) continue
            val libre = (e.almacen[m.id] ?: 0) > 0
            if (!libre && m.id !in e.catalogo) continue
            cambios += CambioEstrella(
                CambioEstrella.Tipo.MUEBLE, m.id, m.nombre, h.id, if (libre) 0 else m.precio, g, tras.second,
                tocaDeseo = tras.second != null && h.id in deseados,
            )
        }
    }
    for (p in Fachada.PIEZAS) {
        if (Fachada.motivo(rica, p.id) != null) continue
        val g = gana(aplicar(rica, Accion.PonerFachada(p.id), AzarSemilla(), config).estado)
        if (g > 0) cambios += CambioEstrella(CambioEstrella.Tipo.FACHADA, p.id, p.nombre, null, if (Fachada.tiene(e, p.id)) 0 else p.precio, g)
    }
    for (x in exteriorDisponible(e)) {
        if (motivoRechazo(rica, Accion.ComprarExterior(x.id), config) != null) continue
        val g = gana(aplicar(rica, Accion.ComprarExterior(x.id), AzarSemilla(), config).estado)
        if (g > 0) cambios += CambioEstrella(CambioEstrella.Tipo.EXTERIOR, x.id, x.nombre, null, x.precio, g)
    }
    for (id in Recibidor.MEJORAS) {
        if (motivoRechazo(rica, Accion.Mejorar(id), config) != null) continue
        val g = gana(aplicar(rica, Accion.Mejorar(id), AzarSemilla(), config).estado)
        if (g > 0) cambios += CambioEstrella(CambioEstrella.Tipo.MEJORA, id, nombreMejora(id), null, Recibidor.precio(id, config) ?: 0, g)
    }
    // Una pieza por cambio y cuarto: la mejor versión de cada una.
    val unicos = cambios.groupBy { it.tipo to it.id }.values.map { v -> v.sortedWith(compareByDescending<CambioEstrella> { it.ganancia }.thenBy { it.tocaDeseo }).first() }
    val faltan = objetivo - puntos
    val llegan = unicos.filter { it.ganancia >= faltan }
    // Menor gasto propio; a igualdad, sin tocar deseos y con más margen.
    val mejor = llegan.minWithOrNull(compareBy<CambioEstrella> { it.coste }.thenBy { it.tocaDeseo }.thenByDescending { it.ganancia })
        ?: unicos.maxWithOrNull(compareBy<CambioEstrella> { it.ganancia.toDouble() / (it.coste + 1) }.thenByDescending { it.ganancia })
    val orden = unicos.sortedWith(compareByDescending<CambioEstrella> { it.ganancia >= faltan }.thenBy { it.coste }.thenByDescending { it.ganancia })
    return PlanEstrella(puntos, objetivo, estrella, orden, mejor, llegan.isNotEmpty())
}

private fun nombreMejora(id: String) = when (id) {
    Recibidor.TINAJA -> "La tinaja"
    Recibidor.TINAJA_LAZO -> "El lazo de la tinaja"
    Recibidor.MOSTRADOR -> "El mostrador"
    Recibidor.BUTACA -> "La butaca doble"
    Recibidor.BANCO_LARGO -> "El banco largo"
    else -> id
}
