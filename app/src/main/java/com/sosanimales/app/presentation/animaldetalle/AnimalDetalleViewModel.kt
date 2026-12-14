package com.sosanimales.app.presentation.animaldetalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetAnimalDetalleUseCase
import com.sosanimales.app.presentation.comun.aTextoUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** El id del animal llega en la ruta ("animales/{idA}") a través del SavedStateHandle. */
class AnimalDetalleViewModel(
    estadoGuardado: SavedStateHandle,
    private val getAnimalDetalle: GetAnimalDetalleUseCase
) : ViewModel() {

    private val idA: Int = checkNotNull(estadoGuardado.get<Int>(ARG_ID_ANIMAL))

    private val _uiState = MutableStateFlow(AnimalDetalleUiState())
    val uiState: StateFlow<AnimalDetalleUiState> = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            getAnimalDetalle(idA)
                .onSuccess { d -> _uiState.update { it.copy(cargando = false, detalle = d) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
        }
    }

    companion object {
        const val ARG_ID_ANIMAL = "idA"
    }
}
