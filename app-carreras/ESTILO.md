# Las dos posadas · Guía de estilo: «Lápiz y caramelo»

**Decisión (17 dic 2026):** el estilo es un **híbrido**. Las formas, los chibis, la paleta pastel y la interfaz de paneles gorditos vienen del mockup cute (`mockups/estetica/cute.html`). El contorno granate tembloroso, el grano de papel y el lenguaje de **boceto a grafito → coloreado** vienen del mockup lápiz (`mockups/estetica/lapiz.html`).

Esta guía manda sobre los dos mockups. Si un mockup y esta guía no coinciden, manda la guía.

---

## 1. Por qué este híbrido

**El encanto para ellas.** El cute es lo más parecido a los juegos que adora Mei, y a Cristina le gustó. Sus chibis redondos, ojos de punto y coloretes funcionan a 50 dp en un móvil; los animales del lápiz, más realistas, no. Del lápiz se conserva lo que Cristina eligió de la posada de zapatillas: la tinta granate, el papel y la sensación de álbum ilustrado.

**La diferenciación frente a la IA.** El cute limpio, con contorno uniforme, arcoíris y sol con cara, es justo el kawaii vectorial genérico que sale de cualquier generador o plantilla. El temblor del trazo y el grano lo convierten en algo **dibujado**, y el boceto a grafito le da una idea propia: lo que todavía no tienes está a lápiz y se colorea al conseguirlo. Además, Animal Restaurant, su favorito, usa trazo tembloroso y rellenos planos: esa es la gramática que a Mei le resulta familiar. Lo que nos separa de él es la tinta granate frente al ocre, el menta y lavanda frente al mostaza, las zapatillas en corte y el boceto.

**El coste real en Compose.** El lápiz completo pide desplazamiento y turbulencia en vivo (AGSL solo existe desde Android 13, y la app arranca en Android 9), rayado en cada relleno y grano encima de todo: no cabe en 6 días para 92 piezas. El híbrido cuesta **lo mismo que el cute más medio día de infraestructura**:
- una función `temblar()` de unas 60 líneas que deforma cada contorno **una sola vez**, al construir el `ImageVector`, con una semilla fija;
- un mosaico de grano generado en código;
- un modo `Boceto` que reutiliza las mismas piezas sin relleno.

Y tiene una ventaja oculta para una sola persona que dibuja: **el temblor perdona**. Una curva un poco torpe en vector limpio canta; con temblor parece intencionada.

---

## 2. Paleta

Todos los colores viven en `ui/tema/Paleta.kt` como `val` de `Color`. No se escribe ningún hex fuera de ese archivo.

| Rol | Nombre en código | Hex | Uso |
|---|---|---|---|
| Tinta de contorno | `Linea` | `#4A2832` | Todos los contornos de arte e interfaz. Granate cacao. |
| Texto | `Texto` | `#3A1F2B` | Texto principal. 13,8:1 sobre crema. |
| Texto secundario | `TextoSuave` | `#6E4A50` | Subtítulos y ayudas. 7,0:1 sobre crema y 6,1:1 sobre bandeja. Nunca gris. |
| Grafito (boceto) | `Grafito` | `#9A878B` | Lo que aún no se tiene: cuarto cerrado, mueble deseado, tramo de barra que falta. **No sirve para texto** (3,1:1). |
| Papel | `Papel` | `#FFF5E3` | Paneles, hoja inferior, postal y carta. |
| Bandeja | `Bandeja` | `#F6E3C3` | Fondo de pestañas, huecos y chips apagados. |
| Madera / miel | `Miel` | `#EBB574` | Suelos, marcos, mostrador y labio de paneles. |
| Madera sombra | `MielSombra` | `#C4874D` | Su única sombra. |
| Cielo alto | `CieloAlto` | `#F7B9A1` | Degradado vertical del cielo: atardecer melocotón. |
| Cielo horizonte | `CieloBajo` | `#FCE0B8` | Ídem, abajo. |
| Hierba | `Hierba` | `#A9D08A` | Suelo exterior. |
| Hierba sombra | `HierbaSombra` | `#7FB06A` | Matas y bordes. |
| **Menta de Mei** | `Mei` | `#B5E3CC` | Zapatilla, barra y avatar de Mei. |
| Menta sombra | `MeiSombra` | `#7FC4A3` | Su sombra y labio. |
| Menta texto | `MeiTexto` | `#1F6B4E` | Texto sobre menta (4,5:1) o sobre papel (5,9:1). |
| **Lavanda de Cristina** | `Cristina` | `#D4C6F0` | Zapatilla, barra y avatar de Cristina. |
| Lavanda sombra | `CristinaSombra` | `#A894D8` | Su sombra y labio. |
| Lavanda texto | `CristinaTexto` | `#5A43A3` | Texto sobre lavanda (4,75:1) o sobre papel (7,0:1). |
| Moneda | `Moneda` | `#FFD25A` | Cara de la moneda y el tarro lleno. |
| Moneda canto | `MonedaCanto` | `#E0A23A` | Canto y aro interior. |
| Corazón | `Corazon` | `#EE6F87` | Corazones, hojitas de felicidad llenas y lazo. |
| Colorete | `Colorete` | `#F4A3A0` | Mejillas, siempre con alfa (ver 6). |
| Lengua | `Lengua` | `#EE8A9A` | Boca abierta de «encantado». |
| Botón principal | `Melocoton` | `#FFB574` | «Salir a correr». Texto encima: 8,6:1. |
| Botón principal labio | `MelocotonSombra` | `#D9803F` | Labio y sombra interior. |
| Acento | `Cereza` | `#B4475A` | Avisos puntuales y lazo del logotipo; 4,9:1 sobre papel. |

