package posadas.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import posadas.app.datos.Nube
import posadas.app.ui.arte.Chibi
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.Formas
import posadas.app.ui.comp.Panel
import posadas.app.ui.posada.Cara
import posadas.app.ui.posada.Especie
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.CristinaSombra
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.MeiSombra
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.EspeciePosadera
import posadas.juego.Estilo
import posadas.juego.Posadera
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.key
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.sp
import posadas.app.ui.arte.COLORES_COMPLEMENTO
import posadas.app.ui.arte.NOMBRE_COMPLEMENTO
import posadas.app.ui.arte.TOCADOR
import posadas.app.ui.posada.AspectoUi
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.MielSombra
import posadas.juego.COMPLEMENTOS

/**
 * Texto de la carta de bienvenida (GDD §10, minuto 0). **Lo escribe David**: esto es un hueco
 * provisional para probar la pantalla, no el texto de la entrega.
 */
const val DEDICATORIA_PROVISIONAL = "(Aquí irá la carta de David.)\n\nEsta posada es tuya. Cada vez que salgas a correr, alguien llamará a la puerta."

private enum class Paso { Carta, Entrar, Quien, Posadera, Permisos }

/**
 * Los primeros minutos (GDD §10): la carta, entrar con Google, quién eres, tu posadera y los
 * permisos. Si al entrar ya había una posada en la nube (móvil nuevo), se recupera y se acaba aquí.
 * El tutorial lo lleva el aviso «Ver» de la posada.
 */
@Composable
fun Onboarding(empezar: (Boolean, Posadera) -> Unit, entrar: suspend (android.content.Context) -> Nube.Entrada) {
    var paso by rememberSaveable { mutableStateOf(Paso.Carta) }
    var soyMei by rememberSaveable { mutableStateOf(true) }
    var posadera by rememberSaveable(stateSaver = GuardaPosadera) { mutableStateOf<Posadera?>(null) }
    androidx.activity.compose.BackHandler(paso != Paso.Carta) { paso = Paso.entries[paso.ordinal - 1] }
    AnimatedContent(
        paso,
        transitionSpec = { (slideInHorizontally { it / 3 } + fadeIn(tween(260))) togetherWith (slideOutHorizontally { -it / 3 } + fadeOut(tween(180))) },
        label = "paso",
    ) { p ->
        when (p) {
            Paso.Carta -> Carta { paso = if (Nube.uid != null) Paso.Quien else Paso.Entrar }
            Paso.Entrar -> Entrar(entrar) { paso = Paso.Quien }
            Paso.Quien -> Quien { mei -> soyMei = mei; paso = Paso.Posadera }
            Paso.Posadera -> TuPosadera(soyMei) { posadera = it; paso = Paso.Permisos }
            Paso.Permisos -> PasoPermisos { posadera?.let { empezar(soyMei, it) } ?: run { paso = Paso.Posadera } }
        }
    }
}

@Composable
private fun Carta(seguir: () -> Unit) {
    // La carta se despliega sola: primero el sobre, luego el papel que se abre hacia abajo.
    val abre = remember { Animatable(0f) }
    val boton = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(350)
        abre.animateTo(1f, spring(dampingRatio = .7f, stiffness = 120f))
        boton.animateTo(1f, tween(400))
    }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Panel(
            Modifier.fillMaxWidth().graphicsLayer {
                scaleY = .08f + .92f * abre.value
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, 0f)
                rotationZ = -1.5f
            },
            forma = Formas.panelB,
            relleno = 24.dp,
        ) {
            Text(
                DEDICATORIA_PROVISIONAL,
                Modifier.graphicsLayer { alpha = ((abre.value - .5f) * 2f).coerceIn(0f, 1f) },
                style = Tipo.carta,
            )
        }
        Spacer(Modifier.height(28.dp))
        BotonGordito("Abrir la posada", seguir, Modifier.fillMaxWidth().graphicsLayer { alpha = boton.value }, habilitado = boton.value > .5f)
    }
}

