package com.example.insertcodeesalasdg.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.insertcodeesalasdg.model.ResultadoRegistro
import com.example.insertcodeesalasdg.model.Rol
import com.example.insertcodeesalasdg.model.validarCorreo
import com.example.insertcodeesalasdg.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class RegistroViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    fun registrar(nombre: String, email: String, clave: String, confirmar: String, rol: Rol) {
        if (_estado.value.cargando) return
        val error = when {
            nombre.isBlank() -> "El nombre es obligatorio"
            validarCorreo(email) != null -> "Ingresa un correo válido"
            clave.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            clave != confirmar -> "Las contraseñas no coinciden"
            !rol.registrable -> "Ese rol solo lo asigna un administrador"
            else -> null
        }
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }
        _estado.value = RegistroUiState(cargando = true)
        viewModelScope.launch {
            val resultado = try {
                repository.registrar(nombre, email, clave, rol)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("REGISTRO", "Excepción", e)
                ResultadoRegistro.ErrorConexion
            }
            _estado.value = when (resultado) {
                ResultadoRegistro.Exito -> RegistroUiState(exito = true)
                ResultadoRegistro.CorreoYaRegistrado -> RegistroUiState(error = "Ese correo ya está registrado")
                ResultadoRegistro.ConfirmarCorreo -> RegistroUiState(error = "Revisa tu correo para confirmar la cuenta")
                ResultadoRegistro.ErrorConexion -> RegistroUiState(error = "Sin conexión. Revisa tu red e intenta de nuevo")
                is ResultadoRegistro.ErrorServidor -> RegistroUiState(error = resultado.mensaje)
            }
        }
    }

    fun limpiarError() = _estado.update { it.copy(error = null) }
    fun consumirExito() { _estado.value = RegistroUiState() }
}