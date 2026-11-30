package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.modelo.dataPerfilPeticion
import com.example.mediagendareforged.vista.EditarInformacionActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsEditarInformacionPresentador(private val vista: EditarInformacionActivity) {

    private val modelo = clsPacienteModelo()

    // Llena el formulario con lo que está guardado
    fun cargarPerfil() {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerPerfil()

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                val p = resultado.data

                when {
                    resultado.status == retrofitCliente.EXITO && p != null -> {
                        vista.llenarFormulario(p, clsFechas.fechaNumerica(p.fechaNacimiento))
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarErrorYCerrar(resultado.message)
                }
            }
        }
    }

    // Mismas validaciones que los pasos 1 y 2 del registro
    fun guardar(
        nombres: String, apellidos: String, fechaNacimiento: String, genero: String,
        telefono: String, codigoPostal: String, ciudad: String, estado: String,
        direccion: String, correo: String
    ) {
        val correoLimpio = correo.trim().lowercase()

        val errorNombres = clsValidaciones.validarTexto(nombres, 60)
        val errorApellidos = clsValidaciones.validarTexto(apellidos, 80)
        val errorFecha = clsValidaciones.validarFechaNacimiento(fechaNacimiento)
        val errorGenero = clsValidaciones.validarObligatorio(genero)
        val errorTelefono = clsValidaciones.validarTelefono(telefono)
        val errorCodigoPostal = clsValidaciones.validarCodigoPostal(codigoPostal)
        val errorCiudad = clsValidaciones.validarTexto(ciudad, 60)
        val errorEstado = clsValidaciones.validarTexto(estado, 60)
        val errorDireccion = clsValidaciones.validarTexto(direccion, 150)
        val errorCorreo = clsValidaciones.validarCorreo(correoLimpio)

        vista.mostrarErrores(
            errorNombres, errorApellidos, errorFecha, errorGenero, errorTelefono,
            errorCodigoPostal, errorCiudad, errorEstado, errorDireccion, errorCorreo
        )
        val hayErrores = listOf(
            errorNombres, errorApellidos, errorFecha, errorGenero, errorTelefono,
            errorCodigoPostal, errorCiudad, errorEstado, errorDireccion, errorCorreo
        ).any { it != null }
        if (hayErrores) return

        val datos = dataPerfilPeticion(
            nombres = nombres.trim(),
            apellidos = apellidos.trim(),
            fechaNacimiento = fechaNacimiento,
            genero = genero,
            telefono = telefono.trim(),
            codigoPostal = codigoPostal.trim(),
            ciudad = ciudad.trim(),
            estado = estado.trim(),
            direccion = direccion.trim(),
            correo = correoLimpio
        )

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.actualizarPerfil(datos)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when {
                    resultado.status == retrofitCliente.EXITO -> vista.cambiosGuardados(resultado.message)
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    // «Este correo ya está registrado.» va debajo del campo, como en el registro
                    resultado.message.contains("correo", ignoreCase = true) -> vista.mostrarErrorCorreo(resultado.message)
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }
}