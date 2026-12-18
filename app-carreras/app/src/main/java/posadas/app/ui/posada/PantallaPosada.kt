package posadas.app.ui.posada

import androidx.compose.foundation.layout.size
import posadas.app.ui.arte.pintar
import androidx.compose.ui.graphics.drawscope.scale

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.vector.toPath
import posadas.app.datos.Partida
import posadas.app.ui.Avisos
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.ChipCara
import posadas.app.ui.comp.Corazones
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.FilaOpcion
import posadas.app.ui.comp.Hoja
import posadas.app.ui.comp.IconoMueble
import posadas.app.ui.comp.IconoCategoria
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.Panel
import posadas.app.ui.comp.TituloHoja
import posadas.app.ui.arte.Chibi
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.Accion
import posadas.juego.Cambio
import posadas.juego.Contenido
import posadas.juego.EstadoPosada
import posadas.juego.OpcionDeseo
import posadas.juego.caraSi
import posadas.juego.comprables
import posadas.juego.hojitas
import posadas.juego.motivoRechazo
import posadas.juego.opcionesDePaso
import posadas.juego.enButaca
import posadas.juego.opcionesDeseo

private sealed interface HojaAbierta {
    data class Cuarto(val id: String) : HojaAbierta
    data class Banco(val id: String) : HojaAbierta
    data class DePaso(val id: String? = null) : HojaAbierta
    data object Tarro : HojaAbierta
    data object Fachada : HojaAbierta
    data object Correr : HojaAbierta
    data object Posadera : HojaAbierta
    data object Jardin : HojaAbierta
    data object Pegatinas : HojaAbierta
    data class Ajeno(val id: String) : HojaAbierta
}

