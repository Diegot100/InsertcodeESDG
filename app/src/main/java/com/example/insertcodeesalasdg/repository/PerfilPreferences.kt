package com.example.insertcodeesalasdg.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.io.IOException

private val Context.perfilDataStore: DataStore<Preferences> by preferencesDataStore(name = "perfil_local")

class PerfilPreferences(private val context: Context) {

    private fun claveFoto(usuarioId: String) = stringPreferencesKey("foto_$usuarioId")

    suspend fun rutaFoto(usuarioId: String): String? {
        val datos = try {
            context.perfilDataStore.data.first()
        } catch (e: IOException) {
            emptyPreferences()
        }
        return datos[claveFoto(usuarioId)]
    }

    suspend fun guardarRutaFoto(usuarioId: String, ruta: String) {
        context.perfilDataStore.edit { it[claveFoto(usuarioId)] = ruta }
    }
}