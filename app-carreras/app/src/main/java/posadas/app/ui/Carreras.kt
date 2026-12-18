package posadas.app.ui

import kotlinx.coroutines.launch
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.graphics.graphicsLayer
import posadas.app.ui.arte.icono
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import posadas.app.datos.Analisis
import posadas.app.datos.CarreraGuardada
import posadas.app.datos.Detalle
import posadas.app.datos.Sincronizar
import posadas.app.datos.MisDatos
import posadas.app.datos.Otra
import posadas.app.datos.Partida
import posadas.app.datos.Repositorio
import posadas.app.ui.arte.Chibi
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.FilaOpcion
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.Hoja
import posadas.app.ui.comp.Panel
import posadas.app.ui.comp.TituloHoja
import posadas.app.ui.posada.Cara
import posadas.app.ui.posada.Mapeo
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Colorete
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.Dias
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/*
 * La pestaña Carreras (GDD §8 y pantallas 19 y 20): totales de semana, mes y año, «juntas este
 * año», las mías y las suyas (solo lo que ella comparte), el detalle y «Mis datos».
 */

private val ES_ES = Locale.forLanguageTag("es-ES")
private val FMT_CORTA = DateTimeFormatter.ofPattern("EEE d MMM", ES_ES)
private val FMT_LARGA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES_ES)
private val FMT_HORA = DateTimeFormatter.ofPattern("H:mm", ES_ES)
private val FMT_DIA = DateTimeFormatter.ofPattern("d 'de' MMMM", ES_ES)

private fun fecha(c: CarreraGuardada): LocalDate = Dias.fecha(Dias.dia(c.carrera.inicio))
private fun mayuscula(s: String) = s.replaceFirstChar { it.uppercase() }

fun duracion(seg: Int): String {
    val min = (seg + 30) / 60
    return if (min < 60) "$min min" else "${min / 60} h ${"%02d".format(min % 60)}"
}

fun ritmo(seg: Int, km: Double): String {
    if (km <= 0) return "—"
    val s = (seg / km).toInt()
    return "${s / 60}:${"%02d".format(s % 60)} /km"
}

@Composable
fun PantallaCarreras(p: Partida, onMisDatos: (MisDatos) -> Unit, depuracion: Depuracion, alDarPermiso: () -> Unit = {}, entrar: suspend (android.content.Context) -> posadas.app.datos.Nube.Entrada = { posadas.app.datos.Nube.Entrada.Cancelada }) {
    var deElla by rememberSaveable { mutableStateOf(false) }
    var abierta by remember { mutableStateOf<Pair<CarreraGuardada, Boolean>?>(null) }
    val ella = Otra.nombre(p.soyMei)
    val hoy = Dias.fecha(Repositorio.diaDeHoy(p))
    val ctx = LocalContext.current
    // Las carreras importadas antes de la ficha completa traen su detalle al abrir la pestaña.
    LaunchedEffect(p.carreras.count { it.detalle == null }) { runCatching { Sincronizar.completarDetalles(ctx) } }

    Pagina("Carreras", null) {
        if (posadas.app.datos.Pruebas.activas) PanelPruebas(p, depuracion)
        AvisoSalud(alDarPermiso)
        Conexion(p, ella, entrar)

        val validas = p.carreras.filter { it.descartada == null }
        Resumen(validas, hoy)
        val juntas = (validas + p.carrerasOtra.filter { it.descartada == null }).filter { fecha(it).year == hoy.year }.sumOf { it.carrera.km }
        // La suma de las dos solo si las dos comparten la distancia: si no, saldría a medias (lote 37).
        val lasDosComparten = p.misDatos.veDistancia(true) && p.datosOtra.veDistancia(true)
        if (juntas > 0 && lasDosComparten) Text("Este año, entre las dos: ${Avisos.km(juntas)} km", style = Tipo.textoFuerte)
        if (validas.isNotEmpty()) Panel(Modifier.fillMaxWidth()) {
            Text("Las últimas 12 semanas", style = Tipo.boton)
            Spacer(Modifier.heightIn(min = 8.dp))
            BarrasSemanas(Analisis.kmPorSemana(validas, hoy))
        }
        Records(validas)

        Selector(listOf("Mías", "De $ella"), if (deElla) 1 else 0) { deElla = it == 1 }
        val lista = if (deElla) p.carrerasOtra else p.carreras
        val datos = if (deElla) p.datosOtra else p.misDatos
        when {
            lista.isEmpty() && deElla -> Etiqueta("Aquí aparecerán las salidas de $ella cuando se sincronicen.")
            lista.isEmpty() -> Etiqueta("Todavía no hay carreras. La primera abre otra habitación.")
        }
        // Por semanas, la más reciente arriba (REVISION-1 §6.2).
        // Lote 32: el sello de la vuelta más larga, solo en las tuyas (no se comparte ni se compara).
        val records = remember(lista, deElla) { if (deElla) emptyMap() else records(lista) }
        lista.groupBy { Analisis.lunes(fecha(it)) }.toSortedMap(compareByDescending { it }).forEach { (lunes, cs) ->
            val km = cs.filter { it.descartada == null }.sumOf { it.carrera.km }
            val cuando = when (lunes) {
                Analisis.lunes(hoy) -> "Esta semana"
                Analisis.lunes(hoy).minusWeeks(1) -> "La semana pasada"
                else -> "Semana del ${lunes.format(FMT_DIA)}"
            }
            Text(
                cuando + if (datos.veDistancia(deElla) && km > 0) " · ${Avisos.km(km)} km" else "",
                Modifier.padding(top = 4.dp), style = Tipo.etiqueta,
            )
            cs.sortedByDescending { it.carrera.inicio }.forEach { c -> FichaCarrera(c, datos, deElla, records[c.carrera.id]) { abierta = c to deElla } }
        }

        Spacer(Modifier.heightIn(min = 6.dp))
        MisDatosTabla(p.misDatos, ella, onMisDatos)
    }

    abierta?.let { (c, suya) ->
        HojaCarrera(c, if (suya) p.datosOtra else p.misDatos, suya, ella, if (suya) null else posadas.app.ui.posada.Mapeo.posadera(p.posada, p.soyMei)) { abierta = null }
    }
}