@Composable
fun PantallaPosada(
    p: Partida,
    onAccion: (Accion) -> Unit,
    onSimular: (Double) -> Unit,
    onVisitar: () -> Unit = {},
    onPegatina: (String) -> Unit = {},
    onPlantar: (String, Int, Int) -> Unit = { _, _, _ -> },
    onMoverJardin: (Long, Int, Int) -> Unit = { _, _, _ -> },
    onConstruirCosturero: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var hoja by remember { mutableStateOf<HojaAbierta?>(null) }
    var enJardin by remember { mutableStateOf<EnJardin?>(null) }
    var residencia by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var decorando by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    // El mundo (REVISION-1 §4.1): se entra de lejos; Mei siempre a la izquierda y Cristina a la derecha.
    var vista by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(Vista.MUNDO) }
    val mia = if (p.soyMei) 0 else 2
    var foco by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(mia) }
    var cuartoZoom by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    val escena = remember(p) { Mapeo.escena(p) }
    val e = p.posada
    val ella = remember(p.otra, p.soyMei) { posadas.app.datos.Pasos.otraDe(p) }
    // La semana de las dos, de lunes a domingo, para la cometa del cielo (izquierda: Mei).
    val semana = remember(e.silencio.salidas, ella.silencio.salidas, p.diasExtra) {
        val hoy = posadas.app.datos.Repositorio.diaDeHoy(p)
        val lunes = hoy - (posadas.juego.Dias.fecha(hoy).dayOfWeek.value - 1)
        val (mei, cristina) = if (p.soyMei) e.silencio.salidas to ella.silencio.salidas else ella.silencio.salidas to e.silencio.salidas
        (0..6).map { i -> (if (lunes + i in mei) 1 else 0) or (if (lunes + i in cristina) 2 else 0) }
    }
    val escenaOtra = remember(ella, e.habitaciones.size) {
        Mapeo.escena(ella, !p.soyMei, e.habitaciones.size).let { it.copy(cuartos = it.cuartos.filter { c -> c.abierto }) }
    }
    // Dónde está cada cuarto mío en la pantalla: el primer plano crece desde ahí (C1).
    val marcos = remember { mutableMapOf<String, androidx.compose.ui.geometry.Rect>() }
    var origen by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    androidx.activity.compose.BackHandler(enabled = vista == Vista.POSADA && decorando == null) { vista = Vista.MUNDO }
    Box(modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val (texto, destino) = sugerencia(p)
        Box(Modifier.padding(horizontal = 12.dp)) { Aviso(texto, destino?.let { d -> { hoja = d } }) }
        // El mundo va de borde a borde: el cielo y la loma no se cortan.
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Paisaje(Modifier.matchParentSize(), conLoma = false)
            // De lejos la bota está cerrada (se ve la fachada); al acercarse, se abre y se ve el interior.
            val cerrada by androidx.compose.animation.core.animateFloatAsState(if (vista == Vista.MUNDO) 1f else 0f, androidx.compose.animation.core.tween(360), label = "fachada")
            @Composable
            fun bota(pantalla: Int) {
                val espejo = pantalla == 2
                if (pantalla == mia) Box(Modifier.fillMaxSize()) { EscenaPosada(
                    escena, Mapeo.ojalesHechos(e),
                    onCuarto = { id ->
                        if (e.habitacion(id) == null) hoja = HojaAbierta.Cuarto(id)
                        else { origen = marcos[id]; decorando = id }
                    },
                    onHuesped = { id -> e.habitacionDe(id)?.let { hoja = HojaAbierta.Cuarto(it.id) } },
                    onBanco = { hoja = HojaAbierta.Banco(it) },
                    onDePaso = { hoja = HojaAbierta.DePaso(it) },
                    onTarro = { hoja = HojaAbierta.Tarro },
                    onPosadera = { hoja = HojaAbierta.Posadera },
                    onOtra = {}, espejo = espejo, conOtra = false, modifier = Modifier.fillMaxSize(), marcos = marcos, cerrada = cerrada,
                )
                    PegatinasEnMiPuerta(p, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
                } else EscenaPosada(
                    escenaOtra, ella.cordones.ojal.coerceIn(0, 6),
                    onCuarto = { id -> ella.habitacion(id)?.huesped?.let { hoja = HojaAbierta.Ajeno(it) } },
                    onHuesped = { hoja = HojaAbierta.Ajeno(it) },
                    onBanco = { hoja = HojaAbierta.Ajeno(it) },
                    onDePaso = { hoja = HojaAbierta.Ajeno(it) },
                    onTarro = {}, onPosadera = {}, onOtra = {}, espejo = espejo, conOtra = false, modifier = Modifier.fillMaxSize(), cerrada = cerrada,
                )
            }
            Mundo(
                vista = vista, foco = foco,
                cuarto = cuartoZoom?.let { rectEnMundo(mia, it) },
                nombreIzquierda = "Mei", nombreDerecha = "Cristina",
                onFoco = { foco = it }, onVista = { vista = it },
                onLlegada = { v -> if (v == Vista.CUARTO) decorando = cuartoZoom },
                modifier = Modifier.fillMaxSize(),
                izquierda = { bota(0) },
                jardin = {
                    JardinDelLazo(p.jardin, remember(p) { estadosJardin(p) }, mudanzasCosturero(p),
                        onClick = { hoja = HojaAbierta.Jardin }, onCosturero = { residencia = true })
                },
                derecha = { bota(2) },
                semana = semana,
                tula = remember(p, ella) {
                    val hoy = posadas.juego.Dias.dia(java.time.LocalDate.now(posadas.juego.Dias.ZONA))
                    buildSet {
                        if (posadas.juego.tulaDuerme(p.posada, hoy)) add(mia)
                        if (posadas.juego.tulaDuerme(ella, hoy)) add(2 - mia)
                    }
                },
                viajeros = { i ->
                    // Lote 36: los que llegan andan por el camino (dos pasos cada 260 ms); quietos con movimiento reducido.
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    val quietos = remember { android.provider.Settings.Global.getFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
                    var paso by remember { mutableStateOf(0) }
                    if (!quietos) androidx.compose.runtime.LaunchedEffect(Unit) { while (true) { kotlinx.coroutines.delay(260); paso = 1 - paso } }
                    val r = if (i == mia) escena.recibidor else escenaOtra.recibidor
                    val quienes = (listOfNotNull(r.dePaso, r.dePasoDos) + r.banco + r.espera).distinctBy { it.id }.take(3)
                    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp), verticalAlignment = Alignment.Bottom) {
                        for ((n, h) in quienes.withIndex()) posadas.app.ui.arte.Chibi(h.especie, h.pelaje, h.cara, h.semilla, alto = 44.dp, aspecto = h.aspecto, pose = if (quietos) null else "anda-${(paso + n) % 2 + 1}")
                        // La maletita del lote 26: se lee que están de viaje, no que ya tienen cuarto.
                        if (quienes.isNotEmpty()) posadas.app.ui.arte.MUNDO["maleta"]?.let { m ->
                            androidx.compose.foundation.Canvas(Modifier.padding(start = 8.dp).size(width = 17.dp, height = 14.dp)) {
                                scale(size.width / m.w, size.height / m.h, pivot = androidx.compose.ui.geometry.Offset.Zero) { pintar(m.d, 1.65f) }
                            }
                        }
                    }
                },
            )
        }
        val enLaSuya = vista == Vista.POSADA && foco == 2 - mia
        if (enLaSuya) BotonGordito("Dejarle una pegatina", { hoja = HojaAbierta.Pegatinas }, Modifier.fillMaxWidth().padding(horizontal = 12.dp))
        else if (vista == Vista.POSADA && foco == 1) BotonGordito("Decorar el jardín", { hoja = HojaAbierta.Jardin }, Modifier.fillMaxWidth().padding(horizontal = 12.dp))
        else BotonGordito("Salir a correr", { hoja = HojaAbierta.Correr }, Modifier.fillMaxWidth().padding(horizontal = 12.dp))
        Spacer(Modifier.height(2.dp))
    }
    enJardin?.let { que ->
        PantallaJardin(
            p, que,
            onPlantar = { id, c, f -> onPlantar(id, c, f); enJardin = null },
            onMover = { n, c, f -> onMoverJardin(n, c, f); enJardin = null },
            onVolver = { enJardin = null },
        )
    }
    if (residencia) PantallaResidencia(p, onVolver = { residencia = false }, onConstruir = onConstruirCosturero)
    decorando?.let { id ->
        androidx.compose.runtime.key(id) {
            PantallaDecorar(e, id, onVolver = { decorando = null; origen = null }, hacer = onAccion, origen = origen, nombreOtra = posadas.app.datos.Otra.nombre(p.soyMei))
        }
    }
    }

    val cerrar = { hoja = null }
    val hacer = { a: Accion -> onAccion(a); hoja = null }
    when (val h = hoja) {
        is HojaAbierta.Cuarto -> HojaCuarto(e, h.id, cerrar, hacer) { decorando = h.id; hoja = null }
        is HojaAbierta.Banco -> HojaBanco(e, h.id, cerrar, hacer)
        is HojaAbierta.DePaso -> HojaDePaso(e, h.id, cerrar, hacer)
        HojaAbierta.Tarro -> HojaRecibidor(p, cerrar, hacer) { hoja = HojaAbierta.Fachada }
        // La fachada se queda abierta al comprar, para ver el cambio (como el armario).
        HojaAbierta.Fachada -> HojaFachada(p, cerrar, onAccion)
        HojaAbierta.Correr -> HojaCorrer(cerrar) { km -> onSimular(km); hoja = null }
        HojaAbierta.Posadera -> HojaArmario(e, escena.posadera, cerrar, onAccion)
        HojaAbierta.Jardin -> HojaJardin(p, cerrar, onElegir = { enJardin = EnJardin.Plantar(it); hoja = null }, onMover = { enJardin = EnJardin.Mover; hoja = null })
        HojaAbierta.Pegatinas -> HojaPegatinas(p, onPegatina, cerrar)
        is HojaAbierta.Ajeno -> FichaAjena(ella, h.id, cerrar)
        null -> {}
    }
}

