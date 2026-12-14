package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.repository.AlimentacionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import java.time.LocalTime

class FakeAlimentacionRepository : AlimentacionRepository {

    private val comidas = MutableStateFlow(
        listOf(
            Comida(1, "Toby", LocalTime.of(8, 0), "Pienso adulto de cordero", 250, true),
            Comida(2, "Luna", LocalTime.of(8, 0), "Pienso hipoalergénico", 150, true),
            Comida(3, "Rocky", LocalTime.of(8, 15), "Pienso cachorro", 300, false),
            Comida(4, "Thor", LocalTime.of(14, 0), "Pienso adulto", 280, false),
            Comida(5, "Toby", LocalTime.of(20, 0), "Pienso adulto de cordero", 250, false),
            Comida(6, "Luna", LocalTime.of(20, 0), "Lata de pescado", 120, false)
        )
    )

    override fun observarComidas(): Flow<List<Comida>> = comidas.onStart { delay(DatosFake.RETARDO_MS) }

    override suspend fun marcarComida(id: Int, dada: Boolean): Result<Comida> {
        delay(DatosFake.RETARDO_CORTO_MS)
        val comida = comidas.value.find { it.id == id } ?: return Result.failure(AppError.NoEncontrado())
        val actualizada = comida.copy(dada = dada)
        comidas.update { lista -> lista.map { if (it.id == id) actualizada else it } }
        return Result.success(actualizada)
    }

    override suspend fun registrarComida(comida: Comida): Result<Comida> {
        delay(DatosFake.RETARDO_MS)
        val nueva = comida.copy(id = (comidas.value.maxOfOrNull { it.id } ?: 0) + 1)
        comidas.update { it + nueva }
        return Result.success(nueva)
    }
}
