package com.example.insertcodeesalasdg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.insertcodeesalasdg.navigation.AppRoutes
import com.example.insertcodeesalasdg.navigation.NavigationEvent
import com.example.insertcodeesalasdg.ui.screens.CamaraDetalleScreen
import com.example.insertcodeesalasdg.ui.screens.CamarasScreen
import com.example.insertcodeesalasdg.ui.screens.EstadoScreen
import com.example.insertcodeesalasdg.ui.screens.HomeScreen
import com.example.insertcodeesalasdg.ui.screens.LoginScreen
import com.example.insertcodeesalasdg.ui.screens.PerfilScreen
import com.example.insertcodeesalasdg.ui.screens.RecuperarClaveScreen
import com.example.insertcodeesalasdg.ui.screens.RegistroScreen
import com.example.insertcodeesalasdg.ui.screens.ResumenScreen
import com.example.insertcodeesalasdg.ui.theme.InserCodeTheme
import com.example.insertcodeesalasdg.viewmodel.CamaraViewModel
import com.example.insertcodeesalasdg.viewmodel.ClimaViewModel
import com.example.insertcodeesalasdg.viewmodel.EstadoViewModel
import com.example.insertcodeesalasdg.viewmodel.LoginViewModel
import com.example.insertcodeesalasdg.viewmodel.NavigationViewModel
import com.example.insertcodeesalasdg.viewmodel.PerfilViewModel
import com.example.insertcodeesalasdg.viewmodel.RecuperarClaveViewModel
import com.example.insertcodeesalasdg.viewmodel.RegistroViewModel

class MainActivity : ComponentActivity() {

    private val estadoViewModel: EstadoViewModel by viewModels()
    private val registroViewModel: RegistroViewModel by viewModels()
    private val perfilViewModel: PerfilViewModel by viewModels()
    private val navigationViewModel: NavigationViewModel by viewModels()

    private val loginViewModel: LoginViewModel by viewModels()
    private val camaraViewModel: CamaraViewModel by viewModels()
    private val climaViewModel: ClimaViewModel by viewModels()
    private val recuperarClaveViewModel: RecuperarClaveViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InserCodeTheme {
                val navController = rememberNavController()
                val loginState by loginViewModel.uiState.collectAsState()
                val perfil = remember(loginState.rol) { loginState.rol?.perfil() }

                LaunchedEffect(Unit) {
                    navigationViewModel.events.collect { evento ->
                        when (evento) {
                            is NavigationEvent.NavigateTo -> navController.navigate(evento.route) {
                                if (evento.limpiarPila) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                }
                            }
                            NavigationEvent.NavigateBack -> navController.popBackStack()
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.Login.route,
                    enterTransition = { slideInHorizontally(initialOffsetX = { it / 4 }) + fadeIn() },
                    exitTransition = { fadeOut() },
                    popEnterTransition = { fadeIn() },
                    popExitTransition = { slideOutHorizontally(targetOffsetX = { it / 4 }) + fadeOut() }
                ) {
                    composable(AppRoutes.Login.route) {
                        LoginScreen(
                            loginViewModel = loginViewModel,
                            onLoginExitoso = {
                                navigationViewModel.navigateTo(AppRoutes.Home.route, limpiarPila = true)
                            },
                            onRegistrarse = {
                                navigationViewModel.navigateTo(AppRoutes.Registro.route)
                            },
                            onOlvideClave = {
                                navigationViewModel.navigateTo(AppRoutes.RecuperarClave.route)
                            }
                        )
                    }
                    composable(AppRoutes.RecuperarClave.route) {
                        RecuperarClaveScreen(
                            viewModel = recuperarClaveViewModel,
                            onVolver = {
                                recuperarClaveViewModel.limpiar()
                                navigationViewModel.navigateBack()
                            }
                        )
                    }
                    composable(AppRoutes.Home.route) {
                        HomeScreen(
                            loginViewModel = loginViewModel,
                            estadoViewModel = estadoViewModel,
                            onNavegar = { ruta -> navigationViewModel.navigateTo(ruta) },
                            onCerrarSesion = {
                                camaraViewModel.limpiar()
                                perfilViewModel.limpiar()
                                loginViewModel.cerrarSesion()
                                navigationViewModel.navigateTo(AppRoutes.Login.route, limpiarPila = true)
                            }
                        )
                    }
                    composable(AppRoutes.Registro.route) {
                        RegistroScreen(
                            viewModel = registroViewModel,
                            onRegistroExitoso = { navigationViewModel.navigateBack() },
                            onVolver = { navigationViewModel.navigateBack() }
                        )
                    }
                    composable(AppRoutes.Resumen.route) {
                        ResumenScreen(
                            viewModel = climaViewModel,
                            onVolver = { navigationViewModel.navigateBack() }
                        )
                    }
                    composable(AppRoutes.Estado.route) {
                        EstadoScreen(
                            viewModel = estadoViewModel,
                            perfil = perfil,
                            onVolver = { navigationViewModel.navigateBack() }
                        )
                    }
                    composable(AppRoutes.Perfil.route) {
                        PerfilScreen(
                            viewModel = perfilViewModel,
                            nombreActual = loginState.nombre,
                            onNombreGuardado = { loginViewModel.actualizarNombre(it) },
                            onVolver = { navigationViewModel.navigateBack() }
                        )
                    }
                    composable(AppRoutes.Camaras.route) {
                        CamarasScreen(
                            viewModel = camaraViewModel,
                            perfil = perfil,
                            onAbrirCamara = { id ->
                                camaraViewModel.seleccionar(id)
                                navigationViewModel.navigateTo(AppRoutes.CamaraDetalle.route)
                            },
                            onVolver = { navigationViewModel.navigateBack() }
                        )
                    }
                    composable(AppRoutes.CamaraDetalle.route) {
                        CamaraDetalleScreen(
                            viewModel = camaraViewModel,
                            perfil = perfil,
                            onVolver = { navigationViewModel.navigateBack() }
                        )
                    }
                }
            }
        }
    }
}