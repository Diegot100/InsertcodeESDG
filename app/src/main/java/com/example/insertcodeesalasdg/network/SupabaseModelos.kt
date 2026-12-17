package com.example.insertcodeesalasdg.network

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class SignUpRequest(
    val email: String,
    val password: String,
    val data: Map<String, String>
)

data class UsuarioAuth(
    val id: String? = null,
    val email: String? = null
)

data class SesionResponse(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    val user: UsuarioAuth? = null
)

data class PerfilDto(
    val id: String? = null,
    val nombre: String? = null,
    val rol: String? = null
)

data class IdTokenRequest(
    val provider: String,
    @SerializedName("id_token") val idToken: String,
    val nonce: String
)

data class CamaraDto(
    val id: Int = 0,
    val nombre: String = "",
    val zona: String = "",
    val estado: String = "",
    val grabando: Boolean = false
)

data class ActualizarCamaraRequest(
    val grabando: Boolean
)
data class RecuperarRequest(
    val email: String
)

data class ActualizarPerfilRequest(
    val nombre: String
)
