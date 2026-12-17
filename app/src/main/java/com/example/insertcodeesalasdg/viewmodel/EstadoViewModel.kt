package com.example.insertcodeesalasdg.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcodeesalasdg.model.AccionRegistro
import com.example.insertcodeesalasdg.model.Camara
import com.example.insertcodeesalasdg.model.EstadoAtencion
import com.example.insertcodeesalasdg.model.EventoAlerta
import com.example.insertcodeesalasdg.model.Prioridad
import com.example.insertcodeesalasdg.network.mensajeDeAccion
import com.example.insertcodeesalasdg.network.mensajeDeError
import com.example.insertcodeesalasdg.repository.CamaraRepository
import com.example.insertcodeesalasdg.repository.EstadoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EstadoViewModel(
    private val repository: EstadoRepository = EstadoRepository(),
    private val camaraRepository: CamaraRepository = CamaraRepository()
) : ViewModel() {

    private val _eventos = MutableStateFlow<List<EventoAlerta>>(emptyList())
    val eventos: StateFlow<List<EventoAlerta>> = _eventos.asStateFlow()

    private val _acciones = MutableStateFlow<List<AccionRegistro>>(emptyList())
    val acciones: StateFlow<List<AccionRegistro>> = _acciones.asStateFlow()

    private val _camaras = MutableStateFlow<List<Camara>>(emptyList())
    val camaras: StateFlow<List<Camara>> = _camaras.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _sinConexion = MutableStateFlow(false)
    val sinConexion: StateFlow<Boolean> = _sinConexion.asStateFlow()

    val totalEventos: Int get() = eventos.value.size
    val pendientes: Int get() = eventos.value.count { it.estadoAtencion == EstadoAtencion.PENDIENTE }
    val atendidos: Int get() = eventos.value.count { it.estadoAtencion == EstadoAtencion.ATENDIDO }

    fun cargar() {
        if (_isLoading.value) return
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                _eventos.value = repository.obtenerEventos()
                _acciones.value = repository.obtenerAcciones()
                _camaras.value = camaraRepository.obtenerCamaras()
                _sinConexion.value = repository.desdeCache || camaraRepository.desdeCache
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = mensajeDeError(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cambiarEstadoAlerta(eventoId: String, nuevoEstado: EstadoAtencion) =
        ejecutar("Estado actualizado") { repository.cambiarEstado(eventoId, nuevoEstado) }

    fun crearEvento(camaraId: Int, ubicacion: String, prioridad: Prioridad, descripcion: String) =
        ejecutar("Evento creado") { repository.crearEvento(camaraId, ubicacion, prioridad, descripcion) }

    fun editarEvento(eventoId: String, camaraId: Int, ubicacion: String, prioridad: Prioridad, descripcion: String) =
        ejecutar("Evento actualizado") { repository.editarEvento(eventoId, camaraId, ubicacion, prioridad, descripcion) }

    fun eliminarEvento(eventoId: String) =
        ejecutar("Evento eliminado") { repository.eliminarEvento(eventoId) }

    private fun ejecutar(exito: String, bloque: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                bloque()
                _eventos.value = repository.obtenerEventos()
                _acciones.value = repository.obtenerAcciones()
                _sinConexion.value = repository.desdeCache
                _mensaje.value = exito
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensaje.value = mensajeDeAccion(e)
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun limpiar() {
        _eventos.value = emptyList()
        _acciones.value = emptyList()
        _camaras.value = emptyList()
        _error.value = null
        _mensaje.value = null
        _sinConexion.value = false
        viewModelScope.launch { repository.limpiarCache() }
    }
}