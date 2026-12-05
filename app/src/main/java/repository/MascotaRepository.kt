package com.example.huellitas.repository

import com.example.huellitas.model.Mascota
import com.google.firebase.firestore.FirebaseFirestore

class MascotaRepository {

    private val db = FirebaseFirestore.getInstance()

    fun obtenerDisponibles(onResultado: (List<Mascota>) -> Unit) {
        db.collection("mascotas").whereEqualTo("estado", "Disponible").get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.documents.mapNotNull { documento ->
                    documento.toObject(Mascota::class.java)
                        ?.copy(idMascota = documento.id)
                }.sortedBy { it.nombre }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun obtenerTodas(onResultado: (List<Mascota>) -> Unit) {
        db.collection("mascotas").get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.documents.mapNotNull { documento ->
                    documento.toObject(Mascota::class.java)
                        ?.copy(idMascota = documento.id)
                }.sortedBy { it.nombre }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun guardarMascota(mascota: Mascota, onTermino: (Boolean) -> Unit) {
        val referencia = if (mascota.idMascota.isEmpty()) {
            db.collection("mascotas").document()
        } else {
            db.collection("mascotas").document(mascota.idMascota)
        }
        referencia.set(mascota.copy(idMascota = referencia.id))
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }

    fun eliminarMascota(idMascota: String, onResultado: (String) -> Unit) {
        db.collection("solicitudesAdopcion").whereEqualTo("idMascota", idMascota).limit(1).get()
            .addOnSuccessListener { solicitudes ->
                if (!solicitudes.isEmpty) {
                    onResultado("No se puede eliminar: tiene solicitudes. Márcala como Adoptada")
                } else {
                    db.collection("mascotas").document(idMascota).delete()
                        .addOnSuccessListener { onResultado("Mascota eliminada") }
                        .addOnFailureListener { onResultado("No se pudo eliminar la mascota") }
                }
            }
            .addOnFailureListener { onResultado("No se pudo eliminar la mascota") }
    }
}