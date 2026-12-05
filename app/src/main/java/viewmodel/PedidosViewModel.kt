package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Pedido
import com.example.huellitas.repository.PedidoRepository

class PedidosViewModel : ViewModel() {

    private val repositorio = PedidoRepository()

    var pedidos by mutableStateOf<List<Pedido>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set

    fun cargarPedidos() {
        cargando = true
        repositorio.obtenerPedidosUsuario {
            pedidos = it
            cargando = false
        }
    }
}