/**
 * Lo más útil que se puede hacer ahora, con la hoja que lo resuelve. Las noticias ya las cuenta
 * la celebración; aquí va «qué hago». Nunca culpa: si no hay nada, invita sin prisa.
 */
private fun sugerencia(p: Partida): Pair<String, HojaAbierta?> {
    val e = p.posada
    e.banco.firstOrNull()?.let { h ->
        val mas = e.banco.size - 1
        return (if (mas > 0) "${h.nombre} y ${if (mas == 1) "1 más esperan" else "$mas más esperan"} cuarto en el banco." else "${h.nombre} espera cuarto en el banco.") to HojaAbierta.Banco(h.id)
    }
    // El día del alta, Cristina sabe que Melchora le escribirá (hallazgo 8 del lote 20).
    if (!p.soyMei && posadas.app.datos.Repositorio.diaDeHoy(p) == 0) {
        return "Melchora está en la posada de ${posadas.app.datos.Otra.nombre(p.soyMei)}. Mañana te escribe." to null
    }
    cuartoParaElDePaso(e)?.let { hab ->
        val dp = e.dePaso!!
        val quien = if (hab.deLaOtra != null) posadas.app.datos.Otra.nombre(p.soyMei) + " te ha abierto la habitación ${hab.id.drop(1)}" else "La habitación ${hab.id.drop(1)} está libre"
        return "$quien: ¿se queda ${dp.huesped.nombre}?" to HojaAbierta.DePaso()
    }
    e.dePaso?.takeIf { !it.atendido }?.let { dp ->
        return "${dp.huesped.nombre} está de paso y le apetece ${Mapeo.NOMBRE_GUSTO[dp.gusto.clave] ?: "algo"}." to HojaAbierta.DePaso()
    }
    val tope = runCatching { posadas.juego.topeTarroC(e) }.getOrDefault(0L)
    if (tope > 0 && e.tarro.acumuladoC >= tope * 9 / 10) return "Cuando se llena el tarro, el resto pasa a la hucha común." to HojaAbierta.Tarro
    // C5: la bota puede crecer (una sola vez por etapa, mientras no esté en obras).
    if (e.obra == null && posadas.juego.motivoRechazo(e, Accion.Ampliar) == null) {
        return "Tu posada puede crecer: tienes los km, las estrellas y las monedas para la obra." to HojaAbierta.Tarro
    }
    e.residentes.firstOrNull { it.deseo != null }?.let { h ->
        val d = Mapeo.deseo(h)
        val hab = e.habitacionDe(h.id)
        return "${h.nombre} sueña con ${d?.texto ?: "algo"}." to hab?.let { HojaAbierta.Cuarto(it.id) }
    }
    if (e.tarro.acumuladoC >= 100) return "Hay ${e.tarro.acumuladoC / 100} monedas en el tarro." to HojaAbierta.Tarro
    return (p.ultimoAviso ?: "Todo en calma en la posada.") to null
}

