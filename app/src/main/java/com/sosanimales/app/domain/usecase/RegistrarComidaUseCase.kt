package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Campo
import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.domain.repository.AlimentacionRepository
import com.sosanimales.app.domain.repository.HistorialRepository
import java.time.LocalDateTime
import java.time.LocalTime

/** Valida y guarda una comida nueva. */
class RegistrarComidaUseCase(
    private val alimentacion: AlimentacionRepository,
    private val historial: HistorialRepository,
    private val ahora: () -> LocalDateTime = LocalDateTime::now
) {
    suspend operator fun invoke(animal: String?, alimento: String, gramos: Int?, hora: LocalTime?): Result<Comida> {
        val errores = buildMap {
            Validaciones.obligatorio(animal)?.let { put(Campo.ANIMAL, it) }
            Validaciones.obligatorio(alimento)?.let { put(Campo.ALIMENTO, it) }
            Validaciones.rango(gramos, 1..Validaciones.MAX_GRAMOS)?.let { put(Campo.CANTIDAD, it) }
            Validaciones.obligatorio(hora)?.let { put(Campo.HORA, it) }
        }
        if (errores.isNotEmpty()) return Result.failure(AppError.FormularioInvalido(errores))

        val nueva = Comida(id = 0, nombreAnimal = animal!!, hora = hora!!, alimento = alimento.trim(), cantidadGramos = gramos!!, dada = false)
        return alimentacion.registrarComida(nueva).onSuccess {
            historial.registrar(EventoHistorial(ahora(), TipoEvento.COMIDA, it.nombreAnimal, it.alimento))
        }
    }
}
