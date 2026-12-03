package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataCodigoPostal(
    @SerializedName("cp") val cp: String = "",
    @SerializedName("municipio") val municipio: String = "",
    @SerializedName("estado") val estado: String = "",
    @SerializedName("colonias") val colonias: List<String> = emptyList()
)
