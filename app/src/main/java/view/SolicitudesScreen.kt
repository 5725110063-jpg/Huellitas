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
import com.example.huellitas.viewmodel.SolicitudesViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SolicitudesScreen(
    modifier: Modifier = Modifier,
    solicitudesViewModel: SolicitudesViewModel = viewModel()
) {
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        solicitudesViewModel.cargarSolicitudes()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mis solicitudes", style = MaterialTheme.typography.headlineMedium)

        if (solicitudesViewModel.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (solicitudesViewModel.solicitudes.isEmpty()) {
            Text("Aún no has enviado solicitudes de adopción")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(solicitudesViewModel.solicitudes) { solicitud ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                solicitud.nombreMascota,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(formato.format(solicitud.fechaSolicitud))
                            Text("Estado: ${solicitud.estado}")
                            Text("Motivo: ${solicitud.motivo}")
                        }
                    }
                }
            }
        }
    }
}