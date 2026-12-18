package com.example.insertcodeesalasdg.repository

import android.util.Log
import com.example.insertcodeesalasdg.model.ResultadoLogin
import com.example.insertcodeesalasdg.model.ResultadoRegistro
import com.example.insertcodeesalasdg.model.Rol
import com.example.insertcodeesalasdg.network.IdTokenRequest
import com.example.insertcodeesalasdg.network.LoginRequest
import com.example.insertcodeesalasdg.network.RecuperarRequest
import com.example.insertcodeesalasdg.network.SesionResponse
import com.example.insertcodeesalasdg.network.SesionSupabase
import com.example.insertcodeesalasdg.network.SignUpRequest
import com.example.insertcodeesalasdg.network.SupabaseApi
import com.example.insertcodeesalasdg.network.SupabaseClient
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(
    private val api: SupabaseApi = SupabaseClient.api
) {

    var simularSinConexion: Boolean = false

    suspend fun login(email: String, password: String): ResultadoLogin {
        if (simularSinConexion) return ResultadoLogin.ErrorConexion
        SesionSupabase.limpiar()
        return try {
            val sesion = api.login("password", LoginRequest(email.trim(), password))
            completarSesion(sesion)
        } catch (e: HttpException) {
            traducirHttp(e)
        } catch (e: IOException) {
            ResultadoLogin.ErrorConexion
        }
    }

    suspend fun loginConGoogle(idToken: String, nonce: String): ResultadoLogin {
        if (simularSinConexion) return ResultadoLogin.ErrorConexion
        SesionSupabase.limpiar()
        return try {
            val sesion = api.loginConIdToken(
                "id_token",
                IdTokenRequest("google", idToken, nonce)
            )
            completarSesion(sesion)
        } catch (e: HttpException) {
            traducirHttp(e)
        } catch (e: IOException) {
            ResultadoLogin.ErrorConexion
        }
    }

    suspend fun recuperarClave(email: String) {
        api.recuperarClave(RecuperarRequest(email.trim()))
    }

    suspend fun registrar(nombre: String, email: String, password: String, rol: Rol): ResultadoRegistro {
        if (simularSinConexion) return ResultadoRegistro.ErrorConexion
        SesionSupabase.limpiar()
        return try {
            val sesion = api.registrar(
                SignUpRequest(
                    email = email.trim(),
                    password = password,
                    data = mapOf("nombre" to nombre.trim(), "rol" to rol.name)
                )
            )
            if (sesion.accessToken == null) {
                ResultadoRegistro.ConfirmarCorreo
            } else {
                SesionSupabase.limpiar()
                ResultadoRegistro.Exito
            }
        } catch (e: HttpException) {
            val cuerpo = e.response()?.errorBody()?.string().orEmpty()
            Log.e("REGISTRO", "HTTP ${e.code()}: $cuerpo")
            if (e.code() == 422 && cuerpo.contains("already", ignoreCase = true)) {
                ResultadoRegistro.CorreoYaRegistrado
            } else {
                ResultadoRegistro.ErrorServidor("Error ${e.code()}: ${cuerpo.take(150)}")
            }
        } catch (e: IOException) {
            ResultadoRegistro.ErrorConexion
        }
    }

    private suspend fun completarSesion(sesion: SesionResponse): ResultadoLogin {
        val token = sesion.accessToken
        val uid = sesion.user?.id
        if (token == null || uid == null) return ResultadoLogin.CredencialesInvalidas
        SesionSupabase.accessToken = token
        SesionSupabase.usuarioId = uid
        SesionSupabase.email = sesion.user?.email
        val perfil = api.obtenerPerfil("eq.$uid").firstOrNull()
        val rol = Rol.values().find { it.name == perfil?.rol } ?: Rol.OPERADOR
        SesionSupabase.rol = rol.name
        return ResultadoLogin.Exito(rol, sesion.user?.email, perfil?.nombre)
    }

    private fun traducirHttp(e: HttpException): ResultadoLogin {
        return if (e.code() == 400 || e.code() == 401 || e.code() == 422) {
            ResultadoLogin.CredencialesInvalidas
        } else {
            ResultadoLogin.ErrorConexion
        }
    }

    fun cerrarSesion() {
        SesionSupabase.limpiar()
    }
}