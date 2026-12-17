package com.example.insertcodeesalasdg.repository

import com.example.insertcodeesalasdg.model.ResultadoPerfil
import com.example.insertcodeesalasdg.network.ActualizarPerfilRequest
import com.example.insertcodeesalasdg.network.SesionSupabase
import com.example.insertcodeesalasdg.network.SupabaseClient
import retrofit2.HttpException
import java.io.IOException

class PerfilRepository {

    suspend fun actualizarNombre(nombre: String): ResultadoPerfil {
        val uid = SesionSupabase.usuarioId
            ?: return ResultadoPerfil.Error("La sesión no es válida, vuelve a iniciar sesión")
        return try {
            val filas = SupabaseClient.api.actualizarPerfil("eq.$uid", ActualizarPerfilRequest(nombre))
            if (filas.isEmpty()) {
                ResultadoPerfil.Error("No se pudo actualizar el perfil")
            } else {
                ResultadoPerfil.Exito(filas.first().nombre ?: nombre)
            }
        } catch (e: HttpException) {
            if (e.code() == 401 || e.code() == 403) {
                ResultadoPerfil.Error("No tienes permiso para actualizar el perfil")
            } else {
                ResultadoPerfil.Error("Error ${e.code()} al guardar el nombre")
            }
        } catch (e: IOException) {
            ResultadoPerfil.ErrorConexion
        }
    }
}