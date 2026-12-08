package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataCita(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("fecha") val fecha: String = "",
    @SerializedName("hora") val hora: String = "",
    @SerializedName("estado") val estado: String = "",
    @SerializedName("cancelada_por") val canceladaPor: String? = null,
    @SerializedName("id_paciente") val idPaciente: Int = 0,
    @SerializedName("paciente") val paciente: String = "",
    @SerializedName("id_medico") val idMedico: Int = 0,
    @SerializedName("medico") val medico: String = "",
    @SerializedName("especialidad") val especialidad: String = "",
    @SerializedName("consultorio") val consultorio: String = "",
    @SerializedName("ubicacion") val ubicacion: String = "",
    @SerializedName("puede_cancelar") val puedeCancelar: Boolean? = null,
    @SerializedName("puede_reprogramar") val puedeReprogramar: Boolean? = null,
    @SerializedName("consulta") val consulta: dataConsulta? = null,
    @SerializedName("asistencia") val asistencia: String? = null,
    @SerializedName("motivo_cancelacion") val motivoCancelacion: String? = null
) {
    fun noAsistio(): Boolean = asistencia == ESTADO_NO_ASISTIO && estado != ESTADO_CANCELADA

    fun estadoVisible(): String = if (noAsistio()) ESTADO_NO_ASISTIO else estado

    fun cancelable(): Boolean =
        (estado == ESTADO_AGENDADA || estado == ESTADO_REPROGRAMADA) && asistencia.isNullOrEmpty()

    companion object {
        const val ESTADO_AGENDADA = "Agendada"
        const val ESTADO_REPROGRAMADA = "Reprogramada"
        const val ESTADO_CANCELADA = "Cancelada"
        const val ESTADO_NO_ASISTIO = "No asistió"
    }
}

