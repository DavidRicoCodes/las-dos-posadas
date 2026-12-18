package posadas.app.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import posadas.app.datos.CarreraGuardada
import posadas.app.datos.MisDatos
import posadas.app.datos.Partida
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.Silueta
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.ChipCara
import posadas.app.ui.comp.Corazones
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.FilaOpcion
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.IconoMueble
import posadas.app.ui.comp.IconoCategoria
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.Panel
import posadas.app.ui.posada.Mapeo
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.Hierba
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.Accion
import posadas.juego.Contenido
import posadas.juego.Dias
import posadas.juego.comprables
import posadas.juego.motivoRechazo
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ES = Locale("es", "ES")
internal fun fechaCorta(dia: Int) = Dias.fecha(dia).format(DateTimeFormatter.ofPattern("EEE d MMM", ES))

@Composable
internal fun Pagina(titulo: String, sub: String?, contenido: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(titulo, style = Tipo.titulo)
        if (sub != null) Text(sub, style = Tipo.texto.copy(color = TextoSuave))
        contenido()
        Spacer(Modifier.height(12.dp))
    }
}

/* ---------------- Tienda ---------------- */

@Composable
fun PantallaTienda(p: Partida, onAccion: (Accion) -> Unit) {
    val e = p.posada
    // Auditoría 7.1: tocar una fila no compra. Abre la pieza en grande, en un cuarto, con lo que cuesta.
    var mirando by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf<String?>(null) }
    val ilusion = remember(e) { ilusionPorMueble(e) }
    mirando?.let { id -> mueblePorId[id]?.let { m -> HojaCompra(e, m, ilusion[m.id].orEmpty(), { mirando = null }) { onAccion(Accion.Comprar(m.id)); mirando = null } } }
    Pagina("Tienda", "Toca una pieza para verla de cerca y probarla en un cuarto. Lo que compres va al almacén.") {
        // Justo después de comprar: dónde quedó y la opción de deshacer.
        e.ultimaCompra?.let { u ->
            Panel(Modifier.fillMaxWidth(), fondo = Bandeja, relleno = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoMueble(u.mueble, mueblePorId[u.mueble]?.gusto?.clave, 32.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${mueblePorId[u.mueble]?.nombre ?: "La pieza"} está en el almacén", style = Tipo.textoFuerte)
                        Etiqueta("Ponla tocando una habitación de la posada.")
                    }
                    BotonHoja("Deshacer", { onAccion(Accion.Devolver(u.mueble)) }, cara = Papel)
                }
            }
        }
        val lista = runCatching { comprables(e) }.getOrDefault(emptyList())
        // Auditoría 7.2: primero, lo que haría ilusión a alguien de casa.
        val deseadas = lista.filter { it.id in ilusion }
        if (deseadas.isNotEmpty()) {
            Etiqueta("LES HARÍA ILUSIÓN")
            deseadas.forEach { m -> FilaTienda(e, m, ilusion[m.id].orEmpty()) { mirando = m.id } }
        }
        lista.groupBy { it.pagina }.forEach { (pagina, muebles) ->
            Etiqueta(nombrePagina(pagina).uppercase(ES))
            muebles.forEach { m -> FilaTienda(e, m, ilusion[m.id].orEmpty()) { mirando = m.id } }
        }
        if (lista.isEmpty()) Etiqueta("El catálogo tendrá más páginas a medida que avance tu cordón.")
    }
}

private val mueblePorId: Map<String, posadas.juego.Mueble> by lazy { Contenido.MUEBLES.associateBy { it.id } }

/** Para cada pieza, a quién de casa le cumpliría el deseo (nombre y cuarto). */
private fun ilusionPorMueble(e: posadas.juego.EstadoPosada): Map<String, List<Pair<String, String>>> {
    val r = mutableMapOf<String, MutableList<Pair<String, String>>>()
    for (h in e.residentes) {
        val hab = e.habitacionDe(h.id) ?: continue
        runCatching { posadas.juego.opcionesDeseo(e, h.id) }.getOrDefault(emptyList())
            .forEach { o -> r.getOrPut(o.mueble.id) { mutableListOf() } += h.nombre to hab.id }
    }
    return r
}

