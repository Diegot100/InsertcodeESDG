package com.example.insertcodeesalasdg.model

private val PATRON_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

fun validarCorreo(correo: String): String? = when {
    correo.isBlank() -> "El correo es obligatorio"
    !PATRON_CORREO.matches(correo.trim()) -> "Ingresa un correo válido"
    else -> null
}