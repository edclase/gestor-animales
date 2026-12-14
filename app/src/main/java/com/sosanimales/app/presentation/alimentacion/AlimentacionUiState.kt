package com.sosanimales.app.presentation.alimentacion

import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.presentation.comun.TextoUi

data class AlimentacionUiState(
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val comidas: List<Comida> = emptyList(),
    val guardando: Set<Int> = emptySet()
) {
    val dadas: Int get() = comidas.count { it.dada }
}
