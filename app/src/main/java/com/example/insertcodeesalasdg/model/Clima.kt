package com.example.insertcodeesalasdg.model

data class Clima(
    val temperatura: Double,
    val viento: Double,
    val descripcion: String
)

data class ClimaUiState(
    val cargando: Boolean = false,
    val clima: Clima? = null,
    val error: String? = null
)

fun descripcionClima(codigo: Int): String = when (codigo) {
    0 -> "Despejado"
    1 -> "Mayormente despejado"
    2 -> "Parcialmente nublado"
    3 -> "Nublado"
    45, 48 -> "Niebla"
    51, 53, 55, 56, 57 -> "Llovizna"
    61, 63, 65, 66, 67 -> "Lluvia"
    71, 73, 75, 77 -> "Nieve"
    80, 81, 82 -> "Chubascos"
    85, 86 -> "Chubascos de nieve"
    95, 96, 99 -> "Tormenta eléctrica"
    else -> "Sin información"
}