@Composable
private fun FilaTienda(e: posadas.juego.EstadoPosada, m: posadas.juego.Mueble, para: List<Pair<String, String>>, onClick: () -> Unit) {
    val tienes = e.almacen[m.id] ?: 0
    FilaOpcion(
        m.nombre,
        listOfNotNull(
            para.firstOrNull()?.let { "para ${it.first}" },
            m.estilo?.clave, m.gusto?.let { Mapeo.NOMBRE_GUSTO[it.clave] }, if (tienes > 0) "tienes $tienes" else null,
        ).joinToString(" · "),
        onClick = onClick,
        icono = { IconoMueble(m.id, m.gusto?.clave, 32.dp) },
        derecha = { Row(verticalAlignment = Alignment.CenterVertically) { MonedaIcono(18.dp); Spacer(Modifier.width(4.dp)); Text("${m.precio}", style = Tipo.numero) } },
    )
}

/**
 * Auditoría 7.1: ver antes de pagar. La pieza en grande o probada en un cuarto (el de quien la desea, si
 * hay), el coste y lo que quedará; y solo entonces «Comprar». Se puede deshacer justo después.
 */
@Composable
private fun HojaCompra(e: posadas.juego.EstadoPosada, m: posadas.juego.Mueble, para: List<Pair<String, String>>, cerrar: () -> Unit, comprar: () -> Unit) {
    val config = remember { posadas.juego.GameConfig() }
    val hora = remember { posadas.app.ui.posada.horaAhora() }
    val cuartos = remember(e, m) {
        val preferidos = para.map { it.second }
        (preferidos + e.habitaciones.map { it.id }).distinct()
            .mapNotNull { id -> posadas.juego.cuartoSi(e, id, m.id, null, config)?.let { id to it } }
    }
    var cuarto by remember(m) { androidx.compose.runtime.mutableStateOf(cuartos.firstOrNull()?.first) }
    posadas.app.ui.comp.Hoja(cerrar) {
        posadas.app.ui.comp.TituloHoja(m.nombre, listOfNotNull(m.estilo?.clave?.replaceFirstChar { it.uppercase() }, m.gusto?.let { Mapeo.NOMBRE_GUSTO[it.clave] }).joinToString(" · ").ifEmpty { null })
        val prueba = cuartos.firstOrNull { it.first == cuarto }
        if (prueba != null) {
            val hab = e.habitacion(prueba.first)!!
            val hu = hab.huesped?.let { e.huesped(it) }?.let { Mapeo.huesped(e, it, true) }
            posadas.app.ui.posada.VistaCuarto(prueba.second.first, config, 1f, hora, hu, actual = hab, nuevo = m.id)
            if (cuartos.size > 1) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                cuartos.forEach { (id, _) -> BotonHoja("Cuarto ${id.drop(1)}", { cuarto = id }, cara = if (id == cuarto) posadas.app.ui.tema.Miel else Papel) }
            }
            prueba.second.second?.let { sale -> Etiqueta("Para probarla, ${mueblePorId[sale]?.nombre ?: "lo que hay"} iría al almacén. Comprar no cambia nada del cuarto.") }
        } else {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { IconoMueble(m.id, m.gusto?.clave, 140.dp) }
        }
        para.forEach { (nombre, hab) -> Text("A $nombre (cuarto ${hab.drop(1)}) le haría ilusión.", style = Tipo.texto) }
        val tienes = e.monedasC / 100
        val quedan = tienes - m.precio
        // Lote 46: la información acompaña la decisión; una sola acción principal y el motivo si no se puede.
        posadas.app.ui.comp.BloqueInfo(if (quedan >= 0) "Tienes $tienes. Te quedarían $quedan monedas." else "Tienes $tienes. Te faltan ${-quedan} monedas.")
        val motivo = motivoRechazo(e, Accion.Comprar(m.id))
        BotonHoja("Comprar por\u00A0${m.precio}\u00A0monedas", comprar, Modifier.fillMaxWidth(), habilitado = motivo == null, motivo = motivo)
        BotonHoja("Volver a la tienda", cerrar, Modifier.fillMaxWidth(), cara = Papel)
    }
}

