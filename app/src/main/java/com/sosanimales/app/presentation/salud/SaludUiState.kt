package com.sosanimales.app.presentation.salud

import com.sosanimales.app.domain.model.DatosSalud
import com.sosanimales.app.presentation.comun.TextoUi

data class SaludUiState(
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val datos: DatosSalud? = null
) {
    val vacio: Boolean get() = datos != null && datos.vacunas.isEmpty() && datos.medicacion.isEmpty()
}
