package com.sosanimales.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

// Modelos de dominio. Siguen el diagrama E/R oficial (contrato v2 de la API).

data class Animal(
    val idA: Int,
    val nombre: String,
    val tieneChip: Boolean,
    val alergias: String?,
    val medicamentos: String?,
    val nChip: Int?,
    val adoptado: Boolean
)

data class AnimalDetalle(
    val animal: Animal,
    val chip: Chip?,
    val alimentos: List<Alimento>,
    val vacunas: List<VacunaAplicada>
)

data class Chip(
    val nChip: Int,
    val nombreA: String,
    val nombreD: String,
    val dni: Int,
    val pasaporte: Boolean
)

data class Alimento(
    val tAlimento: String,
    val descripcion: String,
    val tamano: String
)

data class VacunaAplicada(
    val idVacuna: Int,
    val nVacuna: String,
    val fecha: LocalDate?,
    val nDosis: Int
)

data class Usuario(
    val idU: Int,
    val nombre: String,
    val apellidos: String,
    val dni: Int,
    val letraDni: String,
    val direccion: String,
    val telefono: Int,
    val correo: String
) {
    val nombreCompleto: String get() = "$nombre $apellidos".trim()
    val dniCompleto: String get() = dni.toString().padStart(8, '0') + letraDni
}

/** Usuario que se va a registrar (todavía sin idU). */
data class NuevoUsuario(
    val nombre: String,
    val apellidos: String,
    val dni: Int,
    val letraDni: String,
    val direccion: String,
    val telefono: Int,
    val correo: String
)

data class Veterinario(
    val mV: Int,
    val nVet: String,
    val direccion: String,
    val nombreLugar: String,
    val telf: Int
)

data class TipoCita(
    val tipoCita: String,
    val desc: String
)

data class Cita(
    val id: Int,
    val fechaHora: LocalDateTime?,
    val duracionMin: Int,
    val idU: Int,
    val idA: Int,
    val tipoCita: String,
    val mV: Int
)

data class NuevaCita(
    val fechaHora: LocalDateTime,
    val duracionMin: Int,
    val idU: Int,
    val idA: Int,
    val tipoCita: String,
    val mV: Int
)

data class Adopcion(
    val idU: Int,
    val idA: Int,
    val fechaAdopcion: LocalDate?
)
