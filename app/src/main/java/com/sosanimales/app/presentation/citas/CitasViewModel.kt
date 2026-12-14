package com.sosanimales.app.presentation.citas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetCitasUseCase
import com.sosanimales.app.presentation.comun.aTextoUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CitasViewModel(private val getCitas: GetCitasUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(CitasUiState())
    val uiState: StateFlow<CitasUiState> = _uiState.asStateFlow()

    /**
     * La pantalla llama a cargar() cada vez que se muestra (también al volver del formulario).
     * Si ya hay citas, recarga sin volver al skeleton para que no parpadee.
     */
    fun cargar() {
        val primeraVez = _uiState.value.citas.isEmpty()
        _uiState.update { it.copy(cargando = primeraVez, error = null) }
        viewModelScope.launch {
            getCitas()
                .onSuccess { lista -> _uiState.update { it.copy(cargando = false, citas = lista) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
        }
    }
}