@Composable
private fun Entrar(entrar: suspend (android.content.Context) -> Nube.Entrada, seguir: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val alcance = androidx.compose.runtime.rememberCoroutineScope()
    var ocupada by remember { mutableStateOf(false) }
    var problema by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Cordon(Modifier.fillMaxWidth().height(96.dp))
        Spacer(Modifier.height(18.dp))
        Text("Un cordón entre las dos", style = Tipo.titulo, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Entra con tu cuenta de Google para que las dos posadas se vean, os dejéis pegatinas en la puerta " +
                "y compartáis la hucha, el jardín y los datos de las salidas que elijáis en «Mis datos».",
            style = Tipo.texto.copy(color = TextoSuave), textAlign = TextAlign.Center,
        )
        problema?.let {
            Spacer(Modifier.height(12.dp))
            Etiqueta(it)
        }
        Spacer(Modifier.height(26.dp))
        BotonGordito(if (ocupada) "Un momento…" else "Entrar con Google", {
            if (!ocupada) {
                ocupada = true; problema = null
                alcance.launch {
                    val r = entrar(ctx)
                    ocupada = false
                    when (r) {
                        Nube.Entrada.Dentro -> seguir()
                        Nube.Entrada.Cancelada -> Unit
                        Nube.Entrada.NoEsDeLaPareja -> problema = "Esta cuenta no está vinculada a las posadas. Prueba con la que elegiste para el regalo."
                        is Nube.Entrada.Fallo -> problema = "No se ha podido iniciar sesión. Puedes seguir y volver a intentarlo en Carreras."
                        Nube.Entrada.SinComprobar -> problema = "Has entrado, pero no he podido mirar si ya tenías una posada guardada. Revisa la conexión y vuelve a pulsar «Entrar con Google»."
                    }
                }
            }
        }, Modifier.fillMaxWidth(), habilitado = !ocupada)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.heightIn(min = 48.dp).clickable(remember { MutableInteractionSource() }, null, role = Role.Button) { seguir() },
            contentAlignment = Alignment.Center,
        ) { Text("Ahora no", style = Tipo.boton.copy(color = TextoSuave)) }
    }
}

/** Las dos botas atadas por un cordón que se ondula despacio. */
@Composable
private fun Cordon(modifier: Modifier) {
    val ola = androidx.compose.animation.core.rememberInfiniteTransition(label = "cordon")
    val fase by ola.animateFloat(0f, 6.2832f, androidx.compose.animation.core.infiniteRepeatable(tween(5200, easing = androidx.compose.animation.core.LinearEasing)), label = "fase")
    Box(modifier) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val y = size.height * .66f
            val x0 = size.width * .16f; val x1 = size.width * .84f
            val ruta = androidx.compose.ui.graphics.Path().apply {
                moveTo(x0, y)
                val n = 40
                for (i in 1..n) {
                    val t = i / n.toFloat()
                    val x = x0 + (x1 - x0) * t
                    val combo = kotlin.math.sin(t * 3.1416f).toFloat()
                    lineTo(x, y + combo * size.height * .16f + kotlin.math.sin(t * 9f + fase) * 3.5f * combo)
                }
            }
            drawPath(ruta, Miel, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawPath(ruta, Linea, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(7f, 9f))))
        }
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Chibi(Especie.Gata, 0, Cara.Contento, 3, alto = 80.dp)
            Chibi(Especie.Ardilla, 0, Cara.Contento, 11, alto = 80.dp)
        }
    }
}

@Composable
private fun Quien(elegir: (Boolean) -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Chibi(Especie.Gata, 0, Cara.Encantado, 3, alto = 92.dp)
            Chibi(Especie.Ardilla, 0, Cara.Encantado, 11, alto = 92.dp)
        }
        Spacer(Modifier.height(18.dp))
        Text("Las dos posadas", style = Tipo.titulo.copy(fontSize = Tipo.titulo.fontSize * 1.4f), textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("Dos zapatillas, dos posadas y un cordón que las une.\n¿Quién abre esta?", style = Tipo.texto.copy(color = TextoSuave), textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        BotonGordito("Soy Mei", { elegir(true) }, Modifier.fillMaxWidth(), cara = Mei)
        Spacer(Modifier.height(14.dp))
        BotonGordito("Soy Cristina", { elegir(false) }, Modifier.fillMaxWidth(), cara = Cristina)
    }
}

/** Estilos que llegan en la v1 (GDD §329), con su color de papel y lo que traen. */
private val ESTILOS = listOf(
    Triple(Estilo.BOSQUE, Color(0xFFDCEBCB), "Setas, musgo y madera"),
    Triple(Estilo.HUERTA, Color(0xFFFFF0B8), "Macetas, mimbre y limones"),
    Triple(Estilo.DULCE, Color(0xFFFBDDE3), "Lazos, fresas y galletas"),
)

