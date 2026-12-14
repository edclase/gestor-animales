package com.sosanimales.app.di

import com.sosanimales.app.data.repository.FakeAlimentacionRepository
import com.sosanimales.app.data.repository.FakeAnimalRepository
import com.sosanimales.app.data.repository.FakeAuthRepository
import com.sosanimales.app.data.repository.FakeCitaRepository
import com.sosanimales.app.data.repository.FakeCuidadoRepository
import com.sosanimales.app.data.repository.FakeHistorialRepository
import com.sosanimales.app.data.repository.FakePaseoRepository
import com.sosanimales.app.data.repository.FakeSaludRepository
import com.sosanimales.app.domain.repository.AlimentacionRepository
import com.sosanimales.app.domain.repository.AnimalRepository
import com.sosanimales.app.domain.repository.AuthRepository
import com.sosanimales.app.domain.repository.CitaRepository
import com.sosanimales.app.domain.repository.CuidadoRepository
import com.sosanimales.app.domain.repository.HistorialRepository
import com.sosanimales.app.domain.repository.PaseoRepository
import com.sosanimales.app.domain.repository.SaludRepository
import com.sosanimales.app.domain.usecase.CrearCitaUseCase
import com.sosanimales.app.domain.usecase.GetAnimalDetalleUseCase
import com.sosanimales.app.domain.usecase.GetAnimalesUseCase
import com.sosanimales.app.domain.usecase.GetCitasUseCase
import com.sosanimales.app.domain.usecase.GetComidasUseCase
import com.sosanimales.app.domain.usecase.GetCuidadosUseCase
import com.sosanimales.app.domain.usecase.GetHistorialUseCase
import com.sosanimales.app.domain.usecase.GetOpcionesCitaUseCase
import com.sosanimales.app.domain.usecase.GetPaseosDelDiaUseCase
import com.sosanimales.app.domain.usecase.GetResumenDiaUseCase
import com.sosanimales.app.domain.usecase.GetSaludUseCase
import com.sosanimales.app.domain.usecase.GetSesionUseCase
import com.sosanimales.app.domain.usecase.LoginUseCase
import com.sosanimales.app.domain.usecase.LogoutUseCase
import com.sosanimales.app.domain.usecase.MarcarComidaUseCase
import com.sosanimales.app.domain.usecase.MarcarCuidadoUseCase
import com.sosanimales.app.domain.usecase.MarcarPaseoUseCase
import com.sosanimales.app.domain.usecase.RegistrarComidaUseCase
import com.sosanimales.app.presentation.comun.Mensajero

/**
 * Inyección de dependencias MANUAL, como en el proyecto de clase (sin Hilt ni Koin).
 * Aquí se decide qué implementación usa cada contrato: hoy todo es Fake.
 * Para conectar la API solo hay que cambiar las líneas de los repositorios.
 */
object AppContainer {

    // ---------- Repositorios (data) ----------
    private val fakeAnimales = FakeAnimalRepository()

    private val authRepository: AuthRepository = FakeAuthRepository()
    private val animalRepository: AnimalRepository = fakeAnimales
    private val citaRepository: CitaRepository = FakeCitaRepository(fakeAnimales)
    private val paseoRepository: PaseoRepository = FakePaseoRepository()
    private val alimentacionRepository: AlimentacionRepository = FakeAlimentacionRepository()
    private val cuidadoRepository: CuidadoRepository = FakeCuidadoRepository()
    private val saludRepository: SaludRepository = FakeSaludRepository()
    private val historialRepository: HistorialRepository = FakeHistorialRepository()

    // ---------- Casos de uso (domain) ----------
    val loginUseCase = LoginUseCase(authRepository)
    val logoutUseCase = LogoutUseCase(authRepository)
    val getSesionUseCase = GetSesionUseCase(authRepository)

    val getResumenDiaUseCase = GetResumenDiaUseCase(paseoRepository, alimentacionRepository, cuidadoRepository, saludRepository)

    val getAnimalesUseCase = GetAnimalesUseCase(animalRepository)
    val getAnimalDetalleUseCase = GetAnimalDetalleUseCase(animalRepository)

    val getPaseosDelDiaUseCase = GetPaseosDelDiaUseCase(paseoRepository)
    val marcarPaseoUseCase = MarcarPaseoUseCase(paseoRepository, historialRepository)

    val getComidasUseCase = GetComidasUseCase(alimentacionRepository)
    val marcarComidaUseCase = MarcarComidaUseCase(alimentacionRepository, historialRepository)
    val registrarComidaUseCase = RegistrarComidaUseCase(alimentacionRepository, historialRepository)

    val getCuidadosUseCase = GetCuidadosUseCase(cuidadoRepository)
    val marcarCuidadoUseCase = MarcarCuidadoUseCase(cuidadoRepository, historialRepository)

    val getSaludUseCase = GetSaludUseCase(saludRepository)

    val getCitasUseCase = GetCitasUseCase(citaRepository, animalRepository)
    val getOpcionesCitaUseCase = GetOpcionesCitaUseCase(citaRepository, animalRepository)
    val crearCitaUseCase = CrearCitaUseCase(citaRepository, historialRepository)

    val getHistorialUseCase = GetHistorialUseCase(historialRepository)

    // ---------- Presentación ----------
    /** Avisos (Snackbar) de éxito y error compartidos por todas las pantallas. */
    val mensajero = Mensajero()
}
