package com.example.insertcodeesalasdg.model

data class LoginUiState(
    val email: String = "",
    val nombre: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errores: LoginErrores = LoginErrores(),
    val rol: Rol? = null,
    val recordarme: Boolean = false
) {
    val isLoginEnabled: Boolean
        get() = email.isNotBlank() && password.isNotBlank() && !isLoading
}