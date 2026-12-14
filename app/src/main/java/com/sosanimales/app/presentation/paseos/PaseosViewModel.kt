package com.sosanimales.app.presentation.paseos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetPaseosDelDiaUseCase
import com.sosanimales.app.domain.usecase.MarcarPaseoUseCase
import com.sosanimales.app.presentation.comun.Mensajero
import com.sosanimales.app.presentation.comun.aTextoUi
import com.sosanimales.app.presentation.comun.texto
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PaseosViewModel(
    private val getPaseosDelDia: GetPaseosDelDiaUseCase,
    private val marcarPaseo: MarcarPaseoUseCase,
    private val mensajero: Mensajero
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaseosUiState())
    val uiState: StateFlow<PaseosUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        observacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            getPaseosDelDia()
                .catch { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
                .collect { lista -> _uiState.update { it.copy(cargando = false, paseos = lista) } }
        }
    }

    fun onMarcarPaseo(paseo: Paseo, completado: Boolean) {
        if (paseo.id in _uiState.value.guardando) return
        _uiState.update { it.copy(guardando = it.guardando + paseo.id) }
        viewModelScope.launch {
            marcarPaseo(paseo, completado)
                .onSuccess {
                    mensajero.exito(
                        texto(if (completado) R.string.paseo_completado_msg else R.string.paseo_pendiente_msg, paseo.nombreAnimal)
                    )
                }
                .onFailure { mensajero.error(it.comoAppError().aTextoUi()) }
            _uiState.update { it.copy(guardando = it.guardando - paseo.id) }
        }
    }
}
