package com.example.huellitas.repository

import com.example.huellitas.model.Usuario
import com.google.firebase.firestore.FirebaseFirestore

class UsuarioRepository {

    private val db = FirebaseFirestore.getInstance()

    fun obtenerNombres(onResultado: (Map<String, String>) -> Unit) {
        db.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                val mapa = resultado.toObjects(Usuario::class.java)
                    .associate { it.idUsuario to "${it.nombre} ${it.apellido}" }
                onResultado(mapa)
            }
            .addOnFailureListener { onResultado(emptyMap()) }
    }
}