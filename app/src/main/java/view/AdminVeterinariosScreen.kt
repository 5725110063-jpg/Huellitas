package com.example.huellitas.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellitas.model.Veterinario
import com.example.huellitas.viewmodel.AdminVeterinariosViewModel

@Composable
fun AdminVeterinariosScreen(
    modifier: Modifier = Modifier,
    adminViewModel: AdminVeterinariosViewModel = viewModel()
) {
    val contexto = LocalContext.current
    var formulario by remember { mutableStateOf<Veterinario?>(null) }
    var porEliminar by remember { mutableStateOf<Veterinario?>(null) }

    LaunchedEffect(Unit) {
        adminViewModel.cargar()
    }

    LaunchedEffect(adminViewModel.mensaje) {
        adminViewModel.mensaje?.let { texto ->
            Toast.makeText(contexto, texto, Toast.LENGTH_SHORT).show()
            adminViewModel.limpiarMensaje()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Veterinarios", style = MaterialTheme.typography.headlineMedium)

        Button(
            onClick = { formulario = Veterinario() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar veterinario")
        }

        if (adminViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (adminViewModel.veterinarios.isEmpty()) {
            Text("No hay veterinarios")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(adminViewModel.veterinarios) { veterinario ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    veterinario.nombre,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (veterinario.especialidad.isNotBlank()) {
                                    Text(veterinario.especialidad)
                                }
                                Text("Tel: ${veterinario.telefono}")
                                Text(veterinario.direccion)
                                if (veterinario.horario.isNotBlank()) {
                                    Text(veterinario.horario)
                                }
                            }
                            IconButton(onClick = { formulario = veterinario }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { porEliminar = veterinario }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    formulario?.let { veterinario ->
        FormularioVeterinario(
            inicial = veterinario,
            onGuardar = {
                adminViewModel.guardar(it)
                formulario = null
            },
            onCancelar = { formulario = null }
        )
    }

    porEliminar?.let { veterinario ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar veterinario") },
            text = { Text("¿Eliminar \"${veterinario.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    adminViewModel.eliminar(veterinario)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun FormularioVeterinario(
    inicial: Veterinario,
    onGuardar: (Veterinario) -> Unit,
    onCancelar: () -> Unit
) {
    val esNuevo = inicial.idVeterinario.isEmpty()
    var nombre by remember { mutableStateOf(inicial.nombre) }
    var especialidad by remember { mutableStateOf(inicial.especialidad) }
    var telefono by remember { mutableStateOf(inicial.telefono) }
    var direccion by remember { mutableStateOf(inicial.direccion) }
    var horario by remember { mutableStateOf(inicial.horario) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (esNuevo) "Nuevo veterinario" else "Editar veterinario") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre o clínica") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = especialidad,
                    onValueChange = { especialidad = it },
                    label = { Text("Especialidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = direccion,
                    onValueChange = { direccion = it },
                    label = { Text("Dirección") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = horario,
                    onValueChange = { horario = it },
                    label = { Text("Horario de atención") },
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    nombre.isBlank() -> error = "Escribe el nombre"
                    telefono.isBlank() -> error = "Escribe el teléfono"
                    direccion.isBlank() -> error = "Escribe la dirección"
                    else -> onGuardar(
                        inicial.copy(
                            nombre = nombre.trim(),
                            especialidad = especialidad.trim(),
                            telefono = telefono.trim(),
                            direccion = direccion.trim(),
                            horario = horario.trim()
                        )
                    )
                }
            }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}