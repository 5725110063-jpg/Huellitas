package com.example.huellitas.repository

import com.example.huellitas.model.Usuario
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun registrar(
        usuario: Usuario,
        contrasena: String,
        onResultado: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(usuario.correo, contrasena)
            .addOnSuccessListener { resultado ->
                val uid = resultado.user?.uid ?: ""
                val usuarioConId = usuario.copy(idUsuario = uid)
                db.collection("usuarios").document(uid).set(usuarioConId)
                    .addOnSuccessListener { onResultado(true, null) }
                    .addOnFailureListener { e -> onResultado(false, e.message) }
            }
            .addOnFailureListener { e -> onResultado(false, e.message) }
    }

    fun iniciarSesion(
        correo: String,
        contrasena: String,
        onResultado: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo, contrasena)
            .addOnSuccessListener { onResultado(true, null) }
            .addOnFailureListener { e -> onResultado(false, e.message) }
    }

    fun cerrarSesion() {
        auth.signOut()
    }

    fun haySesion(): Boolean = auth.currentUser != null

    fun obtenerUsuarioActual(onResultado: (Usuario?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResultado(null)
            return
        }
        db.collection("usuarios").document(uid).get()
            .addOnSuccessListener { documento ->
                onResultado(documento.toObject(Usuario::class.java))
            }
            .addOnFailureListener { onResultado(null) }
    }

    fun actualizarPerfil(
        nombre: String,
        apellido: String,
        telefono: String,
        onResultado: (Boolean) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResultado(false)
            return
        }
        db.collection("usuarios").document(uid)
            .update(
                mapOf(
                    "nombre" to nombre,
                    "apellido" to apellido,
                    "telefono" to telefono
                )
            )
            .addOnSuccessListener { onResultado(true) }
            .addOnFailureListener { onResultado(false) }
    }
}