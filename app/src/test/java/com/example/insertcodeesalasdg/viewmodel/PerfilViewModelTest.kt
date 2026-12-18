package com.example.insertcodeesalasdg.viewmodel

import android.app.Application
import com.example.insertcodeesalasdg.MainDispatcherRule
import com.example.insertcodeesalasdg.model.ResultadoPerfil
import com.example.insertcodeesalasdg.repository.PerfilPreferences
import com.example.insertcodeesalasdg.repository.PerfilRepository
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
class PerfilViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var application: Application
    private lateinit var repository: PerfilRepository
    private lateinit var preferencias: PerfilPreferences
    private lateinit var viewModel: PerfilViewModel

    @Before
    fun setup() {
        application = mockk(relaxed = true)
        repository = mockk(relaxed = true)
        preferencias = mockk(relaxed = true)
        viewModel = PerfilViewModel(application, repository, preferencias)
    }

    @Test
    fun guardarNombreInvalidoNoLlamaRepositorio() {
        var llamado = false
        viewModel.onNombreChange("En")
        viewModel.guardarNombre { llamado = true }

        assertEquals("Mínimo 3 caracteres", viewModel.uiState.value.errorNombre)
        assertFalse(llamado)
    }

    @Test
    fun guardarNombreExitosoActualizaEstadoYLlamaCallback() = runTest {
        coEvery { repository.actualizarNombre("Enzo Salas") } returns
                ResultadoPerfil.Exito("Enzo Salas")

        var nombreCallback = ""
        viewModel.onNombreChange("  Enzo Salas  ")
        viewModel.guardarNombre { nombreCallback = it }

        val estado = viewModel.uiState.value
        assertTrue(estado.guardadoExitoso)
        assertFalse(estado.guardando)
        assertEquals("Enzo Salas", estado.nombre)
        assertEquals("Enzo Salas", nombreCallback)
        assertNull(estado.errorNombre)
    }

    @Test
    fun guardarNombreSinConexionMuestraErrorGeneral() = runTest {
        coEvery { repository.actualizarNombre(any()) } returns ResultadoPerfil.ErrorConexion

        viewModel.onNombreChange("Enzo Salas")
        viewModel.guardarNombre {}

        val estado = viewModel.uiState.value
        assertFalse(estado.guardando)
        assertFalse(estado.guardadoExitoso)
        assertEquals("Sin conexión. Revisa tu red e intenta de nuevo", estado.errorGeneral)
    }

    @Test
    fun guardarNombreConErrorMuestraMensajeDelServidor() = runTest {
        coEvery { repository.actualizarNombre(any()) } returns
                ResultadoPerfil.Error("No autorizado")

        viewModel.onNombreChange("Enzo Salas")
        viewModel.guardarNombre {}

        assertEquals("No autorizado", viewModel.uiState.value.errorGeneral)
    }
}