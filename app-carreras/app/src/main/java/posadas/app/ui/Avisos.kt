package posadas.app.ui

import posadas.app.datos.Partida
import posadas.juego.Contenido
import posadas.juego.Destino
import posadas.juego.Evento
import java.util.Locale

/** Frases del «último aviso» (voz tierna y neutra, sin culpa). */
object Avisos {
    private val es = Locale("es", "ES")
    fun monedas(c: Long) = (c / 100).toString()
    fun km(d: Double) = String.format(es, "%.1f", d)

    fun especie(e: String?): String = when (e) {
        "erizo" -> "un erizo"; "liebre" -> "una liebre"; "raton" -> "una ratoncita"; "rana" -> "una rana"
        "oveja" -> "una oveja"; "melchora" -> "Melchora"; "topo" -> "un topo"; "pato" -> "un pato"; "petirrojo" -> "un petirrojo"
        "zorro" -> "un zorro"; "tejon" -> "un tejón"; "nutria" -> "una nutria"; "buho" -> "un búho"; "cabra" -> "una cabra"
        "cerdita" -> "una cerdita"; "tortuga" -> "una tortuga"; "caracol" -> "un caracol"
        "ajolote" -> "un ajolote"; "tucan" -> "un tucán"; "abeja" -> "una abeja"; "burro" -> "un burro"
        "bartolo" -> "un búho"; "cayetano" -> "un caracol"; "nieves" -> "una nutria"; "abu" -> "una abubilla"; "candida" -> "una cigüeña"
        "felix" -> "un murciélago"; "ines" -> "una cierva"; "rosario" -> "una foca"; "blasco" -> "un gallo"; "rufina" -> "una castora"; "gaspar" -> "una jirafa"; "pilar" -> "una elefanta"; "anselmo" -> "un pavo real"; "mercedes" -> "una pingüina"; "jacinta" -> "una mariposa"; "leonor" -> "una ballena"; "facundo" -> "un pulpo"; "trinidad" -> "una leona"; "eusebio" -> "un koala"
        null -> "alguien"; else -> "un animalito"
    }

    private val ELLAS = setOf(
        "Lola", "Remedios", "Rosario", "Encarna", "Pilarín", "Celia", "Fuensanta", "Herminia", "Jacinta", "Maruja",
        "Olvido", "Ramona", "Trini", "Valentina", "Paquita", "Melchora", "Tula", "Tomasa", "Gala", "Nieves", "Cándida", "Inés", "Pilar",
    )

    /** Si el nombre es de mujer, para que concuerden «contenta» y «encantada». */
    fun femenina(nombre: String?): Boolean = nombre != null && (nombre in ELLAS || (nombre.endsWith("a") && nombre !in setOf("Ulises")))

    fun mueble(id: String): String = Contenido.MUEBLE[id]?.nombre?.lowercase(es) ?: id

    /** Elige el evento más importante del lote y lo cuenta en una frase. */
    /** Lote 32: lo que dice cada ilustre al mudarse al costurero. */
    internal val DESPEDIDA = mapOf(
        "melchora" to "Me llevo el último trocito de roscón para el camino.",
        "bartolo" to "He pedido la ventana que da a tu ventana.",
        "cayetano" to "Si me duermo a mitad de camino, movedme con maceta y todo.",
        "nieves" to "¿Me envuelves una galleta para la travesía?",
        "abu" to "Cuando oigas tres silbidos, ya habré llegado.",
        "candida" to "En cuanto sepa quién vive arriba te escribo.",
        "felix" to "Déjame la luz de la tarde, que me mudo al anochecer.",
        "ines" to "Voy a aprenderme el nombre de cada hierba del jardín.",
        "rosario" to "Con la bufanda bien apretada, hasta la puerta de al lado.",
        "blasco" to "¡Se hace saber que estreno balcón!",
        "rufina" to "Si chirría mi puerta, ya llevo la aceitera.",
        "gaspar" to "Voy a ver qué hay detrás de la última tomatera.",
        "pilar" to "Recordaré este cuarto cada vez que huela a anís.",
        "anselmo" to "Me iré de espaldas para que se luzca la cola.",
        "mercedes" to "Llave, faro, maleta, todo en su sitio.",
        "jacinta" to "Me he puesto las alas de los domingos para cruzar el jardín.",
        "leonor" to "Te cantaré el final desde mi nueva ventana.",
        "facundo" to "Añado esta llave a mi colección de cosas que abren algo.",
        "trinidad" to "Te dejo una hebra que llega hasta mi puerta.",
        "eusebio" to "Cuando termine de bostezar ya estaré en casa.",
    )

