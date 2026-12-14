package com.sosanimales.app.domain.model

import java.time.LocalDateTime

data class Cita(
    val id: Int,
    val fechaHora: LocalDateTime,
    val duracionMin: Int,
    val idU: Int,
    val idA: Int,
    val tipoCita: String,
    val mV: Int
)

/** Cita que se va a crear (todavía sin id). */
data class NuevaCita(
    val fechaHora: LocalDateTime,
    val duracionMin: Int,
    val idU: Int,
    val idA: Int,
    val tipoCita: String,
    val mV: Int
)

/** Cita con los nombres del animal y del veterinario ya resueltos, lista para mostrar. */
data class CitaDetallada(
    val cita: Cita,
    val nombreAnimal: String,
    val nombreVeterinario: String
)

/** Tipos de cita del E/R: paseo, ducha y consulta. */
data class TipoCita(
    val tipoCita: String,
    val desc: String
)

data class Veterinario(
    val mV: Int,
    val nVet: String,
    val direccion: String,
    val nombreLugar: String,
    val telf: Int
)

/** Todo lo que hace falta para rellenar el formulario de cita. */
data class OpcionesCita(
    val animales: List<Animal>,
    val tipos: List<TipoCita>,
    val veterinarios: List<Veterinario>
)
