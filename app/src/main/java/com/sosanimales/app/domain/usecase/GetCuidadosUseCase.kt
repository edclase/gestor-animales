package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.repository.CuidadoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetCuidadosUseCase(private val repository: CuidadoRepository) {
    operator fun invoke(): Flow<List<TareaCuidado>> = repository.observarCuidados().map { it.sortedBy { t -> t.fecha } }
}
