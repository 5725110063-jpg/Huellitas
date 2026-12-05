package com.example.huellitas.model

import java.util.Date

data class SolicitudAdopcion(
    val idSolicitud: String = "",
    val idUsuario: String = "",
    val idMascota: String = "",
    val nombreMascota: String = "",
    val motivo: String = "",
    val fechaSolicitud: Date = Date(),
    val estado: String = "En revisión"
)