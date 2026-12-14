package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.repository.HistorialRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Historial del más reciente al más antiguo. */
class GetHistorialUseCase(private val repository: HistorialRepository) {
    operator fun invoke(): Flow<List<EventoHistorial>> =
        repository.observarHistorial().map { it.sortedByDescending { e -> e.fechaHora } }
}
