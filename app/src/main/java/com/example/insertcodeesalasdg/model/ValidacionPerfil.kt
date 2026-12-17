package com.example.insertcodeesalasdg.model

fun validarNombrePerfil(nombre: String): String? = when {
    nombre.isBlank() -> "El nombre no puede estar vacío"
    nombre.trim().length < 3 -> "Mínimo 3 caracteres"
    nombre.trim().length > 60 -> "Máximo 60 caracteres"
    else -> null
}