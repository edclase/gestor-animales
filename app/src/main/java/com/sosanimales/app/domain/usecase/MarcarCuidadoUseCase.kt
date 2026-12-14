package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.domain.repository.CuidadoRepository
import com.sosanimales.app.domain.repository.HistorialRepository
import java.time.LocalDateTime

class MarcarCuidadoUseCase(
    private val cuidados: CuidadoRepository,
    private val historial: HistorialRepository,
    private val ahora: () -> LocalDateTime = LocalDateTime::now
) {
    suspend operator fun invoke(tarea: TareaCuidado, hecha: Boolean): Result<TareaCuidado> =
        cuidados.marcarCuidado(tarea.id, hecha).onSuccess {
            if (hecha) historial.registrar(EventoHistorial(ahora(), TipoEvento.CUIDADO, tarea.nombreAnimal, tarea.tipo.name))
        }
}
