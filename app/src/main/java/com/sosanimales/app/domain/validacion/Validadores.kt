package com.sosanimales.app.domain.validacion

import java.time.LocalDateTime

/** Validación de formularios. Kotlin puro para poder probarlo con JUnit. Devuelve el error o null. */
object ValidadorUsuario {

    private const val LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE"
    private val CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun obligatorio(valor: String, campo: String): String? =
        if (valor.isBlank()) "$campo es obligatorio" else null

    fun validarDni(numero: String): String? = when {
        numero.isBlank() -> "El DNI es obligatorio"
        !numero.all { it.isDigit() } -> "Solo números (la letra va aparte)"
        numero.length !in 1..8 -> "Máximo 8 dígitos"
        else -> null
    }

    /** Comprueba que la letra sea la que corresponde al número (módulo 23). */
    fun validarLetraDni(numero: String, letra: String): String? {
        if (letra.isBlank()) return "Falta la letra"
        if (letra.length != 1 || !letra[0].isLetter()) return "Una sola letra"
        val n = numero.toIntOrNull() ?: return null // el error ya sale en el número
        val esperada = LETRAS_DNI[n % 23]
        return if (letra.uppercase()[0] == esperada) null else "La letra no corresponde a ese DNI"
    }

    fun validarTelefono(telefono: String): String? = when {
        telefono.isBlank() -> "El teléfono es obligatorio"
        !telefono.all { it.isDigit() } -> "Solo números"
        telefono.length != 9 -> "Debe tener 9 dígitos"
        else -> null
    }

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio"
        !CORREO.matches(correo.trim()) -> "El correo no es válido"
        else -> null
    }
}

object ValidadorCita {

    const val DURACION_MAX = 480

    fun validarDuracion(duracion: String): String? {
        val minutos = duracion.toIntOrNull() ?: return "Indica los minutos"
        return when {
            minutos <= 0 -> "Debe ser mayor que 0"
            minutos > DURACION_MAX -> "Máximo $DURACION_MAX minutos"
            else -> null
        }
    }

    fun validarFechaHora(fechaHora: LocalDateTime?, ahora: LocalDateTime = LocalDateTime.now()): String? = when {
        fechaHora == null -> "Elige fecha y hora"
        fechaHora.isBefore(ahora) -> "La cita no puede ser en el pasado"
        else -> null
    }
}
