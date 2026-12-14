package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Campo
import com.sosanimales.app.domain.model.Sesion
import com.sosanimales.app.domain.repository.AuthRepository

/** Valida el formulario y, si está bien, inicia sesión. */
class LoginUseCase(private val repository: AuthRepository) {

    suspend operator fun invoke(correo: String, contrasena: String): Result<Sesion> {
        val errores = buildMap {
            Validaciones.correo(correo)?.let { put(Campo.CORREO, it) }
            Validaciones.contrasena(contrasena)?.let { put(Campo.CONTRASENA, it) }
        }
        if (errores.isNotEmpty()) return Result.failure(AppError.FormularioInvalido(errores))
        return repository.login(correo.trim(), contrasena)
    }
}
