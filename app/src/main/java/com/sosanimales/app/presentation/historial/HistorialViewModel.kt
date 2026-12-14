package com.sosanimales.app.presentation.historial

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
import com.sosanimales.app.domain.usecase.GetHistorialUseCase

class HistorialViewModel(private val getHistorial: GetHistorialUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        observacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            getHistorial()
                .catch { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
                .collect { datos -> _uiState.update { it.copy(cargando = false, eventos = datos) } }
        }
    }
}
