package com.example.huellitas.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.huellitas.view.LoginScreen
import com.example.huellitas.view.PrincipalScreen
import com.example.huellitas.view.RegistroScreen
import com.example.huellitas.viewmodel.AuthViewModel

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val pantallaInicial = if (authViewModel.haySesion()) "principal" else "login"

    NavHost(
        navController = navController,
        startDestination = pantallaInicial,
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate("principal") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onIrARegistro = { navController.navigate("registro") }
            )
        }
        composable("registro") {
            RegistroScreen(
                onRegistroExitoso = {
                    navController.navigate("principal") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onIrALogin = { navController.popBackStack() }
            )
        }
        composable("principal") {
            PrincipalScreen(
                onCerrarSesion = {
                    navController.navigate("login") {
                        popUpTo("principal") { inclusive = true }
                    }
                }
            )
        }
    }
}