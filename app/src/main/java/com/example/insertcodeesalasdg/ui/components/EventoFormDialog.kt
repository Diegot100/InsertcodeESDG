package com.example.insertcodeesalasdg.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.insertcodeesalasdg.model.Camara
import com.example.insertcodeesalasdg.model.ErroresEvento
import com.example.insertcodeesalasdg.model.EventoAlerta
import com.example.insertcodeesalasdg.model.Prioridad
import com.example.insertcodeesalasdg.model.validarEvento

@Composable
fun EventoFormDialog(
    inicial: EventoAlerta?,
    camaras: List<Camara>,
    onCancelar: () -> Unit,
    onGuardar: (Int, String, Prioridad, String) -> Unit
) {
    var camaraId by remember { mutableStateOf(inicial?.camaraNumero?.takeIf { it > 0 }) }
    var ubicacion by remember { mutableStateOf(inicial?.ubicacionReferencial ?: "") }
    var prioridad by remember { mutableStateOf(inicial?.prioridad) }
    var descripcion by remember { mutableStateOf(inicial?.descripcion ?: "") }
    var errores by remember { mutableStateOf(ErroresEvento()) }
    var menuAbierto by remember { mutableStateOf(false) }

    val textoCamara = camaras.find { it.id == camaraId }?.nombre
        ?: camaraId?.let { "CAM-%02d".format(it) }
        ?: "Selecciona una cámara"

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial == null) "Nuevo evento" else "Editar evento") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    OutlinedButton(
                        onClick = { menuAbierto = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(textoCamara) }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        camaras.forEach { camara ->
                            DropdownMenuItem(
                                text = { Text("${camara.nombre} · ${camara.zona}") },
                                onClick = {
                                    camaraId = camara.id
                                    errores = errores.copy(camara = null)
                                    menuAbierto = false
                                }
                            )
                        }
                    }
                }
                errores.camara?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = {
                        ubicacion = it
                        errores = errores.copy(ubicacion = null)
                    },
                    label = { Text("Ubicación referencial") },
                    isError = errores.ubicacion != null,
                    supportingText = { errores.ubicacion?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Prioridad", style = MaterialTheme.typography.labelLarge)
                Prioridad.values().forEach { opcion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                prioridad = opcion
                                errores = errores.copy(prioridad = null)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = prioridad == opcion, onClick = {
                            prioridad = opcion
                            errores = errores.copy(prioridad = null)
                        })
                        Text(opcion.name)
                    }
                }
                errores.prioridad?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = {
                        descripcion = it
                        errores = errores.copy(descripcion = null)
                    },
                    label = { Text("Descripción") },
                    isError = errores.descripcion != null,
                    supportingText = { errores.descripcion?.let { Text(it) } },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val validacion = validarEvento(camaraId, ubicacion, prioridad, descripcion)
                errores = validacion
                val camaraElegida = camaraId
                val prioridadElegida = prioridad
                if (!validacion.hayErrores && camaraElegida != null && prioridadElegida != null) {
                    onGuardar(camaraElegida, ubicacion, prioridadElegida, descripcion)
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}