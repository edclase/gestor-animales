package com.sosanimales.app.presentation.salud

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.presentation.comun.aTextoUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.sosanimales.app.domain.usecase.GetSaludUseCase

class SaludViewModel(private val getSalud: GetSaludUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(SaludUiState())
    val uiState: StateFlow<SaludUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        observacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            getSalud()
                .catch { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
                .collect { datos -> _uiState.update { it.copy(cargando = false, datos = datos) } }
        }
    }
}
