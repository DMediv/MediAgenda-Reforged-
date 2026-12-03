package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataNotificaciones(
    @SerializedName("no_leidas") val noLeidas: Int = 0,
    @SerializedName("notificaciones") val notificaciones: List<dataNotificacion> = emptyList()
)
