package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.ErrorValidacion

/** Reglas de validación compartidas por los casos de uso. Devuelven el error o null si el valor es válido. */
object Validaciones {

    const val MIN_CONTRASENA = 4
    const val MAX_GRAMOS = 5000
    const val MAX_DURACION_MIN = 480

    private val CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun correo(valor: String): ErrorValidacion? = when {
        valor.isBlank() -> ErrorValidacion.OBLIGATORIO
        !CORREO.matches(valor.trim()) -> ErrorValidacion.FORMATO_CORREO
        else -> null
    }

    fun contrasena(valor: String): ErrorValidacion? = when {
        valor.isEmpty() -> ErrorValidacion.OBLIGATORIO
        valor.length < MIN_CONTRASENA -> ErrorValidacion.CONTRASENA_CORTA
        else -> null
    }

    fun obligatorio(valor: Any?): ErrorValidacion? =
        if (valor == null || (valor is String && valor.isBlank())) ErrorValidacion.OBLIGATORIO else null

    fun rango(valor: Int?, rango: IntRange): ErrorValidacion? = when {
        valor == null -> ErrorValidacion.OBLIGATORIO
        valor !in rango -> ErrorValidacion.FUERA_DE_RANGO
        else -> null
    }
}
