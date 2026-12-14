package com.sosanimales.app.presentation.navegacion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.material3.SnackbarHostState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sosanimales.app.di.AppContainer
import com.sosanimales.app.presentation.comun.LocalSnackbar
import com.sosanimales.app.presentation.comun.RecogerMensajes
import com.sosanimales.app.presentation.comun.calcularTamanoVentana
import com.sosanimales.app.presentation.login.LoginScreen

/**
 * Raíz de la UI: login -> zona principal.
 * Al entrar o al cerrar sesión se limpia la pila, para que "Atrás" no vuelva a la pantalla anterior.
 */
@Composable
fun SosAnimalesApp() {
    val snackbar = remember { SnackbarHostState() }
    val tamano = calcularTamanoVentana()
    val navController = rememberNavController()
    val inicio = if (AppContainer.getSesionUseCase().value != null) Rutas.PRINCIPAL else Rutas.LOGIN

    CompositionLocalProvider(LocalSnackbar provides snackbar) {
        RecogerMensajes(AppContainer.mensajero, snackbar)

        NavHost(navController = navController, startDestination = inicio) {
            composable(Rutas.LOGIN) {
                LoginScreen(onEntrado = {
                    navController.navigate(Rutas.PRINCIPAL) {
                        popUpTo(Rutas.LOGIN) { inclusive = true } // quita el login de la pila
                    }
                })
            }
            composable(Rutas.PRINCIPAL) {
                PantallaPrincipal(tamano = tamano, onSesionCerrada = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.PRINCIPAL) { inclusive = true }
                    }
                })
            }
        }
    }
}
