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

    private var cpPedido = ""          // v12: descarta respuestas de un C.P. que ya se cambió
    private var cpEncontrado = false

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
                        // v12: trae estado, municipio y colonias del C.P. guardado
                        buscarCodigoPostal(p.codigoPostal, p.colonia)
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarErrorYCerrar(resultado.message)
                }
            }
        }
    }

    // v12: con 5 dígitos llena estado, municipio y la lista de colonias.
    // coloniaElegida: la colonia guardada, para dejarla seleccionada al cargar.
    fun buscarCodigoPostal(cp: String, coloniaElegida: String = "") {
        val limpio = cp.trim()
        if (clsValidaciones.validarCodigoPostal(limpio) != null) {
            cpPedido = ""
            cpEncontrado = false
            vista.limpiarCodigoPostal()
            return
        }
        if (limpio == cpPedido) return
        cpPedido = limpio
        cpEncontrado = false

        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerCodigoPostal(limpio)
            withContext(Dispatchers.Main) {
                if (limpio != cpPedido) return@withContext
                val datos = resultado.data
                when {
                    resultado.status == retrofitCliente.EXITO && datos != null -> {
                        cpEncontrado = true
                        vista.mostrarCodigoPostal(datos.municipio, datos.estado, datos.colonias, coloniaElegida)
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> { cpPedido = ""; vista.abrirSinConexion() }
                    else -> vista.mostrarErrorCodigoPostal(resultado.message)
                }
            }
        }
    }

    fun guardar(
        nombres: String, apellidos: String, fechaNacimiento: String, genero: String,
        telefono: String, codigoPostal: String, colonia: String, calle: String,
        numero: String, correo: String
    ) {
        val correoLimpio = correo.trim().lowercase()

        val errorNombres = clsValidaciones.validarTexto(nombres, 60)
        val errorApellidos = clsValidaciones.validarTexto(apellidos, 80)
        val errorFecha = clsValidaciones.validarFechaNacimiento(fechaNacimiento)
        val errorGenero = clsValidaciones.validarObligatorio(genero)
        val errorTelefono = clsValidaciones.validarTelefono(telefono)
        val errorCodigoPostal = clsValidaciones.validarCodigoPostal(codigoPostal)
            ?: if (!cpEncontrado) "Escribe un código postal válido para llenar el estado y el municipio." else null
        val errorColonia = clsValidaciones.validarObligatorio(colonia)
        val errorCalle = clsValidaciones.validarTexto(calle, 80)
        val errorNumero = clsValidaciones.validarNumeroDomicilio(numero)
        val errorCorreo = clsValidaciones.validarCorreo(correoLimpio)

        vista.mostrarErrores(
            errorNombres, errorApellidos, errorFecha, errorGenero, errorTelefono,
            errorCodigoPostal, errorColonia, errorCalle, errorNumero, errorCorreo
        )
        val hayErrores = listOf(
            errorNombres, errorApellidos, errorFecha, errorGenero, errorTelefono,
            errorCodigoPostal, errorColonia, errorCalle, errorNumero, errorCorreo
        ).any { it != null }
        if (hayErrores) {
            if (!cpEncontrado && clsValidaciones.validarCodigoPostal(codigoPostal) == null) {
                cpPedido = ""
                buscarCodigoPostal(codigoPostal, colonia)
            }
            return
        }

        val datos = dataPerfilPeticion(
            nombres = nombres.trim(),
            apellidos = apellidos.trim(),
            fechaNacimiento = fechaNacimiento,
            genero = genero,
            telefono = telefono.trim(),
            codigoPostal = codigoPostal.trim(),
            calle = calle.trim(),
            numero = numero.trim().uppercase(),
            colonia = colonia,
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
                    resultado.message.contains("correo", ignoreCase = true) -> vista.mostrarErrorCorreo(resultado.message)
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }
}
