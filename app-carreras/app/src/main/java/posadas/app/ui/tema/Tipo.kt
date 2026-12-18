package posadas.app.ui.tema

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import posadas.app.R

val Rotulo = FontFamily(
    Font(R.font.grandstander_bold, FontWeight.Bold),
    Font(R.font.grandstander_extrabold, FontWeight.ExtraBold),
)
val Cuerpo = FontFamily(
    Font(R.font.zen_maru_gothic_medium, FontWeight.Medium),
    Font(R.font.zen_maru_gothic_bold, FontWeight.Bold),
)
val Carta = FontFamily(Font(R.font.mali_medium, FontWeight.Medium))

object Tipo {
    val contador = TextStyle(fontFamily = Rotulo, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 28.sp, fontFeatureSettings = "tnum", color = Texto)
    val titulo = TextStyle(fontFamily = Rotulo, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 26.sp, letterSpacing = (-0.01).em, color = Texto)
    val botonGrande = TextStyle(fontFamily = Rotulo, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, lineHeight = 22.sp, color = Texto)
    val boton = TextStyle(fontFamily = Rotulo, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 20.sp, color = Texto)
    val numero = TextStyle(fontFamily = Rotulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp, fontFeatureSettings = "tnum", color = Texto)
    val texto = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp, color = Texto)
    val textoFuerte = texto.copy(fontWeight = FontWeight.Bold)
    val etiqueta = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, lineHeight = 16.sp, color = TextoSuave)
    val carta = TextStyle(fontFamily = Carta, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, color = Texto)
}
