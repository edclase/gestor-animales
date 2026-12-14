package com.sosanimales.app.presentation

import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sosanimales.app.di.AppContainer
import com.sosanimales.app.presentation.alimentacion.AlimentacionViewModel
import com.sosanimales.app.presentation.animaldetalle.AnimalDetalleViewModel
import com.sosanimales.app.presentation.animales.AnimalesViewModel
import com.sosanimales.app.presentation.citas.CitasViewModel
import com.sosanimales.app.presentation.cuidados.CuidadosViewModel
import com.sosanimales.app.presentation.dashboard.DashboardViewModel
import com.sosanimales.app.presentation.historial.HistorialViewModel
import com.sosanimales.app.presentation.login.LoginViewModel
import com.sosanimales.app.presentation.navegacion.PrincipalViewModel
import com.sosanimales.app.presentation.nuevacita.NuevaCitaViewModel
import com.sosanimales.app.presentation.nuevacomida.NuevaComidaViewModel
import com.sosanimales.app.presentation.paseos.PaseosViewModel
import com.sosanimales.app.presentation.salud.SaludViewModel

/**
 * Fábrica ÚNICA de ViewModels (equivale a la GameViewModelFactory del proyecto de clase).
 * Cada initializer saca del AppContainer los casos de uso que necesita su ViewModel,
 * así los ViewModels reciben todo por constructor y no conocen las implementaciones.
 *
 * Uso en una pantalla: viewModel(factory = AppViewModelFactory.Factory)
 */
object AppViewModelFactory {

    val Factory = viewModelFactory {
        initializer { LoginViewModel(AppContainer.loginUseCase, AppContainer.mensajero) }
        initializer { PrincipalViewModel(AppContainer.logoutUseCase, AppContainer.mensajero) }
        initializer { DashboardViewModel(AppContainer.getSesionUseCase, AppContainer.getResumenDiaUseCase) }
        initializer { AnimalesViewModel(AppContainer.getAnimalesUseCase) }
        initializer {
            // createSavedStateHandle() trae los argumentos de la ruta (el idA del animal).
            AnimalDetalleViewModel(createSavedStateHandle(), AppContainer.getAnimalDetalleUseCase)
        }
        initializer { PaseosViewModel(AppContainer.getPaseosDelDiaUseCase, AppContainer.marcarPaseoUseCase, AppContainer.mensajero) }
        initializer { AlimentacionViewModel(AppContainer.getComidasUseCase, AppContainer.marcarComidaUseCase, AppContainer.mensajero) }
        initializer {
            NuevaComidaViewModel(AppContainer.getAnimalesUseCase, AppContainer.registrarComidaUseCase, AppContainer.mensajero)
        }
        initializer { CuidadosViewModel(AppContainer.getCuidadosUseCase, AppContainer.marcarCuidadoUseCase, AppContainer.mensajero) }
        initializer { SaludViewModel(AppContainer.getSaludUseCase) }
        initializer { CitasViewModel(AppContainer.getCitasUseCase) }
        initializer {
            NuevaCitaViewModel(AppContainer.getOpcionesCitaUseCase, AppContainer.crearCitaUseCase, AppContainer.mensajero)
        }
        initializer { HistorialViewModel(AppContainer.getHistorialUseCase) }
    }
}
