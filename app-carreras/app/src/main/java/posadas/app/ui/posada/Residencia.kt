package posadas.app.ui.posada

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import posadas.app.datos.Otra
import posadas.app.datos.Partida
import posadas.app.datos.Pasos
import posadas.app.ui.TEXTOS
import posadas.app.ui.arte.Chibi
import posadas.app.ui.arte.MUNDO
import posadas.app.ui.arte.Silueta
import posadas.app.ui.arte.pintar
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.Hoja
import posadas.app.ui.comp.MonedaIcono
import posadas.app.ui.comp.TituloHoja
import posadas.app.ui.tema.Bandeja
import posadas.app.ui.tema.CieloBajo
import posadas.app.ui.tema.Colorete
import posadas.app.ui.tema.Corazon
import posadas.app.ui.tema.Cristina
import posadas.app.ui.tema.Linea
import posadas.app.ui.tema.Mei
import posadas.app.ui.tema.Miel
import posadas.app.ui.tema.MielSombra
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.Texto
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo
import posadas.juego.Carta
import posadas.juego.Contenido
import posadas.juego.Ilustre
import posadas.juego.JardinReglas
import posadas.juego.insignias

/*
 * Lote 30: el costurero de los ilustres, de las dos. Es el álbum de logros común: 20 huecos en una
 * estantería de mimbre, con el ilustre (si alguna lo trajo) o su silueta y su pista, y debajo las dos
 * insignias, la de Mei (círculo con hoja) y la de Cristina (rombo con estrella). Al tocar un ilustre,
 * sus cinco cartas; las que haya abierto cualquiera de las dos se pueden leer.
 */

/** Cuántos se han mudado ya al costurero, entre las dos posadas: una ventana encendida por cada uno. */
fun mudanzasCosturero(p: Partida): Int = (p.posada.album.mudados + Pasos.otraDe(p).album.mudados).toSet().size

/** La pista en pocas palabras, para el hueco (la entera sale al tocarlo). Maqueta del lote 30. */
private val PISTA_CORTA = mapOf(
    "melchora" to "La trajeron los Reyes",
    "bartolo" to "Amanecer y luz de noche",
    "cayetano" to "Paseo largo y planta de bosque",
    "nieves" to "5 km en la semana y barreño",
    "abu" to "Día de lazo y limonero",
    "candida" to "Invitación del ojal de 200 km",
    "felix" to "Sal una tarde",
    "ines" to "Una planta de bosque",
    "rosario" to "Un sábado de invierno",
    "blasco" to "Tres pegatinas en su puerta",
    "rufina" to "Cuatro días de lazo",
    "gaspar" to "Cuatro cuartos abiertos",
    "pilar" to "Guarda seis cartas",
    "anselmo" to "Seis semanas de las dos",
    "mercedes" to "9 km juntas en la semana",
    "jacinta" to "En primavera, adorna el alféizar",
    "leonor" to "100 km entre las dos",
    "facundo" to "En verano, 4 recuerdos",
    "trinidad" to "En otoño, 10 semanas de las dos",
    "eusebio" to "Diez días de lazo",
)

private val TODOS: List<Ilustre> get() = listOf(Contenido.MELCHORA) + Contenido.ILUSTRES.filter { it.id != "melchora" }

/** Dónde está ahora: en una posada, o ya en el costurero. */
private fun donde(p: Partida, id: String): String? {
    val ella = Pasos.otraDe(p)
    val otra = Otra.nombre(p.soyMei)
    return when {
        id in p.posada.album.mudados || id in ella.album.mudados -> "Vive en el costurero"
        p.posada.huesped(id) != null || p.posada.sillon?.ilustre == id -> "Está en tu posada"
        ella.huesped(id) != null || ella.sillon?.ilustre == id -> "Está en la posada de $otra"
        else -> null
    }
}

