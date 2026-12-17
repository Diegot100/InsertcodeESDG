package com.example.insertcodeesalasdg.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.insertcodeesalasdg.model.AccionRegistro
import com.example.insertcodeesalasdg.model.EstadoAtencion
import com.example.insertcodeesalasdg.model.EventoAlerta
import com.example.insertcodeesalasdg.model.Prioridad
import com.example.insertcodeesalasdg.model.roles.Permiso
import com.example.insertcodeesalasdg.model.roles.PerfilRol
import com.example.insertcodeesalasdg.ui.components.AvisoSinConexion
import com.example.insertcodeesalasdg.ui.components.EventoFormDialog
import com.example.insertcodeesalasdg.viewmodel.EstadoViewModel

@Composable
fun EstadoScreen(
    viewModel: EstadoViewModel,
    perfil: PerfilRol?,
    onVolver: () -> Unit = {}
) {
    val eventos by viewModel.eventos.collectAsState()
    val acciones by viewModel.acciones.collectAsState()
    val camaras by viewModel.camaras.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val sinConexion by viewModel.sinConexion.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var formAbierto by remember { mutableStateOf(false) }
    var eventoEnEdicion by remember { mutableStateOf<EventoAlerta?>(null) }
    var eventoAEliminar by remember { mutableStateOf<EventoAlerta?>(null) }

    val puedeCrear = perfil?.tiene(Permiso.CREAR_EVENTO) == true
    val puedeEditar = perfil?.tiene(Permiso.EDITAR_EVENTO) == true
    val puedeCambiar = perfil?.tiene(Permiso.CAMBIAR_ESTADO) == true
    val puedeEliminar = perfil?.tiene(Permiso.ELIMINAR_EVENTO) == true

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LaunchedEffect(mensaje) {
        val texto = mensaje
        if (texto != null) {
            snackbarHostState.showSnackbar(texto)
            viewModel.limpiarMensaje()
        }
    }

    val mensajeError = error
    val pendientes = eventos.count { it.estadoAtencion == EstadoAtencion.PENDIENTE }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (puedeCrear) {
                ExtendedFloatingActionButton(onClick = {
                    eventoEnEdicion = null
                    formAbierto = true
                }) { Text("Nuevo evento") }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onVolver) { Text("← Volver al Inicio") }
                    Text(
                        text = "Alertas y eventos",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$pendientes pendientes de ${eventos.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (sinConexion) {
                item { AvisoSinConexion() }
            }

            item {
                Crossfade(
                    targetState = Triple(isLoading && eventos.isEmpty(), mensajeError, eventos.isEmpty()),
                    label = "estado_eventos_crossfade"
                ) { (cargandoInicial, errorActual, sinEventos) ->
                    when {
                        cargandoInicial -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        errorActual != null -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(text = errorActual, color = MaterialTheme.colorScheme.error)
                                Button(onClick = viewModel::cargar) { Text("Reintentar") }
                            }
                        }
                        sinEventos -> {
                            Text(
                                text = "No hay eventos registrados por ahora.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        else -> Spacer(modifier = Modifier.height(0.dp))
                    }
                }
            }

            items(eventos, key = { it.id }) { evento ->
                TarjetaEvento(
                    evento = evento,
                    puedeCambiar = puedeCambiar,
                    puedeEditar = puedeEditar,
                    puedeEliminar = puedeEliminar,
                    onCambiar = { nuevo -> viewModel.cambiarEstadoAlerta(evento.id, nuevo) },
                    onEditar = {
                        eventoEnEdicion = evento
                        formAbierto = true
                    },
                    onEliminar = { eventoAEliminar = evento }
                )
            }

            item {
                Text(
                    text = "Historial de acciones",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (acciones.isEmpty()) {
                item {
                    Text(
                        text = "Aún no hay acciones registradas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(acciones, key = { it.id }) { accion ->
                FilaAccion(accion = accion)
            }

            item { Spacer(modifier = Modifier.height(88.dp)) }
        }
    }

    if (formAbierto) {
        EventoFormDialog(
            inicial = eventoEnEdicion,
            camaras = camaras,
            onCancelar = { formAbierto = false },
            onGuardar = { camaraId, ubicacion, prioridad, descripcion ->
                formAbierto = false
                val editando = eventoEnEdicion
                if (editando == null) {
                    viewModel.crearEvento(camaraId, ubicacion, prioridad, descripcion)
                } else {
                    viewModel.editarEvento(editando.id, camaraId, ubicacion, prioridad, descripcion)
                }
            }
        )
    }

    eventoAEliminar?.let { evento ->
        AlertDialog(
            onDismissRequest = { eventoAEliminar = null },
            title = { Text("Eliminar evento") },
            text = { Text("Se eliminará el evento de ${evento.camaraId}. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarEvento(evento.id)
                    eventoAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { eventoAEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaEvento(
    evento: EventoAlerta,
    puedeCambiar: Boolean,
    puedeEditar: Boolean,
    puedeEliminar: Boolean,
    onCambiar: (EstadoAtencion) -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorObjetivo = when (evento.prioridad) {
        Prioridad.ALTA -> MaterialTheme.colorScheme.error
        Prioridad.MEDIA -> Color(0xFFB45309)
        Prioridad.BAJA -> Color(0xFF15803D)
    }
    val colorPrioridad by animateColorAsState(
        targetValue = colorObjetivo,
        label = "prioridad_color"
    )
    val etiquetaEstado = when (evento.estadoAtencion) {
        EstadoAtencion.PENDIENTE -> "Pendiente"
        EstadoAtencion.EN_PROCESO -> "En proceso"
        EstadoAtencion.ATENDIDO -> "Atendido"
    }

    var presionada by remember { mutableStateOf(false) }
    val escala by animateFloatAsState(
        targetValue = if (presionada) 0.985f else 1f,
        label = "tarjeta_evento_escala"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        presionada = true
                        tryAwaitRelease()
                        presionada = false
                    }
                )
            }
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = evento.camaraId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "● ${evento.prioridad.name}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorPrioridad,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(text = evento.descripcion, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${evento.ubicacionReferencial} · $etiquetaEstado",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (puedeCambiar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onCambiar(EstadoAtencion.EN_PROCESO) },
                        enabled = evento.estadoAtencion == EstadoAtencion.PENDIENTE,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("En proceso")
                    }
                    Button(
                        onClick = { onCambiar(EstadoAtencion.ATENDIDO) },
                        enabled = evento.estadoAtencion != EstadoAtencion.ATENDIDO,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Atendido")
                    }
                }
            }
            if (puedeEditar || puedeEliminar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (puedeEditar) TextButton(onClick = onEditar) { Text("Editar") }
                    if (puedeEliminar) {
                        TextButton(onClick = onEliminar) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaAccion(
    accion: AccionRegistro,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = "${accion.accion} · evento #${accion.eventoId}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "${accion.usuario} · ${accion.fecha}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}