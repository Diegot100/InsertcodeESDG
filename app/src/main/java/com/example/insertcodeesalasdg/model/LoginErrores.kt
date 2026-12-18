package com.example.insertcodeesalasdg.model

data class LoginErrores(
    val email: String? = null,
    val password: String? = null,
    val general: String? = null
) {
    val hayErroresDeCampo: Boolean
        get() = email != null || password != null
}