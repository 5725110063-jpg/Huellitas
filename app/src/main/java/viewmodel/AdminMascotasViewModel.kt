package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Mascota
import com.example.huellitas.repository.MascotaRepository

class AdminMascotasViewModel : ViewModel() {

    private val repositorio = MascotaRepository()

    var mascotas by mutableStateOf<List<Mascota>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        cargando = true
        repositorio.obtenerTodas {
            mascotas = it
            cargando = false
        }
    }

    fun guardar(mascota: Mascota) {
        repositorio.guardarMascota(mascota) { exito ->
            mensaje = if (exito) "Mascota guardada" else "No se pudo guardar la mascota"
            cargar()
        }
    }

    fun eliminar(mascota: Mascota) {
        repositorio.eliminarMascota(mascota.idMascota) { texto ->
            mensaje = texto
            cargar()
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}