@Composable
fun PantallaResidencia(p: Partida, onVolver: () -> Unit, onConstruir: () -> Unit) {
    androidx.activity.compose.BackHandler { onVolver() }
    val ella = remember(p) { Pasos.otraDe(p) }
    val mias = remember(p) { insignias(p.posada) }
    val suyas = remember(p) { insignias(ella) }
    val (deMei, deCristina) = if (p.soyMei) mias to suyas else suyas to mias
    val conocidos = TODOS.count { it.id in deMei || it.id in deCristina }
    val mudanzas = mudanzasCosturero(p)
    val planta = JardinReglas.plantaCosturero(p.jardin, mudanzas)
    var abierto by remember { mutableStateOf<Ilustre?>(null) }

    Box(Modifier.fillMaxSize().background(Papel).clickable(remember { MutableInteractionSource() }, indication = null) {}) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding(),
        ) {
            // Cabecera: volver, título y cuántos hay de 20.
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onVolver)
                        .semantics { contentDescription = "Volver" },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(22.dp)) {
                        val st = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                        val w = size.width
                        drawLine(Linea, Offset(w * .68f, w * .1f), Offset(w * .28f, w * .5f), st.width, StrokeCap.Round)
                        drawLine(Linea, Offset(w * .28f, w * .5f), Offset(w * .68f, w * .9f), st.width, StrokeCap.Round)
                    }
                }
                Text("La residencia", style = Tipo.titulo.copy(fontSize = 28.sp, lineHeight = 32.sp), modifier = Modifier.weight(1f).semantics { heading() })
                Text("$conocidos de 20", style = Tipo.textoFuerte)
            }
            Row(Modifier.fillMaxWidth().padding(start = 8.dp, top = 4.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Insignia(true, true, 20.dp); Spacer(Modifier.width(6.dp)); Text("Mei", style = Tipo.textoFuerte)
                Spacer(Modifier.width(16.dp))
                Insignia(false, true, 20.dp); Spacer(Modifier.width(6.dp)); Text("Cristina", style = Tipo.textoFuerte)
                Spacer(Modifier.weight(1f))
                Etiqueta("Toca para leer las cartas")
            }

            // La estantería: tejado de tela con su lazo y cinco baldas de cuatro huecos.
            Canvas(Modifier.fillMaxWidth().height(40.dp)) {
                // La tapa de tela del costurero (maqueta del lote 30), con su lazo en el centro.
                val w = size.width; val h = size.height; val g = 2.5.dp.toPx()
                val tapa = androidx.compose.ui.graphics.Path().apply {
                    moveTo(g, h); lineTo(w * .07f, h * .3f); quadraticTo(w / 2, h * .05f, w * .93f, h * .3f); lineTo(w - g, h); close()
                }
                drawPath(tapa, Mei); drawPath(tapa, Linea, style = Stroke(g))
                val c = Offset(w / 2, h * .32f); val r = 7.dp.toPx()
                for (lado in listOf(-1f, 1f)) {
                    val o = Offset(c.x + lado * r * 1.1f, c.y)
                    drawOval(Colorete, o - Offset(r, r * .7f), androidx.compose.ui.geometry.Size(r * 2, r * 1.4f))
                    drawOval(Linea, o - Offset(r, r * .7f), androidx.compose.ui.geometry.Size(r * 2, r * 1.4f), style = Stroke(2.dp.toPx()))
                }
                drawCircle(Colorete, r * .5f, c); drawCircle(Linea, r * .5f, c, style = Stroke(2.dp.toPx()))
            }
            Column(
                Modifier.fillMaxWidth().background(Miel).border(2.5.dp, Linea).padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TODOS.chunked(4).forEach { fila ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        fila.forEach { il ->
                            Hueco(il, il.id in deMei, il.id in deCristina, Modifier.weight(1f)) { abierto = il }
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(5.dp).background(MielSombra, RoundedCornerShape(3.dp)))
                }
            }

            // El pie: el solar con su cartel, o la planta y cuántos viven ya allí.
            Spacer(Modifier.height(16.dp))
            if (planta == 0) {
                val hucha = p.huchaC / 100
                val precio = JardinReglas.PRECIO_COSTURERO
                Column(Modifier.fillMaxWidth().background(Bandeja, RoundedCornerShape(18.dp)).border(2.5.dp, Linea, RoundedCornerShape(18.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Todavía es un solar", style = Tipo.textoFuerte)
                    Text(
                        "Cuando compréis el costurero, los ilustres que lleven unos días con 5 corazones se mudarán aquí y dejarán su cuarto libre. " +
                            "Se paga con la hucha de las dos.",
                        style = Tipo.texto,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MonedaIcono(20.dp); Spacer(Modifier.width(6.dp))
                        Text("$hucha de $precio en la hucha", style = Tipo.textoFuerte)
                    }
                    BotonHoja(
                        if (hucha >= precio) "Construir el costurero" else "Faltan ${precio - hucha} en la hucha",
                        onConstruir, Modifier.fillMaxWidth(), habilitado = hucha >= precio,
                    )
                }
            } else {
                Text(
                    when (planta) {
                        1 -> "Planta baja"; 2 -> "Primer piso"; 3 -> "Bajo la tapa"; else -> "La torre"
                    } + " · " + (if (mudanzas == 1) "vive 1 ilustre" else "viven $mudanzas ilustres"),
                    style = Tipo.textoFuerte, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                )
            }
            Text("Una casa de las dos", style = Tipo.texto.copy(color = TextoSuave, fontSize = 18.sp), textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp))
        }
    }
    abierto?.let { il -> HojaIlustre(p, il, il.id in deMei, il.id in deCristina) { abierto = null } }
}