private fun nombrePagina(id: String): String = when {
    id == "basicos" -> "Básicos"
    id.contains('_') -> id.substringBefore('_').replaceFirstChar { it.uppercase() } + " · página " + id.substringAfterLast('_')
    else -> id.replaceFirstChar { it.uppercase() }
}

fun plural(n: Int, uno: String, varios: String) = "$n " + if (n == 1) uno else varios

/* ---------------- Huéspedes ---------------- */

@Composable
fun PantallaHuespedes(p: Partida) {
    val e = p.posada
    var abierto by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Recuerdo?>(null) }
    abierto?.let { HojaRecuerdo(e, it) { abierto = null } }
    Pagina("Huéspedes", "${e.residentes.size} en sus cuartos · ${e.banco.size} esperando · " + plural(e.album.especies.size, "especie", "especies") + " en el álbum") {
        (e.residentes + e.banco).forEach { h ->
            val enCuarto = e.habitacionDe(h.id)
            val hu = Mapeo.huesped(e, h, enCuarto != null)
            Panel(Modifier.fillMaxWidth(), relleno = 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Chibi(hu.especie, hu.pelaje, hu.cara, hu.semilla, aspecto = hu.aspecto, alto = 52.dp, animar = false)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(h.nombre, style = Tipo.textoFuerte)
                        Etiqueta(enCuarto?.let { "Habitación ${it.id.drop(1)} · " + plural(h.deseosCumplidos, "deseo cumplido", "deseos cumplidos") } ?: "En el banco")
                        Corazones(hu.corazones, tam = 12.dp)
                    }
                    if (enCuarto != null) ChipCara(hu.cara, fem = Avisos.femenina(h.nombre))
                }
            }
        }
        // Los ilustres (GDD §3.7): quien ya vino, con sus cartas; quien no, en silueta con su pista.
        Spacer(Modifier.height(4.dp))
        Text("Ilustres", style = Tipo.titulo)
        Etiqueta("Toca el costurero del jardín para ver la residencia: quién vino a cada posada y vuestras insignias.")
        val deLaOtra = p.otra?.let { posadas.juego.ilustresConocidos(it) }.orEmpty()
        posadas.juego.Contenido.ILUSTRES.forEach { il ->
            val aqui = il.id in e.album.ilustres || e.huesped(il.id) != null
            val cartas = e.album.cartas.count { it.huesped == il.id }
            Panel(Modifier.fillMaxWidth(), relleno = 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (aqui || il.id in deLaOtra) Chibi(Mapeo.especie(il.especie), 0, posadas.app.ui.posada.Cara.Contento, il.id.hashCode(), alto = 52.dp, animar = false)
                    else Silueta(il.id, 52.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (aqui || il.id in deLaOtra) il.nombre else "¿Quién será?", style = Tipo.textoFuerte)
                        Etiqueta(when {
                            il.id in e.album.mudados || p.otra?.album?.mudados?.contains(il.id) == true -> "Vive en el costurero del jardín"
                            aqui && cartas == 0 -> "Está en tu posada. Te irá escribiendo su historia"
                            aqui -> "Te ha escrito $cartas de sus 5 cartas"
                            il.id in deLaOtra -> "Se aloja en la posada de ${posadas.app.datos.Otra.nombre(p.soyMei)}"
                            else -> il.pista
                        })
                    }
                }
            }
        }
        // Las postales y las cartas se abren: la postal en su marco, la carta en su papel (lotes 10 y 14).
        Spacer(Modifier.height(4.dp))
        Text("Recuerdos", style = Tipo.titulo)
        val recuerdos = (e.album.postales.map { Recuerdo.DePostal(it) } + e.album.cartas.map { Recuerdo.DeCarta(it) }).sortedByDescending { it.dia }
        if (recuerdos.isEmpty()) {
            Etiqueta(TEXTOS["vacio_album"] ?: "Aquí guardarás las cartas y las postales de tus visitas.")
        } else {
            Etiqueta("${plural(e.album.postales.size, "postal", "postales")} · ${plural(e.album.cartas.size, "carta", "cartas")}")
            recuerdos.take(8).forEach { r ->
                when (r) {
                    is Recuerdo.DePostal -> FilaOpcion(r.postal.nombre ?: Avisos.especie(r.postal.especie), "Postal del ${fechaCorta(r.dia)}", onClick = { abierto = r }, icono = { MiniRecuerdo(r) })
                    is Recuerdo.DeCarta -> FilaOpcion(r.carta.nombre, "Carta del ${fechaCorta(r.dia)}", onClick = { abierto = r }, icono = { MiniRecuerdo(r) })
                }
            }
        }
    }
}

