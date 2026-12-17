package com.example.insertcodeesalasdg.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CamarasMsApi {
    @GET("api/camaras") suspend fun listar(): List<CamaraDto>
    @POST("api/camaras") suspend fun crear(@Body cuerpo: CamaraRequest): CamaraDto
    @PUT("api/camaras/{id}") suspend fun editar(@Path("id") id: Int, @Body cuerpo: CamaraRequest): CamaraDto
    @PATCH("api/camaras/{id}/grabacion") suspend fun grabacion(@Path("id") id: Int, @Body cuerpo: ActualizarCamaraRequest): CamaraDto
    @DELETE("api/camaras/{id}") suspend fun eliminar(@Path("id") id: Int)
}