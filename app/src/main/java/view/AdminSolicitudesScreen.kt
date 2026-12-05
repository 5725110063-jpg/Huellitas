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
import com.example.huellitas.viewmodel.AdminSolicitudesViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminSolicitudesScreen(
    modifier: Modifier = Modifier,
    adminViewModel: AdminSolicitudesViewModel = viewModel()
) {
    val contexto = LocalContext.current
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val estados = listOf("En revisión", "Aprobada", "Rechazada")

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
        Text("Solicitudes de adopción", style = MaterialTheme.typography.headlineMedium)

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = adminViewModel.estadoFiltro == null,
                    onClick = { adminViewModel.seleccionarEstado(null) },
                    label = { Text("Todas") }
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
        } else if (adminViewModel.solicitudesFiltradas().isEmpty()) {
            Text("No hay solicitudes")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(adminViewModel.solicitudesFiltradas()) { solicitud ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                solicitud.nombreMascota,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Solicitante: " +
                                        (adminViewModel.nombres[solicitud.idUsuario] ?: "Desconocido")
                            )
                            Text(formato.format(solicitud.fechaSolicitud))
                            Text("Estado: ${solicitud.estado}")
                            Text("Motivo: ${solicitud.motivo}")

                            if (solicitud.estado == "En revisión") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            adminViewModel.cambiarEstado(solicitud, "Aprobada")
                                        }
                                    ) { Text("Aprobar") }
                                    OutlinedButton(
                                        onClick = {
                                            adminViewModel.cambiarEstado(solicitud, "Rechazada")
                                        }
                                    ) { Text("Rechazar") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}