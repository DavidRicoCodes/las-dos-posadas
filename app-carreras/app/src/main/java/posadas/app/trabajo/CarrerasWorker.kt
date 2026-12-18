package posadas.app.trabajo

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import posadas.app.MainActivity
import posadas.app.R
import posadas.app.datos.Pasos
import posadas.app.datos.Repositorio
import posadas.app.datos.Sincronizar
import posadas.juego.Destino
import posadas.juego.Evento
import java.util.concurrent.TimeUnit

/**
 * Cada 15 minutos (GDD 19.3): pone la posada al día (noches) e importa carreras de Health Connect.
 * Si llega una carrera con la app cerrada, un aviso: «Tu carrera ya está en la posada».
 */
class CarrerasWorker(contexto: Context, params: WorkerParameters) : CoroutineWorker(contexto, params) {
    override suspend fun doWork(): Result {
        val repo = Repositorio.de(applicationContext)
        if (repo.partida.value == null) repo.cargar()
        if (repo.partida.value == null) return Result.success()
        repo.avanzar { p -> if (p == null) null to Unit else Pasos.alDia(p).first to Unit }
        val ev = runCatching { Sincronizar.importar(applicationContext) }.getOrDefault(emptyList())
        if (ev.any { it is Evento.CarreraContada }) avisar(applicationContext, ev)
        // Con sesión: sube lo mío, baja lo suyo y, si ha corrido o me ha dejado algo, un aviso.
        val s = runCatching { posadas.app.datos.Nube.sincronizar(applicationContext) }.getOrNull()
        if (s != null) posadas.app.ui.Avisos.social(s, repo.partida.value)?.let { avisarDeElla(applicationContext, it) }
        return Result.success()
    }

    companion object {
        private const val NOMBRE = "carreras"
        const val CANAL = "carreras"
        const val CANAL_ELLA = "la_otra"

        fun programar(contexto: Context) {
            val req = PeriodicWorkRequestBuilder<CarrerasWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(contexto).enqueueUniquePeriodicWork(NOMBRE, ExistingPeriodicWorkPolicy.KEEP, req)
        }

        /** Pruebas: la misma tarea una vez, dentro de 20 s, para probarla con la app cerrada. */
        fun probar(contexto: Context) {
            val req = androidx.work.OneTimeWorkRequestBuilder<CarrerasWorker>().setInitialDelay(20, TimeUnit.SECONDS).build()
            WorkManager.getInstance(contexto).enqueue(req)
        }

        fun crearCanal(contexto: Context) {
            val canal = NotificationChannel(CANAL, "Carreras y llegadas", NotificationManager.IMPORTANCE_DEFAULT)
            canal.description = "Cuando una carrera llega a la posada"
            val ella = NotificationChannel(CANAL_ELLA, "La otra posada", NotificationManager.IMPORTANCE_DEFAULT)
            ella.description = "Cuando la otra sale a correr o te deja una pegatina"
            contexto.getSystemService(NotificationManager::class.java).createNotificationChannels(listOf(canal, ella))
        }

        /** Un aviso de lo que ha hecho la otra (GDD §11): una frase, sin insistir. */
        fun avisarDeElla(contexto: Context, texto: String) {
            if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val abrir = PendingIntent.getActivity(
                contexto, 1, Intent(contexto, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
            val n = NotificationCompat.Builder(contexto, CANAL_ELLA)
                .setSmallIcon(R.drawable.ic_aviso)
                .setContentTitle("Desde la otra posada")
                .setContentText(texto)
                .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
                .setContentIntent(abrir)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(contexto).notify(7_001, n)
        }

        /** Un aviso por carrera (GDD §11). Nunca culpa ni prisa. */
        fun avisar(contexto: Context, ev: List<Evento>) {
            if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val llegada = ev.filterIsInstance<Evento.Llegada>().firstOrNull()
            val km = ev.filterIsInstance<Evento.CarreraContada>().sumOf { it.kmContados }
            val texto = when (llegada?.destino) {
                Destino.BANCO -> "${llegada.huesped.nombre} llama a la puerta."
                Destino.DE_PASO -> "${llegada.huesped.nombre} pasará la noche en la butaca."
                else -> "${if (km > 0) "Tu cordón avanza ${posadas.app.ui.Avisos.km(km)} km." else "Salida guardada en Carreras."}"
            }
            val abrir = PendingIntent.getActivity(
                contexto, 0, Intent(contexto, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
            val n = NotificationCompat.Builder(contexto, CANAL)
                .setSmallIcon(R.drawable.ic_aviso)
                .setContentTitle("Tu carrera ya está en la posada")
                .setContentText(texto)
                .setContentIntent(abrir)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(contexto).notify(ev.filterIsInstance<Evento.CarreraContada>().first().runId.hashCode(), n)
        }
    }
}
