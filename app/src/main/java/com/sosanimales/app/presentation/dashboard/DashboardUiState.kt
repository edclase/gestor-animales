package com.sosanimales.app.presentation.dashboard

import com.sosanimales.app.domain.model.ResumenDia
import com.sosanimales.app.presentation.comun.TextoUi

data class DashboardUiState(
    val nombre: String = "",
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val resumen: ResumenDia? = null
)