/* ---------------- Totales ---------------- */

@Composable
private fun Resumen(carreras: List<CarreraGuardada>, hoy: LocalDate) {
    val lunes = hoy.with(DayOfWeek.MONDAY)
    val semana = carreras.filter { !fecha(it).isBefore(lunes) && !fecha(it).isAfter(hoy) }
    val mes = carreras.filter { fecha(it).year == hoy.year && fecha(it).monthValue == hoy.monthValue }
    val anio = carreras.filter { fecha(it).year == hoy.year }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Total(semana, "esta semana", Modifier.weight(1f))
        Total(mes, "este mes", Modifier.weight(1f))
        Total(anio, "este año", Modifier.weight(1f))
    }
}

@Composable
private fun Total(c: List<CarreraGuardada>, cuando: String, modifier: Modifier) {
    Panel(modifier, relleno = 10.dp) {
        Text("${Avisos.km(c.sumOf { it.carrera.km })} km", style = Tipo.numero.copy(fontSize = Tipo.contador.fontSize * .7f))
        Etiqueta(cuando)
        Text(
            plural(c.size, "salida", "salidas") + if (c.isNotEmpty()) " · " + duracion(c.sumOf { it.carrera.tiempoMovS }) else "",
            style = Tipo.etiqueta.copy(color = TextoSuave),
        )
    }
}

/** Tus mejores marcas: siempre contra una misma y en positivo (GDD 8.3). */
@Composable
private fun Records(carreras: List<CarreraGuardada>) {
    if (carreras.size < 2) return
    val r = Analisis.records(carreras)
    val ultima = carreras.maxBy { it.carrera.inicio }
    fun cuando(c: CarreraGuardada) = if (c === ultima) "hoy" else "el ${fecha(c).format(FMT_CORTA)}"
    val filas = listOfNotNull(
        r.larga?.let { "La más larga" to "${Avisos.km(it.carrera.km)} km · ${cuando(it)}" },
        r.km1?.let { "1 km más ágil" to "${ritmo(it.seg, 1.0).removeSuffix(" /km")} · ${cuando(it.carrera)}" },
        r.km5?.let { "5 km más ágiles" to "${duracionExacta(it.seg)} · ${cuando(it.carrera)}" },
        r.km10?.let { "10 km más ágiles" to "${duracionExacta(it.seg)} · ${cuando(it.carrera)}" },
        r.semana?.takeIf { it.second >= 2 }?.let { "Semana con más salidas" to "${it.second} · la del ${it.first.format(FMT_DIA)}" },
    )
    Panel(Modifier.fillMaxWidth()) {
        Text("Tus mejores marcas", style = Tipo.boton)
        Spacer(Modifier.heightIn(min = 4.dp))
        filas.forEach { (que, valor) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(que, Modifier.weight(1f), style = Tipo.texto)
                Text(valor, style = Tipo.numero, textAlign = TextAlign.End)
            }
        }
    }
}

