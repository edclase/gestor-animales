package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.repository.AlimentacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetComidasUseCase(private val repository: AlimentacionRepository) {
    operator fun invoke(): Flow<List<Comida>> = repository.observarComidas().map { it.sortedBy { c -> c.hora } }
}
