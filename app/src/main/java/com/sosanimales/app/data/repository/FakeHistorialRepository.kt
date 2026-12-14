package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.domain.repository.HistorialRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import java.time.LocalDate

class FakeHistorialRepository(hoy: LocalDate = LocalDate.now()) : HistorialRepository {

    private val eventos = MutableStateFlow(
        listOf(
            EventoHistorial(hoy.atTime(11, 45), TipoEvento.PASEO, "Rocky", "45"),
            EventoHistorial(hoy.atTime(9, 10), TipoEvento.CUIDADO, "Luna", "CEPILLADO"),
            EventoHistorial(hoy.atTime(8, 0), TipoEvento.COMIDA, "Toby", "Pienso adulto de cordero"),
            EventoHistorial(hoy.minusDays(1).atTime(17, 0), TipoEvento.CITA, "Thor", "consulta"),
            EventoHistorial(hoy.minusDays(1).atTime(10, 30), TipoEvento.SALUD, "Toby", "Rabia"),
            EventoHistorial(hoy.minusDays(3).atTime(12, 0), TipoEvento.ANIMAL, "Thor", "")
        )
    )

    override fun observarHistorial(): Flow<List<EventoHistorial>> = eventos.onStart { delay(DatosFake.RETARDO_MS) }

    override suspend fun registrar(evento: EventoHistorial) {
        eventos.update { listOf(evento) + it }
    }
}
