package com.sosanimales.app.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetResumenDiaUseCase
import com.sosanimales.app.domain.usecase.GetSesionUseCase
import com.sosanimales.app.presentation.comun.aTextoUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    getSesion: GetSesionUseCase,
    private val getResumenDia: GetResumenDiaUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState(nombre = getSesion().value?.nombre.orEmpty()))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    init {
        cargar()
    }

    /** Se suscribe al resumen: cada cambio (p. ej. un paseo marcado) llega solo. */
    fun cargar() {
        observacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            getResumenDia()
                .catch { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
                .collect { resumen -> _uiState.update { it.copy(cargando = false, resumen = resumen) } }
        }
    }
}
