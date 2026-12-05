package com.example.huellitas.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.huellitas.viewmodel.AuthViewModel

@Composable
fun EditarPerfilScreen(
    authViewModel: AuthViewModel,
    onTerminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usuario = authViewModel.usuarioActual
    var nombre by remember(usuario) { mutableStateOf(usuario?.nombre ?: "") }
    var apellido by remember(usuario) { mutableStateOf(usuario?.apellido ?: "") }
    var telefono by remember(usuario) { mutableStateOf(usuario?.telefono ?: "") }
    val contexto = LocalContext.current

    LaunchedEffect(authViewModel.mensaje) {
        authViewModel.mensaje?.let { texto ->
            Toast.makeText(contexto, texto, Toast.LENGTH_SHORT).show()
            authViewModel.limpiarMensaje()
        }
    }

    LaunchedEffect(authViewModel.perfilGuardado) {
        if (authViewModel.perfilGuardado) {
            Toast.makeText(contexto, "Perfil actualizado", Toast.LENGTH_SHORT).show()
            authViewModel.reiniciarPerfilGuardado()
            onTerminar()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Editar datos", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = apellido,
            onValueChange = { apellido = it },
            label = { Text("Apellido") },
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
            value = usuario?.correo ?: "",
            onValueChange = {},
            label = { Text("Correo electrónico (no se puede cambiar)") },
            enabled = false,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { authViewModel.actualizarPerfil(nombre, apellido, telefono) },
            enabled = !authViewModel.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (authViewModel.cargando) "Guardando..." else "Guardar cambios")
        }

        OutlinedButton(
            onClick = onTerminar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancelar")
        }
    }
}