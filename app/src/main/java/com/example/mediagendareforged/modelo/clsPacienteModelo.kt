package com.example.mediagendareforged.modelo

import com.example.mediagendareforged.conexion.retrofitCliente

class clsPacienteModelo {

    suspend fun obtenerPerfil(): dataRespuesta<dataPerfil> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerPerfil()
        }
    }

    suspend fun obtenerMisCitas(tipo: String, estado: String? = null): dataRespuesta<List<dataCita>> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerMisCitas(tipo, estado)
        }
    }

    suspend fun actualizarPerfil(datos: dataPerfilPeticion): dataRespuesta<Any> {
        return retrofitCliente.llamar {
            retrofitCliente.api.actualizarPerfil(datos)
        }
    }

    suspend fun obtenerEspecialidades(): dataRespuesta<List<dataEspecialidad>> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerEspecialidades()
        }
    }

    suspend fun obtenerMedicos(): dataRespuesta<List<dataMedico>> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerMedicos()
        }
    }

    // mes: "2026-12"
    suspend fun obtenerDiasDisponibles(idMedico: Int, mes: String): dataRespuesta<dataDiasMes> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerDiasDisponibles(idMedico, mes)
        }
    }

    // fecha: "2026-12-01"
    suspend fun obtenerHorariosDisponibles(idMedico: Int, fecha: String): dataRespuesta<dataHorariosDia> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerHorariosDisponibles(idMedico, fecha)
        }
    }

    // hora: "09:30"
    suspend fun agendarCita(idMedico: Int, fecha: String, hora: String): dataRespuesta<dataCita> {
        return retrofitCliente.llamar {
            retrofitCliente.api.agendarCita(dataAgendarPeticion(idMedico, fecha, hora))
        }
    }

    suspend fun reprogramarCita(idCita: Int, fecha: String, hora: String): dataRespuesta<dataCita> {
        return retrofitCliente.llamar {
            retrofitCliente.api.reprogramarCita(dataReprogramarPeticion(idCita = idCita, fecha = fecha, hora = hora))
        }
    }

    suspend fun obtenerDetalleCita(idCita: Int): dataRespuesta<dataCita> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerDetalleCita(idCita)
        }
    }

    suspend fun cancelarCita(idCita: Int): dataRespuesta<Any> {
        return retrofitCliente.llamar {
            retrofitCliente.api.cancelarCita(dataCancelarPeticion(idCita = idCita))
        }
    }

    suspend fun obtenerCodigoPostal(cp: String): dataRespuesta<dataCodigoPostal> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerCodigoPostal(cp)
        }
    }

    suspend fun completarRegistro(datos: dataCompletarRegistroPeticion): dataRespuesta<dataRegistroCompleto> {
        return retrofitCliente.llamar {
            retrofitCliente.api.completarRegistro(datos)
        }
    }

    suspend fun obtenerDatosMedicos(): dataRespuesta<dataHistorialMedico> {
        return retrofitCliente.llamar {
            retrofitCliente.api.obtenerDatosMedicos()
        }
    }

    suspend fun actualizarDatosMedicos(datos: dataDatosMedicosPeticion): dataRespuesta<Any> {
        return retrofitCliente.llamar {
            retrofitCliente.api.actualizarDatosMedicos(datos)
        }
    }



}