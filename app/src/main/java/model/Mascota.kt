package com.example.huellitas.model

data class Mascota(
    val idMascota: String = "",
    val nombre: String = "",
    val especie: String = "",
    val raza: String = "",
    val edad: Int = 0,
    val sexo: String = "",
    val descripcion: String = "",
    val estado: String = "Disponible",
    val imagen: String = ""
)