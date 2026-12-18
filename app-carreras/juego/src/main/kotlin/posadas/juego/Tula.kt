package posadas.juego

/*
 * Tula, la lirona del lazo (GDD 3.8 y lote 32). Se duerme en el lazo cuando una lleva 21 días sin
 * salir (o el doble de su intervalo mediano, si es más). Sin contador ni aviso: solo se la ve
 * dormida. La siguiente salida la despierta: postal y un visitante de pelaje raro garantizado.
 * En agosto, la siesta: la primera salida del mes la despierta para las dos, sin condición.
 */

/** Días sin salir que duermen a Tula para esta jugadora. */
fun umbralTula(e: EstadoPosada): Int {
    val s = e.silencio.salidas.sorted()
    if (s.size < 3) return 21
    val huecos = s.zipWithNext { a, b -> b - a }.sorted()
    val mediana = huecos[huecos.size / 2]
    return maxOf(21, 2 * mediana)
}

/**
 * ¿Duerme Tula en el lazo para esta jugadora el día [dia]? Cuenta desde su última salida (la de ese mismo
 * día incluida: si ya ha salido hoy, está despierta) o desde Reyes.
 */
fun tulaDuerme(e: EstadoPosada, dia: Int): Boolean {
    val ultima = e.silencio.salidas.filter { it <= dia }.maxOrNull() ?: 0
    return dia - ultima >= umbralTula(e)
}

/** ¿Es la siesta de agosto? La primera salida de agosto de cada una. */
private fun siestaDeAgosto(e: EstadoPosada, dia: Int): Boolean {
    val f = Dias.fecha(dia)
    if (f.monthValue != 8) return false
    // Cualquier salida de ese agosto, también una posterior que llegó antes (carrera atrasada): ya hubo siesta.
    return e.silencio.salidas.none { Dias.fecha(it).monthValue == 8 && Dias.fecha(it).year == f.year }
}

/** Con la salida del día [dia]: si Tula dormía, se despierta, deja su postal y el siguiente que llegue es raro. */
internal fun EstadoPosada.despertarTula(dia: Int, ev: MutableList<Evento>): EstadoPosada {
    // Auditoría 3.1: una sola vez. Si ese día (o uno posterior, si la carrera llega atrasada) ya hubo salida,
    // Tula ya se despertó con ella.
    if (silencio.salidas.any { it >= dia }) return this
    val siesta = siestaDeAgosto(this, dia)
    if (!tulaDuerme(this, dia) && !siesta) return this
    ev += Evento.TulaDespierta(siesta && !tulaDuerme(this, dia))
    val p = Postal(TipoPostal.TULA, dia, "lirona", "tula", "Tula")
    return copy(album = album.copy(postales = album.postales + p), sinRaro = maxOf(sinRaro, 5))
}

/** Cuántas veces la has despertado (el álbum lo cuenta siempre en positivo). */
fun despertaresDeTula(e: EstadoPosada): Int = e.album.postales.count { it.tipo == TipoPostal.TULA }
