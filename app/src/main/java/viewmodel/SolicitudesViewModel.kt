package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.SolicitudAdopcion
import com.example.huellitas.repository.SolicitudRepository

class SolicitudesViewModel : ViewModel() {

    private val repositorio = SolicitudRepository()

    var solicitudes by mutableStateOf<List<SolicitudAdopcion>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set

    fun cargarSolicitudes() {
        cargando = true
        repositorio.obtenerSolicitudesUsuario {
            solicitudes = it
            cargando = false
        }
    }
}