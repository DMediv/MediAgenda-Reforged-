package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataPerfilPeticion(
    @SerializedName("nombres") val nombres: String = "",
    @SerializedName("apellidos") val apellidos: String = "",
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String = "",
    @SerializedName("genero") val genero: String = "",
    @SerializedName("telefono") val telefono: String = "",
    @SerializedName("codigo_postal") val codigoPostal: String = "",
    @SerializedName("calle") val calle: String = "",
    @SerializedName("numero") val numero: String = "",
    @SerializedName("colonia") val colonia: String = "",
    @SerializedName("correo") val correo: String = ""
)
