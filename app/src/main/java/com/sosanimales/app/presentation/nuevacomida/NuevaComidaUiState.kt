package com.sosanimales.app.presentation.nuevacomida

import com.sosanimales.app.presentation.comun.TextoUi
import java.time.LocalTime

data class NuevaComidaUiState(
    /** Nombres de los animales para el desplegable. */
    val animales: List<String> = emptyList(),
    val animal: String? = null,
    val alimento: String = "",
    val gramos: String = "",
    val hora: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val errorAnimal: TextoUi? = null,
    val errorAlimento: TextoUi? = null,
    val errorGramos: TextoUi? = null,
    val guardando: Boolean = false,
    val guardada: Boolean = false
)
