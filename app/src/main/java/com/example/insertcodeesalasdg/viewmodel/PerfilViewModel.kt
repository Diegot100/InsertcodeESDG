package com.example.insertcodeesalasdg.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcodeesalasdg.model.PerfilUiState
import com.example.insertcodeesalasdg.model.ResultadoPerfil
import com.example.insertcodeesalasdg.model.validarNombrePerfil
import com.example.insertcodeesalasdg.network.SesionSupabase
import com.example.insertcodeesalasdg.repository.PerfilPreferences
import com.example.insertcodeesalasdg.repository.PerfilRepository
import com.example.insertcodeesalasdg.ui.utils.copiarImagenAInterno
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PerfilViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: PerfilRepository = PerfilRepository(),
    private val preferencias: PerfilPreferences = PerfilPreferences(application)
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    fun iniciar(nombreActual: String) {
        _uiState.update { PerfilUiState(nombre = nombreActual, fotoUri = it.fotoUri) }
        cargarFoto()
    }

    fun limpiar() {
        _uiState.value = PerfilUiState()
    }

    private fun cargarFoto() {
        val uid = SesionSupabase.usuarioId ?: return
        viewModelScope.launch {
            val ruta = try {
                preferencias.rutaFoto(uid)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            val archivo = ruta?.let { File(it) }
            if (archivo != null && archivo.exists()) {
                _uiState.update { it.copy(fotoUri = Uri.fromFile(archivo)) }
            }
        }
    }

    fun onNombreChange(valor: String) {
        _uiState.update {
            it.copy(nombre = valor, errorNombre = null, errorGeneral = null, guardadoExitoso = false)
        }
    }

    fun guardarNombre(onExito: (String) -> Unit) {
        val estado = _uiState.value
        if (estado.guardando) return
        val error = validarNombrePerfil(estado.nombre)
        if (error != null) {
            _uiState.update { it.copy(errorNombre = error) }
            return
        }
        val nombreLimpio = estado.nombre.trim()
        _uiState.update {
            it.copy(guardando = true, errorNombre = null, errorGeneral = null, guardadoExitoso = false)
        }
        viewModelScope.launch {
            val resultado = try {
                repository.actualizarNombre(nombreLimpio)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResultadoPerfil.ErrorConexion
            }
            when (resultado) {
                is ResultadoPerfil.Exito -> {
                    _uiState.update {
                        it.copy(guardando = false, nombre = resultado.nombre, guardadoExitoso = true)
                    }
                    onExito(resultado.nombre)
                }
                ResultadoPerfil.ErrorConexion -> _uiState.update {
                    it.copy(guardando = false, errorGeneral = "Sin conexión. Revisa tu red e intenta de nuevo")
                }
                is ResultadoPerfil.Error -> _uiState.update {
                    it.copy(guardando = false, errorGeneral = resultado.mensaje)
                }
            }
        }
    }

    fun actualizarDesdeGaleria(uri: Uri?) {
        if (uri != null) guardarFoto(uri)
    }

    fun actualizarDesdeCamara(uri: Uri?, exito: Boolean) {
        if (exito && uri != null) guardarFoto(uri)
    }

    private fun guardarFoto(origen: Uri) {
        val uid = SesionSupabase.usuarioId ?: return
        val contexto = getApplication<Application>()
        viewModelScope.launch {
            val archivo = withContext(Dispatchers.IO) {
                copiarImagenAInterno(contexto, origen, uid)
            }
            if (archivo == null) {
                _uiState.update { it.copy(errorGeneral = "No se pudo guardar la foto") }
                return@launch
            }
            try {
                preferencias.guardarRutaFoto(uid, archivo.absolutePath)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
            }
            _uiState.update { it.copy(fotoUri = Uri.fromFile(archivo), errorGeneral = null) }
        }
    }
}