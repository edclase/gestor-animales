package com.sosanimales.app.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Campo
import com.sosanimales.app.domain.model.comoAppError
import com.sosanimales.app.domain.usecase.LoginUseCase
import com.sosanimales.app.presentation.comun.Mensajero
import com.sosanimales.app.presentation.comun.aTextoUi
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.comun.textoDe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val login: LoginUseCase,
    private val mensajero: Mensajero
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onCorreoCambiado(valor: String) =
        _uiState.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }

    fun onContrasenaCambiada(valor: String) =
        _uiState.update { it.copy(contrasena = valor, errorContrasena = null, errorGeneral = null) }

    fun onEntrar() {
        val estado = _uiState.value
        if (estado.cargando) return
        _uiState.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            login(estado.correo, estado.contrasena)
                .onSuccess { sesion ->
                    mensajero.exito(texto(R.string.login_bienvenida, sesion.nombre))
                    _uiState.update { it.copy(cargando = false, entrado = true) }
                }
                .onFailure { e ->
                    when (val error = e.comoAppError()) {
                        // Errores de los campos: se muestran debajo de cada uno.
                        is AppError.FormularioInvalido -> _uiState.update {
                            it.copy(
                                cargando = false,
                                errorCorreo = error.textoDe(Campo.CORREO),
                                errorContrasena = error.textoDe(Campo.CONTRASENA)
                            )
                        }
                        // Credenciales o red: texto general + Snackbar.
                        else -> {
                            val mensaje = error.aTextoUi()
                            mensajero.error(mensaje)
                            _uiState.update { it.copy(cargando = false, errorGeneral = mensaje) }
                        }
                    }
                }
        }
    }
}
