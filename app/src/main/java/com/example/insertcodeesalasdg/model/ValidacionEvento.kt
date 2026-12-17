package com.example.insertcodeesalasdg.model

data class ErroresEvento(
    val camara: String? = null,
    val ubicacion: String? = null,
    val prioridad: String? = null,
    val descripcion: String? = null
) {
    val hayErrores: Boolean
        get() = camara != null || ubicacion != null || prioridad != null || descripcion != null
}

fun validarEvento(
    camaraId: Int?,
    ubicacion: String,
    prioridad: Prioridad?,
    descripcion: String
): ErroresEvento = ErroresEvento(
    camara = if (camaraId == null) "Selecciona una cámara" else null,
    ubicacion = when {
        ubicacion.isBlank() -> "La ubicación es obligatoria"
        ubicacion.trim().length > 120 -> "Máximo 120 caracteres"
        else -> null
    },
    prioridad = if (prioridad == null) "Elige una prioridad" else null,
    descripcion = when {
        descripcion.trim().length < 5 -> "Describe el evento (mínimo 5 caracteres)"
        descripcion.trim().length > 500 -> "Máximo 500 caracteres"
        else -> null
    }
)