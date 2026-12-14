package com.sosanimales.app.presentation.nuevacita

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Campo
import com.sosanimales.app.domain.model.TipoCita
import com.sosanimales.app.domain.model.Veterinario
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.CrearCitaUseCase
import com.sosanimales.app.domain.usecase.GetOpcionesCitaUseCase
import com.sosanimales.app.presentation.comun.Mensajero
import com.sosanimales.app.presentation.comun.aTextoUi
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.comun.textoDe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class NuevaCitaViewModel(
    private val getOpcionesCita: GetOpcionesCitaUseCase,
    private val crearCita: CrearCitaUseCase,
    private val mensajero: Mensajero
) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevaCitaUiState())
    val uiState: StateFlow<NuevaCitaUiState> = _uiState.asStateFlow()

    init {
        cargarOpciones()
    }

    fun cargarOpciones() {
        _uiState.update { it.copy(cargando = true, errorCarga = null) }
        viewModelScope.launch {
            getOpcionesCita()
                .onSuccess { op -> _uiState.update { it.copy(cargando = false, opciones = op) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, errorCarga = e.comoAppError().aTextoUi()) } }
        }
    }

    fun onAnimal(animal: Animal) = _uiState.update { it.copy(animal = animal, errorAnimal = null, errorGuardar = null) }
    fun onTipo(tipo: TipoCita) = _uiState.update { it.copy(tipo = tipo, errorTipo = null, errorGuardar = null) }
    fun onVeterinario(vet: Veterinario) = _uiState.update { it.copy(veterinario = vet, errorVeterinario = null, errorGuardar = null) }
    fun onFecha(fecha: LocalDate) = _uiState.update { it.copy(fecha = fecha, errorFechaHora = null, errorGuardar = null) }
    fun onHora(hora: LocalTime) = _uiState.update { it.copy(hora = hora, errorFechaHora = null, errorGuardar = null) }

    /** Solo se aceptan dígitos (máximo 3). */
    fun onDuracion(valor: String) =
        _uiState.update { it.copy(duracion = valor.filter(Char::isDigit).take(3), errorDuracion = null) }

    fun onGuardar() {
        val e = _uiState.value
        if (e.guardando) return
        _uiState.update { it.copy(guardando = true, errorGuardar = null) }
        viewModelScope.launch {
            crearCita(
                idA = e.animal?.idA,
                nombreAnimal = e.animal?.nombre,
                tipoCita = e.tipo?.tipoCita,
                mV = e.veterinario?.mV,
                fechaHora = if (e.fecha != null && e.hora != null) e.fecha.atTime(e.hora) else null,
                duracionMin = e.duracion.toIntOrNull()
            ).onSuccess {
                mensajero.exito(texto(R.string.cita_guardada_msg, e.animal?.nombre.orEmpty()))
                _uiState.update { it.copy(guardando = false, guardada = true) }
            }.onFailure { error -> mostrarError(error.comoAppError(), e.animal?.nombre.orEmpty()) }
        }
    }

    private fun mostrarError(error: AppError, nombreAnimal: String) {
        when (error) {
            is AppError.FormularioInvalido -> _uiState.update {
                it.copy(
                    guardando = false,
                    errorAnimal = error.textoDe(Campo.ANIMAL),
                    errorTipo = error.textoDe(Campo.TIPO_CITA),
                    errorVeterinario = error.textoDe(Campo.VETERINARIO),
                    errorFechaHora = error.textoDe(Campo.FECHA_HORA),
                    errorDuracion = error.textoDe(Campo.DURACION)
                )
            }
            else -> {
                // 409: ya hay cita a esa hora. 404: algo de lo elegido ya no existe.
                val mensaje = when (error) {
                    is AppError.Conflicto -> texto(R.string.error_cita_conflicto, nombreAnimal)
                    is AppError.NoEncontrado -> texto(R.string.error_cita_no_encontrado)
                    else -> error.aTextoUi()
                }
                mensajero.error(mensaje)
                _uiState.update { it.copy(guardando = false, errorGuardar = mensaje) }
            }
        }
    }
}
