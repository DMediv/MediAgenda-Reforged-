package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsAutentificacionModelo
import com.example.mediagendareforged.modelo.dataRegistroPeticion
import com.example.mediagendareforged.vista.RegistroActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// v12: crear cuenta solo con correo, usuario y contraseña (como MediAgenda Web).
// Después el paciente inicia sesión y completa su registro.
class clsRegistroPresentador(private val vista: RegistroActivity) {

    private val modelo = clsAutentificacionModelo()

    fun crearCuenta(correo: String, usuario: String, contrasena: String, confirmacion: String) {
        val correoLimpio = correo.trim().lowercase()
        val usuarioLimpio = usuario.trim()

        val errorCorreo = clsValidaciones.validarCorreo(correoLimpio)
        val errorUsuario = clsValidaciones.validarUsuario(usuarioLimpio)
        val errorContrasena = clsValidaciones.validarContrasena(contrasena)
        val errorConfirmacion = clsValidaciones.validarConfirmacion(contrasena, confirmacion)

        vista.mostrarErrores(errorCorreo, errorUsuario, errorContrasena, errorConfirmacion)
        if (listOf(errorCorreo, errorUsuario, errorContrasena, errorConfirmacion).any { it != null }) return

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            // 1. ¿El correo y el usuario están libres? (mensaje en el campo correspondiente)
            val correoLibre = modelo.verificarCorreo(correoLimpio)
            val usuarioLibre = if (correoLibre.status == retrofitCliente.EXITO) modelo.verificarUsuario(usuarioLimpio) else null

            val problema = when {
                correoLibre.status == retrofitCliente.SIN_CONEXION || usuarioLibre?.status == retrofitCliente.SIN_CONEXION -> "sin_conexion"
                correoLibre.status != retrofitCliente.EXITO -> "aviso"
                correoLibre.data?.disponible != true -> "correo"
                usuarioLibre?.status != retrofitCliente.EXITO -> "aviso"
                usuarioLibre?.data?.disponible != true -> "usuario"
                else -> null
            }
            if (problema != null) {
                withContext(Dispatchers.Main) {
                    vista.mostrarCargando(false)
                    when (problema) {
                        "sin_conexion" -> vista.abrirSinConexion()
                        "correo" -> vista.mostrarErrorCorreo(correoLibre.message)
                        "usuario" -> vista.mostrarErrorUsuario(usuarioLibre?.message ?: "")
                        else -> vista.mostrarAviso(usuarioLibre?.message ?: correoLibre.message)
                    }
                }
                return@launch
            }

            // 2. Crear la cuenta
            val resultado = modelo.registrarPaciente(
                dataRegistroPeticion(correoLimpio, usuarioLimpio, contrasena, confirmacion)
            )
            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when (resultado.status) {
                    retrofitCliente.EXITO -> vista.cuentaCreada(resultado.message)
                    retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }
}
