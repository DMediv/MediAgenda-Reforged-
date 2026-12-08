package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataCancelarCitasPeticion(
    @SerializedName("fecha") val fecha: String = "",
    @SerializedName("ids") val ids: List<Int> = emptyList(),
    @SerializedName("motivo") val motivo: String = ""
)
