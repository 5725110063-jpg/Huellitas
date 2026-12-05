package com.example.huellitas.model

data class Producto(
    val idProducto: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val stock: Int = 0,
    val imagen: String = "",
    val idCategoria: String = ""
)