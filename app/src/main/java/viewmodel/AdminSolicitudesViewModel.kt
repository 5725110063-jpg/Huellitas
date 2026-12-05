package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.SolicitudAdopcion
import com.example.huellitas.repository.SolicitudRepository

class AdminSolicitudesViewModel : ViewModel() {

    private val repositorio = SolicitudRepository()

    var solicitudes by mutableStateOf<List<SolicitudAdopcion>>(emptyList())
        private set
    var nombres by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var estadoFiltro by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        cargando = true
        repositorio.obtenerNombresUsuarios { nombres = it }
        repositorio.obtenerTodas {
            solicitudes = it
            cargando = false
        }
    }

    fun seleccionarEstado(estado: String?) {
        estadoFiltro = estado
    }

    fun solicitudesFiltradas(): List<SolicitudAdopcion> {
        val filtro = estadoFiltro
        return if (filtro == null) solicitudes
        else solicitudes.filter { it.estado == filtro }
    }

    fun cambiarEstado(solicitud: SolicitudAdopcion, nuevoEstado: String) {
        repositorio.cambiarEstado(solicitud, nuevoEstado) { exito ->
            mensaje = if (exito) "Solicitud de ${solicitud.nombreMascota}: $nuevoEstado"
            else "No se pudo actualizar la solicitud"
            cargar()
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}