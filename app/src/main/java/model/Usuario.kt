package com.example.huellitas.model

data class Usuario(
    val idUsuario: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val telefono: String = "",
    val rol: String = "usuario"
)