package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.AnimalDetalle
import com.sosanimales.app.domain.repository.AnimalRepository

/** Ficha de un animal con las vacunas de la más reciente a la más antigua. */
class GetAnimalDetalleUseCase(private val repository: AnimalRepository) {
    suspend operator fun invoke(idA: Int): Result<AnimalDetalle> =
        repository.getAnimal(idA).map { it.copy(vacunas = it.vacunas.sortedByDescending { v -> v.fecha }) }
}
