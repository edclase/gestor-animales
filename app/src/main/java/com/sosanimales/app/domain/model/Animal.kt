package com.sosanimales.app.domain.model

import java.time.LocalDate

// Modelos según el diagrama E/R oficial del proyecto (tablas ANIMAL, CHIP, ALIMENTO, VACUNA).

data class Animal(
    val idA: Int,
    val nombre: String,
    val tieneChip: Boolean,
    val alergias: String?,
    val medicamentos: String?,
    val nChip: Int?,
    val adoptado: Boolean
)

/** Ficha completa: el animal con su chip, su dieta y sus vacunas. */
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

/** Vacuna puesta a un animal (relación ANIMAL-VACUNA con fecha y número de dosis). */
data class VacunaAplicada(
    val idVacuna: Int,
    val nVacuna: String,
    val fecha: LocalDate,
    val nDosis: Int
)

/** Filtro de la lista de animales. [adoptado] = null significa "todos". */
enum class FiltroAnimales(val adoptado: Boolean?) {
    DISPONIBLES(false),
    ADOPTADOS(true),
    TODOS(null)
}
