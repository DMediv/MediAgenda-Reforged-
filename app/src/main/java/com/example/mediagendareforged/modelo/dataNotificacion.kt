package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataNotificacion(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("id_cita") val idCita: Int? = null,
    @SerializedName("tipo") val tipo: String = "",
    @SerializedName("titulo") val titulo: String = "",
    @SerializedName("mensaje") val mensaje: String = "",
    @SerializedName("leida") val leida: Boolean = false,
    @SerializedName("fecha") val fecha: String = ""
)

