package com.example.huellitas.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.huellitas.model.Usuario

@Composable
fun InicioScreen(
    usuario: Usuario?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "¡Hola, ${usuario?.nombre ?: ""}! 🐾",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            "¿Qué te gustaría hacer hoy?",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}