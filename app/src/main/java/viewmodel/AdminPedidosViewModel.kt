package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Pedido
import com.example.huellitas.repository.PedidoRepository
import com.example.huellitas.repository.UsuarioRepository

class AdminPedidosViewModel : ViewModel() {

    private val repositorio = PedidoRepository()
    private val usuarioRepositorio = UsuarioRepository()

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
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
        usuarioRepositorio.obtenerNombres { nombres = it }
        repositorio.obtenerTodos {
            pedidos = it
            cargando = false
        }
    }

    fun seleccionarEstado(estado: String?) {
        estadoFiltro = estado
    }

    fun pedidosFiltrados(): List<Pedido> {
        val filtro = estadoFiltro
        return if (filtro == null) pedidos
        else pedidos.filter { it.estado == filtro }
    }

    fun siguientesEstados(estadoActual: String): List<String> = when (estadoActual) {
        "Pendiente" -> listOf("En proceso", "Cancelado")
        "En proceso" -> listOf("Entregado", "Cancelado")
        else -> emptyList()
    }

    fun cambiarEstado(pedido: Pedido, nuevoEstado: String) {
        repositorio.cambiarEstado(pedido.idPedido, nuevoEstado) { exito ->
            mensaje = if (exito) "Pedido actualizado: $nuevoEstado"
            else "No se pudo actualizar el pedido"
            cargar()
        }
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}