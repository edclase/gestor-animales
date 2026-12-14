package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.model.TipoCuidado
import com.sosanimales.app.domain.repository.CuidadoRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import java.time.LocalDate

class FakeCuidadoRepository(hoy: LocalDate = LocalDate.now()) : CuidadoRepository {

    private val tareas = MutableStateFlow(
        listOf(
            TareaCuidado(1, "Rocky", TipoCuidado.DUCHA, hoy, false),
            TareaCuidado(2, "Luna", TipoCuidado.CEPILLADO, hoy, true),
            TareaCuidado(3, "Thor", TipoCuidado.UNAS, hoy, false),
            TareaCuidado(4, "Toby", TipoCuidado.OIDOS, hoy.plusDays(1), false),
            TareaCuidado(5, "Thor", TipoCuidado.DUCHA, hoy.plusDays(2), false)
        )
    )

    override fun observarCuidados(): Flow<List<TareaCuidado>> = tareas.onStart { delay(DatosFake.RETARDO_MS) }

    override suspend fun marcarCuidado(id: Int, hecha: Boolean): Result<TareaCuidado> {
        delay(DatosFake.RETARDO_CORTO_MS)
        val tarea = tareas.value.find { it.id == id } ?: return Result.failure(AppError.NoEncontrado())
        val actualizada = tarea.copy(hecha = hecha)
        tareas.update { lista -> lista.map { if (it.id == id) actualizada else it } }
        return Result.success(actualizada)
    }
}
