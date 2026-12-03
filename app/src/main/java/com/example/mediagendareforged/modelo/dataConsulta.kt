package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataConsulta(
    @SerializedName("diagnostico") val diagnostico: String = "",
    @SerializedName("enfermedades") val enfermedades: List<String> = emptyList(),
    @SerializedName("tratamiento") val tratamiento: List<dataReceta> = emptyList(),
    @SerializedName("actualizado") val actualizado: String? = null
)

