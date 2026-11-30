package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsAutentificacionModelo
import com.example.mediagendareforged.modelo.dataRestablecerPeticion
import com.example.mediagendareforged.vista.RecuperarContrasenaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsRecuperarContrasenaPresentador(private val vista: RecuperarContrasenaActivity) {

    private val modelo = clsAutentificacionModelo()

    private var correo = ""
    private var codigo = ""

    // ---------- Paso 1 (A7): correo ----------
    fun enviarCodigo(correoEscrito: String) {
        val correoLimpio = correoEscrito.trim().lowercase()
        val error = clsValidaciones.validarCorreo(correoLimpio)
        vista.mostrarErrorCorreo(error)
        if (error != null) return

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.solicitarCodigo(correoLimpio)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when (resultado.status) {
                    retrofitCliente.EXITO -> {
                        correo = correoLimpio
                        vista.mostrarAviso(resultado.message)
                        vista.prepararCodigo(correo)
                        vista.mostrarPaso(1)
                    }
                    retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarErrorCorreo(resultado.message)
                }
            }
        }
    }

    fun verificarCodigo(codigoEscrito: String) {
        if (!Regex("^[0-9]{6}$").matches(codigoEscrito)) {
            vista.mostrarErrorCodigo("Escribe los 6 dígitos del código.")
            return
        }
        vista.mostrarErrorCodigo(null)

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.verificarCodigo(correo, codigoEscrito)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when (resultado.status) {
                    retrofitCliente.EXITO -> {
                        codigo = codigoEscrito
                        vista.mostrarPaso(2)
                    }
                    retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> {
                        vista.mostrarErrorCodigo(resultado.message)
                        vista.limpiarCodigo()
                    }
                }
            }
        }
    }

    fun reenviarCodigo() {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.solicitarCodigo(correo)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when (resultado.status) {
                    retrofitCliente.EXITO -> {
                        vista.mostrarErrorCodigo(null)
                        vista.limpiarCodigo()
                        vista.mostrarAviso(resultado.message)
                    }
                    retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }

    fun guardarContrasena(contrasena: String, confirmacion: String) {
        val errorContrasena = clsValidaciones.validarContrasena(contrasena)
        val errorConfirmacion = clsValidaciones.validarConfirmacion(contrasena, confirmacion)
        vista.mostrarErroresContrasena(errorContrasena, errorConfirmacion)
        if (errorContrasena != null || errorConfirmacion != null) return

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val peticion = dataRestablecerPeticion(correo, codigo, contrasena, confirmacion)
            val resultado = modelo.restablecerContrasena(peticion)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when {
                    resultado.status == retrofitCliente.EXITO -> vista.contrasenaGuardada(resultado.message)
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    // El código venció mientras escribía: regresa al paso 2 para pedir otro
                    resultado.message.contains("código") -> {
                        vista.mostrarPaso(1)
                        vista.limpiarCodigo()
                        vista.mostrarErrorCodigo(resultado.message)
                    }
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }

    fun anterior(pasoActual: Int) {
        if (pasoActual > 0) vista.mostrarPaso(pasoActual - 1) else vista.cerrar()
    }
}
