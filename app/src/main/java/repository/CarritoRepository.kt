package com.example.huellitas.repository

import com.example.huellitas.model.DetalleCarrito
import com.example.huellitas.model.Producto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

class CarritoRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun coleccionCarrito(): CollectionReference? {
        val uid = auth.currentUser?.uid ?: return null
        return db.collection("usuarios").document(uid).collection("carrito")
    }

    fun agregarProducto(producto: Producto, onResultado: (Boolean) -> Unit) {
        val referencia = coleccionCarrito()?.document(producto.idProducto)
        if (referencia == null) {
            onResultado(false)
            return
        }
        referencia.get()
            .addOnSuccessListener { documento ->
                val cantidadActual = documento.getLong("cantidad")?.toInt() ?: 0
                val detalle = DetalleCarrito(
                    idProducto = producto.idProducto,
                    nombre = producto.nombre,
                    precioUnitario = producto.precio,
                    cantidad = cantidadActual + 1
                )
                referencia.set(detalle)
                    .addOnSuccessListener { onResultado(true) }
                    .addOnFailureListener { onResultado(false) }
            }
            .addOnFailureListener { onResultado(false) }
    }

    fun obtenerCarrito(onResultado: (List<DetalleCarrito>) -> Unit) {
        val coleccion = coleccionCarrito()
        if (coleccion == null) {
            onResultado(emptyList())
            return
        }
        coleccion.get()
            .addOnSuccessListener { resultado ->
                onResultado(resultado.toObjects(DetalleCarrito::class.java))
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun cambiarCantidad(idProducto: String, cantidad: Int, onTermino: () -> Unit) {
        val referencia = coleccionCarrito()?.document(idProducto)
        if (referencia == null) {
            onTermino()
            return
        }
        if (cantidad <= 0) {
            referencia.delete().addOnCompleteListener { onTermino() }
        } else {
            referencia.update("cantidad", cantidad).addOnCompleteListener { onTermino() }
        }
    }

    fun vaciarCarrito(onTermino: () -> Unit) {
        val coleccion = coleccionCarrito()
        if (coleccion == null) {
            onTermino()
            return
        }
        coleccion.get()
            .addOnSuccessListener { resultado ->
                val lote = db.batch()
                resultado.documents.forEach { lote.delete(it.reference) }
                lote.commit().addOnCompleteListener { onTermino() }
            }
            .addOnFailureListener { onTermino() }
    }
}