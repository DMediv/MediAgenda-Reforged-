package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataRegistroPeticion(
    @SerializedName("correo") val correo: String = "",
    @SerializedName("usuario") val usuario: String = "",
    @SerializedName("contrasena") val contrasena: String = "",
    @SerializedName("confirmacion") val confirmacion: String = ""
)
