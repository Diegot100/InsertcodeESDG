package com.example.insertcodeesalasdg.repository

import android.util.Log
import com.example.insertcodeesalasdg.MainDispatcherRule
import com.example.insertcodeesalasdg.model.ResultadoLogin
import com.example.insertcodeesalasdg.model.ResultadoRegistro
import com.example.insertcodeesalasdg.model.Rol
import com.example.insertcodeesalasdg.network.PerfilDto
import com.example.insertcodeesalasdg.network.SesionResponse
import com.example.insertcodeesalasdg.network.SesionSupabase
import com.example.insertcodeesalasdg.network.SupabaseApi
import com.example.insertcodeesalasdg.network.UsuarioAuth
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var api: SupabaseApi
    private lateinit var repository: AuthRepository

    @Before
    fun setup() {
        mockkStatic(Log::class)
        every { Log.e(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0

        SesionSupabase.limpiar()
        api = mockk(relaxed = true)
        repository = AuthRepository(api)
    }

    @After
    fun tearDown() {
        SesionSupabase.limpiar()
        unmockkStatic(Log::class)
    }

    @Test
    fun loginSinConexionSimuladaRetornaErrorConexion() = runTest {
        repository.simularSinConexion = true

        val resultado = repository.login("enzo@guardian.cl", "123456")

        assertEquals(ResultadoLogin.ErrorConexion, resultado)
        coVerify(exactly = 0) { api.login(any(), any()) }
    }

    @Test
    fun loginExitosoGuardaSesionYObtienRol() = runTest {
        coEvery { api.login("password", any()) } returns SesionResponse(
            accessToken = "token-123",
            user = UsuarioAuth(id = "uid-99", email = "enzo@guardian.cl")
        )
        coEvery { api.obtenerPerfil("eq.uid-99") } returns listOf(
            PerfilDto(id = "uid-99", nombre = "Enzo", rol = "OPERADOR")
        )

        val resultado = repository.login("  enzo@guardian.cl  ", "123456")

        assertTrue(resultado is ResultadoLogin.Exito)
        val exito = resultado as ResultadoLogin.Exito
        assertEquals(Rol.OPERADOR, exito.rol)
        assertEquals("enzo@guardian.cl", exito.email)
        assertEquals("Enzo", exito.nombre)
        assertEquals("token-123", SesionSupabase.accessToken)
        assertEquals("uid-99", SesionSupabase.usuarioId)
        assertEquals("OPERADOR", SesionSupabase.rol)
    }

    @Test
    fun loginCon401RetornaCredencialesInvalidas() = runTest {
        val errorResponse = Response.error<SesionResponse>(
            401,
            """{"error":"invalid_grant"}""".toResponseBody("application/json".toMediaType())
        )
        coEvery { api.login("password", any()) } throws HttpException(errorResponse)

        val resultado = repository.login("enzo@guardian.cl", "mala")

        assertEquals(ResultadoLogin.CredencialesInvalidas, resultado)
    }

    @Test
    fun loginConIOExceptionRetornaErrorConexion() = runTest {
        coEvery { api.login("password", any()) } throws IOException("timeout")

        val resultado = repository.login("enzo@guardian.cl", "123456")

        assertEquals(ResultadoLogin.ErrorConexion, resultado)
    }

    @Test
    fun registrarSinAccessTokenRetornaConfirmarCorreo() = runTest {
        coEvery { api.registrar(any()) } returns SesionResponse(
            accessToken = null,
            user = UsuarioAuth(id = "uid-1", email = "nuevo@guardian.cl")
        )

        val resultado = repository.registrar("Nuevo", "nuevo@guardian.cl", "123456", Rol.GUARDIAN)

        assertEquals(ResultadoRegistro.ConfirmarCorreo, resultado)
    }

    @Test
    fun registrarCorreoYaExistenteRetornaCorreoYaRegistrado() = runTest {
        val errorResponse = Response.error<SesionResponse>(
            422,
            """{"msg":"User already registered"}""".toResponseBody("application/json".toMediaType())
        )
        coEvery { api.registrar(any()) } throws HttpException(errorResponse)

        val resultado = repository.registrar("Enzo", "enzo@guardian.cl", "123456", Rol.OPERADOR)

        assertEquals(ResultadoRegistro.CorreoYaRegistrado, resultado)
    }
}