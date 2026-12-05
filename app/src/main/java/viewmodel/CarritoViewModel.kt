package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.DetalleCarrito
import com.example.huellitas.model.Producto
import com.example.huellitas.repository.CarritoRepository
import com.example.huellitas.repository.PedidoRepository

class CarritoViewModel : ViewModel() {

    private val repositorio = CarritoRepository()
    private val pedidoRepositorio = PedidoRepository()

    var items by mutableStateOf<List<DetalleCarrito>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cargarCarrito() {
        cargando = true
        repositorio.obtenerCarrito {
            items = it
            cargando = false
        }
    }

    fun agregar(producto: Producto) {
        repositorio.agregarProducto(producto) { exito ->
            mensaje = if (exito) "${producto.nombre} agregado al carrito"
            else "No se pudo agregar el producto"
        }
    }

    fun cambiarCantidad(item: DetalleCarrito, nuevaCantidad: Int) {
        repositorio.cambiarCantidad(item.idProducto, nuevaCantidad) {
            cargarCarrito()
        }
    }

    fun realizarPedido() {
        if (items.isEmpty()) {
            mensaje = "Tu carrito está vacío"
            return
        }
        pedidoRepositorio.crearPedido(items, total()) { exito ->
            if (exito) {
                repositorio.vaciarCarrito {
                    cargarCarrito()
                    mensaje = "Pedido realizado correctamente"
                }
            } else {
                mensaje = "No se pudo registrar el pedido"
            }
        }
    }

    fun total(): Double = items.sumOf { it.subtotal() }

    fun limpiarMensaje() {
        mensaje = null
    }
}