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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellitas.viewmodel.CarritoViewModel
import com.example.huellitas.viewmodel.TiendaViewModel

@Composable
fun TiendaScreen(
    modifier: Modifier = Modifier,
    tiendaViewModel: TiendaViewModel = viewModel(),
    carritoViewModel: CarritoViewModel = viewModel(),
    onVerCarrito: () -> Unit = {}
) {
    val contexto = LocalContext.current

    LaunchedEffect(Unit) {
        tiendaViewModel.cargarDatos()
    }

    LaunchedEffect(carritoViewModel.mensaje) {
        carritoViewModel.mensaje?.let { texto ->
            Toast.makeText(contexto, texto, Toast.LENGTH_SHORT).show()
            carritoViewModel.limpiarMensaje()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tienda", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = onVerCarrito) {
                Text("Ver carrito")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = tiendaViewModel.categoriaSeleccionada == null,
                    onClick = { tiendaViewModel.seleccionarCategoria(null) },
                    label = { Text("Todos") }
                )
            }
            items(tiendaViewModel.categorias) { categoria ->
                FilterChip(
                    selected = tiendaViewModel.categoriaSeleccionada == categoria.idCategoria,
                    onClick = { tiendaViewModel.seleccionarCategoria(categoria.idCategoria) },
                    label = { Text(categoria.nombre) }
                )
            }
        }

        if (tiendaViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (tiendaViewModel.productosFiltrados().isEmpty()) {
            Text("No hay productos en esta categoría")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tiendaViewModel.productosFiltrados()) { producto ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(producto.descripcion, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "$" + "%.2f".format(producto.precio),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Button(onClick = { carritoViewModel.agregar(producto) }) {
                                Text("Agregar al carrito")
                            }
                        }
                    }
                }
            }
        }
    }
}