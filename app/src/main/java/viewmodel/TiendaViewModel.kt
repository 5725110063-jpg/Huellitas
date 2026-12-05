package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Categoria
import com.example.huellitas.model.Producto
import com.example.huellitas.repository.TiendaRepository

class TiendaViewModel : ViewModel() {

    private val repositorio = TiendaRepository()

    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set
    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set
    var categoriaSeleccionada by mutableStateOf<String?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set

    fun cargarDatos() {
        cargando = true
        repositorio.obtenerCategorias { categorias = it }
        repositorio.obtenerProductos {
            productos = it
            cargando = false
        }
    }

    fun seleccionarCategoria(idCategoria: String?) {
        categoriaSeleccionada = idCategoria
    }

    fun productosFiltrados(): List<Producto> {
        val seleccion = categoriaSeleccionada
        return if (seleccion == null) productos
        else productos.filter { it.idCategoria == seleccion }
    }
}