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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellitas.viewmodel.AdminPedidosViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminPedidosScreen(
    modifier: Modifier = Modifier,
    adminViewModel: AdminPedidosViewModel = viewModel()
) {
    val contexto = LocalContext.current
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val estados = listOf("Pendiente", "En proceso", "Entregado", "Cancelado")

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
        Text("Gestión de pedidos", style = MaterialTheme.typography.headlineMedium)

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = adminViewModel.estadoFiltro == null,
                    onClick = { adminViewModel.seleccionarEstado(null) },
                    label = { Text("Todos") }
                )
            }
            items(estados) { estado ->
                FilterChip(
                    selected = adminViewModel.estadoFiltro == estado,
                    onClick = { adminViewModel.seleccionarEstado(estado) },
                    label = { Text(estado) }
                )
            }
        }

        if (adminViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (adminViewModel.pedidosFiltrados().isEmpty()) {
            Text("No hay pedidos")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(adminViewModel.pedidosFiltrados()) { pedido ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Pedido #" + pedido.idPedido.take(6).uppercase(),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Cliente: " +
                                        (adminViewModel.nombres[pedido.idUsuario] ?: "Desconocido")
                            )
                            Text(formato.format(pedido.fecha))
                            Text("Estado: ${pedido.estado}")
                            pedido.detalles.forEach { detalle ->
                                Text("${detalle.cantidad} x ${detalle.nombre}")
                            }
                            Text(
                                "Total: $" + "%.2f".format(pedido.total),
                                style = MaterialTheme.typography.titleSmall
                            )

                            val siguientes = adminViewModel.siguientesEstados(pedido.estado)
                            if (siguientes.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    siguientes.forEach { nuevoEstado ->
                                        if (nuevoEstado == "Cancelado") {
                                            OutlinedButton(
                                                onClick = {
                                                    adminViewModel.cambiarEstado(pedido, nuevoEstado)
                                                }
                                            ) { Text(nuevoEstado) }
                                        } else {
                                            Button(
                                                onClick = {
                                                    adminViewModel.cambiarEstado(pedido, nuevoEstado)
                                                }
                                            ) { Text(nuevoEstado) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
