package com.sosanimales.app.presentation.navegacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.R
import com.sosanimales.app.domain.usecase.LogoutUseCase
import com.sosanimales.app.presentation.comun.Mensajero
import com.sosanimales.app.presentation.comun.texto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PrincipalUiState(val sesionCerrada: Boolean = false)

/** ViewModel del marco principal (barra de navegación): solo se encarga de cerrar sesión. */
class PrincipalViewModel(
    private val logout: LogoutUseCase,
    private val mensajero: Mensajero
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrincipalUiState())
    val uiState: StateFlow<PrincipalUiState> = _uiState.asStateFlow()

    fun onCerrarSesion() {
        viewModelScope.launch {
            logout()
            mensajero.exito(texto(R.string.sesion_cerrada))
            _uiState.value = PrincipalUiState(sesionCerrada = true)
        }
    }
}
