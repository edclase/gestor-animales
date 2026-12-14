package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.CitaDetallada
import com.sosanimales.app.domain.repository.AnimalRepository
import com.sosanimales.app.domain.repository.CitaRepository

/** Citas ordenadas por fecha con el nombre del animal y del veterinario ya puestos. */
class GetCitasUseCase(
    private val citas: CitaRepository,
    private val animales: AnimalRepository
) {
    suspend operator fun invoke(): Result<List<CitaDetallada>> = runCatching {
        // Map para buscar por id en O(1) en vez de recorrer la lista por cada cita.
        val nombresAnimales: Map<Int, String> = animales.getAnimales(adoptado = null).getOrThrow().associate { it.idA to it.nombre }
        val nombresVets: Map<Int, String> = citas.getVeterinarios().getOrThrow().associate { it.mV to it.nVet }
        citas.getCitas().getOrThrow()
            .sortedBy { it.fechaHora }
            .map { cita ->
                CitaDetallada(
                    cita = cita,
                    nombreAnimal = nombresAnimales[cita.idA] ?: "#${cita.idA}",
                    nombreVeterinario = nombresVets[cita.mV] ?: "#${cita.mV}"
                )
            }
    }
}
