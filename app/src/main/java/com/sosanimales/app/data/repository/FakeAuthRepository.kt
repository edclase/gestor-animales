package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Sesion
import com.sosanimales.app.domain.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Login de mentira mientras la API no tenga autenticación: acepta cualquier correo válido
 * con una contraseña de 4 o más caracteres (eso ya lo comprueba LoginUseCase).
 * Para probar el error de credenciales, la contraseña "error" se rechaza siempre.
 */
class FakeAuthRepository : AuthRepository {

    // Mutable solo aquí dentro; hacia fuera se expone como StateFlow de solo lectura.
    private val _sesion = MutableStateFlow<Sesion?>(null)
    override val sesion: StateFlow<Sesion?> = _sesion.asStateFlow()

    override suspend fun login(correo: String, contrasena: String): Result<Sesion> {
        delay(DatosFake.RETARDO_MS)
        if (contrasena == CONTRASENA_RECHAZADA) return Result.failure(AppError.CredencialesInvalidas())
        val sesion = Sesion(nombre = nombreDesdeCorreo(correo), correo = correo)
        _sesion.value = sesion
        return Result.success(sesion)
    }

    override suspend fun logout() {
        _sesion.value = null
    }

    /** "maria.lopez@x.com" -> "Maria". */
    private fun nombreDesdeCorreo(correo: String): String =
        correo.substringBefore('@').split('.', '_', '-').first().replaceFirstChar { it.uppercase() }

    companion object {
        const val CONTRASENA_RECHAZADA = "error"
    }
}
