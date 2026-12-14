package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.domain.repository.PaseoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Checklist de paseos del día, ordenado por hora. */
class GetPaseosDelDiaUseCase(private val repository: PaseoRepository) {
    operator fun invoke(): Flow<List<Paseo>> = repository.observarPaseos().map { it.sortedBy { p -> p.hora } }
}
