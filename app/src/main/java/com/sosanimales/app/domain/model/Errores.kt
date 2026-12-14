package com.sosanimales.app.domain.model

/**
 * Errores que conoce el dominio. Los repositorios y casos de uso devuelven Result.failure(AppError).
 * El texto que ve el usuario lo elige la capa de presentación (strings.xml);
 * [detalle] solo guarda un mensaje del servidor, si lo hubiera.
 */
sealed class AppError(val detalle: String? = null) : Exception(detalle) {
    /** 404: algo de lo que se pide no existe. */
    class NoEncontrado(detalle: String? = null) : AppError(detalle)

    /** 409: choca con los datos actuales (cita a la misma hora, animal ya adoptado...). */
    class Conflicto(detalle: String? = null) : AppError(detalle)

    /** Correo o contraseña incorrectos. */
    class CredencialesInvalidas : AppError()

    /** Sin conexión con el servidor. */
    class SinConexion : AppError()

    /** El formulario tiene errores: un error por cada campo que falla. */
    class FormularioInvalido(val errores: Map<Campo, ErrorValidacion>) : AppError()

    class Desconocido(detalle: String? = null) : AppError(detalle)
}

/** Campos de los formularios de la app. */
enum class Campo {
    CORREO, CONTRASENA,
    ANIMAL, ALIMENTO, CANTIDAD, HORA,
    TIPO_CITA, VETERINARIO, FECHA_HORA, DURACION
}

/** Motivo por el que un campo no es válido. */
enum class ErrorValidacion {
    OBLIGATORIO,
    FORMATO_CORREO,
    CONTRASENA_CORTA,
    FUERA_DE_RANGO,
    FECHA_PASADA
}

fun Throwable.comoAppError(): AppError = this as? AppError ?: AppError.Desconocido(message)
