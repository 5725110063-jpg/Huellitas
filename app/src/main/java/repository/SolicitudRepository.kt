package com.example.huellitas.repository

import com.example.huellitas.model.Mascota
import com.example.huellitas.model.SolicitudAdopcion
import com.example.huellitas.model.Usuario
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class SolicitudRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun crearSolicitud(
        mascota: Mascota,
        motivo: String,
        onResultado: (Boolean, String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResultado(false, "Inicia sesión para enviar la solicitud")
            return
        }
        val coleccion = db.collection("solicitudesAdopcion")
        coleccion
            .whereEqualTo("idUsuario", uid)
            .whereEqualTo("idMascota", mascota.idMascota)
            .get()
            .addOnSuccessListener { existentes ->
                if (!existentes.isEmpty) {
                    onResultado(false, "Ya enviaste una solicitud para ${mascota.nombre}")
                    return@addOnSuccessListener
                }
                val referencia = coleccion.document()
                val solicitud = SolicitudAdopcion(
                    idSolicitud = referencia.id,
                    idUsuario = uid,
                    idMascota = mascota.idMascota,
                    nombreMascota = mascota.nombre,
                    motivo = motivo,
                    fechaSolicitud = Date(),
                    estado = "En revisión"
                )
                referencia.set(solicitud)
                    .addOnSuccessListener { onResultado(true, "Solicitud enviada correctamente") }
                    .addOnFailureListener { onResultado(false, "No se pudo enviar la solicitud") }
            }
            .addOnFailureListener { onResultado(false, "No se pudo enviar la solicitud") }
    }

    fun obtenerSolicitudesUsuario(onResultado: (List<SolicitudAdopcion>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResultado(emptyList())
            return
        }
        db.collection("solicitudesAdopcion").whereEqualTo("idUsuario", uid).get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.toObjects(SolicitudAdopcion::class.java)
                    .sortedByDescending { it.fechaSolicitud }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }
    fun obtenerTodas(onResultado: (List<SolicitudAdopcion>) -> Unit) {
        db.collection("solicitudesAdopcion").get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.toObjects(SolicitudAdopcion::class.java)
                    .sortedByDescending { it.fechaSolicitud }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun obtenerNombresUsuarios(onResultado: (Map<String, String>) -> Unit) {
        db.collection("usuarios").get()
            .addOnSuccessListener { resultado ->
                val mapa = resultado.toObjects(Usuario::class.java)
                    .associate { it.idUsuario to "${it.nombre} ${it.apellido}" }
                onResultado(mapa)
            }
            .addOnFailureListener { onResultado(emptyMap()) }
    }

    fun cambiarEstado(
        solicitud: SolicitudAdopcion,
        nuevoEstado: String,
        onTermino: (Boolean) -> Unit
    ) {
        val lote = db.batch()
        lote.update(
            db.collection("solicitudesAdopcion").document(solicitud.idSolicitud),
            "estado", nuevoEstado
        )
        if (nuevoEstado == "Aprobada") {
            lote.update(
                db.collection("mascotas").document(solicitud.idMascota),
                "estado", "Adoptada"
            )
        }
        lote.commit()
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }
}