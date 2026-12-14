package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.DatosSalud
import com.sosanimales.app.domain.repository.SaludRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.emitAll

/** Vacunas próximas (por fecha) y medicación activa juntas. */
class GetSaludUseCase(private val repository: SaludRepository) {
    operator fun invoke(): Flow<DatosSalud> = flow {
        val medicacion = repository.getMedicacionActiva().getOrThrow()
        emitAll(repository.observarVacunasProximas().map { DatosSalud(it.sortedBy { v -> v.fecha }, medicacion) })
    }
}
