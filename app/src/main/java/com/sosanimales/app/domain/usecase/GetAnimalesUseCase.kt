package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.FiltroAnimales
import com.sosanimales.app.domain.repository.AnimalRepository

/** Animales según el filtro, ordenados por nombre. */
class GetAnimalesUseCase(private val repository: AnimalRepository) {
    suspend operator fun invoke(filtro: FiltroAnimales): Result<List<Animal>> =
        repository.getAnimales(filtro.adoptado).map { lista -> lista.sortedBy { it.nombre } }
}
