package com.example.insertcodeesalasdg.network

import com.google.gson.annotations.SerializedName

data class EventoRequest(
    @SerializedName("camara_id") val camaraId: Int,
    @SerializedName("ubicacion_referencial") val ubicacionReferencial: String,
    val prioridad: String,
    val descripcion: String
)

data class CamaraRequest(
    val nombre: String,
    val zona: String,
    val estado: String,
    val grabando: Boolean
)