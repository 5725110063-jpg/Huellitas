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
import com.example.huellitas.model.Categoria
import com.example.huellitas.model.Producto
import com.example.huellitas.viewmodel.AdminProductosViewModel

@Composable
fun AdminProductosScreen(
    modifier: Modifier = Modifier,
    adminViewModel: AdminProductosViewModel = viewModel()
) {
    val contexto = LocalContext.current
    var formulario by remember { mutableStateOf<Producto?>(null) }
    var porEliminar by remember { mutableStateOf<Producto?>(null) }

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
        Text("Productos", style = MaterialTheme.typography.headlineMedium)

        Button(
            onClick = { formulario = Producto() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar producto")
        }

        if (adminViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (adminViewModel.productos.isEmpty()) {
            Text("No hay productos")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(adminViewModel.productos) { producto ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(adminViewModel.nombreCategoria(producto.idCategoria))
                                Text("$" + "%.2f".format(producto.precio) + "  ·  Stock: ${producto.stock}")
                            }
                            IconButton(onClick = { formulario = producto }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { porEliminar = producto }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    formulario?.let { producto ->
        FormularioProducto(
            inicial = producto,
            categorias = adminViewModel.categorias,
            onGuardar = {
                adminViewModel.guardar(it)
                formulario = null
            },
            onCancelar = { formulario = null }
        )
    }

    porEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Eliminar \"${producto.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    adminViewModel.eliminar(producto)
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
private fun FormularioProducto(
    inicial: Producto,
    categorias: List<Categoria>,
    onGuardar: (Producto) -> Unit,
    onCancelar: () -> Unit
) {
    val esNuevo = inicial.idProducto.isEmpty()
    var nombre by remember { mutableStateOf(inicial.nombre) }
    var descripcion by remember { mutableStateOf(inicial.descripcion) }
    var precio by remember { mutableStateOf(if (esNuevo) "" else inicial.precio.toString()) }
    var stock by remember { mutableStateOf(if (esNuevo) "" else inicial.stock.toString()) }
    var idCategoria by remember { mutableStateOf(inicial.idCategoria) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (esNuevo) "Nuevo producto" else "Editar producto") },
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
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = { Text("Precio") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it },
                    label = { Text("Stock") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Categoría")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categorias) { categoria ->
                        FilterChip(
                            selected = idCategoria == categoria.idCategoria,
                            onClick = { idCategoria = categoria.idCategoria },
                            label = { Text(categoria.nombre) }
                        )
                    }
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val precioNumero = precio.replace(',', '.').toDoubleOrNull()
                val stockNumero = stock.toIntOrNull()
                when {
                    nombre.isBlank() -> error = "Escribe el nombre"
                    precioNumero == null || precioNumero <= 0 -> error = "Precio no válido"
                    stockNumero == null || stockNumero < 0 -> error = "Stock no válido"
                    idCategoria.isEmpty() -> error = "Elige una categoría"
                    else -> onGuardar(
                        inicial.copy(
                            nombre = nombre.trim(),
                            descripcion = descripcion.trim(),
                            precio = precioNumero,
                            stock = stockNumero,
                            idCategoria = idCategoria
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