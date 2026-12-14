package com.sosanimales.app.presentation.animales

import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.FiltroAnimales
import com.sosanimales.app.presentation.comun.TextoUi

data class AnimalesUiState(
    val filtro: FiltroAnimales = FiltroAnimales.DISPONIBLES,
    val cargando: Boolean = true,
    val error: TextoUi? = null,
    val animales: List<Animal> = emptyList()
)
