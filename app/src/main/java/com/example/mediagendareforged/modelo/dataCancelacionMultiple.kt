package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataCancelacionMultiple(
    @SerializedName("canceladas") val canceladas: Int = 0,
    @SerializedName("ids") val ids: List<Int> = emptyList()
)