/** «24:05» o «1:02:40», para tiempos de tramo. */
fun duracionExacta(seg: Int): String {
    val h = seg / 3600; val m = seg % 3600 / 60; val s = seg % 60
    return if (h > 0) "$h:${"%02d".format(m)}:${"%02d".format(s)}" else "$m:${"%02d".format(s)}"
}

/* ---------------- Lista ---------------- */

@Composable
private fun Selector(opciones: List<String>, elegida: Int, onElegir: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Bandeja, Formas.botonB).border(2.dp, Linea, Formas.botonB).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        opciones.forEachIndexed { i, o ->
            val sel = i == elegida
            Box(
                Modifier.weight(1f).heightIn(min = 44.dp)
                    .background(if (sel) Miel else Bandeja, Formas.botonB)
                    .then(if (sel) Modifier.border(2.dp, Linea, Formas.botonB) else Modifier)
                    .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Tab) { onElegir(i) }
                    .semantics { selected = sel },
                contentAlignment = Alignment.Center,
            ) { Text(o, style = Tipo.boton) }
        }
    }
}

private fun lineaDatos(c: CarreraGuardada, d: MisDatos, deElla: Boolean): List<String> {
    val car = c.carrera
    return listOfNotNull(
        if (d.veDistancia(deElla)) "${Avisos.km(car.km)} km" else null,
        if (d.veTiempo(deElla)) duracion(car.tiempoMovS) else null,
        if (d.veRitmo(deElla) && car.tiempoMovS > 0 && car.km > 0) ritmo(car.tiempoMovS, car.km) else null,
    )
}

private fun queTrajo(c: CarreraGuardada, deElla: Boolean): String = if (c.descartada != null) "En el historial sin sumar al cordón. ${c.descartada}" else when (c.destino) {
    "banco" -> if (deElla) "Le trajo a ${c.trajo}" else "Trajo a ${c.trajo}"
    "de_paso" -> "${c.trajo} vino de paso"
    "sigue" -> "${c.trajo} dejó una postal"
    else -> if (c.kmContados > 0) (if (deElla) "Sumó a sus cordones" else "Sumó a tus cordones") else "Salida guardada en el historial"
}

/**
 * Lote 32: las carreras que superan a todas las anteriores («de todas tus salidas») o a las anteriores del
 * mismo mes («del mes»). La primera, sin referencia, y los empates no cuentan. Si es las dos, solo la histórica.
 */
internal fun records(lista: List<CarreraGuardada>): Map<String, String> {
    val r = mutableMapOf<String, String>()
    var maxTotal = -1.0
    val maxMes = mutableMapOf<java.time.YearMonth, Double>()
    for (c in lista.filter { it.descartada == null && it.carrera.km > 0 }.sortedBy { it.carrera.inicio }) {
        val km = c.carrera.km
        val mes = java.time.YearMonth.from(fecha(c))
        val antesMes = maxMes[mes]
        when {
            maxTotal >= 0 && km > maxTotal -> r[c.carrera.id] = "de todas tus salidas"
            antesMes != null && km > antesMes -> r[c.carrera.id] = "del mes"
        }
        maxTotal = maxOf(maxTotal, km); maxMes[mes] = maxOf(antesMes ?: 0.0, km)
    }
    return r
}

@Composable
private fun FichaCarrera(c: CarreraGuardada, d: MisDatos, deElla: Boolean, record: String?, onAbrir: () -> Unit) {
    val partes = lineaDatos(c, d, deElla)
    FilaOpcion(
        mayuscula(fecha(c).format(FMT_CORTA)) + if (partes.isNotEmpty()) " · " + partes.joinToString(" · ") else "",
        queTrajo(c, deElla) + (if (c.carrera.fuente == "simulada") " (prueba)" else "") +
            (record?.let { ". Tu vuelta más larga $it." } ?: ""),
        onClick = onAbrir,
        icono = {
            Box {
                c.especie?.let { Chibi(Mapeo.especie(it), 0, Cara.Contento, it.hashCode(), alto = 34.dp, animar = false) }
                // El sello (120 × 120) a 32 dp, ladeado sobre la esquina, como pegado a mano.
                if (record != null) posadas.app.ui.arte.ICONOS["sello-record"]?.let {
                    androidx.compose.foundation.Canvas(Modifier.align(Alignment.BottomEnd).offset(10.dp, 6.dp).size(32.dp).graphicsLayer { rotationZ = -8f }) {
                        icono("sello-record", size.minDimension)
                    }
                }
            }
        },
    )
}

