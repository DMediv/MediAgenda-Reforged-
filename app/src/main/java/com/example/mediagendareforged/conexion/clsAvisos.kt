package com.example.mediagendareforged.conexion
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.mediagendareforged.R
import com.example.mediagendareforged.vista.LoginActivity
import com.example.mediagendareforged.vista.NotificacionesActivity

object clsAvisos {

    const val CANAL_CITAS = "citas"

    fun crearCanal(contexto: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            CANAL_CITAS,
            contexto.getString(R.string.canal_citas_nombre),
            NotificationManager.IMPORTANCE_HIGH
        )
        canal.description = contexto.getString(R.string.canal_citas_descripcion)
        contexto.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun mostrar(contexto: Context, titulo: String, mensaje: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val destino = if (retrofitCliente.token.isNotEmpty()) NotificacionesActivity::class.java
        else LoginActivity::class.java
        val intent = Intent(contexto, destino)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        val alTocar = PendingIntent.getActivity(
            contexto, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val aviso = NotificationCompat.Builder(contexto, CANAL_CITAS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(contexto.getColor(R.color.azul_primario))
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(alTocar)
            .build()

        NotificationManagerCompat.from(contexto).notify(System.currentTimeMillis().toInt(), aviso)
    }
}
