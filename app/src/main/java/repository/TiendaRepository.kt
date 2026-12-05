package com.example.huellitas.repository

import com.example.huellitas.model.Categoria
import com.example.huellitas.model.Producto
import com.google.firebase.firestore.FirebaseFirestore

class TiendaRepository {

    private val db = FirebaseFirestore.getInstance()

    fun obtenerCategorias(onResultado: (List<Categoria>) -> Unit) {
        db.collection("categorias").get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.documents.mapNotNull { documento ->
                    documento.toObject(Categoria::class.java)?.copy(idCategoria = documento.id)
                }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun obtenerProductos(onResultado: (List<Producto>) -> Unit) {
        db.collection("productos").get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.documents.mapNotNull { documento ->
                    documento.toObject(Producto::class.java)?.copy(idProducto = documento.id)
                }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun guardarProducto(producto: Producto, onTermino: (Boolean) -> Unit) {
        val referencia = if (producto.idProducto.isEmpty()) {
            db.collection("productos").document()
        } else {
            db.collection("productos").document(producto.idProducto)
        }
        referencia.set(producto.copy(idProducto = referencia.id))
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }

    fun eliminarProducto(idProducto: String, onTermino: (Boolean) -> Unit) {
        db.collection("productos").document(idProducto).delete()
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }
    fun guardarCategoria(categoria: Categoria, onTermino: (Boolean) -> Unit) {
        val referencia = if (categoria.idCategoria.isEmpty()) {
            db.collection("categorias").document()
        } else {
            db.collection("categorias").document(categoria.idCategoria)
        }
        referencia.set(categoria.copy(idCategoria = referencia.id))
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }

    fun eliminarCategoria(idCategoria: String, onResultado: (String) -> Unit) {
        db.collection("productos").whereEqualTo("idCategoria", idCategoria).limit(1).get()
            .addOnSuccessListener { productos ->
                if (!productos.isEmpty) {
                    onResultado("No se puede eliminar: la categoría tiene productos")
                } else {
                    db.collection("categorias").document(idCategoria).delete()
                        .addOnSuccessListener { onResultado("Categoría eliminada") }
                        .addOnFailureListener { onResultado("No se pudo eliminar la categoría") }
                }
            }
            .addOnFailureListener { onResultado("No se pudo eliminar la categoría") }
    }
}