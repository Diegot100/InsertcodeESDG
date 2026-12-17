package com.example.insertcodeesalasdg.model

import android.net.Uri

data class PerfilUiState(
    val nombre: String = "",
    val errorNombre: String? = null,
    val errorGeneral: String? = null,
    val guardando: Boolean = false,
    val guardadoExitoso: Boolean = false,
    val fotoUri: Uri? = null
)