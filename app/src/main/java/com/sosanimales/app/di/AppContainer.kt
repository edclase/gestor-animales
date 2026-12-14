package com.sosanimales.app.di

import com.sosanimales.app.data.repository.FakeAuthRepository
import com.sosanimales.app.data.repository.FakeGestorRepository
import com.sosanimales.app.data.repository.FakeRepository
import com.sosanimales.app.domain.repository.AlimentacionRepository
import com.sosanimales.app.domain.repository.AnimalRepository
import com.sosanimales.app.domain.repository.AuthRepository
import com.sosanimales.app.domain.repository.CitaRepository
import com.sosanimales.app.domain.repository.CuidadoRepository
import com.sosanimales.app.domain.repository.HistorialRepository
import com.sosanimales.app.domain.repository.PaseoRepository
import com.sosanimales.app.domain.repository.ResumenRepository
import com.sosanimales.app.domain.repository.SaludRepository
import com.sosanimales.app.ui.common.Mensajero

/**
 * Inyección de dependencias manual, como en el proyecto de clase (Arquitectura-simplificada).
 * Todo es fake por ahora. Para conectar la API basta con cambiar aquí la implementación;
 * los ViewModels solo conocen las interfaces.
 */
object AppContainer {

    private val fakeDatos = FakeRepository()
    private val fakeGestor = FakeGestorRepository()

    val authRepository: AuthRepository = FakeAuthRepository()
    val animalRepository: AnimalRepository = fakeDatos
    val citaRepository: CitaRepository = fakeDatos

    val paseoRepository: PaseoRepository = fakeGestor
    val alimentacionRepository: AlimentacionRepository = fakeGestor
    val cuidadoRepository: CuidadoRepository = fakeGestor
    val saludRepository: SaludRepository = fakeGestor
    val historialRepository: HistorialRepository = fakeGestor
    val resumenRepository: ResumenRepository = fakeGestor

    /** Snackbars de éxito y error de toda la app. */
    val mensajero = Mensajero()
}
