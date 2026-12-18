package posadas.app.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import posadas.app.datos.Salud
import posadas.app.datos.Sincronizar
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.Panel
import posadas.app.ui.tema.Tipo

/**
 * El banner amable de Carreras (GDD §17): si la posada no ve las carreras de Samsung, lo dice
 * sin culpa y ofrece arreglarlo. Con los permisos dados no se ve nada.
 */
@Composable
fun AvisoSalud(alDarPermiso: () -> Unit) {
    val ctx = LocalContext.current
    var vuelta by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { vuelta++; onPauseOrDispose { } }
    val estado by produceState<Salud.Estado?>(null, vuelta) { value = Salud.estado(ctx) }
    val faltaDetalle by produceState(false, vuelta) { value = Salud.faltaDetalle(ctx) }
    val alcance = rememberCoroutineScope()

    val avisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val permisos = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) { dados ->
        vuelta++
        if (dados.any { it in Salud.PERMISOS_DETALLE }) alcance.launch { Sincronizar.completarDetalles(ctx) }
        if (dados.containsAll(Salud.PERMISOS)) {
            alDarPermiso()
            // Los avisos («tu carrera ya está en la posada») se piden justo después, explicando para qué.
            if (Build.VERSION.SDK_INT >= 33) avisos.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val pedir = produceState<Set<String>>(Salud.PERMISOS, vuelta) { value = Salud.permisosBasicos(ctx) }
    // La ficha completa es opcional: si dice «Ahora no», no se vuelve a ofrecer aquí (queda en «Mis datos»).
    val prefs = remember { ctx.getSharedPreferences("posadas", android.content.Context.MODE_PRIVATE) }
    var sinDetalle by remember { mutableStateOf(prefs.getBoolean("ficha_ahora_no", false)) }

    val c = when (estado) {
        null -> return
        Salud.Estado.Lista -> if (!faltaDetalle || sinDetalle) return else Cuatro(
            "¿Quieres ver más detalles de tus salidas?",
            "Con tu permiso podemos leer el pulso, la velocidad, los pasos, la cadencia, el desnivel y la potencia que haya registrado tu dispositivo. " +
                "En «Mis datos» puedes compartir el pulso y los parciales, incluida la velocidad. La posada nunca lee tu ruta ni tus calorías.",
            "Dar permiso",
            otro = "Ahora no" to { prefs.edit().putBoolean("ficha_ahora_no", true).apply(); sinDetalle = true },
        ) { permisos.launch(Salud.PERMISOS_DETALLE) }
        Salud.Estado.SinPermiso -> Cuatro(
            "Conecta tus salidas con la posada",
            "Health Connect nos da la hora, la duración y la distancia de tus salidas. Para ver más detalles puedes dar otro permiso después. " +
                "En Samsung Health, mira que esté activado Ajustes → Health Connect.",
            "Revisar permisos",
        ) { permisos.launch(pedir.value) }
        Salud.Estado.HayQueActualizar -> Cuatro(
            "Falta actualizar Health Connect",
            "Es la app por la que Samsung Health le cuenta tus carreras a la posada.",
            "Actualizarla",
        ) { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        Salud.Estado.NoDisponible -> Cuatro(
            "Este móvil no tiene Health Connect",
            "En este móvil no podemos leer las salidas. Puedes seguir visitando la posada.",
            null,
        ) { }
    }
    val titulo = c.titulo; val texto = c.texto; val boton = c.boton; val accion = c.accion; val otro = c.otro
    Panel(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = Tipo.boton)
            Text(texto, style = Tipo.texto)
            if (boton != null) BotonGordito(boton, accion, Modifier.fillMaxWidth())
            otro?.let { (t, a) -> posadas.app.ui.comp.BotonHoja(t, a, Modifier.fillMaxWidth()) }
        }
    }
}

private data class Cuatro(
    val titulo: String,
    val texto: String,
    val boton: String?,
    /** Un segundo botón, más discreto: «Ahora no». */
    val otro: Pair<String, () -> Unit>? = null,
    val accion: () -> Unit,
)
