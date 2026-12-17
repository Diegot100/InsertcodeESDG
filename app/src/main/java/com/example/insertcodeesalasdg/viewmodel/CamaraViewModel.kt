package com.example.insertcodeesalasdg.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcodeesalasdg.model.CamaraUiState
import com.example.insertcodeesalasdg.model.EstadoCamara
import com.example.insertcodeesalasdg.network.mensajeDeAccion
import com.example.insertcodeesalasdg.network.mensajeDeError
import com.example.insertcodeesalasdg.repository.CamaraRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CamaraViewModel(
    private val repository: CamaraRepository = CamaraRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CamaraUiState())
    val uiState: StateFlow<CamaraUiState> = _uiState.asStateFlow()

    fun cargarCamaras() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val lista = repository.obtenerCamaras()
                _uiState.update { it.copy(isLoading = false, camaras = lista, sinConexion = repository.desdeCache) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = mensajeDeError(e)) }
            }
        }
    }

    fun onSimularErrorChange(activo: Boolean) {
        repository.simularError = activo
        _uiState.update { it.copy(simularError = activo) }
        cargarCamaras()
    }

    fun seleccionar(id: Int) {
        _uiState.update { it.copy(camaraSeleccionadaId = id) }
    }

    fun alternarGrabacion(id: Int) {
        val actual = _uiState.value.camaras.find { it.id == id } ?: return
        viewModelScope.launch {
            try {
                val actualizada = repository.actualizarGrabacion(id, !actual.grabando)
                _uiState.update { estado ->
                    estado.copy(camaras = estado.camaras.map { if (it.id == id) actualizada else it })
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = mensajeDeAccion(e)) }
            }
        }
    }

    fun crearCamara(nombre: String, zona: String, estado: EstadoCamara) =
        mutar("Cámara creada") { repository.crear(nombre, zona, estado) }

    fun editarCamara(id: Int, nombre: String, zona: String, estado: EstadoCamara) {
        val grabando = _uiState.value.camaras.find { it.id == id }?.grabando ?: false
        mutar("Cámara actualizada") { repository.editar(id, nombre, zona, estado, grabando) }
    }

    fun eliminarCamara(id: Int) =
        mutar("Cámara eliminada") { repository.eliminar(id) }

    private fun mutar(exito: String, bloque: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                bloque()
                val lista = repository.obtenerCamaras()
                _uiState.update { it.copy(camaras = lista, mensaje = exito, sinConexion = repository.desdeCache) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(mensaje = mensajeDeAccion(e)) }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }

    fun limpiar() {
        _uiState.value = CamaraUiState(simularError = _uiState.value.simularError)
        viewModelScope.launch { repository.limpiarCache() }
    }
}