**Reglas de color**
- Cada relleno tiene **un tono base y como mucho una sombra**: sin degradados en personajes ni muebles. El único degradado es el cielo.
- La sombra de una pieza es una mancha plana del tono `…Sombra`, nunca negro con alfa.
- El blanco puro solo aparece en el brillo de los ojos «contento» y en los destellos. Tampoco hay negro puro: lo más oscuro es `Texto`.
- Los empapelados (topos, rayas, estrellitas, helechos, limones, fresas) se dibujan en el tono de la pared y su sombra, con poco contraste, para que no compitan con el huésped.

---

## 3. Tipografías

| Uso | Fuente | Pesos | Por qué |
|---|---|---|---|
| Números (monedas, km), títulos de hoja, botones, rótulos de suela | **Grandstander** | 700 y 800 | Rotulación infantil gruesa y algo torcida, como pintada a mano: es la voz que acompaña al trazo tembloroso. Tiene tildes, ñ, ¿ y ¡. |
| Texto, etiquetas de pestaña, avisos, descripciones | **Zen Maru Gothic** | 500 y 700 | Redondeada como pide lo cute, pero sobria y muy legible a 12-15 sp. Calma a Grandstander. |
| Solo en el papel de carta, la postal y la dedicatoria | **Mali** | 500 | Letra escolar a lápiz para lo que «escribe» alguien. |

Quedan fuera Fredoka, Nunito, Baloo y Quicksand. Mochiy Pop One, la del mockup cute, también se descarta: pesa varios MB por sus glifos japoneses y su pegada redonda y perfecta choca con el trazo a mano.

**Empaquetado en `res/font`** (todas OFL):
1. Descarga de `github.com/google/fonts`: `ofl/grandstander/Grandstander[wght].ttf`, `ofl/zenmarugothic/ZenMaruGothic-Medium.ttf` y `-Bold.ttf`, y `ofl/mali/Mali-Medium.ttf`.
2. Saca instancias estáticas de la variable (más simple que `FontVariation`):
   `fonttools varLib.instancer "Grandstander[wght].ttf" wght=700 -o grandstander_bold.ttf`, y lo mismo con `wght=800` para `grandstander_extrabold.ttf`.
3. Recorta las tres familias a latín, porque Zen Maru pesa varios MB por los glifos japoneses:
   `pyftsubset ZenMaruGothic-Medium.ttf --unicodes="U+0020-007E,U+00A0-00FF,U+0152-0153,U+2013-2014,U+2018-201E,U+2022,U+2026,U+20AC" --layout-features="*" --output-file=zen_maru_gothic_medium.ttf`
   Así cada archivo queda en unos 30-60 KB.
4. Los nombres van en minúsculas y con guion bajo: `grandstander_bold.ttf`, `grandstander_extrabold.ttf`, `zen_maru_gothic_medium.ttf`, `zen_maru_gothic_bold.ttf`, `mali_medium.ttf`. Copia los `OFL.txt` a `assets/licencias/`.

