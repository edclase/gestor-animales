package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.domain.repository.HistorialRepository
import com.sosanimales.app.domain.repository.PaseoRepository
import java.time.LocalDateTime

/** Marca o desmarca un paseo. Si se completa, queda apuntado en el historial. */
class MarcarPaseoUseCase(
    private val paseos: PaseoRepository,
    private val historial: HistorialRepository,
    private val ahora: () -> LocalDateTime = LocalDateTime::now
) {
    suspend operator fun invoke(paseo: Paseo, completado: Boolean): Result<Paseo> =
        paseos.marcarPaseo(paseo.id, completado).onSuccess {
            if (completado) {
                historial.registrar(EventoHistorial(ahora(), TipoEvento.PASEO, paseo.nombreAnimal, "${paseo.duracionMin}"))
            }
        }
}
