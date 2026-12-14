package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Cita
import com.sosanimales.app.domain.model.NuevaCita
import com.sosanimales.app.domain.model.TipoCita
import com.sosanimales.app.domain.model.Veterinario
import com.sosanimales.app.domain.repository.CitaRepository
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

/** Citas en memoria. Imita las respuestas de la API: 404 si algo no existe y 409 si se repite la hora. */
class FakeCitaRepository(
    private val animales: FakeAnimalRepository
) : CitaRepository {

    private val tipos: List<TipoCita> = listOf(
        TipoCita("paseo", "Paseo con un voluntario"),
        TipoCita("ducha", "Baño y cepillado"),
        TipoCita("consulta", "Consulta veterinaria")
    )

    private val veterinarios: Map<Int, Veterinario> = listOf(
        Veterinario(1001, "Dra. Marta Soler", "C/ Colón 5", "Clínica Colón", 963000111),
        Veterinario(1002, "Dr. Pablo Ferrer", "Av. Blasco Ibáñez 50", "Hospital Veterinario Turia", 963000222)
    ).associateBy { it.mV }

    private val citas: MutableList<Cita> = mutableListOf(
        Cita(1, LocalDate.now().plusDays(2).atTime(LocalTime.of(10, 0)), 30, 1, 1, "paseo", 1001),
        Cita(2, LocalDate.now().plusDays(5).atTime(LocalTime.of(17, 30)), 45, 1, 5, "consulta", 1002),
        Cita(3, LocalDate.now().minusDays(1).atTime(LocalTime.of(12, 0)), 20, 1, 2, "ducha", 1001)
    )

    override suspend fun getCitas(): Result<List<Cita>> {
        delay(DatosFake.RETARDO_MS)
        return Result.success(citas.toList())
    }

    override suspend fun getTiposCita(): Result<List<TipoCita>> {
        delay(DatosFake.RETARDO_CORTO_MS)
        return Result.success(tipos)
    }

    override suspend fun getVeterinarios(): Result<List<Veterinario>> {
        delay(DatosFake.RETARDO_CORTO_MS)
        return Result.success(veterinarios.values.toList())
    }

    override suspend fun crearCita(cita: NuevaCita): Result<Cita> {
        delay(DatosFake.RETARDO_MS)
        val noExiste = cita.idA !in animales.ids ||
            cita.mV !in veterinarios ||
            tipos.none { it.tipoCita == cita.tipoCita }
        if (noExiste) return Result.failure(AppError.NoEncontrado())
        if (citas.any { it.idA == cita.idA && it.fechaHora == cita.fechaHora }) {
            return Result.failure(AppError.Conflicto())
        }
        val nueva = Cita(
            id = (citas.maxOfOrNull { it.id } ?: 0) + 1,
            fechaHora = cita.fechaHora,
            duracionMin = cita.duracionMin,
            idU = cita.idU,
            idA = cita.idA,
            tipoCita = cita.tipoCita,
            mV = cita.mV
        )
        citas += nueva
        return Result.success(nueva)
    }
}
