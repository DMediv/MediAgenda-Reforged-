package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsNotificacionesModelo
import com.example.mediagendareforged.vista.NotificacionesActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsNotificacionesPresentador(private val vista: NotificacionesActivity) {

    private val modelo = clsNotificacionesModelo()

    fun cargarNotificaciones() {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerNotificaciones()
            val datos = resultado.data
            if (resultado.status == retrofitCliente.EXITO && datos != null && datos.noLeidas > 0) {
                modelo.marcarLeidas()
            }

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when {
                    resultado.status == retrofitCliente.EXITO && datos != null -> {
                        if (datos.notificaciones.isEmpty()) vista.mostrarVacio(resultado.message)
                        else vista.mostrarNotificaciones(datos.notificaciones)
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }

    fun fechaVisible(fecha: String): String {
        if (fecha.length < 16) return fecha
        return "${fecha.substring(8, 10)}/${fecha.substring(5, 7)}/${fecha.substring(0, 4)} · ${fecha.substring(11, 16)}"
    }

    fun seleccionar(idCita: Int?) {
        if (idCita == null || idCita == 0) return
        when (retrofitCliente.rol) {
            "paciente" -> vista.abrirDetallePaciente(idCita)
            "medico" -> vista.abrirDetalleMedico(idCita)
        }
    }
}
