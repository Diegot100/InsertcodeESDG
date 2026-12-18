package com.example.insertcodeesalasdg.viewmodel

import com.example.insertcodeesalasdg.MainDispatcherRule
import com.example.insertcodeesalasdg.model.ResultadoRegistro
import com.example.insertcodeesalasdg.model.Rol
import com.example.insertcodeesalasdg.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: AuthRepository
    private lateinit var viewModel: RegistroViewModel

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        viewModel = RegistroViewModel(repository)
    }

    @Test
    fun registroConRolNoRegistrableMuestraError() {
        viewModel.registrar("Enzo", "enzo@guardian.cl", "123456", "123456", Rol.ADMIN)
        assertEquals("Ese rol solo lo asigna un administrador", viewModel.estado.value.error)
    }

    @Test
    fun registroConClavesDistintasMuestraError() {
        viewModel.registrar("Enzo", "enzo@guardian.cl", "123456", "654321", Rol.OPERADOR)
        assertEquals("Las contraseñas no coinciden", viewModel.estado.value.error)
    }

    @Test
    fun registroConCorreoInvalidoMuestraError() {
        viewModel.registrar("Enzo", "correo-malo", "123456", "123456", Rol.GUARDIAN)
        assertEquals("Ingresa un correo válido", viewModel.estado.value.error)
    }

    @Test
    fun registroExitosoMarcaExito() = runTest {
        coEvery { repository.registrar("Enzo", "enzo@guardian.cl", "123456", Rol.OPERADOR) } returns
                ResultadoRegistro.Exito

        viewModel.registrar("Enzo", "enzo@guardian.cl", "123456", "123456", Rol.OPERADOR)

        assertTrue(viewModel.estado.value.exito)
        assertFalse(viewModel.estado.value.cargando)
        assertNull(viewModel.estado.value.error)
    }

    @Test
    fun registroConCorreoYaRegistradoMuestraError() = runTest {
        coEvery { repository.registrar(any(), any(), any(), any()) } returns
                ResultadoRegistro.CorreoYaRegistrado

        viewModel.registrar("Enzo", "enzo@guardian.cl", "123456", "123456", Rol.OPERADOR)

        assertEquals("Ese correo ya está registrado", viewModel.estado.value.error)
        assertFalse(viewModel.estado.value.exito)
    }

    @Test
    fun registroConErrorServidorMuestraMensaje() = runTest {
        coEvery { repository.registrar(any(), any(), any(), any()) } returns
                ResultadoRegistro.ErrorServidor("Fallo 500")

        viewModel.registrar("Enzo", "enzo@guardian.cl", "123456", "123456", Rol.OPERADOR)

        assertEquals("Fallo 500", viewModel.estado.value.error)
    }
}