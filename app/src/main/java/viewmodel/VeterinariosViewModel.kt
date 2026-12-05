package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Veterinario
import com.example.huellitas.repository.VeterinarioRepository

class VeterinariosViewModel : ViewModel() {

    private val repositorio = VeterinarioRepository()

    var veterinarios by mutableStateOf<List<Veterinario>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set

    fun cargarVeterinarios() {
        cargando = true
        repositorio.obtenerVeterinarios {
            veterinarios = it
            cargando = false
        }
    }
}