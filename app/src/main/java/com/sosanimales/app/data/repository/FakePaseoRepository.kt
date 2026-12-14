package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.domain.repository.PaseoRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import java.time.LocalTime

class FakePaseoRepository : PaseoRepository {

    // StateFlow de una List inmutable: para cambiar algo se crea una lista nueva con update {}.
    private val paseos = MutableStateFlow(
        listOf(
            Paseo(1, 1, "Toby", LocalTime.of(8, 30), 30, "Marta", false),
            Paseo(2, 2, "Luna", LocalTime.of(9, 0), 20, "Marta", false),
            Paseo(3, 3, "Rocky", LocalTime.of(11, 0), 45, "Jorge", true),
            Paseo(4, 5, "Thor", LocalTime.of(12, 30), 30, "Jorge", false),
            Paseo(5, 1, "Toby", LocalTime.of(18, 0), 30, "Lucía", false),
            Paseo(6, 3, "Rocky", LocalTime.of(19, 30), 20, "Lucía", false)
        )
    )

    override fun observarPaseos(): Flow<List<Paseo>> = paseos.onStart { delay(DatosFake.RETARDO_MS) }

    override suspend fun marcarPaseo(id: Int, completado: Boolean): Result<Paseo> {
        delay(DatosFake.RETARDO_CORTO_MS)
        val paseo = paseos.value.find { it.id == id } ?: return Result.failure(AppError.NoEncontrado())
        val actualizado = paseo.copy(completado = completado)
        paseos.update { lista -> lista.map { if (it.id == id) actualizado else it } }
        return Result.success(actualizado)
    }
}
