package com.example.insertcodeesalasdg.viewmodel

import android.app.Application
import com.example.insertcodeesalasdg.MainDispatcherRule
import com.example.insertcodeesalasdg.model.ResultadoLogin
import com.example.insertcodeesalasdg.model.Rol
import com.example.insertcodeesalasdg.repository.AuthRepository
import com.example.insertcodeesalasdg.repository.SesionPreferences
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var application: Application
    private lateinit var repository: AuthRepository
    private lateinit var sesionPreferences: SesionPreferences
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        application = mockk(relaxed = true)
        repository = mockk(relaxed = true)
        sesionPreferences = mockk(relaxed = true)
        every { sesionPreferences.preferencias } returns emptyFlow()

        viewModel = LoginViewModel(application, repository, sesionPreferences)
    }

    @Test
    fun validarFormularioConDatosInvalidosMarcaErrores() {
        viewModel.onEmailChange("correo-malo")
        viewModel.onPasswordChange("123")

        val valido = viewModel.validarFormulario()

        assertFalse(valido)
        assertEquals("Ingresa un correo válido", viewModel.uiState.value.errores.email)
        assertEquals("Debe tener al menos 6 caracteres", viewModel.uiState.value.errores.password)
    }

    @Test
    fun validarFormularioConDatosCorrectosRetornaTrue() {
        viewModel.onEmailChange("operador@guardian.cl")
        viewModel.onPasswordChange("123456")

        assertTrue(viewModel.validarFormulario())
        assertNull(viewModel.uiState.value.errores.email)
        assertNull(viewModel.uiState.value.errores.password)
    }

    @Test
    fun iniciarSesionExitosoActualizaRolYNombreYGuardaPreferencias() = runTest {
        coEvery { repository.login("operador@guardian.cl", "123456") } returns
                ResultadoLogin.Exito(Rol.OPERADOR, "operador@guardian.cl", "Enzo")

        viewModel.onEmailChange("operador@guardian.cl")
        viewModel.onPasswordChange("123456")
        viewModel.onRecordarmeChange(true)
        viewModel.iniciarSesion()

        val estado = viewModel.uiState.value
        assertFalse(estado.isLoading)
        assertEquals(Rol.OPERADOR, estado.rol)
        assertEquals("Enzo", estado.nombre)
        coVerify { sesionPreferences.guardar(true, "operador@guardian.cl") }
    }

    @Test
    fun iniciarSesionConCredencialesInvalidasMuestraErrorEnPassword() = runTest {
        coEvery { repository.login(any(), any()) } returns ResultadoLogin.CredencialesInvalidas

        viewModel.onEmailChange("operador@guardian.cl")
        viewModel.onPasswordChange("wrongpass")
        viewModel.iniciarSesion()

        val estado = viewModel.uiState.value
        assertFalse(estado.isLoading)
        assertNull(estado.rol)
        assertEquals("Correo o contraseña incorrectos", estado.errores.password)
    }

    @Test
    fun iniciarSesionSinConexionMuestraErrorGeneral() = runTest {
        coEvery { repository.login(any(), any()) } returns ResultadoLogin.ErrorConexion

        viewModel.onEmailChange("operador@guardian.cl")
        viewModel.onPasswordChange("123456")
        viewModel.iniciarSesion()

        val estado = viewModel.uiState.value
        assertFalse(estado.isLoading)
        assertEquals("Sin conexión. Revisa tu red e intenta de nuevo", estado.errores.general)
    }

    @Test
    fun onSinConexionChangeActualizaRepositorio() {
        viewModel.onSinConexionChange(true)
        assertTrue(viewModel.sinConexion.value)
        verify { repository.simularSinConexion = true }
    }
}