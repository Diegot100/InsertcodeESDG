package com.example.insertcodeesalasdg.model

sealed class ResultadoLogin {
    data class Exito(
        val rol: Rol,
        val email: String? = null,
        val nombre: String? = null
    ) : ResultadoLogin()
    data object CredencialesInvalidas : ResultadoLogin()
    data object ErrorConexion : ResultadoLogin()
}