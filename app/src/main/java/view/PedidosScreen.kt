package com.example.huellitas.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellitas.viewmodel.PedidosViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PedidosScreen(
    modifier: Modifier = Modifier,
    pedidosViewModel: PedidosViewModel = viewModel()
) {
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        pedidosViewModel.cargarPedidos()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mis pedidos", style = MaterialTheme.typography.headlineMedium)

        if (pedidosViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (pedidosViewModel.pedidos.isEmpty()) {
            Text("Aún no has realizado pedidos")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(pedidosViewModel.pedidos) { pedido ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Pedido #" + pedido.idPedido.take(6).uppercase(),
                                style = MaterialTheme.typography.titleMedium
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
                        }
                    }
                }
            }
        }
    }
}