package com.example.huellitas.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellitas.viewmodel.CarritoViewModel

@Composable
fun CarritoScreen(
    modifier: Modifier = Modifier,
    carritoViewModel: CarritoViewModel = viewModel()
) {
    val contexto = LocalContext.current

    LaunchedEffect(Unit) {
        carritoViewModel.cargarCarrito()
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
        Text("Carrito", style = MaterialTheme.typography.headlineMedium)

        if (carritoViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (carritoViewModel.items.isEmpty()) {
            Text("Tu carrito está vacío")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(carritoViewModel.items) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(item.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("Precio: $" + "%.2f".format(item.precioUnitario))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        carritoViewModel.cambiarCantidad(item, item.cantidad - 1)
                                    }
                                ) { Text("-") }
                                Text("${item.cantidad}")
                                OutlinedButton(
                                    onClick = {
                                        carritoViewModel.cambiarCantidad(item, item.cantidad + 1)
                                    }
                                ) { Text("+") }
                                Spacer(modifier = Modifier.weight(1f))
                                Text("Subtotal: $" + "%.2f".format(item.subtotal()))
                            }
                        }
                    }
                }
            }
            Text(
                "Total: $" + "%.2f".format(carritoViewModel.total()),
                style = MaterialTheme.typography.titleLarge
            )
            Button(
                onClick = { carritoViewModel.realizarPedido() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Realizar pedido")
            }
        }
    }
}