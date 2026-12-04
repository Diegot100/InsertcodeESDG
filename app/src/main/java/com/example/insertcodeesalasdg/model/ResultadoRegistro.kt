package com.example.insertcodeesalasdg.model

sealed class ResultadoRegistro {
    data object Exito : ResultadoRegistro()
    data object CorreoYaRegistrado : ResultadoRegistro()
    data object ConfirmarCorreo : ResultadoRegistro()
    data object ErrorConexion : ResultadoRegistro()
    data class ErrorServidor(val mensaje: String) : ResultadoRegistro()
}