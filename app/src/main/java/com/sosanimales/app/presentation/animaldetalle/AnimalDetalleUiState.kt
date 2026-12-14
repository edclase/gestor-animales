package com.sosanimales.app.presentation.animaldetalle

import com.sosanimales.app.domain.model.AnimalDetalle
import com.sosanimales.app.presentation.comun.TextoUi

data class AnimalDetalleUiState(
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val detalle: AnimalDetalle? = null
)
