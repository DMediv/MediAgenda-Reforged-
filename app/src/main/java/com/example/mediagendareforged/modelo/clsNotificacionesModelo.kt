package com.example.mediagendareforged.modelo

import com.example.mediagendareforged.conexion.retrofitCliente

class clsNotificacionesModelo {

    suspend fun registrarDispositivo(tokenFcm: String): dataRespuesta<Any> {
        return retrofitCliente.llamar {
            retrofitCliente.api.registrarDispositivo(dataDispositivoPeticion(tokenFcm))
        }
    }

    suspend fun obtenerNotificaciones(): dataRespuesta<dataNotificaciones> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerNotificaciones()
        }
    }

    suspend fun marcarLeidas(idNotificacion: Int? = null): dataRespuesta<Any> {
        return retrofitCliente.llamar {
            retrofitCliente.api.actualizarNotificaciones(dataLeerNotificacionPeticion(idNotificacion))
        }
    }
}
