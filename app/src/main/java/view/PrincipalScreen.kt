package com.example.huellitas.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.huellitas.viewmodel.AuthViewModel

private data class OpcionMenu(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
)

@Composable
fun PrincipalScreen(
    onCerrarSesion: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val opciones = listOf(
        OpcionMenu("inicio", "Inicio", Icons.Filled.Home),
        OpcionMenu("tienda", "Tienda", Icons.Filled.ShoppingCart),
        OpcionMenu("adopcion", "Adopción", Icons.Filled.Favorite),
        OpcionMenu("veterinarios", "Vets", Icons.Filled.Place),
        OpcionMenu("perfil", "Perfil", Icons.Filled.Person)
    )

    LaunchedEffect(Unit) {
        authViewModel.cargarUsuario()
    }

    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                opciones.forEach { opcion ->
                    NavigationBarItem(
                        selected = rutaActual == opcion.ruta,
                        onClick = {
                            navController.navigate(opcion.ruta) {
                                popUpTo("inicio") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(opcion.icono, contentDescription = opcion.titulo) },
                        label = { Text(opcion.titulo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("inicio") { InicioScreen(usuario = authViewModel.usuarioActual) }
            composable("tienda") { TiendaScreen(onVerCarrito = { navController.navigate("carrito") }) }
            composable("carrito") { CarritoScreen() }
            composable("adopcion") { AdopcionScreen() }
            composable("veterinarios") { VeterinariosScreen() }
            composable("perfil") {
                PerfilScreen(
                    usuario = authViewModel.usuarioActual,
                    onEditarPerfil = { navController.navigate("editarPerfil") },
                    onVerPedidos = { navController.navigate("pedidos") },
                    onVerSolicitudes = { navController.navigate("solicitudes") },
                    onVerAdmin = { navController.navigate("admin") },
                    onCerrarSesion = {
                        authViewModel.cerrarSesion()
                        onCerrarSesion()
                    }
                )
            }
            composable("pedidos") { PedidosScreen() }
            composable("solicitudes") { SolicitudesScreen() }
            composable("editarPerfil") {
                EditarPerfilScreen(
                    authViewModel = authViewModel,
                    onTerminar = { navController.popBackStack() }
                )
            }
            composable("admin") {
                AdminScreen(
                    onVerSolicitudes = { navController.navigate("adminSolicitudes") },
                    onVerPedidos = { navController.navigate("adminPedidos") },
                    onVerProductos = { navController.navigate("adminProductos") },
                    onVerCategorias = { navController.navigate("adminCategorias") },
                    onVerMascotas = { navController.navigate("adminMascotas") },
                    onVerVeterinarios = { navController.navigate("adminVeterinarios") }
                )
            }
            composable("adminVeterinarios") { AdminVeterinariosScreen() }
            composable("adminMascotas") { AdminMascotasScreen() }
            composable("adminCategorias") { AdminCategoriasScreen() }
            composable("adminProductos") { AdminProductosScreen() }
            composable("adminPedidos") { AdminPedidosScreen() }
            composable("adminSolicitudes") { AdminSolicitudesScreen() }
        }
    }
}

@Composable
fun PantallaProvisional(titulo: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$titulo (próximamente)")
    }
}