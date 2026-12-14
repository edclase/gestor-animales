package com.sosanimales.app.presentation.nuevacomida

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Campo
import com.sosanimales.app.domain.model.FiltroAnimales
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.GetAnimalesUseCase
import com.sosanimales.app.domain.usecase.RegistrarComidaUseCase
import com.sosanimales.app.presentation.comun.Mensajero
import com.sosanimales.app.presentation.comun.aTextoUi
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.comun.textoDe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

class NuevaComidaViewModel(
    getAnimales: GetAnimalesUseCase,
    private val registrarComida: RegistrarComidaUseCase,
    private val mensajero: Mensajero
) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevaComidaUiState())
    val uiState: StateFlow<NuevaComidaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getAnimales(FiltroAnimales.DISPONIBLES)
                .onSuccess { lista -> _uiState.update { it.copy(animales = lista.map { a -> a.nombre }) } }
                .onFailure { mensajero.error(texto(R.string.error_cargar_animales)) }
        }
    }

    fun onAnimal(valor: String) = _uiState.update { it.copy(animal = valor, errorAnimal = null) }
    fun onAlimento(valor: String) = _uiState.update { it.copy(alimento = valor, errorAlimento = null) }

    /** Solo dígitos, máximo 4. */
    fun onGramos(valor: String) = _uiState.update { it.copy(gramos = valor.filter(Char::isDigit).take(4), errorGramos = null) }

    fun onHora(valor: LocalTime) = _uiState.update { it.copy(hora = valor) }

    fun onGuardar() {
        val e = _uiState.value
        if (e.guardando) return
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            registrarComida(e.animal, e.alimento, e.gramos.toIntOrNull(), e.hora)
                .onSuccess {
                    mensajero.exito(texto(R.string.comida_guardada_msg, it.nombreAnimal))
                    _uiState.update { s -> s.copy(guardando = false, guardada = true) }
                }
                .onFailure { error ->
                    when (val appError = error.comoAppError()) {
                        is AppError.FormularioInvalido -> _uiState.update {
                            it.copy(
                                guardando = false,
                                errorAnimal = appError.textoDe(Campo.ANIMAL),
                                errorAlimento = appError.textoDe(Campo.ALIMENTO),
                                errorGramos = appError.textoDe(Campo.CANTIDAD)
                            )
                        }
                        else -> {
                            mensajero.error(appError.aTextoUi())
                            _uiState.update { it.copy(guardando = false) }
                        }
                    }
                }
        }
    }
}