/* ---------------- Detalle (pantalla 20) ---------------- */

@Composable
private fun HojaCarrera(c: CarreraGuardada, d: MisDatos, deElla: Boolean, ella: String, posadera: posadas.app.ui.posada.PosaderaUi?, onCerrar: () -> Unit) {
    val car = c.carrera
    val hora = Instant.ofEpochMilli(car.inicio).atZone(Dias.ZONA).format(FMT_HORA)
    val det = c.detalle
    val fuente = when (car.fuente) {
        "health_connect" -> if (det?.origen == null) "de Health Connect" else null
        "simulada" -> "de prueba"
        else -> null
    }
    Hoja(onCerrar) {
        TituloHoja(
            mayuscula(fecha(c).format(FMT_LARGA)),
            listOfNotNull(if (deElla) "La carrera de $ella" else null, det?.titulo?.takeIf { it != "Carrera de prueba" }, "a las $hora", fuente).joinToString(" · "),
        )
        val cifras = listOfNotNull(
            if (d.veDistancia(deElla)) Avisos.km(car.km) to "km" else null,
            if (d.veTiempo(deElla)) duracion(car.tiempoMovS) to "en movimiento" else null,
            if (d.veRitmo(deElla) && car.tiempoMovS > 0 && car.km > 0) ritmo(car.tiempoMovS, car.km).removeSuffix(" /km") to "min/km" else null,
        )
        if (cifras.isEmpty()) {
            Text(
                if (deElla) "Esta ficha de $ella no muestra cifras." else "No tienes ningún dato a la vista: lo eliges abajo, en «Mis datos».",
                style = Tipo.texto.copy(color = TextoSuave),
            )
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cifras.forEach { (valor, que) ->
                    Panel(Modifier.weight(1f), relleno = 12.dp) {
                        Text(valor, style = Tipo.contador)
                        Etiqueta(que)
                    }
                }
            }
        }

        // Lote 32: con qué salió ese día. La figura es la de ahora con la ropa de entonces.
        if (posadera != null && c.ropa.isNotEmpty()) {
            val nombres = c.ropa.mapNotNull { id -> posadas.juego.Contenido.ROPA.firstOrNull { it.id == id }?.nombre?.lowercase() }
            Panel(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Chibi(posadera.especie, posadera.pelaje, Cara.Contento, 17, alto = 72.dp, ropa = c.ropa, aspecto = posadera.aspecto, animar = false)
                    Column(Modifier.weight(1f)) {
                        Text("Salió así", style = Tipo.boton)
                        if (nombres.isNotEmpty()) Etiqueta("Con " + (if (nombres.size == 1) nombres[0] else nombres.dropLast(1).joinToString(", ") + " y " + nombres.last()) + ".")
                    }
                }
            }
        }

        if (det != null) FichaCompleta(car.distanciaM, car.tiempoMovS, (car.fin - car.inicio) / 1000, det, d, deElla, ella)

        Panel(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                c.especie?.let { Chibi(Mapeo.especie(it), 0, Cara.Encantado, it.hashCode(), alto = 72.dp) }
                Column(Modifier.weight(1f)) {
                    Text(queTrajo(c, deElla), style = Tipo.boton)
                    val contados = c.kmContados
                    val suyos = if (deElla) "sus" else "tus"
                    val detalle = when {
                        contados <= 0 -> null
                        contados + 0.05 < car.km -> "De ${Avisos.km(car.km)} km, ${Avisos.km(contados)} sumaron al cordón."
                        else -> "${Avisos.km(contados)} km para el cordón."
                    }
                    if (detalle != null) Text(detalle, style = Tipo.etiqueta)
                }
            }
        }
        when {
            det?.origen != null -> Etiqueta("Datos de ${det.origen}")
            car.fuente == "health_connect" && det == null -> Etiqueta("Si faltan datos, revisa los permisos de la ficha completa y lo que comparte tu aplicación de ejercicio.")
        }
    }
}

