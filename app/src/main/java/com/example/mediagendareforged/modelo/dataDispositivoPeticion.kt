package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataDispositivoPeticion(
    @SerializedName("token_fcm") val tokenFcm: String? = null
)

