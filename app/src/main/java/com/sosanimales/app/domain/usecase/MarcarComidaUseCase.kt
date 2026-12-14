package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.domain.repository.AlimentacionRepository
import com.sosanimales.app.domain.repository.HistorialRepository
import java.time.LocalDateTime

/** Marca una comida como dada (o pendiente) y la apunta en el historial. */
class MarcarComidaUseCase(
    private val alimentacion: AlimentacionRepository,
    private val historial: HistorialRepository,
    private val ahora: () -> LocalDateTime = LocalDateTime::now
) {
    suspend operator fun invoke(comida: Comida, dada: Boolean): Result<Comida> =
        alimentacion.marcarComida(comida.id, dada).onSuccess {
            if (dada) historial.registrar(EventoHistorial(ahora(), TipoEvento.COMIDA, comida.nombreAnimal, comida.alimento))
        }
}
