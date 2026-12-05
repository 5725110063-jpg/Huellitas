package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Veterinario
import com.example.huellitas.repository.VeterinarioRepository

class AdminVeterinariosViewModel : ViewModel() {

    private val repositorio = VeterinarioRepository()

    var veterinarios by mutableStateOf<List<Veterinario>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        cargando = true
        repositorio.obtenerVeterinarios {
            veterinarios = it
            cargando = false
        }
    }

    fun guardar(veterinario: Veterinario) {
        repositorio.guardarVeterinario(veterinario) { exito ->
            mensaje = if (exito) "Veterinario guardado" else "No se pudo guardar el veterinario"
            cargar()
        }
    }

    fun eliminar(veterinario: Veterinario) {
        repositorio.eliminarVeterinario(veterinario.idVeterinario) { exito ->
            mensaje = if (exito) "Veterinario eliminado" else "No se pudo eliminar el veterinario"
            cargar()
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}