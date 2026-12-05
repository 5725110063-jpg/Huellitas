package com.example.huellitas.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.huellitas.model.Usuario

@Composable
fun PerfilScreen(
    usuario: Usuario?,
    onEditarPerfil: () -> Unit,
    onVerPedidos: () -> Unit,
    onVerSolicitudes: () -> Unit,
    onVerAdmin: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mi perfil", style = MaterialTheme.typography.headlineMedium)
        Text("Nombre: ${usuario?.nombre ?: ""} ${usuario?.apellido ?: ""}")
        Text("Correo: ${usuario?.correo ?: ""}")
        Text("Teléfono: ${usuario?.telefono ?: ""}")

        OutlinedButton(
            onClick = onEditarPerfil,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Editar datos")
        }

        OutlinedButton(
            onClick = onVerPedidos,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mis pedidos")
        }

        OutlinedButton(
            onClick = onVerSolicitudes,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mis solicitudes de adopción")
        }

        if (usuario?.rol == "admin") {
            OutlinedButton(
                onClick = onVerAdmin,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Administración")
            }
        }

        Button(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}