package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.Sesion
import com.sosanimales.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow

/** Sesión actual: null si nadie ha iniciado sesión. */
class GetSesionUseCase(private val repository: AuthRepository) {
    operator fun invoke(): StateFlow<Sesion?> = repository.sesion
}
