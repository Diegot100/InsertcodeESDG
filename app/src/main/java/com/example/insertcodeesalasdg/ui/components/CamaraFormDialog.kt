package com.example.insertcodeesalasdg.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.insertcodeesalasdg.model.Camara
import com.example.insertcodeesalasdg.model.ErroresCamara
import com.example.insertcodeesalasdg.model.EstadoCamara
import com.example.insertcodeesalasdg.model.validarCamara

@Composable
fun CamaraFormDialog(
    inicial: Camara?,
    onCancelar: () -> Unit,
    onGuardar: (String, String, EstadoCamara) -> Unit
) {
    var nombre by remember { mutableStateOf(inicial?.nombre ?: "") }
    var zona by remember { mutableStateOf(inicial?.zona ?: "") }
    var estado by remember { mutableStateOf(inicial?.estado ?: EstadoCamara.EN_LINEA) }
    var errores by remember { mutableStateOf(ErroresCamara()) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (inicial == null) "Nueva cámara" else "Editar cámara") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        errores = errores.copy(nombre = null)
                    },
                    label = { Text("Nombre") },
                    isError = errores.nombre != null,
                    supportingText = { errores.nombre?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = zona,
                    onValueChange = {
                        zona = it
                        errores = errores.copy(zona = null)
                    },
                    label = { Text("Zona") },
                    isError = errores.zona != null,
                    supportingText = { errores.zona?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Estado", style = MaterialTheme.typography.labelLarge)
                EstadoCamara.values().forEach { opcion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { estado = opcion },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = estado == opcion, onClick = { estado = opcion })
                        Text(opcion.etiqueta)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val validacion = validarCamara(nombre, zona)
                errores = validacion
                if (!validacion.hayErrores) onGuardar(nombre, zona, estado)
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}