```kotlin
val Rotulo = FontFamily(
    Font(R.font.grandstander_bold, FontWeight.Bold),
    Font(R.font.grandstander_extrabold, FontWeight.ExtraBold),
)
val Cuerpo = FontFamily(
    Font(R.font.zen_maru_gothic_medium, FontWeight.Medium),
    Font(R.font.zen_maru_gothic_bold, FontWeight.Bold),
)
val Carta = FontFamily(Font(R.font.mali_medium, FontWeight.Medium))
```

**Escala** (en sp, para respetar el tamaño de letra del sistema):

| Estilo | Fuente y peso | Tamaño | Interlineado |
|---|---|---|---|
| Contador | Rotulo 800 | 26 | 28 |
| Título | Rotulo 800 | 22 | 26 |
| Botón | Rotulo 800 | 20 (CTA) / 16 | 24 / 20 |
| Texto | Cuerpo 500 | 15 | 21 |
| Etiqueta | Cuerpo 700 | 12,5 | 16 |
| Carta | Carta 500 | 16 | 24 |

- Tracking de 0 a −0,01 em en Rotulo; nunca más apretado.
- Los contadores animados van con `fontFeatureSettings = "tnum"`. Si Grandstander no trae `tnum` (compruébalo en el primer prototipo), el número va en una caja de ancho fijo para que no baile.
- Nada de mayúsculas sostenidas ni de etiquetas encima de los títulos.

---

## 4. El contorno y el temblor

**Grosor** (en dp; las piezas se dibujan con viewport = tamaño en dp, así 1 unidad = 1 dp):

| Pieza | Tamaño típico | Contorno |
|---|---|---|
| Zapatilla-posada | 170-200 dp | 3 |
| Posadera y huésped | 50-64 dp | 2,25 |
| Muebles | 20-40 dp | 2 |
| Iconos de pestaña y categoría | 24-28 dp | 1,75-2 |
| Paneles y botones | — | 2,5 |
| Detalles interiores (costuras, vetas, bigotes) | — | 1,25-1,5, en `Linea` al 70 % |

- La regla general es un 3,5 % del lado menor de la pieza, entre 1,5 y 3 dp.
- Siempre `StrokeCap.Round` y `StrokeJoin.Round`, y un solo color de tinta (`Linea`). La única excepción es el modo boceto, que va en `Grafito`.

**El temblor se precalcula, nunca se anima.**
- Cada contorno se remuestrea cada **4 dp** y cada punto se desplaza por su normal con un **ruido 1D suave y determinista**.
- La amplitud es de **±0,8 dp** en personajes y muebles y de **±1,2 dp** en la zapatilla. La «onda» (cada cuánto cambia el ruido) es de 0,12 por dp.
- Se rehace la curva con cuadráticas por los puntos medios.
- Se hace **una vez** por pieza y semilla, en un `by lazy` o en una caché `Map<Pair<Pieza, Int>, ImageVector>`.
- **Semilla fija por pieza**, sacada del nombre (`"erizo".hashCode()`): el erizo siempre sale igual. Dos erizos distintos (Eusebio y Elvira) pueden usar semillas distintas: el mismo dibujo con un trazo un poco diferente, como si se hubiera dibujado dos veces.
- El relleno usa **los mismos nodos temblados** que el contorno, para que no asome nada.
- **No se tiembla:** ojos, bocas, coloretes, brillos, números ni texto. Tampoco las piezas de menos de 12 dp. Lo pequeño y lo que expresa va limpio.
- Las formas que cambian de tamaño en vivo (la barra de progreso, el bocadillo con texto variable) usan el `PathEffect` discreto en `Canvas` (ejemplo B), y solo si su tamaño no se anima: si cambia la longitud, el temblor salta.

### Ejemplo A · `temblar()`: perturbar una ruta al construir el `ImageVector`