/**
 * «Tu posadera», el tocador del lote 27: el espejo arriba, que reacciona a lo que eliges, y tres tiras
 * (quién es, su pelaje y un detalle). Debajo, su nombre y su rincón favorito.
 */
@Composable
private fun TuPosadera(soyMei: Boolean, listo: (Posadera) -> Unit) {
    var especieI by rememberSaveable { mutableIntStateOf(if (soyMei) 0 else TOCADOR.indexOfFirst { it.juego == EspeciePosadera.ARDILLA }) }
    var pelaje by rememberSaveable { mutableIntStateOf(0) }
    var complementoI by rememberSaveable { mutableIntStateOf(-1) }
    var color by rememberSaveable { mutableIntStateOf(0) }
    var nombre by rememberSaveable { mutableStateOf(if (soyMei) "Mei" else "Cristina") }
    var estilo by rememberSaveable { mutableStateOf(Estilo.DULCE) }
    val lona = if (soyMei) Mei else Cristina
    val esp = TOCADOR[especieI]
    val complemento = COMPLEMENTOS.getOrNull(complementoI)?.let { "$it-${COLORES_COMPLEMENTO[color]}" }

    // El espejo reacciona: saluda al cambiar de especie y se alegra con el pelaje o el detalle. Quieta con movimiento reducido.
    val contexto = LocalContext.current
    val reducido = remember { android.provider.Settings.Global.getFloat(contexto.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
    var reaccion by remember { mutableIntStateOf(0) }
    var saluda by remember { mutableStateOf(false) }
    var alegre by remember { mutableStateOf(false) }
    LaunchedEffect(reaccion) { if (reaccion > 0) { delay(1400); saluda = false; alegre = false } }
    fun reaccionar(conSaludo: Boolean) { if (!reducido) { saluda = conSaludo; alegre = !conSaludo; reaccion++ } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Tu posadera", style = Tipo.titulo)

        // El espejo del tocador: marco de madera, cristal azul cielo y una repisa donde se apoya.
        Box(Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.TopCenter) {
            Box(
                Modifier.size(226.dp).background(Color(0xFFCFE4F3), CircleShape)
                    .border(9.dp, Miel, CircleShape).border(2.dp, Linea, CircleShape),
            )
            Box(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp).fillMaxWidth(.82f).height(16.dp)
                    .background(MielSombra, RoundedCornerShape(8.dp)).border(2.dp, Linea, RoundedCornerShape(8.dp)),
            )
            key(especieI) {
                Chibi(
                    esp.especie, pelaje, if (alegre) Cara.Encantado else Cara.Contento, 5,
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp), alto = 196.dp,
                    aspecto = AspectoUi(complemento = complemento), pose = if (saluda) "saluda" else null,
                )
            }
        }

        Tira(esp.nombre, TOCADOR.size, especieI, lona, { TOCADOR[it].nombre }, { especieI = it; reaccionar(true) }) { i, alto ->
            Chibi(TOCADOR[i].especie, 0, Cara.Contento, 30 + i, alto = alto, animar = false)
        }
        Tira(esp.pelajes[pelaje].nombre, esp.pelajes.size, pelaje, lona, { esp.pelajes[it].nombre }, { pelaje = it; reaccionar(false) }) { i, alto ->
            Chibi(esp.especie, i, Cara.Contento, 40 + i, alto = alto, animar = false)
        }
        // El detalle: «nada» y los ocho complementos, con sus tres colores al lado del nombre.
        Tira(
            COMPLEMENTOS.getOrNull(complementoI)?.let { NOMBRE_COMPLEMENTO[it] } ?: "Sin detalle",
            COMPLEMENTOS.size + 1, complementoI + 1, lona,
            { COMPLEMENTOS.getOrNull(it - 1)?.let { c -> NOMBRE_COMPLEMENTO[c] } ?: "Sin detalle" },
            { complementoI = it - 1; reaccionar(false) },
            extra = {
                if (complementoI >= 0) Row {
                    COLORES_TOCADOR.forEachIndexed { i, (c, nombreColor) ->
                        val sel = i == color
                        Box(
                            Modifier.size(44.dp)
                                .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.RadioButton) { color = i; reaccionar(false) }
                                .semantics { selected = sel; contentDescription = "Color $nombreColor" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(if (sel) 30.dp else 24.dp).background(c, CircleShape).border(if (sel) 3.dp else 1.5.dp, Linea, CircleShape))
                        }
                    }
                }
            },
        ) { i, alto ->
            val c = COMPLEMENTOS.getOrNull(i - 1)?.let { "$it-${COLORES_COMPLEMENTO[color]}" }
            Chibi(esp.especie, pelaje, Cara.Contento, 50 + i, alto = alto, animar = false, aspecto = AspectoUi(complemento = c))
        }

        // El nombre, escrito a mano sobre una línea.
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.Bottom) {
            Text("Me llamo", style = Tipo.boton, modifier = Modifier.padding(bottom = 10.dp))
            Spacer(Modifier.width(16.dp))
            BasicTextField(
                nombre, { nombre = it.take(16) },
                Modifier.weight(1f).heightIn(min = 52.dp)
                    .drawBehind { drawLine(Linea, Offset(0f, size.height - 2f), Offset(size.width, size.height - 2f), 2.dp.toPx(), StrokeCap.Round) }
                    .padding(horizontal = 4.dp, vertical = 8.dp)
                    .semantics { contentDescription = "Nombre de tu posadera" },
                textStyle = Tipo.carta.copy(fontSize = 26.sp, lineHeight = 32.sp),
                singleLine = true,
                cursorBrush = SolidColor(Linea),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            )
        }

        // El rincón favorito: abre su primera página del catálogo.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Mi rincón favorito", style = Tipo.boton)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ESTILOS.forEach { (e, papel, _) ->
                    val sel = e == estilo
                    Box(
                        Modifier.weight(1f).heightIn(min = 52.dp)
                            .background(if (sel) papel else Papel, Formas.botonB)
                            .border(if (sel) 3.dp else 2.dp, if (sel) Linea else TextoSuave.copy(alpha = .45f), Formas.botonB)
                            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.RadioButton) { estilo = e }
                            .semantics { selected = sel },
                        contentAlignment = Alignment.Center,
                    ) { Text(e.clave.replaceFirstChar { it.uppercase() }, style = Tipo.boton) }
                }
            }
            Etiqueta(ESTILOS.first { it.first == estilo }.third + " · así empieza tu catálogo")
        }

        BotonGordito(
            "Seguir",
            {
                listo(Posadera(esp.juego, pelaje = pelaje, nombre = nombre, estiloFavorito = estilo,
                    complemento = COMPLEMENTOS.getOrNull(complementoI), colorComplemento = color))
            },
            Modifier.fillMaxWidth(), cara = lona, habilitado = nombre.isNotBlank(),
        )
    }
}

