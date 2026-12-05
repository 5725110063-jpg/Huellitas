package com.example.huellitas.repository

import com.example.huellitas.model.DetalleCarrito
import com.example.huellitas.model.DetallePedido
import com.example.huellitas.model.Pedido
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date

class PedidoRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun crearPedido(
        items: List<DetalleCarrito>,
        total: Double,
        onResultado: (Boolean) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResultado(false)
            return
        }
        val detalles = items.map {
            DetallePedido(it.idProducto, it.nombre, it.precioUnitario, it.cantidad)
        }
        val pedido = Pedido(
            idUsuario = uid,
            fecha = Date(),
            estado = "Pendiente",
            total = total,
            detalles = detalles
        )
        val referencia = db.collection("pedidos").document()
        referencia.set(pedido.copy(idPedido = referencia.id))
            .addOnSuccessListener { onResultado(true) }
            .addOnFailureListener { onResultado(false) }
    }

    fun obtenerPedidosUsuario(onResultado: (List<Pedido>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResultado(emptyList())
            return
        }
        db.collection("pedidos").whereEqualTo("idUsuario", uid).get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.toObjects(Pedido::class.java)
                    .sortedByDescending { it.fecha }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }
    fun obtenerTodos(onResultado: (List<Pedido>) -> Unit) {
        db.collection("pedidos").get()
            .addOnSuccessListener { resultado ->
                val lista = resultado.toObjects(Pedido::class.java)
                    .sortedByDescending { it.fecha }
                onResultado(lista)
            }
            .addOnFailureListener { onResultado(emptyList()) }
    }

    fun cambiarEstado(idPedido: String, nuevoEstado: String, onTermino: (Boolean) -> Unit) {
        db.collection("pedidos").document(idPedido).update("estado", nuevoEstado)
            .addOnSuccessListener { onTermino(true) }
            .addOnFailureListener { onTermino(false) }
    }
}