package com.sosanimales.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Modelos del gestor de paseos, cuidados y salud. De momento solo los usan los repositorios fake.

data class Sesion(
    val nombre: String,
    val correo: String
)

data class Paseo(
    val id: Int,
    val idA: Int,
    val nombreAnimal: String,
    val hora: LocalTime,
    val duracionMin: Int,
    val voluntario: String,
    val completado: Boolean
)

data class Comida(
    val id: Int,
    val nombreAnimal: String,
    val hora: LocalTime,
    val alimento: String,
    val cantidadGramos: Int,
    val dada: Boolean
)

enum class TipoCuidado(val etiqueta: String) {
    DUCHA("Ducha"),
    CEPILLADO("Cepillado"),
    UNAS("Corte de uñas"),
    OIDOS("Limpieza de oídos")
}

data class TareaCuidado(
    val id: Int,
    val nombreAnimal: String,
    val tipo: TipoCuidado,
    val fecha: LocalDate,
    val hecha: Boolean
)

data class VacunaProxima(
    val nombreAnimal: String,
    val vacuna: String,
    val fecha: LocalDate,
    val dosis: Int
)

data class Medicacion(
    val nombreAnimal: String,
    val medicamento: String,
    val pauta: String,
    val hasta: LocalDate?
)

/** Tipo de evento del historial. Cada uno se pinta con el color e icono de su sección. */
enum class TipoEvento { PASEO, COMIDA, CUIDADO, SALUD, CITA, ANIMAL }

data class EventoHistorial(
    val fechaHora: LocalDateTime,
    val tipo: TipoEvento,
    val texto: String
)

data class ResumenDia(
    val paseosPendientes: Int,
    val paseosTotales: Int,
    val vacunasProximas: Int,
    val comidasPendientes: Int,
    val cuidadosPendientes: Int
)
