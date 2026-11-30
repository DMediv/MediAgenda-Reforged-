package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.vista.InformacionPersonalActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsInformacionPersonalPresentador(private val vista: InformacionPersonalActivity) {

    private val modelo = clsPacienteModelo()

    fun cargarPerfil() {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerPerfil()

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                val p = resultado.data

                when {
                    resultado.status == retrofitCliente.EXITO && p != null -> {
                        vista.mostrarPerfil(
                            "${p.nombres} ${p.apellidos}",
                            p.usuario,
                            clsFechas.fechaCompleta(p.fechaNacimiento),
                            p.genero,
                            p.telefono,
                            "${p.direccion}, ${p.ciudad}, ${p.estado}, C.P. ${p.codigoPostal}",
                            p.correo
                        )
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }
}
