package com.sosanimales.app.presentation.paseos

import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.presentation.comun.TextoUi

data class PaseosUiState(
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val paseos: List<Paseo> = emptyList(),
    /** Ids de los paseos que se están guardando (Set: no hay repetidos y buscar es O(1)). */
    val guardando: Set<Int> = emptySet()
) {
    val completados: Int get() = paseos.count { it.completado }
}
