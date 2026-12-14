package com.sosanimales.app.presentation.cuidados

import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.presentation.comun.TextoUi

data class CuidadosUiState(
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val tareas: List<TareaCuidado> = emptyList(),
    val guardando: Set<Int> = emptySet()
)
