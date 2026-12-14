package com.sosanimales.app.domain.validacion

object ValidadorLogin {

    const val MIN_CONTRASENA = 4
    private val CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "Escribe tu correo"
        !CORREO.matches(correo.trim()) -> "El correo no es válido"
        else -> null
    }

    fun validarContrasena(contrasena: String): String? = when {
        contrasena.isEmpty() -> "Escribe tu contraseña"
        contrasena.length < MIN_CONTRASENA -> "Mínimo $MIN_CONTRASENA caracteres"
        else -> null
    }
}