@Composable
private fun Aviso(texto: String, onClick: (() -> Unit)?) {
    val m = Modifier.fillMaxWidth()
    Panel(
        if (onClick != null) m.clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick) else m,
        relleno = 10.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(texto, Modifier.weight(1f), style = Tipo.texto, maxLines = 2)
            if (onClick != null) Text("Ver", Modifier.padding(start = 8.dp), style = Tipo.boton.copy(color = posadas.app.ui.tema.Cereza))
        }
    }
}

private fun nombreMueble(id: String) = Contenido.MUEBLE[id]?.nombre ?: id

@Composable
private fun PrecioOAlmacen(o: OpcionDeseo) {
    if (o.delAlmacen) Etiqueta("del almacén")
    else Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(16.dp); Spacer(Modifier.width(4.dp)); Text("${o.precio}", style = Tipo.numero) }
}

@Composable
private fun HojaCuarto(e: EstadoPosada, id: String, cerrar: () -> Unit, hacer: (Accion) -> Unit, decorar: () -> Unit) {
    val hab = e.habitacion(id)
    Hoja(cerrar) {
        if (hab == null) {
            val km = runCatching { posadas.juego.kmParaSiguienteHabitacion(e) }.getOrNull()
            if (!e.cordones.primeraSalida) { TituloHoja("Habitación cerrada", "Tu primera salida válida abre esta habitación."); return@Hoja }
            TituloHoja("Habitación cerrada", km?.let { "Quedan ${Avisos.km(it)} km de cordón. Suman tus kilómetros y un cuarto de los de tu amiga." } ?: "Se abrirá más adelante.")
            return@Hoja
        }
        val huesped = hab.huesped?.let { e.huesped(it) }
        if (huesped != null) {
            val hu = Mapeo.huesped(e, huesped, true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Chibi(hu.especie, hu.pelaje, hu.cara, hu.semilla, aspecto = hu.aspecto, alto = 64.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(huesped.nombre, style = Tipo.titulo)
                    Corazones(hu.corazones)
                    Spacer(Modifier.height(4.dp))
                    ChipCara(hu.cara, "Está ", fem = posadas.app.ui.Avisos.femenina(huesped.nombre))
                }
            }
            Mapeo.loQueTrae(huesped)?.let { Etiqueta("$it.") }
            runCatching { hojitas(e, huesped.id) }.getOrNull()?.let { hj ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Hojita("Lo que pidió", hj.loQuePidio, Modifier.weight(1f))
                    Hojita("Sus gustos", hj.loSuyo, Modifier.weight(1f))
                    Hojita("Comodidad", hj.comodidad, Modifier.weight(1f))
                    Hojita("Sorpresas", hj.sorpresas, Modifier.weight(1f))
                }
            }
            Mapeo.deseo(huesped)?.let { d ->
                Text(if (d.itemId != null) "Le haría ilusión:" else "Le apetece ${d.texto}:", style = Tipo.textoFuerte)
                val opciones = runCatching { opcionesDeseo(e, huesped.id) }.getOrDefault(emptyList())
                if (opciones.isEmpty()) Etiqueta("En las próximas páginas del catálogo habrá más opciones.")
                opciones.take(6).forEach { o ->
                    val motivo = motivoRechazo(e, Accion.CumplirDeseo(huesped.id, o.mueble.id))
                    FilaOpcion(
                        o.mueble.nombre, (if (o.deSuEstilo) "de su estilo · " else "") + (motivo ?: if (o.delAlmacen) "del almacén, a su cuarto" else "lo compras y va a su cuarto"),
                        onClick = { hacer(Accion.CumplirDeseo(huesped.id, o.mueble.id)) }, habilitada = motivo == null,
                        icono = { IconoMueble(o.mueble.id, o.mueble.gusto?.clave, 34.dp) },
                        derecha = { Column(horizontalAlignment = Alignment.End) { PrecioOAlmacen(o); ChipCara(Mapeo.cara(o.cara), fem = posadas.app.ui.Avisos.femenina(huesped.nombre)) } },
                    )
                }
            }
        } else {
            TituloHoja("Habitación libre", "Decórala: quien llegue la elegirá según lo que tenga.")
        }
        Spacer(Modifier.height(4.dp))
        val libres = runCatching { posadas.juego.huecosLibres(e, id) }.getOrDefault(0)
        Etiqueta(
            "${hab.muebles.size} de ${hab.muebles.size + libres} huecos ocupados" +
                (hab.papel?.let { " · papel: ${nombreMueble(it).lowercase()}" } ?: " · sin papel"),
        )
        BotonGordito("Decorar el cuarto", decorar, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Hojita(titulo: String, puntos: Int, modifier: Modifier) {
    Panel(modifier, fondo = Bandeja, relleno = 6.dp) {
        Text("$puntos", Modifier.fillMaxWidth(), style = Tipo.numero, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(titulo, Modifier.fillMaxWidth(), style = Tipo.etiqueta.copy(fontSize = Tipo.etiqueta.fontSize * .9f), maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun HojaBanco(e: EstadoPosada, id: String, cerrar: () -> Unit, hacer: (Accion) -> Unit) {
    val h = e.huesped(id) ?: return
    val hu = Mapeo.huesped(e, h, false)
    Hoja(cerrar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chibi(hu.especie, hu.pelaje, hu.cara, hu.semilla, aspecto = hu.aspecto, alto = 64.dp)
            Spacer(Modifier.width(12.dp))
            TituloHoja(h.nombre, "Espera en el banco. ¿Qué cuarto le das?")
        }
        Mapeo.loQueTrae(h)?.let { Text("$it.", style = Tipo.texto) }
        Etiqueta("Le gusta: ${Mapeo.NOMBRE_GUSTO[h.gusto.clave] ?: h.gusto.clave} · estilo ${h.estilo.clave}")
        val libres = e.habitaciones.filter { it.huesped == null }
        if (libres.isEmpty()) Etiqueta("No hay cuartos libres.")
        libres.forEach { hab ->
            val c = runCatching { caraSi(e, id, hab.id) }.getOrNull()
            FilaOpcion(
                "Habitación ${hab.id.drop(1)}", "${hab.muebles.size} muebles" + (hab.papel?.let { " · con papel" } ?: ""),
                onClick = { hacer(Accion.Instalar(id, hab.id)) },
                derecha = { c?.let { ChipCara(Mapeo.cara(it), "estaría ", fem = posadas.app.ui.Avisos.femenina(h.nombre)) } },
            )
        }
    }
}

/** Un cuarto libre que no espera nadie del banco, para que el de paso se quede (hallazgo 3 del lote 20). */
internal fun cuartoParaElDePaso(e: EstadoPosada): posadas.juego.Habitacion? {
    if (e.dePaso == null) return null
    val libres = e.habitaciones.filter { it.huesped == null }
    return if (libres.size > e.banco.size) libres.sortedByDescending { it.deLaOtra ?: -1 }.first() else null
}

@Composable
private fun HojaDePaso(e: EstadoPosada, id: String?, cerrar: () -> Unit, hacer: (Accion) -> Unit) {
    // Quien espera en el banco largo (C4): no tiene deseo; solo espera sitio.
    e.espera.firstOrNull { it.huesped.id == id }?.let { w ->
        val hu = Mapeo.huesped(e, w.huesped, false)
        Hoja(cerrar) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Chibi(hu.especie, hu.pelaje, hu.cara, hu.semilla, aspecto = hu.aspecto, alto = 64.dp)
                Spacer(Modifier.width(12.dp))
                TituloHoja(w.huesped.nombre, "Puede esperar dos noches en el banco largo. Si queda un cuarto o una butaca libre, pasará allí. Después seguirá su viaje.")
            }
            Mapeo.loQueTrae(w.huesped)?.let { Etiqueta("$it.") }
        }
        return
    }
    // El ilustre del sillón (C5): nunca es de paso; entra el primero en cuanto se abra un cuarto.
    e.sillon?.takeIf { it.id == id }?.let { g ->
        val hu = Mapeo.huesped(e, g, false)
        Hoja(cerrar) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Chibi(hu.especie, hu.pelaje, hu.cara, hu.semilla, aspecto = hu.aspecto, alto = 64.dp)
                Spacer(Modifier.width(12.dp))
                TituloHoja(g.nombre, "Espera en tu sillón. El próximo cuarto será para esta visita.")
            }
        }
        return
    }
    val dp = e.enButaca(id) ?: return
    val hu = Mapeo.huesped(e, dp.huesped, false)
    Hoja(cerrar) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chibi(hu.especie, hu.pelaje, hu.cara, hu.semilla, aspecto = hu.aspecto, alto = 64.dp)
            Spacer(Modifier.width(12.dp))
            TituloHoja(dp.huesped.nombre, if (dp.atendido) "Ya has atendido a esta visita. Mañana seguirá su viaje." else "Está de paso y pasa la noche en la butaca. Le apetece ${Mapeo.NOMBRE_GUSTO[dp.gusto.clave] ?: "algo"}.")
        }
        cuartoParaElDePaso(e)?.let { hab ->
            BotonHoja("Que se quede en la habitación ${hab.id.drop(1)}", { hacer(Accion.QuedarseDePaso(hab.id, dp.huesped.id)) }, Modifier.fillMaxWidth())
            Etiqueta(if (dp.atendido) "Te deja hoy su propina y se queda a vivir." else "Se queda a vivir: deja de estar de paso.")
        }
        if (!dp.atendido) {
            runCatching { opcionesDePaso(e, dp.huesped.id) }.getOrDefault(emptyList()).take(6).forEach { o ->
                val a = Accion.AtenderDePaso(o.mueble.id, comprar = !o.delAlmacen, huesped = dp.huesped.id)
                val motivo = motivoRechazo(e, a)
                FilaOpcion(
                    o.mueble.nombre, motivo ?: if (o.delAlmacen) "se lo prestas" else "lo compras y luego es tuyo",
                    onClick = { hacer(a) }, habilitada = motivo == null,
                    icono = { IconoMueble(o.mueble.id, o.mueble.gusto?.clave, 34.dp) }, derecha = { PrecioOAlmacen(o) },
                )
            }
            BotonHoja("No tengo nada", { hacer(Accion.AtenderDePaso(null, huesped = dp.huesped.id)) }, Modifier.fillMaxWidth(), cara = Bandeja)
        }
    }
}