```kotlin
// ui/arte/Temblor.kt
import android.graphics.PathMeasure
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

private fun azar(i: Int, semilla: Int): Float {           // −1..1, determinista
    var h = i * 374_761_393 + semilla * 668_265_263
    h = (h xor (h ushr 13)) * 1_274_126_177
    return ((h xor (h ushr 16)) and 0xFFFF) / 32_767.5f - 1f
}

/** Ruido 1D suave: misma semilla, mismo trazo, siempre. */
private fun ruido(x: Float, semilla: Int): Float {
    val i = floor(x).toInt()
    val f = x - i
    val t = f * f * (3 - 2 * f)
    return azar(i, semilla) * (1 - t) + azar(i + 1, semilla) * t
}

/**
 * Convierte una ruta SVG (relativa o absoluta) en nodos con temblor de lápiz.
 * Se llama UNA vez por pieza y semilla; el resultado se cachea.
 */
fun temblar(
    d: String,
    semilla: Int,
    amp: Float = 0.8f,     // dp de desvío máximo
    paso: Float = 4f,      // dp entre muestras
    onda: Float = 0.12f,   // frecuencia del ruido por dp
): List<PathNode> {
    val medida = PathMeasure(PathParser().parsePathString(d).toPath().asAndroidPath(), false)
    val pos = FloatArray(2)
    val tan = FloatArray(2)
    val nodos = mutableListOf<PathNode>()
    var contorno = 0
    do {
        val largo = medida.length
        if (largo < paso) continue
        val cerrado = medida.isClosed
        val s0 = semilla + contorno * 7_919
        val n = max(4, (largo / paso).roundToInt())
        val pts = List(if (cerrado) n else n + 1) { i ->
            val s = largo * i / n
            medida.getPosTan(s, pos, tan)
            // En rutas cerradas, el ruido se funde con su propio inicio: sin costura.
            val k = if (cerrado) s / largo else 0f
            val desvio = amp * (ruido(s * onda, s0) * (1 - k) + ruido((s - largo) * onda, s0) * k)
            Offset(pos[0] - tan[1] * desvio, pos[1] + tan[0] * desvio)   // por la normal
        }
        fun medio(a: Offset, b: Offset) = Offset((a.x + b.x) / 2, (a.y + b.y) / 2)
        if (cerrado) {
            val m0 = medio(pts.last(), pts[0])
            nodos += PathNode.MoveTo(m0.x, m0.y)
            for (i in pts.indices) {
                val p = pts[i]; val m = medio(p, pts[(i + 1) % pts.size])
                nodos += PathNode.QuadTo(p.x, p.y, m.x, m.y)
            }
            nodos += PathNode.Close
        } else {
            nodos += PathNode.MoveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.lastIndex) {
                val p = pts[i]; val m = medio(p, pts[i + 1])
                nodos += PathNode.QuadTo(p.x, p.y, m.x, m.y)
            }
            nodos += PathNode.LineTo(pts.last().x, pts.last().y)
        }
        contorno++
    } while (medida.nextContour())
    return nodos
}

enum class Modo { Color, Boceto }

/** Una forma de la pieza: relleno plano + contorno granate, o solo grafito en boceto. */
fun ImageVector.Builder.forma(
    d: String, relleno: Color?, semilla: Int, modo: Modo,
    grosor: Float = 2.25f, amp: Float = 0.8f,
) {
    val nodos = temblar(d, semilla, amp)
    if (modo == Modo.Color && relleno != null) addPath(nodos, fill = SolidColor(relleno))
    addPath(
        nodos,
        stroke = SolidColor(if (modo == Modo.Color) Linea else Grafito),
        strokeAlpha = if (modo == Modo.Color) 1f else 0.85f,
        strokeLineWidth = if (modo == Modo.Color) grosor else grosor * 0.7f,
        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    )
}

// Uso:
// fun lamparaSeta(semilla: Int = "lampara_seta".hashCode(), modo: Modo = Modo.Color) =
//     ImageVector.Builder("lampara_seta", 32.dp, 40.dp, 32f, 40f).apply {
//         forma(SOMBRERO, Corazon, semilla, modo, grosor = 2f)
//         forma(PIE, Papel, semilla + 1, modo, grosor = 2f)
//     }.build()
```

### Ejemplo B · temblor en `Canvas` para formas dinámicas (sin AGSL; vale en Android 9)

