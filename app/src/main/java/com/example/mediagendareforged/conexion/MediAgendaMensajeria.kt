package com.example.mediagendareforged.conexion

import com.example.mediagendareforged.R
import com.example.mediagendareforged.modelo.clsNotificacionesModelo
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class MediAgendaMensajeria : FirebaseMessagingService() {

    override fun onMessageReceived(mensaje: RemoteMessage) {
        val texto = mensaje.notification?.body ?: return
        val titulo = mensaje.notification?.title ?: getString(R.string.app_name)
        clsAvisos.mostrar(this, titulo, texto)
    }

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun onNewToken(token: String) {
        if (retrofitCliente.token.isEmpty()) return
        CoroutineScope(Dispatchers.IO).launch {
            clsNotificacionesModelo().registrarDispositivo(token)
        }
    }
}
