package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Mascota
import com.example.huellitas.repository.MascotaRepository
import com.example.huellitas.repository.SolicitudRepository

class AdopcionViewModel : ViewModel() {

    private val repositorio = MascotaRepository()
    private val solicitudRepositorio = SolicitudRepository()

    var mascotas by mutableStateOf<List<Mascota>>(emptyList())
        private set
    var especieSeleccionada by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargarMascotas() {
        cargando = true
        repositorio.obtenerDisponibles {
            mascotas = it
            cargando = false
        }
    }

    fun seleccionarEspecie(especie: String?) {
        especieSeleccionada = especie
    }

    fun especies(): List<String> = mascotas.map { it.especie }.distinct().sorted()

    fun mascotasFiltradas(): List<Mascota> {
        val seleccion = especieSeleccionada
        return if (seleccion == null) mascotas
        else mascotas.filter { it.especie == seleccion }
    }

    fun enviarSolicitud(mascota: Mascota, motivo: String) {
        if (motivo.isBlank()) {
            mensaje = "Cuéntanos por qué quieres adoptar"
            return
        }
        solicitudRepositorio.crearSolicitud(mascota, motivo.trim()) { _, texto ->
            mensaje = texto
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}