@Composable
private fun HojaCorrer(cerrar: () -> Unit, simular: (Double) -> Unit) {
    Hoja(cerrar) {
        TituloHoja("Salir a correr", "Corre con Samsung Health como siempre. Al volver, tu carrera llegará sola y alguien llamará a la puerta.")
        Etiqueta("Cuenta desde 1 km o 10 minutos. Las dos primeras del día traen huésped.")
        if (posadas.app.datos.Pruebas.activas) {
            Spacer(Modifier.height(6.dp))
            Text("Pruebas (solo en esta versión)", style = Tipo.etiqueta.copy(color = TextoSuave))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonHoja("1,2 km", { simular(1.2) }, Modifier.weight(1f))
                BotonHoja("3,4 km", { simular(3.4) }, Modifier.weight(1f))
                BotonHoja("6,1 km", { simular(6.1) }, Modifier.weight(1f))
            }
        }
    }
}

/** El cielo de detrás: una loma de hierba donde apoya la zapatilla y dos nubes que pasan despacio. */
@Composable
internal fun Paisaje(modifier: Modifier, conLoma: Boolean = true) {
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "nubes")
    val x by t.animateFloat(0f, 1f, androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(90_000, easing = androidx.compose.animation.core.LinearEasing)), label = "x")
    val loma = remember { posadas.app.ui.arte.temblar("M -40 60 C 40 14 300 0 400 44 L 400 120 L -40 120 Z", 77, amp = 1.4f).toPath() }
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width; val h = size.height
        // Nubes: dos, a distinta altura y velocidad; dan la vuelta por el borde.
        listOf(Triple(.08f, 1f, .9f), Triple(.22f, .6f, .7f)).forEachIndexed { i, (yy, vel, k) ->
            val cw = 92.dp.toPx() * k
            val cx = ((x * vel + i * .55f) % 1f) * (w + cw * 2) - cw
            nube(Offset(cx, h * yy), cw)
        }
        if (!conLoma) return@Canvas
        // Loma: más ancha que la pantalla; la zapatilla apoya en su cima.
        val alto = 60.dp.toPx()
        val k = w / 360f
        val m = androidx.compose.ui.graphics.Matrix().apply { translate(0f, h - alto); scale(k, alto / 80f) }
        val p = androidx.compose.ui.graphics.Path().apply { addPath(loma); transform(m) }
        drawPath(p, posadas.app.ui.tema.Hierba)
        drawPath(p, posadas.app.ui.tema.Linea, style = androidx.compose.ui.graphics.drawscope.Stroke(2.5.dp.toPx()))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.nube(o: Offset, w: Float) {
    val p = androidx.compose.ui.graphics.Path().apply {
        moveTo(o.x + w * .12f, o.y + w * .36f)
        cubicTo(o.x - w * .02f, o.y + w * .36f, o.x, o.y + w * .14f, o.x + w * .18f, o.y + w * .16f)
        cubicTo(o.x + w * .22f, o.y - w * .02f, o.x + w * .46f, o.y - w * .04f, o.x + w * .52f, o.y + w * .1f)
        cubicTo(o.x + w * .62f, o.y, o.x + w * .86f, o.y + w * .04f, o.x + w * .84f, o.y + w * .2f)
        cubicTo(o.x + w * 1.0f, o.y + w * .22f, o.x + w * .98f, o.y + w * .38f, o.x + w * .86f, o.y + w * .36f)
        close()
    }
    drawPath(p, posadas.app.ui.tema.Papel.copy(alpha = .85f))
    drawPath(p, posadas.app.ui.tema.Linea.copy(alpha = .55f), style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
}
