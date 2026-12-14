package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Campo
import com.sosanimales.app.domain.model.Cita
import com.sosanimales.app.domain.model.ErrorValidacion
import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.NuevaCita
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.domain.repository.CitaRepository
import com.sosanimales.app.domain.repository.HistorialRepository
import java.time.LocalDateTime

/**
 * Valida y crea una cita. El repositorio puede devolver AppError.Conflicto (409: el animal ya
 * tiene cita a esa hora) o AppError.NoEncontrado (404: animal, veterinario o tipo inexistente).
 */
class CrearCitaUseCase(
    private val citas: CitaRepository,
    private val historial: HistorialRepository,
    private val ahora: () -> LocalDateTime = LocalDateTime::now
) {
    suspend operator fun invoke(
        idA: Int?,
        nombreAnimal: String?,
        tipoCita: String?,
        mV: Int?,
        fechaHora: LocalDateTime?,
        duracionMin: Int?
    ): Result<Cita> {
        val errores = buildMap {
            Validaciones.obligatorio(idA)?.let { put(Campo.ANIMAL, it) }
            Validaciones.obligatorio(tipoCita)?.let { put(Campo.TIPO_CITA, it) }
            Validaciones.obligatorio(mV)?.let { put(Campo.VETERINARIO, it) }
            when {
                fechaHora == null -> put(Campo.FECHA_HORA, ErrorValidacion.OBLIGATORIO)
                fechaHora.isBefore(ahora()) -> put(Campo.FECHA_HORA, ErrorValidacion.FECHA_PASADA)
            }
            Validaciones.rango(duracionMin, 1..Validaciones.MAX_DURACION_MIN)?.let { put(Campo.DURACION, it) }
        }
        if (errores.isNotEmpty()) return Result.failure(AppError.FormularioInvalido(errores))

        val nueva = NuevaCita(fechaHora!!, duracionMin!!, USUARIO_DEMO, idA!!, tipoCita!!, mV!!)
        return citas.crearCita(nueva).onSuccess {
            historial.registrar(EventoHistorial(ahora(), TipoEvento.CITA, nombreAnimal.orEmpty(), it.tipoCita))
        }
    }

    companion object {
        /** Sin usuarios reales todavía: las citas se piden a nombre del usuario 1 de los datos fake. */
        const val USUARIO_DEMO = 1
    }
}
