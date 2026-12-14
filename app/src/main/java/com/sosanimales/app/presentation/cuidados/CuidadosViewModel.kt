package com.sosanimales.app.presentation.cuidados

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetCuidadosUseCase
import com.sosanimales.app.domain.usecase.MarcarCuidadoUseCase
import com.sosanimales.app.presentation.comun.Mensajero
import com.sosanimales.app.presentation.comun.aTextoUi
import com.sosanimales.app.presentation.comun.etiqueta
import com.sosanimales.app.presentation.comun.texto
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CuidadosViewModel(
    private val getCuidados: GetCuidadosUseCase,
    private val marcarCuidado: MarcarCuidadoUseCase,
    private val mensajero: Mensajero
) : ViewModel() {

    private val _uiState = MutableStateFlow(CuidadosUiState())
    val uiState: StateFlow<CuidadosUiState> = _uiState.asStateFlow()

    private var observacion: Job? = null

    init {
        cargar()
    }

    fun cargar() {
        observacion?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        observacion = viewModelScope.launch {
            getCuidados()
                .catch { e -> _uiState.update { it.copy(cargando = false, error = e.comoAppError().aTextoUi()) } }
                .collect { lista -> _uiState.update { it.copy(cargando = false, tareas = lista) } }
        }
    }

    fun onMarcarCuidado(tarea: TareaCuidado, hecha: Boolean) {
        if (tarea.id in _uiState.value.guardando) return
        _uiState.update { it.copy(guardando = it.guardando + tarea.id) }
        viewModelScope.launch {
            marcarCuidado(tarea, hecha)
                .onSuccess {
                    // El tipo ("Ducha") va como texto anidado; se resuelve al mostrar el Snackbar.
                    mensajero.exito(
                        texto(
                            if (hecha) R.string.cuidado_hecho_msg else R.string.cuidado_pendiente_msg,
                            texto(tarea.tipo.etiqueta),
                            tarea.nombreAnimal
                        )
                    )
                }
                .onFailure { mensajero.error(it.comoAppError().aTextoUi()) }
            _uiState.update { it.copy(guardando = it.guardando - tarea.id) }
        }
    }
}
