package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsAutentificacionModelo
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.modelo.dataCompletarRegistroPeticion
import com.example.mediagendareforged.vista.CompletarRegistroActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class clsCompletarRegistroPresentador(private val vista: CompletarRegistroActivity) {

    private val modeloPaciente = clsPacienteModelo()
    private val modeloAutentificacion = clsAutentificacionModelo()

    private var datos = dataCompletarRegistroPeticion()
    private var cpPedido = ""          // descarta respuestas de un C.P. que ya se cambió
    private var cpEncontrado = false   // true cuando el C.P. existe en el catálogo

    fun validarEtapa1(nombres: String, apellidos: String, fechaNacimiento: String, genero: String) {
        val errorNombres = clsValidaciones.validarTexto(nombres, 60)
        val errorApellidos = clsValidaciones.validarTexto(apellidos, 80)
        val errorFecha = clsValidaciones.validarFechaNacimiento(fechaNacimiento)
        val errorGenero = clsValidaciones.validarObligatorio(genero)

        vista.mostrarErroresEtapa1(errorNombres, errorApellidos, errorFecha, errorGenero)
        if (hayErrores(errorNombres, errorApellidos, errorFecha, errorGenero)) return

        datos = datos.copy(
            nombres = nombres.trim(),
            apellidos = apellidos.trim(),
            fechaNacimiento = fechaNacimiento,
            genero = genero
        )
        vista.mostrarEtapa(1)
    }

    // Se llama cada vez que cambia el C.P.; solo consulta la API con 5 dígitos.
    fun buscarCodigoPostal(cp: String) {
        val limpio = cp.trim()
        if (clsValidaciones.validarCodigoPostal(limpio) != null) {
            cpPedido = ""
            cpEncontrado = false
            vista.limpiarCodigoPostal()
            return
        }
        if (limpio == cpPedido) return   // ya se pidió (o ya se encontró) este C.P.
        cpPedido = limpio
        cpEncontrado = false

        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modeloPaciente.obtenerCodigoPostal(limpio)
            withContext(Dispatchers.Main) {
                if (limpio != cpPedido) return@withContext   // el paciente ya escribió otro C.P.
                val cp = resultado.data
                when {
                    resultado.status == retrofitCliente.EXITO && cp != null -> {
                        cpEncontrado = true
                        vista.mostrarCodigoPostal(cp.municipio, cp.estado, cp.colonias)
                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> { cpPedido = ""; vista.abrirSinConexion() }
                    else -> vista.mostrarErrorCodigoPostal(resultado.message)
                }
            }
        }
    }

    fun validarEtapa2(telefono: String, codigoPostal: String, colonia: String, calle: String, numero: String) {
        val errorTelefono = clsValidaciones.validarTelefono(telefono)
        val errorCodigoPostal = clsValidaciones.validarCodigoPostal(codigoPostal)
            ?: if (!cpEncontrado) "Escribe un código postal válido para llenar el estado y el municipio." else null
        if (errorCodigoPostal != null && clsValidaciones.validarCodigoPostal(codigoPostal) == null) {
            cpPedido = ""                      // p. ej. no hubo conexión: se vuelve a consultar
            buscarCodigoPostal(codigoPostal)
        }
        val errorColonia = clsValidaciones.validarObligatorio(colonia)
        val errorCalle = clsValidaciones.validarTexto(calle, 80)
        val errorNumero = clsValidaciones.validarNumeroDomicilio(numero)

        vista.mostrarErroresEtapa2(errorTelefono, errorCodigoPostal, errorColonia, errorCalle, errorNumero)
        if (hayErrores(errorTelefono, errorCodigoPostal, errorColonia, errorCalle, errorNumero)) return

        datos = datos.copy(
            telefono = telefono.trim(),
            codigoPostal = codigoPostal.trim(),
            colonia = colonia,
            calle = calle.trim(),
            numero = numero.trim().uppercase()
        )
        vista.mostrarEtapa(2)
    }

    // Etapa 3 omitida: se guarda el registro sin datos médicos
    fun omitirDatosMedicos() {
        enviar(datos.copy(incluirDatosMedicos = false))
    }

    fun terminar(
        tipoSangre: String, peso: String, estatura: String,
        alergias: String, enfermedades: String, medicamentos: String,
        cirugias: String, antecedentes: String, tabaquismo: String, alcohol: String
    ) {
        val errores = clsValidaciones.validarDatosMedicos(
            tipoSangre, peso, estatura, alergias, enfermedades, medicamentos,
            cirugias, antecedentes, tabaquismo, alcohol
        )
        vista.mostrarErroresEtapa3(errores)
        if (errores.any { it != null }) return

        enviar(
            datos.copy(
                incluirDatosMedicos = true,
                tipoSangre = tipoSangre,
                peso = clsValidaciones.aDecimal(peso),
                estatura = clsValidaciones.aDecimal(estatura),
                alergias = alergias.trim(),
                enfermedadesCronicas = enfermedades.trim(),
                medicamentosActuales = medicamentos.trim(),
                cirugiasPrevias = cirugias.trim(),
                antecedentesFamiliares = antecedentes.trim(),
                tabaquismo = tabaquismo,
                consumoAlcohol = alcohol
            )
        )
    }

    private fun enviar(peticion: dataCompletarRegistroPeticion) {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modeloPaciente.completarRegistro(peticion)
            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                val registro = resultado.data
                when {
                    resultado.status == retrofitCliente.EXITO && registro != null -> vista.abrirPanel(registro.nombre)
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }

    // En la etapa 1, «Atrás» cierra la sesión y regresa al inicio de sesión
    fun anterior(etapaActual: Int) {
        if (etapaActual > 0) {
            vista.mostrarEtapa(etapaActual - 1)
            return
        }
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            modeloAutentificacion.cerrarSesion()
            withContext(Dispatchers.Main) { vista.cerrar() }
        }
    }

    private fun hayErrores(vararg errores: String?): Boolean = errores.any { it != null }
}
