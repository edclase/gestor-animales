package com.sosanimales.app.domain.model

/**
 * Errores que la UI sabe mostrar. Los repositorios devuelven Result.failure(AppError).
 * [mensajeServidor] es el campo "error" del ErrorDto, si lo hay.
 */
sealed class AppError(val mensajeServidor: String? = null) : Exception(mensajeServidor) {
    /** 404: algo de lo que se envía no existe (animal, usuario, veterinario...). */
    class NoEncontrado(mensajeServidor: String? = null) : AppError(mensajeServidor)

    /** 409: animal ya adoptado, cita repetida a esa hora... */
    class Conflicto(mensajeServidor: String? = null) : AppError(mensajeServidor)

    /** 400: datos rechazados por el servidor. */
    class DatosInvalidos(mensajeServidor: String? = null) : AppError(mensajeServidor)

    /** Sin conexión o servidor caído. */
    class SinConexion : AppError()

    /** Cualquier otro fallo (5xx, JSON inesperado...). */
    class Desconocido(mensajeServidor: String? = null) : AppError(mensajeServidor)
}

fun Throwable.comoAppError(): AppError = this as? AppError ?: AppError.Desconocido(message)

/** Texto para el usuario. [conflicto] y [noEncontrado] permiten afinar el mensaje según la pantalla. */
fun AppError.mensaje(
    conflicto: String = "La operación entra en conflicto con los datos actuales",
    noEncontrado: String = "No se ha encontrado lo que buscabas"
): String = when (this) {
    is AppError.NoEncontrado -> mensajeServidor ?: noEncontrado
    is AppError.Conflicto -> mensajeServidor ?: conflicto
    is AppError.DatosInvalidos -> mensajeServidor ?: "Hay datos no válidos"
    is AppError.SinConexion -> "No se puede conectar con el servidor. Revisa tu conexión."
    is AppError.Desconocido -> mensajeServidor ?: "Ha ocurrido un error inesperado"
}