```kotlin
// Discreto (zigzag con azar de Skia) + esquinas redondeadas que lo suavizan.
// El efecto de dentro (discreto) se aplica primero.
@Composable
fun rememberTemblorDinamico(): PathEffect {
    val d = LocalDensity.current
    return remember(d) {
        android.graphics.ComposePathEffect(
            android.graphics.CornerPathEffect(with(d) { 6.dp.toPx() }),
            android.graphics.DiscretePathEffect(with(d) { 10.dp.toPx() }, with(d) { 0.7.dp.toPx() }),
        ).toComposePathEffect()
    }
}
// drawPath(ruta, Linea, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = temblor))
// Comprueba en el móvil que no parpadea entre fotogramas; si lo hace, pásale la ruta a temblar().
```

---

## 5. El grano de papel

- Es un **mosaico de ruido generado en código**: 96 × 96 celdas de 2 px, con semilla fija. Se crea una vez y no hay ningún PNG que mantener.
- Va **encima del cielo, de la escena y del papel** (postal, carta, hoja inferior).
- **No va** encima de los botones, los números ni las caras.
- Opacidad: **7 % en la escena** y **4 % en paneles con texto**.
- Se usa `SrcOver` con alfa, no `Multiply`: en Android 9 el multiply de PorterDuff trata mal el alfa.

### Ejemplo C · grano

```kotlin
// ui/arte/Grano.kt
private fun crearGrano(lado: Int = 96, celda: Int = 2, semilla: Long = 2027): ImageBitmap {
    val px = lado * celda
    val azar = java.util.Random(semilla)
    val pixeles = IntArray(px * px)
    for (cy in 0 until lado) for (cx in 0 until lado) {
        val v = azar.nextFloat()
        val alfa = if (v > 0.55f) ((v - 0.55f) / 0.45f * 255).toInt() else 0   // ~45 % de motas
        val argb = (alfa shl 24) or 0x3A1F2B                                    // tinta granate
        for (y in 0 until celda) for (x in 0 until celda)
            pixeles[(cy * celda + y) * px + cx * celda + x] = argb
    }
    return android.graphics.Bitmap.createBitmap(pixeles, px, px, android.graphics.Bitmap.Config.ARGB_8888)
        .asImageBitmap()
}

private val Grano: ImageBitmap by lazy { crearGrano() }

fun Modifier.granoDePapel(opacidad: Float = 0.07f): Modifier = drawWithCache {
    val pincel = ShaderBrush(ImageShader(Grano, TileMode.Repeated, TileMode.Repeated))
    onDrawWithContent {
        drawContent()
        drawRect(pincel, alpha = opacidad)
    }
}

// Escena: Box(Modifier.fillMaxSize().background(cielo).granoDePapel()) { … }
```

---

## 6. Boceto a grafito → coloreado

Es la idea propia del estilo y el **único momento con autoría** de la app; el resto del movimiento es ambiente.

- **Qué va en boceto:**
  - el cuarto cerrado: suelo, pared y ventana en `Modo.Boceto`, con un rayado diagonal de grafito al 25 % y separación de 5 dp;
  - el mueble que pide un huésped, dibujado en su sitio;
  - el tramo de barra que falta;
  - las prendas y muebles de la tienda que aún no se pueden comprar.
- **Al conseguirlo:**
  - la versión en color se revela **de abajo arriba** con un `clipRect` que sube en **700 ms** con `EaseOutCubic`, encima del boceto, que se queda debajo;
  - al terminar, saltito de la pieza y lluvia de corazones si un huésped estaba esperando.
- El rayado de la sección se dibuja en `Canvas`, con líneas a −32° recortadas por la forma (`clipPath`). No hay rayado en ningún otro sitio.

---

## 7. Paneles, botones, sombras y estado pulsado

**Formas**
- Los paneles y tarjetas llevan **radios irregulares**: así parecen recortados a mano sin coste. Por ejemplo, `RoundedCornerShape(22.dp, 26.dp, 24.dp, 20.dp)`. Hay que variar el orden entre componentes para que no se repita la misma forma.
- Borde de 2,5 dp en `Linea`. Los paneles de interfaz no tiemblan, para que el texto lea limpio; el temblor es del arte.

| Elemento | Forma | Medidas |
|---|---|---|
| Pastilla de monedas y chips | Píldora (`CircleShape` por los lados) | 48 dp de alto o más |
| Hoja inferior | 30 dp arriba | Asa de 46 × 6 dp en `Bandeja` |
| Bocadillo de deseo | Nube de 3-4 lóbulos con temblor; cola de 2 bolitas | Bolitas de 6 y 4 dp |
| Barra de pestañas | Bandeja con radio 24 dp | Activa en `Miel` con labio de 3 dp en `MielSombra` |

