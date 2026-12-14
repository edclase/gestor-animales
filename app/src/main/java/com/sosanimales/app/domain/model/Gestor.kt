package com.sosanimales.app.domain.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Modelos del gestor de paseos, cuidados y salud.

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

enum class TipoCuidado { DUCHA, CEPILLADO, UNAS, OIDOS }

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
    /** null = tratamiento sin fecha de fin. */
    val hasta: LocalDate?
)

data class DatosSalud(
    val vacunas: List<VacunaProxima>,
    val medicacion: List<Medicacion>
)

/** Qué tipo de acción fue. En pantalla cada tipo se pinta con el color e icono de su sección. */
enum class TipoEvento { PASEO, COMIDA, CUIDADO, SALUD, CITA, ANIMAL }

/**
 * Entrada del historial. [animal] y [detalle] son datos; la frase completa
 * ("Paseo de Toby completado") la monta la capa de presentación desde strings.xml.
 */
data class EventoHistorial(
    val fechaHora: LocalDateTime,
    val tipo: TipoEvento,
    val animal: String,
    val detalle: String
)

data class ResumenDia(
    val paseosPendientes: Int,
    val paseosTotales: Int,
    val vacunasEstaSemana: Int,
    val comidasPendientes: Int,
    val cuidadosPendientes: Int
)
