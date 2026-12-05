package com.example.huellitas.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import com.example.huellitas.model.Mascota
import com.example.huellitas.viewmodel.AdopcionViewModel

@Composable
fun AdopcionScreen(
    modifier: Modifier = Modifier,
    adopcionViewModel: AdopcionViewModel = viewModel()
) {
    val contexto = LocalContext.current
    var mascotaSeleccionada by remember { mutableStateOf<Mascota?>(null) }
    var motivo by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        adopcionViewModel.cargarMascotas()
    }

    LaunchedEffect(adopcionViewModel.mensaje) {
        adopcionViewModel.mensaje?.let { texto ->
            Toast.makeText(contexto, texto, Toast.LENGTH_SHORT).show()
            adopcionViewModel.limpiarMensaje()
        }
    }

    mascotaSeleccionada?.let { mascota ->
        AlertDialog(
            onDismissRequest = {
                mascotaSeleccionada = null
                motivo = ""
            },
            title = { Text("Solicitar adopción de ${mascota.nombre}") },
            text = {
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("¿Por qué quieres adoptar a ${mascota.nombre}?") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        adopcionViewModel.enviarSolicitud(mascota, motivo)
                        if (motivo.isNotBlank()) {
                            mascotaSeleccionada = null
                            motivo = ""
                        }
                    }
                ) { Text("Enviar") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mascotaSeleccionada = null
                        motivo = ""
                    }
                ) { Text("Cancelar") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Adopción", style = MaterialTheme.typography.headlineMedium)

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = adopcionViewModel.especieSeleccionada == null,
                    onClick = { adopcionViewModel.seleccionarEspecie(null) },
                    label = { Text("Todos") }
                )
            }
            items(adopcionViewModel.especies()) { especie ->
                FilterChip(
                    selected = adopcionViewModel.especieSeleccionada == especie,
                    onClick = { adopcionViewModel.seleccionarEspecie(especie) },
                    label = { Text(especie) }
                )
            }
        }

        if (adopcionViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (adopcionViewModel.mascotasFiltradas().isEmpty()) {
            Text("No hay mascotas disponibles por el momento")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(adopcionViewModel.mascotasFiltradas()) { mascota ->
                    val textoEdad = if (mascota.edad == 1) "1 año" else "${mascota.edad} años"
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                mascota.nombre,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text("${mascota.especie} · ${mascota.raza}")
                            Text("$textoEdad · ${mascota.sexo}")
                            Text(
                                mascota.descripcion,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = { mascotaSeleccionada = mascota }) {
                                Text("Solicitar adopción")
                            }
                        }
                    }
                }
            }
        }
    }
}