**Sombras**
- Paneles flotantes:
  `Modifier.shadow(6.dp, forma, ambientColor = Linea.copy(alpha = .20f), spotColor = Linea.copy(alpha = .30f))`.
  Las sombras de color funcionan desde la API 28, nuestro mínimo. Siempre con desplazamiento y desenfoque, nunca halos.
- Personajes y muebles sobre el suelo: elipse de contacto plana, `Linea` al 12 %, sin desenfoque.
- **El labio duro** (un bloque de color desplazado sin desenfoque) solo existe en lo que se pulsa:
  - 5 dp en el botón principal;
  - 4 dp en los botones de hoja;
  - 3 dp en la pestaña activa.
  Es lo que hace que se hundan. No se usa como decoración en paneles.

**Estado pulsado**
- **Botón:** la cara baja hasta tapar el labio.
  - Al pulsar: 70 ms con `FastOutLinearIn`.
  - Al soltar: `spring(dampingRatio = 0.45f, stiffness = 900f)`, con un rebotito.
  - Vibración corta (`VIRTUAL_KEY`).
- **Sin ripple** de Material en ningún sitio (`indication = null`).
- **Personaje o tarro tocable:** escala 0,94 al pulsar y saltito al soltar. Su zona táctil va de 48 dp o más aunque el dibujo sea menor.
- **Deshabilitado:** relleno en `Bandeja`, borde y texto en `TextoSuave`, sin labio. Si es algo que se puede conseguir, también se puede mostrar en boceto.
- **Foco de teclado o accesibilidad:** borde discontinuo de 3 dp en `Linea`, separado 3 dp de la pieza.

### Ejemplo D · botón gordito que se hunde

```kotlin
private val Labio = 5.dp

@Composable
fun BotonGordito(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cara: Color = Melocoton,
    labio: Color = MelocotonSombra,
    icono: (@Composable () -> Unit)? = null,
) {
    val interaccion = remember { MutableInteractionSource() }
    val pulsado by interaccion.collectIsPressedAsState()
    val hundido by animateDpAsState(
        targetValue = if (pulsado) Labio else 0.dp,
        animationSpec = if (pulsado) tween(70, easing = FastOutLinearInEasing)
                        else spring(dampingRatio = 0.45f, stiffness = 900f),
        label = "hundido",
    )
    val vista = LocalView.current
    val forma = RoundedCornerShape(22.dp, 26.dp, 22.dp, 24.dp)

    Box(
        modifier
            .fillMaxWidth()
            .height(58.dp + Labio)
            .clickable(interaccion, indication = null, role = Role.Button) {
                vista.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .semantics { contentDescription = texto },
    ) {
        // Labio: fijo abajo, con la sombra suave.
        Box(
            Modifier.matchParentSize().padding(top = Labio)
                .shadow(8.dp, forma, ambientColor = Linea.copy(.2f), spotColor = Linea.copy(.35f))
                .background(labio, forma)
                .border(2.5.dp, Linea, forma),
        )
        // Cara: baja hasta tapar el labio.
        Row(
            Modifier.fillMaxWidth().height(58.dp)
                .offset { IntOffset(0, hundido.roundToPx()) }
                .background(cara, forma)
                .drawBehind {   // brillo bajo interior, de un tono
                    drawRoundRect(
                        labio.copy(alpha = .35f),
                        topLeft = Offset(0f, size.height - 6.dp.toPx()),
                        size = Size(size.width, 6.dp.toPx()),
                        cornerRadius = CornerRadius(22.dp.toPx()),
                    )
                }
                .border(2.5.dp, Linea, forma),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icono?.invoke()
            if (icono != null) Spacer(Modifier.width(10.dp))
            Text(texto, style = Tipo.boton, color = Texto)
        }
    }
}
```

---

## 8. Los chibis

**Proporciones**

| | Posadera (de pie) | Huésped sentado | Huésped de pie con maleta |
|---|---|---|---|
| Alto total | 64 dp | 52 dp | 60 dp |
| Cabeza | 56 % del alto; ancho = 1,1 × alto de la cabeza | 55 % | 55 % |
| Cuerpo | Judía: 44 % del alto, ancho = 0,75 × ancho de la cabeza | Judía sentada, más ancha que alta | Judía |