/** Los bloques de la ficha (REVISION-1 §6.1): solo los que tienen datos y se pueden ver. */
@Composable
private fun FichaCompleta(metros: Int, movS: Int, totalS: Long, det: Detalle, d: MisDatos, deElla: Boolean, ella: String) {
    // El tiempo total solo se cuenta si hubo pausas que restar.
    if (d.veTiempo(deElla) && totalS - movS >= 60) {
        Etiqueta("${duracion(totalS.toInt())} en total, ${duracion(movS)} en movimiento")
    }
    if (d.veParciales(deElla)) {
        val parciales = Analisis.parciales(metros, det)
        if (parciales.isNotEmpty()) Bloque("Ritmo por km") { BarrasParciales(parciales) }
        if (det.velocidad.size >= 2) Bloque("Cómo fue", "Más arriba, más ágil") {
            val v = Analisis.reducir(det.velocidad)
            // Del más lento al más ágil de esta carrera, con aire: desde 0 sería una línea plana.
            val lo = v.minOf { it.v }; val hi = v.maxOf { it.v }
            GraficaCurva(v, Mei, "Velocidad a lo largo de la carrera", min = lo - (hi - lo) * .6f, max = hi + (hi - lo) * .15f)
        }
    }
    if (d.vePulso(deElla) && det.pulso.size >= 2) {
        val medio = Analisis.pulsoMedio(det.pulso); val max = Analisis.pulsoMaximo(det.pulso)
        Bloque("Pulso", "media $medio · máximo $max pulsaciones por minuto") {
            GraficaCurva(det.pulso, Colorete, "Pulso a lo largo de la carrera")
            Spacer(Modifier.heightIn(min = 10.dp))
            ZonasPulso(Analisis.zonas(det.pulso, maxOf(185, max ?: 0)))
        }
    } else if (deElla && det.pulso.isNotEmpty() && !d.vePulso(true)) {
        Etiqueta("El pulso no está visible en esta ficha.")
    }
    val extras = listOfNotNull(
        det.desnivelM?.takeIf { it >= 5 }?.let { "Hoy había cuesta" to "+${it.toInt()} m" },
        det.pasos?.let { "Pasos" to "%,d".format(java.util.Locale.forLanguageTag("es-ES"), it) },
        det.cadencia?.let { "Pasos por minuto" to "$it" },
        det.potenciaW?.let { "Potencia media" to "$it W" },
    )
    if (extras.isNotEmpty() && d.veTiempo(deElla)) Bloque("Otros datos de la salida") {
        extras.forEach { (que, valor) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(que, Modifier.weight(1f), style = Tipo.texto)
                Text(valor, style = Tipo.numero)
            }
        }
    }
    if (d.veRuta(deElla) && det.ruta.size >= 2) Bloque("Por dónde") { TrazoRuta(det.ruta) }
}

@Composable
private fun Bloque(titulo: String, sub: String? = null, contenido: @Composable () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Text(titulo, style = Tipo.boton)
        if (sub != null) Etiqueta(sub)
        Spacer(Modifier.heightIn(min = 8.dp))
        contenido()
    }
}

/* ---------------- Mis datos (GDD 8.2) ---------------- */

@Composable
private fun MisDatosTabla(m: MisDatos, ella: String, onCambio: (MisDatos) -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Text("Mis datos", style = Tipo.boton)
        Text("Elige qué ves en cada ficha y qué compartes con $ella. Las dos veis la hora de inicio y quién llegó. Los totales de tu posada se comparten siempre.", style = Tipo.etiqueta)
        Spacer(Modifier.heightIn(min = 6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            Etiqueta("Lo veo yo", Modifier.width(84.dp), centrado = true)
            Etiqueta("Lo ve $ella", Modifier.width(84.dp), centrado = true)
        }
        FilaDato("Distancia", m.distancia, m.compartirDistancia,
            { onCambio(m.copy(distancia = it)) }, { onCambio(m.copy(compartirDistancia = it)) })
        FilaDato("Tiempo en movimiento", m.tiempo, m.compartirTiempo,
            { onCambio(m.copy(tiempo = it)) }, { onCambio(m.copy(compartirTiempo = it)) })
        FilaDato("Ritmo", m.ritmo, m.compartirRitmo,
            { onCambio(m.copy(ritmo = it)) }, { onCambio(m.copy(compartirRitmo = it)) })
        FilaDato("Parciales y velocidad", m.parciales, m.compartirParciales,
            { onCambio(m.copy(parciales = it)) }, { onCambio(m.copy(compartirParciales = it)) })
        FilaDato("Pulso", m.pulso, m.compartirPulso,
            { onCambio(m.copy(pulso = it)) }, { onCambio(m.copy(compartirPulso = it)) })
        Etiqueta("Las calorías y la ruta no se leen nunca.")
    }
}

