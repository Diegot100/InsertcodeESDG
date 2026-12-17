package com.example.insertcodeesalasdg.model

data class ErroresCamara(
    val nombre: String? = null,
    val zona: String? = null
) {
    val hayErrores: Boolean
        get() = nombre != null || zona != null
}

fun validarCamara(nombre: String, zona: String): ErroresCamara = ErroresCamara(
    nombre = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length > 80 -> "Máximo 80 caracteres"
        else -> null
    },
    zona = when {
        zona.isBlank() -> "La zona es obligatoria"
        zona.trim().length > 80 -> "Máximo 80 caracteres"
        else -> null
    }
)