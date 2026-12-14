package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Sesion
import com.sosanimales.app.domain.repository.AuthRepository
import com.sosanimales.app.domain.validacion.ValidadorLogin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Login de mentira mientras la API no tenga autenticación: vale cualquier correo válido
 * con una contraseña de 4 caracteres o más. La sesión solo vive en memoria.
 */
class FakeAuthRepository(private val retardo: Long = 900L) : AuthRepository {

    private val _sesion = MutableStateFlow<Sesion?>(null)
    override val sesion: StateFlow<Sesion?> = _sesion.asStateFlow()

    override suspend fun login(correo: String, contrasena: String): Result<Sesion> {
        delay(retardo)
        if (ValidadorLogin.validarCorreo(correo) != null || ValidadorLogin.validarContrasena(contrasena) != null) {
            return Result.failure(AppError.DatosInvalidos("Correo o contraseña incorrectos"))
        }
        val limpio = correo.trim()
        val sesion = Sesion(nombre = nombreDesdeCorreo(limpio), correo = limpio)
        _sesion.value = sesion
        return Result.success(sesion)
    }

    override suspend fun logout() {
        _sesion.value = null
    }

    /** "maria.lopez@x.com" -> "Maria". */
    private fun nombreDesdeCorreo(correo: String): String =
        correo.substringBefore('@').split('.', '_', '-').first()
            .replaceFirstChar { it.uppercase() }
}
