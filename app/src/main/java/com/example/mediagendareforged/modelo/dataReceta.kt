package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataReceta(
    @SerializedName("medicamento") val medicamento: String = "",
    @SerializedName("dosis") val dosis: String = "",
    @SerializedName("via") val via: String = "",
    @SerializedName("frecuencia") val frecuencia: String = "",
    @SerializedName("duracion") val duracion: String = "",
    @SerializedName("indicaciones") val indicaciones: String = ""
)
