package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.OpcionesCita
import com.sosanimales.app.domain.repository.AnimalRepository
import com.sosanimales.app.domain.repository.CitaRepository

/** Datos de los desplegables del formulario de cita. Solo se ofrecen animales no adoptados. */
class GetOpcionesCitaUseCase(
    private val citas: CitaRepository,
    private val animales: AnimalRepository
) {
    suspend operator fun invoke(): Result<OpcionesCita> = runCatching {
        OpcionesCita(
            animales = animales.getAnimales(adoptado = false).getOrThrow().sortedBy { it.nombre },
            tipos = citas.getTiposCita().getOrThrow(),
            veterinarios = citas.getVeterinarios().getOrThrow()
        )
    }
}
