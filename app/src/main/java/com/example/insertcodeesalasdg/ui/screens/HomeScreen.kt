package com.example.insertcodeesalasdg.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.insertcodeesalasdg.model.EstadoAtencion
import com.example.insertcodeesalasdg.model.roles.DestinoPrincipal
import com.example.insertcodeesalasdg.navigation.AppRoutes
import com.example.insertcodeesalasdg.ui.components.MenuBotones
import com.example.insertcodeesalasdg.viewmodel.EstadoViewModel
import com.example.insertcodeesalasdg.viewmodel.LoginViewModel

@Composable
fun HomeScreen(
    loginViewModel: LoginViewModel,
    estadoViewModel: EstadoViewModel,
    onNavegar: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val loginState by loginViewModel.uiState.collectAsState()
    val eventos by estadoViewModel.eventos.collectAsState()
    LaunchedEffect(Unit) {
        estadoViewModel.cargar()
    }

    val total = eventos.size
    val pendientes = eventos.count { it.estadoAtencion == EstadoAtencion.PENDIENTE }
    val atendidos = eventos.count { it.estadoAtencion == EstadoAtencion.ATENDIDO }
    val perfil = remember(loginState.rol) { loginState.rol?.perfil() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { MenuBotones(onIrA = onNavegar) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EncabezadoLogin()
            Text(
                text = "Hola, ${loginState.nombre.ifBlank { loginState.rol?.etiqueta ?: "" }}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = loginState.email,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Crossfade(targetState = perfil, label = "perfil_home_crossfade") { perfilActual ->
                if (perfilActual != null) {
                    PanelRol(
                        titulo = perfilActual.titulo,
                        descripcion = perfilActual.descripcion,
                        indicadores = perfilActual.indicadores(total, pendientes, atendidos),
                        detalles = perfilActual.detalles,
                        textoBoton = perfilActual.textoBoton,
                        onBoton = { onNavegar(rutaDe(perfilActual.destinoPrincipal)) }
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            OutlinedButton(
                onClick = {
                    estadoViewModel.limpiar()
                    onCerrarSesion()
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Cerrar sesión")
            }
        }
    }
}

@Composable
private fun PanelRol(
    titulo: String,
    descripcion: String,
    indicadores: List<Pair<String, String>>,
    detalles: List<String>,
    textoBoton: String,
    onBoton: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = descripcion,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            indicadores.forEach { (nombre, valor) ->
                TarjetaIndicador(nombre, valor, Modifier.weight(1f))
            }
        }
        if (detalles.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    detalles.forEach { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
        Button(
            onClick = onBoton,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(textoBoton)
        }
    }
}

@Composable
private fun TarjetaIndicador(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun rutaDe(destino: DestinoPrincipal): String = when (destino) {
    DestinoPrincipal.ALERTAS -> AppRoutes.Estado.route
    DestinoPrincipal.CAMARAS -> AppRoutes.Camaras.route
}