    fun texto(ev: List<Evento>, p: Partida): String? {
        ev.filterIsInstance<Evento.Rechazada>().firstOrNull()?.let { return it.motivo }
        ev.filterIsInstance<Evento.DePasoSeQueda>().firstOrNull()?.let { s -> return "${p.posada.huesped(s.huesped)?.nombre ?: "Tu huésped"} se queda a vivir en la habitación ${s.habitacion.drop(1)}." }
        ev.filterIsInstance<Evento.HabitacionAbierta>().firstOrNull()?.let {
            return if (it.porLaOtra) "Con la ayuda de ${posadas.app.datos.Otra.nombre(p.soyMei)} se ha abierto la habitación ${it.habitacion.drop(1)}." else "¡Se ha abierto otra habitación!"
        }
        ev.filterIsInstance<Evento.Llegada>().firstOrNull()?.let {
            val quien = "${it.huesped.nombre} (${especie(it.huesped.especie)})"
            return when (it.destino) {
                Destino.BANCO -> "Ha llegado $quien. Espera en el banco a que le elijas cuarto."
                Destino.DE_PASO -> "Ha llegado $quien, de paso: pasará la noche en la butaca."
                Destino.SIGUE -> "$quien ha pasado por aquí y te ha dejado una postal."
                Destino.ESPERA -> "$quien te espera en el banco largo."
                Destino.SILLON -> "Ha llegado $quien. No hay cuarto libre: espera en tu sillón y entrará en el primero que se abra."
            }
        }
        // Auditoría 23: lo guardado de los ojales llega con febrero.
        ev.filterIsInstance<Evento.PremiosEntregados>().firstOrNull()?.let {
            return "Ya es febrero: te llega lo que guardabas de los ojales. Míralo en el armario, la fachada y el cuaderno de obras."
        }
        // Auditoría 3.3 / lote 44: el ilustre compartido tiene su propia página (Momentos): aquí no se repite.
        // Lote 30 y 32: la mudanza al costurero, con la despedida de cada uno.
        ev.filterIsInstance<Evento.Mudanza>().firstOrNull()?.let { m ->
            val adios = DESPEDIDA[m.ilustre]?.let { " «$it»" } ?: ""
            return "${m.nombre} ha llevado su maleta al costurero y deja libre la habitación ${m.habitacion.drop(1)}.$adios"
        }
        // Lote 30: cumplió la pista de un ilustre que ya vive con la otra. Sin «tarde»: también es suyo.
        ev.filterIsInstance<Evento.InsigniaTambien>().firstOrNull()?.let { t ->
            val n = posadas.juego.Contenido.ILUSTRE[t.ilustre]?.nombre ?: "Un ilustre"
            return "Has cumplido la pista de $n. Te ha mandado saludos desde la posada de ${posadas.app.datos.Otra.nombre(p.soyMei)}: ya es de las dos."
        }
        ev.filterIsInstance<Evento.RegaloDeCorazones>().firstOrNull()?.let { r ->
            return "${p.posada.huesped(r.huesped)?.nombre ?: "Tu huésped"} te ha dejado ${Avisos.mueble(r.mueble)}. Está en tu almacén."
        }
        ev.filterIsInstance<Evento.EtapaNueva>().firstOrNull()?.let { return "¡Tu bota ha crecido! Ya es una posada ${posadas.app.ui.posada.Progreso.ETAPAS[(it.etapa - 1).coerceIn(0, 4)].lowercase()}." }
        ev.filterIsInstance<Evento.ObraEmpieza>().firstOrNull()?.let { return "Empiezan las obras. Mañana por la mañana se estrena." }
        ev.filterIsInstance<Evento.MejoraHecha>().firstOrNull()?.let { return "${posadas.app.ui.posada.Progreso.MEJORAS[it.mejora]?.nombre ?: "La mejora"}: ya está en el recibidor." }
        ev.filterIsInstance<Evento.DeLaEspera>().firstOrNull()?.let { w ->
            val n = p.posada.huesped(w.huesped)?.nombre ?: "Quien esperaba"
            return if (w.destino == Destino.BANCO) "$n ya tiene cuarto: estaba esperando en el banco largo." else "$n deja el banco largo y pasa a la butaca."
        }
        ev.filterIsInstance<Evento.DeseoCumplido>().firstOrNull()?.let { return "¡Deseo cumplido! Te da ${monedas(it.propinaC)} monedas de propina." }
        ev.filterIsInstance<Evento.Instalado>().firstOrNull()?.let { return "Ya tiene cuarto. Te deja ${monedas(it.propinaC)} monedas al instalarse." }
        ev.filterIsInstance<Evento.Corazones>().firstOrNull()?.let { return "Le tienes cada vez más cariño: ${"♥".repeat(it.corazones)}" }
        ev.filterIsInstance<Evento.DePasoSeVa>().firstOrNull()?.let { return "Tu visita de paso deja una postal y ${monedas(it.propinaC)} monedas." }
        ev.filterIsInstance<Evento.Recogido>().firstOrNull()?.let { return "Para ti · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), it.paraTiC / 100.0)} monedas. Para la hucha común · ${"%.2f".format(java.util.Locale.forLanguageTag("es-ES"), it.aHuchaC / 100.0)} monedas." }
        ev.filterIsInstance<Evento.OjalAlcanzado>().firstOrNull()?.let { return "Nuevo ojal en tu cordón. Mira qué se ha abierto." }
        ev.filterIsInstance<Evento.DeseoNuevo>().firstOrNull()?.let { d -> p.posada.huesped(d.huesped)?.let { return "${it.nombre} está pensando en algo…" } }
        ev.filterIsInstance<Evento.Colocado>().firstOrNull()?.let { return "Has puesto ${mueble(it.mueble)}." }
        ev.filterIsInstance<Evento.AlAlmacen>().firstOrNull()?.let { return "${mueble(it.mueble).replaceFirstChar { c -> c.uppercase() }}, al almacén." }
        ev.filterIsInstance<Evento.CarreraDescartada>().firstOrNull()?.let { return "Salida guardada sin avanzar el cordón. ${it.motivo}" }
        ev.filterIsInstance<Evento.CordonesAvanzan>().firstOrNull()?.let { return "Tus cordones avanzan: ${km(it.kmAhora)} km." }
        return null
    }