@Composable
private fun FilaDato(nombre: String, yo: Boolean, ella: Boolean, onYo: (Boolean) -> Unit, onElla: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(nombre, Modifier.weight(1f), style = Tipo.texto)
        Box(Modifier.width(84.dp), contentAlignment = Alignment.Center) { Interruptor(yo, "$nombre, lo veo yo", onYo) }
        // «Lo ve la otra» solo se puede encender si «lo veo yo» lo está.
        Box(Modifier.width(84.dp).alpha(if (yo) 1f else .35f), contentAlignment = Alignment.Center) {
            Interruptor(yo && ella, "$nombre, lo ve la otra", if (yo) onElla else null)
        }
    }
}

@Composable
private fun Interruptor(activo: Boolean, descripcion: String, onCambio: ((Boolean) -> Unit)?) {
    val x by animateDpAsState(if (activo) 18.dp else 0.dp, label = "bolita")
    Box(
        Modifier.size(56.dp, 48.dp)
            .then(
                if (onCambio != null) Modifier.clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Switch) { onCambio(!activo) }
                else Modifier,
            )
            .semantics { stateDescription = (if (activo) "encendido" else "apagado") + " · " + descripcion },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(40.dp, 22.dp).background(if (activo) Hierba else Bandeja, CircleShape).border(2.dp, Linea, CircleShape).padding(3.dp)) {
            Box(Modifier.offset(x = x).size(16.dp).background(Papel, CircleShape).border(1.5.dp, Linea, CircleShape))
        }
    }
}

@Composable
private fun Etiqueta(texto: String, modifier: Modifier, centrado: Boolean) {
    Text(texto, modifier, style = Tipo.etiqueta, textAlign = if (centrado) TextAlign.Center else null)
}

/**
 * El estado del cordón con la otra. Sin sesión: la invitación a entrar. Esperándola: una línea.
 * Conectadas: nada (lo normal no se anuncia).
 */
@Composable
private fun Conexion(p: Partida, ella: String, entrar: suspend (android.content.Context) -> posadas.app.datos.Nube.Entrada) {
    val ctx = LocalContext.current
    val alcance = androidx.compose.runtime.rememberCoroutineScope()
    var ocupada by remember { mutableStateOf(false) }
    var problema by remember { mutableStateOf<String?>(null) }
    when {
        p.nube.conectada -> Unit
        p.nube.uid != null -> Etiqueta("Tu cuenta está vinculada. Verás la otra posada cuando se sincronicen las dos.")
        else -> Panel(Modifier.fillMaxWidth()) {
            Text("Conectar con la posada de $ella", style = Tipo.boton)
            Spacer(Modifier.heightIn(min = 4.dp))
            Etiqueta("Estás viendo una posada de muestra. Entra con Google para ver la de $ella y compartir la hucha.")
            problema?.let { Spacer(Modifier.heightIn(min = 6.dp)); Etiqueta(it) }
            Spacer(Modifier.heightIn(min = 10.dp))
            posadas.app.ui.comp.BotonGordito(if (ocupada) "Un momento…" else "Entrar con Google", {
                if (!ocupada) {
                    ocupada = true; problema = null
                    alcance.launch {
                        val r = entrar(ctx)
                        ocupada = false
                        problema = when (r) {
                            posadas.app.datos.Nube.Entrada.NoEsDeLaPareja -> "Esta cuenta no está vinculada. Prueba con la cuenta del regalo."
                            is posadas.app.datos.Nube.Entrada.Fallo -> "No se ha podido iniciar sesión. Puedes volver a intentarlo."
                            posadas.app.datos.Nube.Entrada.SinComprobar -> "Has entrado, pero no he podido mirar la nube. Vuelve a intentarlo con conexión."
                            else -> null
                        }
                    }
                }
            }, Modifier.fillMaxWidth(), habilitado = !ocupada)
        }
    }
}

