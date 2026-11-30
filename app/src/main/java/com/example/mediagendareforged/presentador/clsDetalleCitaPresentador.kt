package com.example.mediagendareforged.presentador

import com.example.mediagendareforged.conexion.retrofitCliente
import com.example.mediagendareforged.modelo.clsPacienteModelo
import com.example.mediagendareforged.vista.DetalleCitaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsDetalleCitaPresentador(private val vista: DetalleCitaActivity) {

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
                            cita.estado
                        )

                        // Botones: solo para citas activas. La API dice si se pueden usar AHORA
                        val activa = cita.estado == "Programada" || cita.estado == "Reprogramada"
                        vista.mostrarAcciones(
                            activa,
                            cita.puedeReprogramar == true,
                            cita.puedeCancelar == true,
                            cita.estado == "Reprogramada"
                        )

                        // Texto corto para el diálogo de cancelación: "vie 27 nov, 10:30"
                        vista.prepararDialogo("${clsFechas.fechaCorta(cita.fecha)}, ${cita.hora}", cita.medico)
                        // Datos que necesita "Reprogramar" para abrir Agendar cita en el paso 2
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
                        // p. ej. "Ya no puedes cancelar esta cita porque faltan menos de 3 horas."
                        vista.mostrarAviso(resultado.message)
                        cargarDetalle(idCita)                      // actualiza estado y botones
                    }
                }
            }
        }
    }
}
