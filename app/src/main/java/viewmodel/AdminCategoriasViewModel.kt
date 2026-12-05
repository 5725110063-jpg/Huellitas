package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Categoria
import com.example.huellitas.repository.TiendaRepository

class AdminCategoriasViewModel : ViewModel() {

    private val repositorio = TiendaRepository()

    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        cargando = true
        repositorio.obtenerCategorias { lista ->
            categorias = lista.sortedBy { it.nombre }
            cargando = false
        }
    }

    fun guardar(categoria: Categoria) {
        repositorio.guardarCategoria(categoria) { exito ->
            mensaje = if (exito) "Categoría guardada" else "No se pudo guardar la categoría"
            cargar()
        }
    }

    fun eliminar(categoria: Categoria) {
        repositorio.eliminarCategoria(categoria.idCategoria) { texto ->
            mensaje = texto
            cargar()
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}