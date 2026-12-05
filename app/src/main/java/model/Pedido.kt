package com.example.huellitas.model

import java.util.Date

data class Pedido(
    val idPedido: String = "",
    val idUsuario: String = "",
    val fecha: Date = Date(),
    val estado: String = "Pendiente",
    val total: Double = 0.0,
    val detalles: List<DetallePedido> = emptyList()
)