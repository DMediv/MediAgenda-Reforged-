package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.vista.DetalleCitaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsDetalleCitaPresentador(private val vista: DetalleCitaActivity) {

    companion object {
        const val ESTADO_AGENDADA = "Agendada"
        const val ESTADO_REPROGRAMADA = "Reprogramada"
        const val ESTADO_CANCELADA = "Cancelada"
    }

    private val modelo = clsPacienteModelo()

    fun cargarDetalle(idCita: Int) {
        if (idCita == 0) {
            vista.mostrarErrorYCerrar("La cita no existe.")
            return
        }

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.obtenerDetalleCita(idCita)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                val cita = resultado.data

                when {
                    resultado.status == retrofitCliente.EXITO && cita != null -> {
                        vista.mostrarCita(
                            cita.medico,
                            cita.especialidad,
                            clsFechas.fechaLarga(cita.fecha),
                            clsFechas.rangoHora(cita.hora),
                            cita.consultorio,
                            cita.ubicacion,
                            cita.estadoVisible()
                        )

                        val activa = (cita.estado == ESTADO_AGENDADA || cita.estado == ESTADO_REPROGRAMADA) &&
                            !cita.noAsistio()
                        vista.mostrarAcciones(
                            activa,
                            cita.puedeReprogramar == true,
                            cita.puedeCancelar == true,
                            cita.estado == ESTADO_REPROGRAMADA,
                            cita.estado == ESTADO_CANCELADA && cita.canceladaPor == "medico",
                            cita.motivoCancelacion.orEmpty(),
                            cita.noAsistio()
                        )

                        val consulta = cita.consulta
                        if (consulta == null) {
                            vista.ocultarConsulta()
                        } else {
                            vista.mostrarConsulta(
                                consulta.diagnostico,
                                consulta.enfermedades.joinToString("\n") { "• $it" },
                                consulta.tratamiento.map { receta ->
                                    val detalle = listOf(receta.dosis, receta.via, receta.frecuencia, receta.duracion)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · ")
                                    val texto = if (receta.indicaciones.isBlank()) detalle
                                    else "$detalle\n${receta.indicaciones}"
                                    Pair(receta.medicamento, texto)
                                }
                            )
                        }

                        vista.prepararDialogo("${clsFechas.fechaCorta(cita.fecha)}, ${cita.hora}", cita.medico)
                        vista.prepararReprogramar(
                            cita.idMedico, cita.medico, cita.especialidad,
                            cita.consultorio, cita.ubicacion
                        )

                    }
                    resultado.status == retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    resultado.status == retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> vista.mostrarErrorYCerrar(resultado.message)   // p. ej. 404
                }
            }
        }
    }

    fun cancelarCita(idCita: Int) {
        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.IO).launch {
            val resultado = modelo.cancelarCita(idCita)

            withContext(Dispatchers.Main) {
                vista.mostrarCargando(false)
                when (resultado.status) {
                    retrofitCliente.EXITO -> vista.citaCancelada(resultado.message)
                    retrofitCliente.SESION_EXPIRADA -> vista.abrirSesionExpirada()
                    retrofitCliente.SIN_CONEXION -> vista.abrirSinConexion()
                    else -> {
                        vista.mostrarAviso(resultado.message)
                        cargarDetalle(idCita)
                    }
                }
            }
        }
    }
}

