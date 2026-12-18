package posadas.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import posadas.app.ui.arte.icono
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import posadas.app.datos.Partida
import posadas.app.ui.arte.Chibi
import posadas.app.ui.comp.BarraCordon
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.Pastilla
import posadas.app.ui.posada.Cara
import posadas.app.ui.posada.Especie
import posadas.app.ui.posada.PantallaPosada
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.CristinaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiSombra
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.Contenido

enum class Pestana(val titulo: String, val arte: String) { Posada("Posada", "posada"), Tienda("Tienda", "tienda"), Huespedes("Huéspedes", "huespedes"), Carreras("Carreras", "carreras") }

@Composable
fun App(vm: PosadaViewModel = viewModel()) {
    val cargada by vm.cargada.collectAsStateWithLifecycle()
    val p by vm.partida.collectAsStateWithLifecycle()
    val carga by vm.carga.collectAsStateWithLifecycle()
    // Al volver a la app, pasan las noches que falten.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { if (cargada) vm.refrescar() }
    when {
        !cargada -> Box(Modifier.fillMaxSize())
        p == null && carga == posadas.app.datos.Repositorio.Carga.ILEGIBLE -> PartidaIlegible(vm::recargar)
        p == null -> Onboarding(vm::empezar, vm::entrar)
        else -> Principal(p!!, vm)
    }
}

/** Auditoría 3.4: la partida está, pero hoy no se puede abrir. No se borra nada ni se empieza otra. */
@Composable
private fun PartidaIlegible(reintentar: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(posadas.app.ui.tema.Papel).padding(32.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("No he podido abrir tu posada", style = posadas.app.ui.tema.Tipo.titulo, textAlign = TextAlign.Center)
        androidx.compose.foundation.layout.Spacer(Modifier.height(10.dp))
        Text(
            "Sigue guardada en este móvil y no se ha borrado nada. Cierra la app y vuelve a abrirla, o pulsa reintentar.",
            style = posadas.app.ui.tema.Tipo.texto, textAlign = TextAlign.Center,
        )
        androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))
        posadas.app.ui.comp.BotonGordito("Reintentar", reintentar, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Principal(p: Partida, vm: PosadaViewModel) {
    var pestana by rememberSaveable { mutableStateOf(Pestana.Posada) }
    var cola by remember { mutableStateOf(listOf<Momento>()) }
    var visitando by rememberSaveable { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(visitando) { visitando = false }
    LaunchedEffect(vm) { vm.eventos.collect { ev -> cola = cola + Momentos.todos(ev, vm.partida.value) } }
    Box(Modifier.fillMaxSize()) {
    if (visitando) posadas.app.ui.posada.PantallaVisita(p, { visitando = false }, vm::dejarPegatina)
    else Column(Modifier.fillMaxSize()) {
        BarraArriba(p)
        Box(Modifier.weight(1f)) {
            when (pestana) {
                Pestana.Posada -> {
                    // La bota de la otra se ve en el mundo: se pone al día al entrar en la pestaña.
                    LaunchedEffect(Unit) { vm.prepararVisita() }
                    PantallaPosada(p, vm::accion, { vm.simularCarrera(it) }, onVisitar = { vm.prepararVisita(); visitando = true }, onPegatina = vm::dejarPegatina, onPlantar = vm::plantar, onMoverJardin = vm::moverEnJardin, onConstruirCosturero = vm::construirCosturero)
                }
                Pestana.Tienda -> PantallaTienda(p, vm::accion)
                Pestana.Huespedes -> PantallaHuespedes(p)
                Pestana.Carreras -> PantallaCarreras(p, vm::cambiarMisDatos, Depuracion({ vm.simularCarrera(it) }, vm::simularOtra, { vm.pasarDias(1) }, vm::reiniciar, vm::regalarMonedas, vm::sincronizarYa, vm::subirEtapa), vm::refrescar, vm::entrar)
            }
        }
        BarraPestanas(pestana) { pestana = it }
    }
    cola.firstOrNull()?.let { m ->
        androidx.compose.runtime.key(m.id) {
            val fin = { cola = cola.drop(1) }
            when {
                m.ritual != null -> RitualCarrera(m.ritual, fin)
                m.llegada != null -> LlegadaPuerta(m.llegada, fin)
                m.regreso != null -> PaginaRegreso(m.regreso, fin) { pestana = it; fin() }
                m.compartida != null -> PaginaPistaCompartida(m.compartida, fin) { pestana = it; fin() }
                else -> Celebracion(m, fin)
            }
        }
    }
    }
}

@Composable
private fun BarraArriba(p: Partida) {
    val e = p.posada
    val km = runCatching { posadas.juego.kmCordones(e) }.getOrDefault(0.0)
    val falta = runCatching { posadas.juego.kmParaSiguienteHabitacion(e) }.getOrNull()
    val sig = runCatching { posadas.juego.siguienteOjal(e) }.getOrNull()
    val previo = Contenido.OJALES.getOrNull(e.cordones.ojal - 1)?.km ?: 0
    val progreso = sig?.let { ((km - previo) / (it.km - previo).coerceAtLeast(1)).toFloat() } ?: 1f
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Pastilla {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MonedaIcono(24.dp); Spacer(Modifier.width(8.dp)); ContadorMonedas(e.monedas)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                (if (!e.cordones.primeraSalida) "Tu primera carrera abre otra habitación" else null)
                    ?: falta?.let { "${Avisos.km(it)} km para otra habitación" } ?: sig?.let { "${Avisos.km(it.km - km)} km para el siguiente ojal" } ?: "Cordones completos",
                style = Tipo.etiqueta.copy(color = Linea), maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            BarraCordon(progreso, Modifier.fillMaxWidth().height(20.dp), color = if (p.soyMei) MeiSombra else CristinaSombra)
        }
    }
}

@Composable
private fun BarraPestanas(actual: Pestana, onCambio: (Pestana) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Papel).padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        Pestana.entries.forEach { t ->
            val sel = t == actual
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).padding(horizontal = 3.dp)
                    .then(if (sel) Modifier.background(Miel, Formas.botonB).border(2.dp, Linea, Formas.botonB) else Modifier)
                    .clickable(MutableInteractionSource(), indication = null, role = Role.Tab) { onCambio(t) }
                    .semantics { selected = sel },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 3.dp)) {
                    // Los iconos del lote 10: rellenos de miel la elegida, solo tinta las demás.
                    androidx.compose.foundation.Canvas(Modifier.size(26.dp)) {
                        icono("tab-${t.arte}-${if (sel) "on" else "off"}", size.minDimension, if (sel) 1f else .7f)
                    }
                    Text(t.titulo, style = Tipo.boton.copy(fontSize = Tipo.boton.fontSize * .8f, color = if (sel) Linea else TextoSuave), maxLines = 1)
                }
            }
        }
    }
}

/** El número rueda hasta el nuevo valor y el contador da un botecito. */
@Composable
private fun ContadorMonedas(monedas: Long) {
    val valor by animateIntAsState(monedas.toInt(), tween(650), label = "monedas")
    val bote = remember { Animatable(1f) }
    LaunchedEffect(monedas) {
        if (bote.value == 1f && valor != monedas.toInt()) {
            bote.snapTo(1.18f); bote.animateTo(1f, spring(dampingRatio = .4f, stiffness = 500f))
        }
    }
    Text(
        "$valor",
        Modifier.graphicsLayer { scaleX = bote.value; scaleY = bote.value },
        style = Tipo.contador.copy(fontSize = Tipo.contador.fontSize * .85f),
    )
}
