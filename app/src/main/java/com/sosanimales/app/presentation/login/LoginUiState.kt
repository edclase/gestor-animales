package com.sosanimales.app.presentation.login

import com.sosanimales.app.presentation.comun.TextoUi

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val errorCorreo: TextoUi? = null,
    val errorContrasena: TextoUi? = null,
    val errorGeneral: TextoUi? = null,
    val cargando: Boolean = false,
    /** true cuando el login ha ido bien: la pantalla navega al dashboard. */
    val entrado: Boolean = false
)