/** Botones para probar el juego sin salir a correr. Desaparecen en la versión de regalo. */
class Depuracion(
    val simular: (Double) -> Unit,
    val otra: (Double) -> Unit,
    val pasarDia: () -> Unit,
    val reiniciar: () -> Unit,
    val monedas: () -> Unit = {},
    val sincronizar: () -> Unit = {},
    val etapa: () -> Unit = {},
)

@Composable
internal fun PanelPruebas(p: Partida, d: Depuracion) {
    Panel(Modifier.fillMaxWidth(), fondo = Bandeja, forma = Formas.panelB) {
        Text("Pruebas", style = Tipo.textoFuerte)
        Etiqueta("Día de juego ${posadas.app.datos.Repositorio.diaDeHoy(p)} · km de la otra ${Avisos.km(p.kmOtra)} · hucha ${p.huchaC / 100} · ${if (p.nube.conectada) "en la nube con la otra" else if (p.nube.uid != null) "en la nube, sin la otra" else "sin nube"}")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonHoja("Corro 2,5", { d.simular(2.5) }, Modifier.weight(1f))
            BotonHoja("Ella 3 km", { d.otra(3.0) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonHoja("Pasa un día", d.pasarDia, Modifier.weight(1f))
            BotonHoja("Empezar de 0", d.reiniciar, Modifier.weight(1f), cara = Papel)
        }
        Spacer(Modifier.height(8.dp))
        val ctx = androidx.compose.ui.platform.LocalContext.current
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonHoja("+500 monedas", d.monedas, Modifier.weight(1f))
            BotonHoja("Revisar en 20 s", { posadas.app.trabajo.CarrerasWorker.probar(ctx) }, Modifier.weight(1f), cara = Papel)
        }
        Spacer(Modifier.height(8.dp))
        BotonHoja("Bota +1 (etapa ${p.posada.etapa})", d.etapa, Modifier.fillMaxWidth(), cara = Papel)
        if (p.nube.uid != null) {
            Spacer(Modifier.height(8.dp))
            BotonHoja("Sincronizar ya", d.sincronizar, Modifier.fillMaxWidth(), cara = Papel)
        }
        Spacer(Modifier.height(8.dp))
        var muestrario by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
        BotonHoja(if (muestrario) "Cerrar muestrario" else "Muestrario de muebles", { muestrario = !muestrario }, Modifier.fillMaxWidth(), cara = Papel)
        if (muestrario) {
            Spacer(Modifier.height(8.dp))
            posadas.juego.Contenido.MUEBLES.chunked(6).forEach { fila ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    fila.forEach { m ->
                        androidx.compose.foundation.layout.Column(Modifier.width(52.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                            posadas.app.ui.arte.DibujoMueble(m.id, 48.dp)
                            Text(m.id.take(9), style = Tipo.etiqueta.copy(fontSize = 8.sp), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
