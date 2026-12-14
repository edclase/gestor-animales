package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.Alimento
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.AnimalDetalle
import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Chip
import com.sosanimales.app.domain.model.VacunaAplicada
import com.sosanimales.app.domain.repository.AnimalRepository
import kotlinx.coroutines.delay
import java.time.LocalDate

/** Animales de la protectora en memoria. */
class FakeAnimalRepository : AnimalRepository {

    // Map por idA: se busca un animal por su clave sin recorrer la lista.
    // linkedMapOf conserva el orden de inserción.
    private val animales: MutableMap<Int, Animal> = linkedMapOf(
        1 to Animal(1, "Toby", true, null, null, 11111111, false),
        2 to Animal(2, "Luna", true, "Pollo", "Apoquel 16 mg", 22222222, false),
        3 to Animal(3, "Rocky", false, null, "Antiparasitario mensual", null, false),
        4 to Animal(4, "Nala", false, "Polen", null, null, true),
        5 to Animal(5, "Thor", false, null, "Omeprazol 10 mg", null, false)
    )

    // Map por número de chip (la clave primaria de CHIP en el E/R).
    private val chips: Map<Int, Chip> = mapOf(
        11111111 to Chip(11111111, "Toby", "Ana García", 12345678, true),
        22222222 to Chip(22222222, "Luna", "Protectora SOS", 87654321, false)
    )

    // Map idA -> lista: cada animal tiene varios alimentos / vacunas.
    private val alimentos: Map<Int, List<Alimento>> = mapOf(
        1 to listOf(Alimento("Pienso", "Pienso adulto de cordero", "Mediano")),
        2 to listOf(
            Alimento("Pienso", "Pienso hipoalergénico de salmón", "Pequeño"),
            Alimento("Húmedo", "Lata de pescado", "Pequeño")
        ),
        3 to listOf(Alimento("Pienso", "Pienso cachorro", "Grande")),
        5 to listOf(Alimento("Pienso", "Pienso adulto", "Grande"))
    )

    private val vacunas: Map<Int, List<VacunaAplicada>> = mapOf(
        1 to listOf(
            VacunaAplicada(1, "Rabia", LocalDate.of(2026, 3, 10), 1),
            VacunaAplicada(2, "Moquillo", LocalDate.of(2026, 4, 2), 2)
        ),
        2 to listOf(VacunaAplicada(1, "Rabia", LocalDate.of(2025, 11, 20), 1)),
        4 to listOf(VacunaAplicada(3, "Parvovirus", LocalDate.of(2026, 1, 15), 3))
    )

    /** Ids existentes, para que otros fakes comprueben referencias (como haría la clave ajena). */
    val ids: Set<Int> get() = animales.keys.toSet()

    override suspend fun getAnimales(adoptado: Boolean?): Result<List<Animal>> {
        delay(DatosFake.RETARDO_MS)
        // toList(): se devuelve una copia, nadie de fuera puede modificar el Map interno.
        return Result.success(animales.values.filter { adoptado == null || it.adoptado == adoptado }.toList())
    }

    override suspend fun getAnimal(idA: Int): Result<AnimalDetalle> {
        delay(DatosFake.RETARDO_MS)
        val animal = animales[idA] ?: return Result.failure(AppError.NoEncontrado())
        return Result.success(
            AnimalDetalle(
                animal = animal,
                chip = animal.nChip?.let { chips[it] },
                alimentos = alimentos[idA].orEmpty(),
                vacunas = vacunas[idA].orEmpty()
            )
        )
    }
}
