package com.example.insertcodeesalasdg.network

import com.google.gson.annotations.SerializedName

data class ClimaRespuesta(
    val current: ClimaActual? = null
)

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double = 0.0,
    @SerializedName("wind_speed_10m") val viento: Double = 0.0,
    @SerializedName("weather_code") val codigo: Int = 0
)