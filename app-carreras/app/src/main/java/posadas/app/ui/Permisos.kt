package posadas.app.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.LifecycleResumeEffect
import posadas.app.datos.Salud
import posadas.app.ui.comp.BotonGordito
import posadas.app.ui.comp.BotonHoja
import posadas.app.ui.comp.Etiqueta
import posadas.app.ui.comp.Panel
import posadas.app.ui.tema.Papel
import posadas.app.ui.tema.TextoSuave
import posadas.app.ui.tema.Tipo

/**
 * GDD §10, minuto 6:30: los tres permisos, cada uno con para qué sirve. Ninguno es obligatorio para
 * abrir la posada; lo que falte se puede hacer luego desde Carreras.
 */
@Composable
fun PasoPermisos(listo: () -> Unit) {
    val ctx = LocalContext.current
    var vuelta by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { vuelta++; onPauseOrDispose { } }

    val salud by produceState<Salud.Estado?>(null, vuelta) { value = Salud.estado(ctx) }
    val pedirSalud by produceState(Salud.PERMISOS, vuelta) { value = Salud.permisosBasicos(ctx) }
    // Se recalculan al volver de Ajustes o de un diálogo (cada vez que cambia `vuelta`).
    val avisos = remember(vuelta) { Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED }
    val bateria = remember(vuelta) { ctx.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(ctx.packageName) }

    val lanzarSalud = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) { vuelta++ }
    val lanzarAvisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vuelta++ }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Antes de abrir", style = Tipo.titulo)
        Text("Puedes seguir y elegir después. Para que lleguen las salidas, conecta Health Connect.", style = Tipo.texto.copy(color = TextoSuave))

        Fila(
            "Tus carreras",
            "Health Connect nos da la hora, la duración y la distancia de tus salidas. " +
                "En Samsung Health: Ajustes → Health Connect, y que esté activado.",
            hecho = salud == Salud.Estado.Lista,
            boton = when (salud) {
                Salud.Estado.SinPermiso -> "Conectar"
                Salud.Estado.HayQueActualizar -> "Actualizar Health Connect"
                else -> null
            },
            nota = if (salud == Salud.Estado.NoDisponible) "Este móvil no tiene Health Connect." else null,
        ) {
            if (salud == Salud.Estado.HayQueActualizar) abrirTienda(ctx) else lanzarSalud.launch(pedirSalud)
        }
        Fila(
            "Avisos",
            "Cuando una carrera llega a la posada o la otra te deja algo. Nunca para meter prisa.",
            hecho = avisos, boton = "Activar",
        ) { if (Build.VERSION.SDK_INT >= 33) lanzarAvisos.launch(Manifest.permission.POST_NOTIFICATIONS) }
        Fila(
            "Permitir actividad en segundo plano",
            "Para que mire tus carreras aunque no la abras. En un Samsung, además: Ajustes → Batería → " +
                "Límites de uso en segundo plano → Apps que nunca se suspenden.",
            hecho = bateria, boton = "Permitir",
        ) { pedirBateria(ctx) }

        Spacer(Modifier.height(4.dp))
        BotonGordito("Abrir mi posada", listo, Modifier.fillMaxWidth())
        if (salud != Salud.Estado.Lista || !avisos || !bateria) Etiqueta("Puedes revisar la conexión en Carreras y los permisos en Ajustes del móvil.")
    }
}

private val Hecho = androidx.compose.ui.graphics.Color(0xFFE4F0D2)

@Composable
private fun Fila(titulo: String, texto: String, hecho: Boolean, boton: String?, nota: String? = null, accion: () -> Unit) {
    Panel(Modifier.fillMaxWidth(), fondo = if (hecho) Hecho else Papel) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(titulo, Modifier.weight(1f), style = Tipo.boton)
                if (hecho) Text("Listo", style = Tipo.textoFuerte)
            }
            Text(texto, style = Tipo.etiqueta)
            if (nota != null) Text(nota, style = Tipo.etiqueta.copy(color = TextoSuave))
            if (!hecho && boton != null) BotonHoja(boton, accion, Modifier.fillMaxWidth())
        }
    }
}

private fun abrirTienda(ctx: Context) {
    ctx.startActivity(
        Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

/** La app no va a Google Play: puede pedir directamente que no la duerman. */
@SuppressLint("BatteryLife")
private fun pedirBateria(ctx: Context) {
    val directo = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}"))
    runCatching { ctx.startActivity(directo) }.onFailure {
        ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}
