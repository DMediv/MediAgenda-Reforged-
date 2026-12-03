package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataRegistroCompleto(
    @SerializedName("id_paciente") val idPaciente: Int = 0,
    @SerializedName("nombre") val nombre: String = ""
)
