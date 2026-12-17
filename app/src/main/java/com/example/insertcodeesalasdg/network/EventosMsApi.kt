package com.example.insertcodeesalasdg.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EventosMsApi {
    @GET("api/eventos") suspend fun listar(): List<EventoDto>
    @GET("api/acciones") suspend fun acciones(): List<AccionDto>
    @POST("api/eventos") suspend fun crear(@Body cuerpo: EventoRequest): EventoDto
    @PUT("api/eventos/{id}") suspend fun editar(@Path("id") id: Long, @Body cuerpo: EventoRequest): EventoDto
    @PATCH("api/eventos/{id}/estado") suspend fun cambiarEstado(@Path("id") id: Long, @Body cuerpo: ActualizarEventoRequest): EventoDto
    @DELETE("api/eventos/{id}") suspend fun eliminar(@Path("id") id: Long)
}