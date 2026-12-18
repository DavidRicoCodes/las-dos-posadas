package posadas.app.ui.posada

import posadas.app.datos.Partida
import posadas.juego.Contenido
import posadas.juego.EspeciePosadera
import posadas.juego.EstadoPosada
import posadas.juego.Huesped
import posadas.juego.Sitio
import posadas.juego.TipoDeseo
import posadas.juego.Cara as CaraJ

/** Traduce el estado del motor a lo que la escena sabe dibujar. Sin reglas: solo lectura. */
object Mapeo {
    private val IDS = (1..6).map { "h$it" }

    fun especie(e: String): Especie = when (e) {
        "gata" -> Especie.Gata; "ardilla" -> Especie.Ardilla; "erizo" -> Especie.Erizo
        "liebre" -> Especie.Liebre; "raton" -> Especie.Raton; "rana" -> Especie.Rana
        "melchora", "camella" -> Especie.Melchora
        "topo" -> Especie.Topo; "oveja" -> Especie.Oveja; "pato" -> Especie.Pato; "petirrojo" -> Especie.Petirrojo
        "zorro" -> Especie.Zorro; "tejon" -> Especie.Tejon; "nutria" -> Especie.Nutria; "buho" -> Especie.Buho
        "cabra" -> Especie.Cabra; "cerdita" -> Especie.Cerdita; "tortuga" -> Especie.Tortuga; "caracol" -> Especie.Caracol
        "ajolote" -> Especie.Ajolote; "tucan" -> Especie.Tucan; "abeja" -> Especie.Abeja; "burro" -> Especie.Burro
        "bartolo" -> Especie.Bartolo; "cayetano" -> Especie.Cayetano; "nieves" -> Especie.Nieves; "abu" -> Especie.Abu; "candida" -> Especie.Candida
        "felix" -> Especie.Felix; "ines" -> Especie.Ines; "rosario" -> Especie.Rosario; "blasco" -> Especie.Blasco; "rufina" -> Especie.Rufina; "gaspar" -> Especie.Gaspar; "pilar" -> Especie.Pilar; "anselmo" -> Especie.Anselmo; "mercedes" -> Especie.Mercedes; "jacinta" -> Especie.Jacinta; "leonor" -> Especie.Leonor; "facundo" -> Especie.Facundo; "trinidad" -> Especie.Trinidad; "eusebio" -> Especie.Eusebio
        else -> Especie.Raton
    }

    fun cara(c: CaraJ?): Cara = when (c) {
        CaraJ.ENCANTADO, CaraJ.DE_CASA -> Cara.Encantado
        CaraJ.CONTENTO -> Cara.Contento
        else -> Cara.AGusto
    }

    /** «del bosque», «de la huerta»…: para «algo de luz del bosque». */
    val ESTILO_DE = mapOf("bosque" to "del bosque", "huerta" to "de la huerta", "dulce" to "dulce", "marinero" to "marinero", "noche" to "de noche")
    val GUSTO_CORTO = mapOf("luz" to "luz", "textil" to "algo blandito", "plantas" to "plantas", "lectura" to "lectura", "golosinas" to "algo dulce")
    private val CAPA = mapOf(Sitio.PISO to "un suelo", Sitio.VISTA to "una ventana con vista", Sitio.CAMA to "una cama", Sitio.PAPEL to "papel pintado")

    val NOMBRE_GUSTO = mapOf("luz" to "algo de luz", "textil" to "algo mullidito", "plantas" to "una planta", "lectura" to "algo para leer", "golosinas" to "algo dulce")

    fun mueble(id: String): MuebleUi {
        val m = Contenido.MUEBLE[id]
        return MuebleUi(id, m?.nombre ?: id, m?.gusto?.clave ?: "otro", m?.estilo?.clave)
    }

    fun deseo(h: Huesped): DeseoUi? = h.deseo?.let { d ->
        when (d.tipo) {
            TipoDeseo.CONCRETO -> {
                val m = d.item?.let { Contenido.MUEBLE[it] }
                DeseoUi(m?.nombre?.lowercase() ?: (d.item ?: "algo"), m?.gusto?.clave, d.item)
            }
            TipoDeseo.ABIERTO -> {
                val g = d.gusto?.clave
                val estilo = d.estilo?.clave?.let { " " + (ESTILO_DE[it] ?: it) } ?: ""
                DeseoUi((NOMBRE_GUSTO[g] ?: "algo") + estilo, g, null)
            }
            TipoDeseo.CAPA -> {
                val estilo = d.estilo?.clave?.let { " " + (ESTILO_DE[it] ?: it) } ?: " nuevo"
                DeseoUi((CAPA[d.sitio] ?: "algo") + estilo, null, null)
            }
            TipoDeseo.AMBIENTE -> {
                val cosas = d.gustos.map { GUSTO_CORTO[it.clave] ?: it.clave }
                val lista = if (cosas.size <= 1) cosas.joinToString() else cosas.dropLast(1).joinToString(", ") + " y " + cosas.last()
                val estilo = d.estilo?.clave?.let { ", algo " + (ESTILO_DE[it] ?: it) } ?: ""
                DeseoUi("un rincón con $lista$estilo", d.gustos.firstOrNull()?.clave, null)
            }
            TipoDeseo.CONJUNTO -> DeseoUi("un cuarto todo " + (ESTILO_DE[d.estilo?.clave] ?: ""), null, null)
        }
    }

