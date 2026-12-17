package com.example.insertcodeesalasdg.repository

import com.example.insertcodeesalasdg.model.Clima
import com.example.insertcodeesalasdg.model.descripcionClima
import com.example.insertcodeesalasdg.network.ClimaApi
import com.example.insertcodeesalasdg.network.ClimaClient
import java.io.IOException

class ClimaRepository(
    private val api: ClimaApi = ClimaClient.api
) {

    suspend fun obtenerClima(): Clima {
        val actual = api.obtenerClima().current ?: throw IOException("Respuesta sin datos")
        return Clima(
            temperatura = actual.temperatura,
            viento = actual.viento,
            descripcion = descripcionClima(actual.codigo)
        )
    }
}