- **Cabeza:**
  - nunca es un círculo perfecto: va un 10 % más ancha que alta y aplanada abajo;
  - se monta sobre el cuerpo **4 dp**, sin cuello.
- **Brazos y piernas:**
  - muñones redondos de 6-7 dp, sin dedos ni codos;
  - las patas traseras asoman 2-3 dp bajo el cuerpo.
- **Rasgos de especie:**
  - van en la silueta (orejas, púas, cola), nunca en la cara;
  - la cara es igual en todos, salvo la rana (abajo).
- **Montaje:**
  - las caras, prendas, marcas y colas son capas con un **punto de anclaje** común por especie;
  - las prendas se anclan a la cabeza o al cuello, sin deformarse.

**La cara** (en una cabeza de 40 dp de ancho; escala proporcional)

| Rasgo | Medida | Posición y color |
|---|---|---|
| Ojos | Óvalos rellenos de 3,0 × 3,6 dp | En `Linea`. Separación entre centros: 42 % del ancho de la cabeza (ojos separados = más bebé). Línea de ojos al **58 %** de la altura de la cabeza (ojos bajos). |
| Boca | 4-5 dp de ancho, trazo de 1,5 dp | Pegada a los ojos: 3 dp bajo su línea y centrada. |
| Coloretes | Elipse de 6 × 3,5 dp, sin contorno | `Colorete`, bajo cada ojo y 1 dp hacia fuera. |
| Nariz | — | Solo gata y ratón: un triángulo redondeado de 2 dp en `Corazon`. |

**Las tres caras** (nunca hay cara triste; GDD, regla 5)

| | Ojos | Boca | Coloretes | Extra |
|---|---|---|---|---|
| **A gusto** | Punto | Curva suave casi recta (‿ pequeña) | Alfa 0,55 | — |
| **Contento** | Punto con brillo blanco de 1,1 dp arriba a la derecha | «ω» en gata, ardilla y ratón; U en erizo y liebre | Alfa 0,75 | — |
| **Encantado** | Arquitos ∩ (trazo de 1,75 dp, puntas redondas) | Abierta en D, con lengua en `Lengua` | Alfa 0,9 y 3 rayitas diagonales de 1 dp encima (el rayado del lápiz, aquí) | Corazones |

- **La rana:** ojos en dos bultos sobre la cabeza y boca ancha de lado a lado. Si aprieta el tiempo, la misma boca de los mamíferos, un 50 % más ancha.
- **Las caras no tiemblan**, y el parpadeo solo escala los ojos (ver 9).

---

## 9. Animaciones

Todo es código sobre las mismas piezas: `graphicsLayer` con `transformOrigin` en los pies.

| Animación | Qué hace | Duración y curva |
|---|---|---|
| **Balanceo** (reposo) | `rotationZ` de −2,5° a +2,5°, con el pivote en los pies `TransformOrigin(0.5f, 1f)` | 2.400 ms por ida, `infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse)`. **Cada personaje empieza con un desfase** sacado de su semilla (0-2.400 ms): nunca se mueven al unísono. |
| **Respiración** (con el balanceo) | `scaleY` 1 → 1,03 y `scaleX` 1 → 0,985 | 2.800 ms, ida y vuelta, `EaseInOutSine` |
| **Saltito** (tocar, ponerse contento, estrenar) | Agacharse con `scaleY` 0,9 y `scaleX` 1,08; subir 10 dp; bajar; aplastarse al caer | 80 ms al agacharse; 180 ms al subir con `EaseOutCubic`; 160 ms al bajar con `EaseInCubic`; al caer, `scaleY` 0,92 y vuelta con `spring(0.45f, 600f)`. Unos 500 ms en total. |
| **Parpadeo** | `scaleY` de los ojos 1 → 0,1 → 1 | 60 + 60 ms, cada 2,5-6 s (azar con semilla). Uno de cada cinco es doble. En «encantado» no parpadea. |
| **Corazones** | 3-5 corazones con 90 ms de desfase entre ellos. Cada uno sube 36-56 dp con deriva lateral senoidal de ±6 dp y gira ±10°. | Escala 0,4 → 1 en 200 ms con `spring(0.5f)`. Subida de 1.100-1.400 ms con `LinearOutSlowInEasing`. El alfa baja a 0 en el último 35 %. |
| **Monedas al contador** | Vuelan por una curva cuadrática hasta la pastilla de monedas, con 60 ms de desfase | 550 ms con `FastOutSlowInEasing`. Al llegar, el contador hace `scale` 1 → 1,25 → 1 con `spring(0.4f, 700f)`. |
| **Bocadillo** | Flota 3 dp | 2.600 ms, `EaseInOutSine`. Al cumplirse, se encoge a 0 en 300 ms con `EaseInCubic` y salen los corazones. |
| **Boceto → color** | Ver sección 6 | 700 ms, `EaseOutCubic` |
| **Hoja inferior** | Entra desde abajo | 450 ms, `CubicBezierEasing(0.16f, 1f, 0.3f, 1f)` |

