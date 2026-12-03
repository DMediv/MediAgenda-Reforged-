package com.example.mediagendareforged.modelo

import com.google.gson.annotations.SerializedName

data class dataPerfil(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nombres") val nombres: String = "",
    @SerializedName("apellidos") val apellidos: String = "",
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String = "",
    @SerializedName("genero") val genero: String = "",
    @SerializedName("telefono") val telefono: String = "",
    @SerializedName("codigo_postal") val codigoPostal: String = "",
    @SerializedName("ciudad") val ciudad: String = "",
    @SerializedName("estado") val estado: String = "",
    @SerializedName("direccion") val direccion: String = "",
    @SerializedName("calle") val calle: String = "",
    @SerializedName("numero") val numero: String = "",
    @SerializedName("colonia") val colonia: String = "",
    @SerializedName("direccion_completa") val direccionCompleta: String = "",
    @SerializedName("correo") val correo: String = "",
    @SerializedName("usuario") val usuario: String = ""
)