private val COLORES_TOCADOR = listOf(Color(0xFFEE6F87) to "rosa", Color(0xFFB5E3CC) to "menta", Color(0xFFD4C6F0) to "lavanda")

/**
 * Una tira del tocador: el nombre de lo elegido encima y seis casillas a la vista (las demás, deslizando).
 * La elegida se pinta del color de su posada.
 */
@Composable
private fun Tira(
    titulo: String, n: Int, sel: Int, lona: Color, nombre: (Int) -> String, elegir: (Int) -> Unit,
    extra: @Composable () -> Unit = {},
    celda: @Composable (Int, androidx.compose.ui.unit.Dp) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(titulo, Modifier.weight(1f), style = Tipo.boton)
            extra()
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val hueco = 6.dp
            val ancho = (maxWidth - hueco * 5) / 6
            val estado = rememberLazyListState()
            LaunchedEffect(Unit) { if (sel >= 6) estado.scrollToItem(sel - 5) }
            LazyRow(state = estado, horizontalArrangement = Arrangement.spacedBy(hueco)) {
                items(n) { i ->
                    val es = i == sel
                    Box(
                        Modifier.size(ancho, ancho * 1.12f)
                            .background(if (es) lona else Bandeja, Formas.botonB)
                            .border(if (es) 3.dp else 2.dp, if (es) Linea else Linea.copy(alpha = .55f), Formas.botonB)
                            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.RadioButton) { elegir(i) }
                            .semantics { selected = es; contentDescription = nombre(i) },
                        contentAlignment = Alignment.BottomCenter,
                    ) { celda(i, ancho * .98f) }
                }
            }
        }
    }
}

private val GuardaPosadera = androidx.compose.runtime.saveable.Saver<Posadera?, String>(
    save = { it?.let { p -> kotlinx.serialization.json.Json.encodeToString(Posadera.serializer(), p) } ?: "" },
    restore = { if (it.isEmpty()) null else kotlinx.serialization.json.Json.decodeFromString(Posadera.serializer(), it) },
)
