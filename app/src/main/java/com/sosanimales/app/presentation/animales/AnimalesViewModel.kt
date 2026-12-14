package com.sosanimales.app.presentation.animales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.domain.model.FiltroAnimales
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetAnimalesUseCase
import com.sosanimales.app.presentation.comun.aTextoUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnimalesViewModel(private val getAnimales: GetAnimalesUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimalesUiState())
    val uiState: StateFlow<AnimalesUiState> = _uiState.asStateFlow()

    private var carga: Job? = null

    init {
        cargar()
    }

    fun onFiltroCambiado(filtro: FiltroAnimales) {
        if (filtro == _uiState.value.filtro) return
        _uiState.update { it.copy(filtro = filtro) }
        cargar()
    }

    fun cargar() {
        carga?.cancel() // si se cambia de filtro rápido, se descarta la carga anterior
        _uiState.update { it.copy(cargando = true, error = null) }
        carga = viewModelScope.launch {
            getAnimales(_uiState.value.filtro)
                .onSuccess { lista -> _uiState.update { it.copy(cargando = false, animales = lista) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
        }
    }
}