**Reducir animaciones**
- Si `Settings.Global.ANIMATOR_DURATION_SCALE` vale 0, se para todo lo de reposo (balanceo, respiración, flotar, parpadeo).
- Los cambios de estado son instantáneos.
- Los corazones aparecen quietos 800 ms y se van.

**Batería:** las animaciones de reposo solo corren con la pantalla de la posada visible (`LifecycleResumed`) y en lo que se ve en pantalla.

---

## 10. Qué NO hacer

- **Nada de arcoíris ni de sol con cara.** Son los clichés del cute de plantilla, y el mockup cute los tenía. El cielo es un atardecer liso con nubes tembladas.
- **Nada de temblor animado por fotograma** ni `Random()` sin semilla: el trazo «hierve» y parece un fallo. Una semilla por pieza, siempre la misma.
- **Nada de AGSL, `RenderEffect` ni `BlurMaskFilter` decorativos:** no existen o cuestan en Android 9-12. Ni filtros de desplazamiento en vivo.
- **Nada de degradados, brillos de plástico, sombras internas 3D ni efecto arcilla** en personajes y muebles. Relleno plano y una sombra.
- **Nada de rayado de lápiz fuera del boceto y las mejillas de «encantado».** Si todo está rayado, el boceto deja de significar algo.
- **Nada de temblar** ojos, bocas, coloretes, texto, números, iconos de menos de 12 dp ni bordes de paneles con texto.
- **Nada de grano** sobre botones, números ni caras.
- **Nada de mezclar tintas:** ni un contorno en negro, marrón u ocre (el de Animal Restaurant), ni un contorno de color por objeto. Una tinta granate y, para lo que no se tiene, grafito.
- **Nada de gris para texto secundario** (`TextoSuave` es granate claro), ni negro ni blanco puros.
- **Nada de ripple de Material, `Card` con su elevación gris, `FloatingActionButton` ni iconos de Material Symbols.** Todos los iconos se dibujan con el mismo trazo de 1,75-2 dp. Sin emoji.
- **Nada de labio duro en paneles que no se pulsan,** ni halos de color sin desplazamiento.
- **Nada de caras tristes, enfadadas ni cansadas**, ni lágrimas.
- **No copiar personajes, monedas ni interfaz** de Animal Restaurant ni de Cats & Soup: ni gatos camareros, ni pescado, ni cerdito, ni marco de madera oscura. Solo su sensación.
- **Nada de Fredoka, Nunito, Baloo, Quicksand ni la sans del sistema** como voz de rótulo.
- **No dibujar piezas a otra escala** y escalarlas: el grosor de línea debe coincidir en toda la escena. Viewport = dp.

---

## 11. Orden de trabajo sugerido (encaja con GDD 19.7)

1. **Medio día de infraestructura:**
   - `Paleta.kt` y `Tipo.kt`;
   - `temblar()`, `forma()` y `Modo`;
   - `granoDePapel()` y `BotonGordito`;
   - una pantalla de pruebas con una pieza en color, en boceto y con el revelado.
   Revisarla en un móvil real con Android 9 o 10 si lo hay.
2. **La zapatilla en corte** (la pieza más cara, 1 día). Con ella se calibran la amplitud y el grosor; si algo se ve mal, se ajusta en `temblar()` y se arregla todo a la vez.
3. **Posaderas y caras**; luego las 4 especies, los muebles, la interfaz, la ropa y Melchora.
4. **Una ronda de revisión** con las dos zapatillas llenas a 390 × 844 dp y a 360 × 760 dp: contraste, grosores iguales, nada sincronizado, nada que hierva.
