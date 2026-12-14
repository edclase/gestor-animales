package com.sosanimales.app.presentation.historial

import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.presentation.comun.TextoUi

data class HistorialUiState(
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val eventos: List<EventoHistorial> = emptyList()
)
