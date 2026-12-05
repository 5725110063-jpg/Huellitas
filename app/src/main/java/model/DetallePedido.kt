package com.example.huellitas.model

data class DetallePedido(
    val idProducto: String = "",
    val nombre: String = "",
    val precioUnitario: Double = 0.0,
    val cantidad: Int = 1
) {
    fun subtotal(): Double = precioUnitario * cantidad
}