/** Un hueco de la estantería: el color dice de quién es (menta, Mei; lavanda, Cristina; melocotón, de las dos). */
@Composable
private fun Hueco(il: Ilustre, mei: Boolean, cristina: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val conocido = mei || cristina
    val fondo = when {
        mei && cristina -> CieloBajo
        mei -> Mei
        cristina -> Cristina
        else -> Bandeja
    }
    val quien = when {
        mei && cristina -> "Lo tenéis las dos"
        mei -> "Lo tiene Mei"
        cristina -> "Lo tiene Cristina"
        else -> "Aún no ha venido. Pista: ${il.pista}"
    }
    Column(
        modifier.heightIn(min = 150.dp).background(fondo, RoundedCornerShape(10.dp))
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = (if (conocido) il.nombre else "¿Quién será?") + ". $quien." }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.height(62.dp), contentAlignment = Alignment.BottomCenter) {
            if (conocido) Chibi(Mapeo.especie(il.especie), 0, Cara.Contento, il.id.hashCode(), alto = 60.dp, animar = false)
            else Silueta(il.id, 60.dp)
        }
        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp).height(2.dp).background(Linea))
        if (conocido) {
            Box(Modifier.fillMaxWidth().background(Papel, RoundedCornerShape(8.dp)).border(2.dp, Linea, RoundedCornerShape(8.dp)).padding(vertical = 3.dp), contentAlignment = Alignment.Center) {
                Text(il.nombre, style = Tipo.textoFuerte.copy(fontSize = 13.sp, lineHeight = 15.sp), maxLines = 1)
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Insignia(true, mei, 22.dp); Insignia(false, cristina, 22.dp) }
        } else {
            Text(PISTA_CORTA[il.id] ?: il.pista, style = Tipo.texto.copy(fontSize = 12.sp, lineHeight = 15.sp), textAlign = TextAlign.Center)
        }
    }
}

/** La insignia de Mei (círculo con hoja) o la de Cristina (rombo con estrella), encendida o apagada. */
@Composable
fun Insignia(deMei: Boolean, encendida: Boolean, tam: Dp) {
    val id = (if (deMei) "insignia-mei" else "insignia-cristina") + if (encendida) "" else "-apagada"
    val l = MUNDO[id]
    Canvas(Modifier.size(tam)) {
        if (l == null) {
            drawCircle(if (encendida) (if (deMei) Mei else Cristina) else Papel, size.minDimension / 2.4f)
            drawCircle(Linea, size.minDimension / 2.4f, style = Stroke(1.8.dp.toPx()))
            return@Canvas
        }
        scale(size.width / l.w, Offset.Zero) { pintar(l.d, 1.4f) }
    }
}

/** Las cinco cartas de un ilustre (lote 30, «Las cartas de Félix»): las abiertas por cualquiera de las dos, y las que faltan. */
@Composable
private fun HojaIlustre(p: Partida, il: Ilustre, mei: Boolean, cristina: Boolean, cerrar: () -> Unit) {
    val ella = Pasos.otraDe(p)
    val cartas: List<Carta> = (p.posada.album.cartas + ella.album.cartas).filter { it.ilustre == il.id }.distinctBy { it.numero }.sortedBy { it.numero }
    Hoja(cerrar) {
        if (!mei && !cristina) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Silueta(il.id, 64.dp); Spacer(Modifier.width(12.dp))
                TituloHoja("¿Quién será?", il.pista)
            }
            Etiqueta("La primera que cumpla la pista lo trae a su posada. Si luego la cumple la otra, también se enciende su insignia.")
            return@Hoja
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Chibi(Mapeo.especie(il.especie), 0, Cara.Contento, il.id.hashCode(), alto = 64.dp, animar = false)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Las cartas de ${il.nombre}", style = Tipo.titulo)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Insignia(true, mei, 18.dp); Spacer(Modifier.width(4.dp)); Insignia(false, cristina, 18.dp)
                    Spacer(Modifier.width(8.dp))
                    Etiqueta(donde(p, il.id) ?: if (mei && cristina) "De las dos" else "")
                }
            }
        }
        for (n in 1..5) {
            val c = cartas.firstOrNull { it.numero == n }
            val fondo = if (n % 2 == 0) Mei.copy(alpha = .55f) else CieloBajo
            Column(
                Modifier.fillMaxWidth().background(if (c != null) fondo else Bandeja, RoundedCornerShape(14.dp))
                    .border(2.dp, Linea, RoundedCornerShape(14.dp)).padding(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.size(12.dp)) { drawCircle(if (c != null) Corazon else Linea.copy(alpha = .25f)) }
                    Spacer(Modifier.width(6.dp))
                    Text("Carta $n", style = Tipo.textoFuerte)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (c != null) TEXTOS["carta_${il.id}_0$n"] ?: "…" else "Llegará con el ${ORDINAL[n - 1]} corazón.",
                    style = Tipo.texto.copy(color = if (c != null) Texto else TextoSuave),
                )
            }
        }
        BotonHoja("Volver a la residencia", cerrar, Modifier.fillMaxWidth())
    }
}

private val ORDINAL = listOf("primer", "segundo", "tercer", "cuarto", "quinto")