    /** «Cristina ha plantado la lavanda junto al banco.» */
    fun jardin(quien: String, pz: posadas.juego.PiezaJardin, j: posadas.juego.EstadoJardin): String {
        val d = posadas.juego.JardinReglas.DISENO[pz.id] ?: return "$quien ha puesto algo en el jardín."
        val verbo = if (pz.id in PLANTAS_JARDIN) "ha plantado" else "ha puesto"
        val junto = posadas.juego.JardinReglas.vecina(j, pz)?.let { v -> posadas.juego.JardinReglas.DISENO[v.id]?.articulo?.let { if (it.startsWith("el ")) " junto al ${it.drop(3)}" else " junto a $it" } } ?: " en el jardín"
        return "$quien $verbo ${d.articulo}$junto."
    }

    private val PLANTAS_JARDIN = setOf("limonero_grande", "seto", "lavanda_macizo", "margaritas", "girasoles", "tomateras", "calabazas", "setas_jardin", "arco_rosas")

    /** Lo que trae la sincronización con la otra: sus carreras y sus pegatinas. Sin prisa ni culpa. */
    /** Lote 32: lo que estrena cada etapa, con su artículo. */
    private val ESTRENO = listOf("", "unas jardineras en los alféizares", "un toldo de rayas", "una buhardilla con chimenea", "enredadera, veleta y banderines")

    /** Lote 32 (textos.md): su bota ha crecido. Invita a ir a verla; nunca compara. */
    fun estreno(ella: String, etapa: Int): String {
        val d = ESTRENO[(etapa - 1).coerceIn(1, 4)]
        return when (etapa % 3) {
            0 -> "$ella estrena $d. ¿Nos asomamos?"
            1 -> "Hay algo nuevo en casa de $ella. Asómate a ver $d."
            else -> "Desde el jardín ya se ve $d. ¿Le hacemos una visita a $ella?"
        }
    }

    fun social(s: posadas.app.datos.Nube.Sincro, p: Partida?): String? {
        if (p == null) return null
        val ella = posadas.app.datos.Otra.nombre(p.soyMei)
        s.pegatinasNuevas.lastOrNull()?.let { pg ->
            val cual = posadas.app.ui.posada.Pegatina.entries.firstOrNull { it.id == pg.tipo }?.nombre ?: "una pegatina"
            return "$ella te ha dejado $cual en la puerta."
        }
        s.jardinNuevas.lastOrNull()?.let { pz -> return jardin(ella, pz, p.jardin) }
        s.etapaOtra?.let { n -> return estreno(ella, n) }
        val nuevas = s.carrerasNuevasDeElla
        if (nuevas.isEmpty()) return null
        return when {
            nuevas.size > 1 -> "$ella ha salido a correr ${nuevas.size} veces. Tus cordones lo notan."
            p.datosOtra.veDistancia(true) -> "$ella ha salido a correr: ${km(nuevas[0].carrera.km)} km. Tus cordones lo notan."
            else -> "$ella ha salido a correr. Tus cordones lo notan."
        }
    }
}
