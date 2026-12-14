package com.sosanimales.app.presentation.citas

import com.sosanimales.app.domain.model.CitaDetallada
import com.sosanimales.app.presentation.comun.TextoUi

data class CitasUiState(
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val citas: List<CitaDetallada> = emptyList()
)
