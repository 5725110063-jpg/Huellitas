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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material3.FilterChip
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
import com.example.huellitas.model.Mascota
import com.example.huellitas.viewmodel.AdminMascotasViewModel

@Composable
fun AdminMascotasScreen(
    modifier: Modifier = Modifier,
    adminViewModel: AdminMascotasViewModel = viewModel()
) {
    val contexto = LocalContext.current
    var formulario by remember { mutableStateOf<Mascota?>(null) }
    var porEliminar by remember { mutableStateOf<Mascota?>(null) }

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
        Text("Mascotas", style = MaterialTheme.typography.headlineMedium)

        Button(
            onClick = { formulario = Mascota() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar mascota")
        }

        if (adminViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (adminViewModel.mascotas.isEmpty()) {
            Text("No hay mascotas")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(adminViewModel.mascotas) { mascota ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(mascota.nombre, style = MaterialTheme.typography.titleMedium)
                                val edadTexto = if (mascota.edad == 1) "1 año" else "${mascota.edad} años"
                                Text("${mascota.especie} · ${mascota.raza} · $edadTexto")
                                Text("${mascota.sexo} · ${mascota.estado}")
                            }
                            IconButton(onClick = { formulario = mascota }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { porEliminar = mascota }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    formulario?.let { mascota ->
        FormularioMascota(
            inicial = mascota,
            onGuardar = {
                adminViewModel.guardar(it)
                formulario = null
            },
            onCancelar = { formulario = null }
        )
    }

    porEliminar?.let { mascota ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar mascota") },
            text = { Text("¿Eliminar a \"${mascota.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    adminViewModel.eliminar(mascota)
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
private fun OpcionesChips(
    opciones: List<String>,
    seleccion: String,
    onSeleccion: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(opciones) { opcion ->
            FilterChip(
                selected = seleccion == opcion,
                onClick = { onSeleccion(opcion) },
                label = { Text(opcion) }
            )
        }
    }
}

@Composable
private fun FormularioMascota(
    inicial: Mascota,
    onGuardar: (Mascota) -> Unit,
    onCancelar: () -> Unit
) {
    val esNueva = inicial.idMascota.isEmpty()
    var nombre by remember { mutableStateOf(inicial.nombre) }
    var especie by remember { mutableStateOf(inicial.especie) }
    var raza by remember { mutableStateOf(inicial.raza) }
    var edad by remember { mutableStateOf(if (esNueva) "" else inicial.edad.toString()) }
    var sexo by remember { mutableStateOf(inicial.sexo) }
    var descripcion by remember { mutableStateOf(inicial.descripcion) }
    var estado by remember { mutableStateOf(inicial.estado) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (esNueva) "Nueva mascota" else "Editar mascota") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Especie")
                OpcionesChips(listOf("Perro", "Gato", "Otro"), especie) { especie = it }
                OutlinedTextField(
                    value = raza,
                    onValueChange = { raza = it },
                    label = { Text("Raza") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = edad,
                    onValueChange = { edad = it },
                    label = { Text("Edad (años)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Sexo")
                OpcionesChips(listOf("Macho", "Hembra"), sexo) { sexo = it }
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Estado")
                OpcionesChips(listOf("Disponible", "Adoptada"), estado) { estado = it }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val edadNumero = edad.toIntOrNull()
                when {
                    nombre.isBlank() -> error = "Escribe el nombre"
                    especie.isEmpty() -> error = "Elige la especie"
                    edadNumero == null || edadNumero < 0 -> error = "Edad no válida"
                    sexo.isEmpty() -> error = "Elige el sexo"
                    else -> onGuardar(
                        inicial.copy(
                            nombre = nombre.trim(),
                            especie = especie,
                            raza = raza.trim(),
                            edad = edadNumero,
                            sexo = sexo,
                            descripcion = descripcion.trim(),
                            estado = estado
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