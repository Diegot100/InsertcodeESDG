package com.example.insertcodeesalasdg.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.insertcodeesalasdg.model.Camara
import com.example.insertcodeesalasdg.model.EstadoCamara
import com.example.insertcodeesalasdg.model.roles.PerfilRol
import com.example.insertcodeesalasdg.model.roles.Permiso
import com.example.insertcodeesalasdg.ui.components.AvisoSinConexion
import com.example.insertcodeesalasdg.ui.components.CamaraFormDialog
import com.example.insertcodeesalasdg.viewmodel.CamaraViewModel

private enum class EstadoCargaCamaras {
    CARGANDO,
    ERROR,
    CONTENIDO
}

@Composable
fun CamarasScreen(
    viewModel: CamaraViewModel,
    perfil: PerfilRol?,
    onAbrirCamara: (Int) -> Unit,
    onVolver: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.cargarCamaras()
    }

    val estado by viewModel.uiState.collectAsState()
    val mensajeError = estado.error
    val snackbarHostState = remember { SnackbarHostState() }
    val puedeGestionar = perfil?.tiene(Permiso.GESTIONAR_CAMARAS) == true

    var formAbierto by remember { mutableStateOf(false) }
    var camaraEnEdicion by remember { mutableStateOf<Camara?>(null) }
    var camaraAEliminar by remember { mutableStateOf<Camara?>(null) }

    LaunchedEffect(estado.mensaje) {
        val texto = estado.mensaje
        if (texto != null) {
            snackbarHostState.showSnackbar(texto)
            viewModel.limpiarMensaje()
        }
    }

    val estadoCarga = when {
        estado.isLoading -> EstadoCargaCamaras.CARGANDO
        mensajeError != null -> EstadoCargaCamaras.ERROR
        else -> EstadoCargaCamaras.CONTENIDO
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onVolver) { Text("← Volver al Inicio") }
            Text(
                text = "Cámaras",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${estado.enLinea} de ${estado.camaras.size} en línea",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (puedeGestionar) {
                Button(
                    onClick = {
                        camaraEnEdicion = null
                        formAbierto = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Nueva cámara") }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Simular error de red",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(
                    checked = estado.simularError,
                    onCheckedChange = viewModel::onSimularErrorChange
                )
            }

            if (estado.sinConexion) {
                AvisoSinConexion()
            }

            Crossfade(
                targetState = estadoCarga,
                label = "camaras_estado_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { estadoActual ->
                when (estadoActual) {
                    EstadoCargaCamaras.CARGANDO -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    EstadoCargaCamaras.ERROR -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = mensajeError.orEmpty(), color = MaterialTheme.colorScheme.error)
                        Button(onClick = viewModel::cargarCamaras) { Text("Reintentar") }
                    }
                    EstadoCargaCamaras.CONTENIDO -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(estado.camaras, key = { it.id }) { camara ->
                            TarjetaCamara(
                                camara = camara,
                                puedeGestionar = puedeGestionar,
                                onClick = { onAbrirCamara(camara.id) },
                                onEditar = {
                                    camaraEnEdicion = camara
                                    formAbierto = true
                                },
                                onEliminar = { camaraAEliminar = camara }
                            )
                        }
                    }
                }
            }
        }
    }

    if (formAbierto) {
        CamaraFormDialog(
            inicial = camaraEnEdicion,
            onCancelar = { formAbierto = false },
            onGuardar = { nombre, zona, estadoCamara ->
                formAbierto = false
                val editando = camaraEnEdicion
                if (editando == null) {
                    viewModel.crearCamara(nombre, zona, estadoCamara)
                } else {
                    viewModel.editarCamara(editando.id, nombre, zona, estadoCamara)
                }
            }
        )
    }

    camaraAEliminar?.let { camara ->
        AlertDialog(
            onDismissRequest = { camaraAEliminar = null },
            title = { Text("Eliminar cámara") },
            text = { Text("Se eliminará ${camara.nombre}. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarCamara(camara.id)
                    camaraAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { camaraAEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaCamara(
    camara: Camara,
    puedeGestionar: Boolean,
    onClick: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enLinea = camara.estado == EstadoCamara.EN_LINEA
    val colorObjetivo = when (camara.estado) {
        EstadoCamara.EN_LINEA -> Color(0xFF15803D)
        EstadoCamara.SIN_CONEXION -> MaterialTheme.colorScheme.error
        EstadoCamara.MANTENCION -> Color(0xFFB45309)
    }
    val colorEstado by animateColorAsState(
        targetValue = colorObjetivo,
        label = "estado_camara_color"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enLinea) { onClick() }
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Color(0xFF0F172A))
                .padding(8.dp)
        ) {
            Text(
                text = if (camara.grabando) "● REC" else if (enLinea) "EN PAUSA" else "OFFLINE",
                color = if (camara.grabando) Color(0xFFF87171) else Color(0xFFCBD5E1),
                style = MaterialTheme.typography.labelSmall
            )
        }
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = camara.nombre,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = camara.zona,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "● ${camara.estado.etiqueta}",
                style = MaterialTheme.typography.bodySmall,
                color = colorEstado,
                fontWeight = FontWeight.SemiBold
            )
            if (puedeGestionar) {
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onEditar) { Text("Editar") }
                    TextButton(onClick = onEliminar) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}