package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.modelo.dataDatosMedicosPeticion
import com.example.mediagendareforged.vista.EditarDatosMedicosActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// v12: completar o editar los datos médicos desde «Información personal»
class clsEditarDatosMedicosPresentador(private val vista: EditarDatosMedicosActivity) {

    private val modelo = clsPacienteModelo()

    fun cargarDatos() {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerDatosMedicos()

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when (resultado.status) {
                    // data null = el paciente omitió la etapa 3: el formulario queda vacío
                    retrofitCliente.EXITO -> vista.llenarFormulario(resultado.data)
                    retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarErrorYCerrar(resultado.message)
                }
            }
        }
    }

    fun guardar(
        tipoSangre: String, peso: String, estatura: String,
        alergias: String, enfermedades: String, medicamentos: String,
        cirugias: String, antecedentes: String, tabaquismo: String, alcohol: String
    ) {
        val errores = clsValidaciones.validarDatosMedicos(
            tipoSangre, peso, estatura, alergias, enfermedades, medicamentos,
            cirugias, antecedentes, tabaquismo, alcohol
        )
        vista.mostrarErrores(errores)
        if (errores.any { it != null }) return

        val datos = dataDatosMedicosPeticion(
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

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.actualizarDatosMedicos(datos)
            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when (resultado.status) {
                    retrofitCliente.EXITO -> vista.cambiosGuardados(resultado.message)
                    retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarAviso(resultado.message)
                }
            }
        }
    }
}
