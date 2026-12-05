package com.example.huellitas.repository

import com.example.huellitas.model.Veterinario
import com.google.firebase.firestore.FirebaseFirestore

class VeterinarioRepository {

    private val db = FirebaseFirestore.getInstance()

    fun obtenerVeterinarios(onResultado: (List<Veterinario>) -> Unit) {
        db.collection("veterinarios").get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.documents.mapNotNull { documento ->
                    documento.toObject(Veterinario::class.java)
                        ?.copy(idVeterinario = documento.id)
                }.sortedBy { it.nombre }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun guardarVeterinario(veterinario: Veterinario, onTermino: (Boolean) -> Unit) {
        val referencia = if (veterinario.idVeterinario.isEmpty()) {
            db.collection("veterinarios").document()
        } else {
            db.collection("veterinarios").document(veterinario.idVeterinario)
        }
        referencia.set(veterinario.copy(idVeterinario = referencia.id))
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }

    fun eliminarVeterinario(idVeterinario: String, onTermino: (Boolean) -> Unit) {
        db.collection("veterinarios").document(idVeterinario).delete()
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }
}