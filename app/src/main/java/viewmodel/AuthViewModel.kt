package com.example.huellitas.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.huellitas.model.Usuario
import com.example.huellitas.repository.AuthRepository

class AuthViewModel : ViewModel() {

    private val repositorio = AuthRepository()

    var cargando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var registroExitoso by mutableStateOf(false)
        private set
    var loginExitoso by mutableStateOf(false)
        private set
    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set
    var perfilGuardado by mutableStateOf(false)
        private set

    fun registrar(
        nombre: String,
        apellido: String,
        correo: String,
        telefono: String,
        contrasena: String,
        confirmar: String
    ) {
        if (nombre.isBlank() || apellido.isBlank() || correo.isBlank() || contrasena.isBlank()) {
            mensaje = "Completa todos los campos obligatorios"
            return
        }
        if (contrasena.length < 6) {
            mensaje = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        if (contrasena != confirmar) {
            mensaje = "Las contraseñas no coinciden"
            return
        }

        cargando = true
        val usuario = Usuario(
            nombre = nombre.trim(),
            apellido = apellido.trim(),
            correo = correo.trim(),
            telefono = telefono.trim()
        )
        repositorio.registrar(usuario, contrasena) { exito, error ->
            cargando = false
            if (exito) {
                registroExitoso = true
                mensaje = "Cuenta creada correctamente"
            } else {
                mensaje = error ?: "No se pudo crear la cuenta"
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        if (correo.isBlank() || contrasena.isBlank()) {
            mensaje = "Escribe tu correo y contraseña"
            return
        }
        cargando = true
        repositorio.iniciarSesion(correo.trim(), contrasena) { exito, _ ->
            cargando = false
            if (exito) {
                loginExitoso = true
            } else {
                mensaje = "Correo o contraseña incorrectos"
            }
        }
    }

    fun cerrarSesion() {
        repositorio.cerrarSesion()
        loginExitoso = false
    }

    fun haySesion(): Boolean = repositorio.haySesion()

    fun cargarUsuario() {
        repositorio.obtenerUsuarioActual { usuarioActual = it }
    }

    fun actualizarPerfil(nombre: String, apellido: String, telefono: String) {
        if (nombre.isBlank() || apellido.isBlank()) {
            mensaje = "El nombre y el apellido son obligatorios"
            return
        }
        cargando = true
        repositorio.actualizarPerfil(nombre.trim(), apellido.trim(), telefono.trim()) { exito ->
            cargando = false
            if (exito) {
                cargarUsuario()
                perfilGuardado = true
            } else {
                mensaje = "No se pudo actualizar el perfil"
            }
        }
    }

    fun reiniciarPerfilGuardado() {
        perfilGuardado = false
    }

    fun limpiarMensaje() {
        mensaje = null
    }
}