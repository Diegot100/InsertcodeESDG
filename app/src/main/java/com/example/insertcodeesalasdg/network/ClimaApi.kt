package com.example.insertcodeesalasdg.network

import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {
    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double = -33.45,
        @Query("longitude") longitud: Double = -70.66,
        @Query("current") actual: String = "temperature_2m,wind_speed_10m,weather_code"
    ): ClimaRespuesta
}