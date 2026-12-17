package com.example.insertcodeesalasdg.network

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

fun mensajeDeError(e: Throwable): String = when (e) {
    is HttpException -> {
        val detalle = runCatching {
            JsonParser.parseString(e.response()?.errorBody()?.string()).asJsonObject.get("error").asString
        }.getOrNull()
        when (e.code()) {
            400 -> "Hay datos inválidos. Revisa el formulario"
            401 -> "Tu sesión no tiene un rol válido. Vuelve a iniciar sesión"
            403 -> "No tienes permiso para realizar esta acción"
            404 -> "El registro ya no existe"
            409 -> detalle ?: "La operación no cumple una regla de negocio"
            else -> "Error del servidor (${e.code()})"
        }
    }
    is IOException -> "No se pudo conectar con el servidor. Revisa tu conexión y que los microservicios estén corriendo"
    else -> "Ocurrió un error inesperado"
}

fun mensajeDeAccion(e: Throwable): String =
    if (e is IOException) "Sin conexión: esta acción necesita conexión con el servidor"
    else mensajeDeError(e)