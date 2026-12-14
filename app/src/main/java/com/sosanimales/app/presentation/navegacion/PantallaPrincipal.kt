package com.sosanimales.app.presentation.navegacion

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.alimentacion.AlimentacionScreen
import com.sosanimales.app.presentation.animaldetalle.AnimalDetalleScreen
import com.sosanimales.app.presentation.animaldetalle.AnimalDetalleViewModel
import com.sosanimales.app.presentation.animales.AnimalesScreen
import com.sosanimales.app.presentation.citas.CitasScreen
import com.sosanimales.app.presentation.comun.TamanoVentana
import com.sosanimales.app.presentation.cuidados.CuidadosScreen
import com.sosanimales.app.presentation.dashboard.DashboardScreen
import com.sosanimales.app.presentation.historial.HistorialScreen
import com.sosanimales.app.presentation.nuevacita.NuevaCitaScreen
import com.sosanimales.app.presentation.nuevacomida.NuevaComidaScreen
import com.sosanimales.app.presentation.paseos.PaseosScreen
import com.sosanimales.app.presentation.salud.SaludScreen
import com.sosanimales.app.presentation.theme.Seccion

/** Zona privada de la app (tras el login): marco de navegación + grafo de las secciones. */
@Composable
fun PantallaPrincipal(
    tamano: TamanoVentana,
    onSesionCerrada: () -> Unit,
    viewModel: PrincipalViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.sesionCerrada) { if (uiState.sesionCerrada) onSesionCerrada() }

    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val seccionActual = Seccion.deRuta(ruta)

    // Hay flecha "volver" si la pantalla no es un destino de la barra (detalle, formularios,
    // o en móvil las secciones que se abren desde el dashboard).
    val enBarra = seccionActual != null && ruta == seccionActual.ruta &&
        (tamano != TamanoVentana.COMPACTO || seccionActual.enBarraMovil)

    MarcoNavegacion(
        tamano = tamano,
        seccionActual = seccionActual,
        titulo = Rutas.titulo(ruta),
        puedeVolver = !enBarra,
        onSeccion = navController::navegarASeccion,
        onVolver = { navController.popBackStack() },
        onCerrarSesion = viewModel::onCerrarSesion
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Seccion.INICIO.ruta,
            modifier = Modifier.padding(padding)
        ) {
            composable(Seccion.INICIO.ruta) { DashboardScreen(onAbrirSeccion = navController::navegarASeccion) }
            composable(Seccion.ANIMALES.ruta) {
                AnimalesScreen(onAbrirAnimal = { navController.navigate(Rutas.detalleAnimal(it)) })
            }
            composable(
                Rutas.DETALLE_ANIMAL,
                arguments = listOf(navArgument(AnimalDetalleViewModel.ARG_ID_ANIMAL) { type = NavType.IntType })
            ) { AnimalDetalleScreen() }
            composable(Seccion.PASEOS.ruta) { PaseosScreen() }
            composable(Seccion.ALIMENTACION.ruta) {
                AlimentacionScreen(onNuevaComida = { navController.navigate(Rutas.NUEVA_COMIDA) })
            }
            composable(Rutas.NUEVA_COMIDA) { NuevaComidaScreen(onGuardada = { navController.popBackStack() }) }
            composable(Seccion.CUIDADOS.ruta) { CuidadosScreen() }
            composable(Seccion.SALUD.ruta) { SaludScreen() }
            composable(Seccion.CITAS.ruta) { CitasScreen(onNuevaCita = { navController.navigate(Rutas.NUEVA_CITA) }) }
            composable(Rutas.NUEVA_CITA) { NuevaCitaScreen(onGuardada = { navController.popBackStack() }) }
            composable(Seccion.HISTORIAL.ruta) { HistorialScreen() }
        }
    }
}

/**
 * Navegación entre secciones como recomienda Android: vuelve a Inicio en la pila,
 * no duplica la pantalla y conserva el estado de cada sección al ir y volver.
 */
private fun NavHostController.navegarASeccion(seccion: Seccion) {
    navigate(seccion.ruta) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
