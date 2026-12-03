package com.example.mediagendareforged.conexion
import com.example.mediagendareforged.modelo.clsNotificacionesModelo
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


object clsDispositivo {

    @Suppress("DEPRECATION")
    fun obtenerToken(alTerminar: (String?) -> Unit) {
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token -> alTerminar(token) }
                .addOnFailureListener { alTerminar(null) }
        } catch (e: Exception) {
            alTerminar(null)
        }
    }

    fun registrar() {
        if (retrofitCliente.token.isEmpty()) return
        obtenerToken { tokenFcm ->
            if (tokenFcm != null) {
                CoroutineScope(Dispatchers.IO).launch {
                    clsNotificacionesModelo().registrarDispositivo(tokenFcm)
                }
            }
        }
    }
}
