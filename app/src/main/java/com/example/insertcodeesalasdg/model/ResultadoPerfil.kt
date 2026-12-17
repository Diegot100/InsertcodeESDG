package com.example.insertcodeesalasdg.model

sealed class ResultadoPerfil {
    data class Exito(val nombre: String) : ResultadoPerfil()
    data object ErrorConexion : ResultadoPerfil()
    data class Error(val mensaje: String) : ResultadoPerfil()
}