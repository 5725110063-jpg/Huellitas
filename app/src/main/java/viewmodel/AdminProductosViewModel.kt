package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Categoria
import com.example.huellitas.model.Producto
import com.example.huellitas.repository.TiendaRepository

class AdminProductosViewModel : ViewModel() {

    private val repositorio = TiendaRepository()

    var productos by mutableStateOf<List<Producto>>(emptyList())
        private set
    var categorias by mutableStateOf<List<Categoria>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargar() {
        cargando = true
        repositorio.obtenerCategorias { categorias = it }
        repositorio.obtenerProductos { lista ->
            productos = lista.sortedBy { it.nombre }
            cargando = false
        }
    }

    fun nombreCategoria(idCategoria: String): String =
        categorias.firstOrNull { it.idCategoria == idCategoria }?.nombre ?: "Sin categoría"

    fun guardar(producto: Producto) {
        repositorio.guardarProducto(producto) { exito ->
            mensaje = if (exito) "Producto guardado" else "No se pudo guardar el producto"
            cargar()
        }
    }

    fun eliminar(producto: Producto) {
        repositorio.eliminarProducto(producto.idProducto) { exito ->
            mensaje = if (exito) "Producto eliminado" else "No se pudo eliminar el producto"
            cargar()
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}