    fun huesped(e: EstadoPosada, h: Huesped, enCuarto: Boolean): HuespedUi = HuespedUi(
        id = h.id, nombre = h.nombre, especie = especie(h.especie), pelaje = h.pelaje,
        cara = if (enCuarto) cara(runCatching { posadas.juego.cara(e, h.id) }.getOrNull()) else Cara.Contento,
        corazones = runCatching { posadas.juego.corazones(h) }.getOrDefault(0),
        deseo = if (enCuarto) deseo(h) else null,
        aspecto = aspecto(h),
    )

    /** La posadera con su especie, pelaje y complemento (lote 27). La ropa puesta en el mismo sitio tapa el complemento. */
    fun posadera(e: posadas.juego.EstadoPosada, esMei: Boolean): PosaderaUi {
        val pos = e.jugadora.posadera
        val puesta = e.jugadora.ropa.puesta
        val tapado = posadas.juego.parteComplemento(pos.complemento)?.let { it in puesta } ?: false
        val complemento = pos.complemento?.takeIf { !tapado }
            ?.let { "$it-${posadas.app.ui.arte.COLORES_COMPLEMENTO[pos.colorComplemento.coerceIn(0, 2)]}" }
        return PosaderaUi(
            pos.nombre.ifBlank { if (esMei) "Mei" else "Cristina" },
            posadas.app.ui.arte.especieTocador(pos.especie).especie, pos.pelaje,
            ropa = puesta.values.toList(), aspecto = AspectoUi(complemento = complemento),
        )
    }

    fun aspecto(h: Huesped): AspectoUi = AspectoUi(h.marca, h.raro, h.accesorios)

    /** Lo que trae, en una frase: «Trae un libro y lleva mochila». Null si llegó antes del lote 19. */
    fun loQueTrae(h: Huesped): String? {
        val d = h.accesorios.mapNotNull { posadas.juego.Aspectos.ACCESORIO[it]?.dice }
        if (d.isEmpty()) return null
        return d.first() + d.drop(1).joinToString("") { " y " + it.replaceFirstChar { c -> c.lowercase() } } + if (h.raro != null) ". Y tiene un pelaje que no se ve todos los días" else ""
    }

    fun escena(p: Partida): EscenaUi = escena(p.posada, p.soyMei, p.otra?.habitaciones?.size ?: 1)

    /** La escena de cualquier posada: la mía o, de visita, la de la otra ([esMei] = de quién es). */
    fun escena(e: EstadoPosada, esMei: Boolean, otraCuartos: Int): EscenaUi {
        val kmSig = runCatching { posadas.juego.kmParaSiguienteHabitacion(e) }.getOrNull()
        var primeraCerrada = true
        val cuartos = IDS.map { id ->
            val hab = e.habitacion(id)
            if (hab == null) {
                val km = if (primeraCerrada && e.cordones.primeraSalida) kmSig else null
                primeraCerrada = false
                CuartoUi(id, false, 0, 0, emptyList(), null, null, km)
            } else {
                val libres = runCatching { posadas.juego.huecosLibres(e, id) }.getOrDefault(0)
                CuartoUi(
                    id, true, hab.nivel, hab.muebles.size + libres,
                    hab.muebles.map(::mueble), hab.papel?.let(::mueble),
                    hab.huesped?.let { e.huesped(it) }?.let { huesped(e, it, true) }, null,
                    suelo = hab.suelo?.substringBefore('@'), vista = hab.vista?.substringBefore('@'), hab = hab,
                )
            }
        }
        val tope = runCatching { posadas.juego.topeTarroC(e) }.getOrDefault(0L)
        fun deButaca(dp: posadas.juego.DePaso?) = dp?.takeIf { !it.atendido }?.let {
            huesped(e, it.huesped, false).copy(deseo = DeseoUi(NOMBRE_GUSTO[it.gusto.clave] ?: "algo", it.gusto.clave, null))
        } ?: dp?.let { huesped(e, it.huesped, false) }
        val dePaso = deButaca(e.dePaso)
        val pos = e.jugadora.posadera
        return EscenaUi(
            esMei = esMei,
            posadera = posadera(e, esMei),
            cuartos = cuartos,
            exterior = e.exterior,
            recibidor = RecibidorUi(
                banco = e.banco.map { huesped(e, it, false) },
                dePaso = dePaso,
                tarroMonedas = (e.tarro.acumuladoC / 100).toInt(),
                tarroLleno = if (tope > 0) (e.tarro.acumuladoC.toFloat() / tope) else 0f,
                tarroNivel = posadas.juego.nivelTarro(e),
                mejoras = e.mejoras.toSet(),
                dePasoDos = deButaca(e.dePasoDos),
                // El ilustre del sillón se sienta el primero; su hoja explica que entra en cuanto haya cuarto.
                espera = e.espera.map { huesped(e, it.huesped, false) },
                sillon = e.sillon?.let { huesped(e, it, false) },
            ),
            etapa = e.etapa,
            obra = e.obra != null,
            fachada = fachadaPuesta(e),
            otraEsMei = !esMei,
            otraCuartos = otraCuartos,
        )
    }

    fun ojalesHechos(e: EstadoPosada) = e.cordones.ojal.coerceIn(0, 6)
}
