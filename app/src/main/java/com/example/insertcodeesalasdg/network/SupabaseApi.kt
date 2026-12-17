package com.example.insertcodeesalasdg.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApi {

    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String,
        @Body cuerpo: LoginRequest
    ): SesionResponse

    @POST("auth/v1/signup")
    suspend fun registrar(
        @Body cuerpo: SignUpRequest
    ): SesionResponse

    @POST("auth/v1/recover")
    suspend fun recuperarClave(
        @Body cuerpo: RecuperarRequest
    )

    @GET("rest/v1/perfiles")
    suspend fun obtenerPerfil(
        @Query("id") filtroId: String,
        @Query("select") seleccion: String = "id,nombre,rol"
    ): List<PerfilDto>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/perfiles")
    suspend fun actualizarPerfil(
        @Query("id") filtroId: String,
        @Body cuerpo: ActualizarPerfilRequest
    ): List<PerfilDto>

    @POST("auth/v1/token")
    suspend fun loginConIdToken(
        @Query("grant_type") grantType: String,
        @Body cuerpo: IdTokenRequest
    ): SesionResponse

    @GET("rest/v1/camaras")
    suspend fun obtenerCamaras(
        @Query("select") seleccion: String = "*",
        @Query("order") orden: String = "id.asc"
    ): List<CamaraDto>

    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/camaras")
    suspend fun actualizarCamara(
        @Query("id") filtroId: String,
        @Body cuerpo: ActualizarCamaraRequest
    ): List<CamaraDto>

}