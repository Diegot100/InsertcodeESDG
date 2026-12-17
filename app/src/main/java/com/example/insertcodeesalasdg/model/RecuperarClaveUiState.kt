package com.example.insertcodeesalasdg.model

data class RecuperarClaveUiState(
    val email: String = "",
    val cargando: Boolean = false,
    val errorEmail: String? = null,
    val errorGeneral: String? = null,
    val enviado: Boolean = false
)