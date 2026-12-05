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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.huellitas.viewmodel.VeterinariosViewModel

@Composable
fun VeterinariosScreen(
    modifier: Modifier = Modifier,
    veterinariosViewModel: VeterinariosViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        veterinariosViewModel.cargarVeterinarios()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Veterinarios y clínicas", style = MaterialTheme.typography.headlineMedium)

        if (veterinariosViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (veterinariosViewModel.veterinarios.isEmpty()) {
            Text("No hay veterinarios registrados")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(veterinariosViewModel.veterinarios) { veterinario ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                veterinario.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                veterinario.especialidad,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text("Teléfono: ${veterinario.telefono}")
                            Text("Dirección: ${veterinario.direccion}")
                            Text("Horario: ${veterinario.horario}")
                        }
                    }
                }
            }
        }
    }
}