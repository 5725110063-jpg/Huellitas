package com.example.huellitas.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AdminScreen(
    onVerSolicitudes: () -> Unit,
    onVerPedidos: () -> Unit,
    onVerProductos: () -> Unit,
    onVerCategorias: () -> Unit,
    onVerMascotas: () -> Unit,
    onVerVeterinarios: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Administración", style = MaterialTheme.typography.headlineMedium)

        OutlinedButton(
            onClick = onVerProductos,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Productos")
        }

        OutlinedButton(
            onClick = onVerCategorias,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Categorías")
        }

        OutlinedButton(
            onClick = onVerMascotas,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mascotas")
        }

        OutlinedButton(
            onClick = onVerVeterinarios,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Veterinarios")
        }

        OutlinedButton(
            onClick = onVerPedidos,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pedidos")
        }

        OutlinedButton(
            onClick = onVerSolicitudes,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Solicitudes de adopción")
        }
    }
}