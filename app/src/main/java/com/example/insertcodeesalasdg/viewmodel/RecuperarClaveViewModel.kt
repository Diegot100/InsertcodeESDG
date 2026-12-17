package com.example.insertcodeesalasdg.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcodeesalasdg.model.RecuperarClaveUiState
import com.example.insertcodeesalasdg.model.validarCorreo
import com.example.insertcodeesalasdg.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class RecuperarClaveViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarClaveUiState())
    val uiState: StateFlow<RecuperarClaveUiState> = _uiState.asStateFlow()

    fun onEmailChange(valor: String) {
        _uiState.update {
            it.copy(email = valor, errorEmail = null, errorGeneral = null, enviado = false)
        }
    }

    fun enviar() {
        val actual = _uiState.value
        if (actual.cargando) return
        val errorEmail = validarCorreo(actual.email)
        if (errorEmail != null) {
            _uiState.update { it.copy(errorEmail = errorEmail) }
            return
        }
        _uiState.update { it.copy(cargando = true, errorGeneral = null, enviado = false) }
        viewModelScope.launch {
            try {
                repository.recuperarClave(actual.email)
                _uiState.update { it.copy(cargando = false, enviado = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                val mensaje = if (e.code() == 429) {
                    "Hiciste muchas solicitudes seguidas. Espera unos minutos e intenta de nuevo"
                } else {
                    "No se pudo procesar la solicitud. Intenta más tarde"
                }
                _uiState.update { it.copy(cargando = false, errorGeneral = mensaje) }
            } catch (e: IOException) {
                _uiState.update {
                    it.copy(cargando = false, errorGeneral = "Sin conexión. Revisa tu red e intenta de nuevo")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, errorGeneral = "Ocurrió un error inesperado")
                }
            }
        }
    }

    fun limpiar() {
        _uiState.value = RecuperarClaveUiState()
    }
}