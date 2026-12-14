package com.sosanimales.app.presentation.alimentacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetComidasUseCase
import com.sosanimales.app.domain.usecase.MarcarComidaUseCase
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

class AlimentacionViewModel(
    private val getComidas: GetComidasUseCase,
    private val marcarComida: MarcarComidaUseCase,
    private val mensajero: Mensajero
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlimentacionUiState())
    val uiState: StateFlow<AlimentacionUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        observacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            getComidas()
                .catch { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
                .collect { lista -> _uiState.update { it.copy(cargando = false, comidas = lista) } }
        }
    }

    fun onMarcarComida(comida: Comida, dada: Boolean) {
        if (comida.id in _uiState.value.guardando) return
        _uiState.update { it.copy(guardando = it.guardando + comida.id) }
        viewModelScope.launch {
            marcarComida(comida, dada)
                .onSuccess {
                    mensajero.exito(texto(if (dada) R.string.comida_dada_msg else R.string.comida_pendiente_msg, comida.nombreAnimal))
                }
                .onFailure { mensajero.error(it.comoAppError().aTextoUi()) }
            _uiState.update { it.copy(guardando = it.guardando - comida.id) }
        }
    }
}
