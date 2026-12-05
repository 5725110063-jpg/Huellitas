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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellitas.model.Categoria
import com.example.huellitas.viewmodel.AdminCategoriasViewModel

@Composable
fun AdminCategoriasScreen(
    modifier: Modifier = Modifier,
    adminViewModel: AdminCategoriasViewModel = viewModel()
) {
    val contexto = LocalContext.current
    var formulario by remember { mutableStateOf<Categoria?>(null) }
    var porEliminar by remember { mutableStateOf<Categoria?>(null) }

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
        Text("Categorías", style = MaterialTheme.typography.headlineMedium)

        Button(
            onClick = { formulario = Categoria() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar categoría")
        }

        if (adminViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (adminViewModel.categorias.isEmpty()) {
            Text("No hay categorías")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(adminViewModel.categorias) { categoria ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(categoria.nombre, style = MaterialTheme.typography.titleMedium)
                                if (categoria.descripcion.isNotBlank()) {
                                    Text(categoria.descripcion)
                                }
                            }
                            IconButton(onClick = { formulario = categoria }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { porEliminar = categoria }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    formulario?.let { categoria ->
        FormularioCategoria(
            inicial = categoria,
            onGuardar = {
                adminViewModel.guardar(it)
                formulario = null
            },
            onCancelar = { formulario = null }
        )
    }

    porEliminar?.let { categoria ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar categoría") },
            text = { Text("¿Eliminar \"${categoria.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    adminViewModel.eliminar(categoria)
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
private fun FormularioCategoria(
    inicial: Categoria,
    onGuardar: (Categoria) -> Unit,
    onCancelar: () -> Unit
) {
    val esNueva = inicial.idCategoria.isEmpty()
    var nombre by remember { mutableStateOf(inicial.nombre) }
    var descripcion by remember { mutableStateOf(inicial.descripcion) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (esNueva) "Nueva categoría" else "Editar categoría") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nombre.isBlank()) {
                    error = "Escribe el nombre"
                } else {
                    onGuardar(
                        inicial.copy(
                            nombre = nombre.trim(),
                            descripcion = descripcion.trim()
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