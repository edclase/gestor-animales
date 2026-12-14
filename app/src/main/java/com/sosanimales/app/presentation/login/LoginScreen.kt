package com.sosanimales.app.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.LocalSnackbar
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.SnackbarApp
import com.sosanimales.app.presentation.comun.resolver
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.BotonCargando
import com.sosanimales.app.presentation.componentes.TextoError
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.SosAnimalesTheme

/** Pantalla con estado: conecta el ViewModel con [LoginContenido]. */
@Composable
fun LoginScreen(
    onEntrado: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.entrado) {
        if (uiState.entrado) onEntrado()
    }
    LoginContenido(
        uiState = uiState,
        onCorreoCambiado = viewModel::onCorreoCambiado,
        onContrasenaCambiada = viewModel::onContrasenaCambiada,
        onEntrar = viewModel::onEntrar
    )
}

/** Pantalla sin estado (state hoisting): recibe el estado y avisa de los eventos por callback. */
@Composable
fun LoginContenido(
    uiState: LoginUiState,
    onCorreoCambiado: (String) -> Unit,
    onContrasenaCambiada: (String) -> Unit,
    onEntrar: () -> Unit
) {
    val foco = LocalFocusManager.current
    var verContrasena by rememberSaveable { mutableStateOf(false) }
    val fondo = Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background))
    val entrar = {
        foco.clearFocus()
        onEntrar()
    }

    Scaffold(snackbarHost = { SnackbarApp(LocalSnackbar.current) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fondo)
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .padding(Dimens.espacioL)
                    .widthIn(max = Dimens.anchoFormulario)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.espacioXs / 2)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = Dimens.espacioXl, vertical = Dimens.espacioXxl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioL)
                ) {
                    Box(
                        Modifier.size(Dimens.logo).background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large),
                        contentAlignment = Alignment.Center
                    ) {
                        // Logo decorativo: el nombre de la app ya está justo debajo.
                        Icon(Icons.Filled.Pets, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(Dimens.iconoL))
                    }
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        stringResource(R.string.login_subtitulo),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(Dimens.espacioXs))

                    OutlinedTextField(
                        value = uiState.correo,
                        onValueChange = onCorreoCambiado,
                        label = { Text(stringResource(R.string.login_correo)) },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        isError = uiState.errorCorreo != null,
                        supportingText = uiState.errorCorreo?.let { { Text(it.resolver()) } },
                        singleLine = true,
                        enabled = !uiState.cargando,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.contrasena,
                        onValueChange = onContrasenaCambiada,
                        label = { Text(stringResource(R.string.login_contrasena)) },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        trailingIcon = {
                            // Botón con icono: necesita contentDescription porque no tiene texto.
                            IconButton(onClick = { verContrasena = !verContrasena }) {
                                Icon(
                                    if (verContrasena) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = stringResource(
                                        if (verContrasena) R.string.login_ocultar_contrasena else R.string.login_mostrar_contrasena
                                    )
                                )
                            }
                        },
                        visualTransformation = if (verContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = uiState.errorContrasena != null,
                        supportingText = uiState.errorContrasena?.let { { Text(it.resolver()) } },
                        singleLine = true,
                        enabled = !uiState.cargando,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { entrar() }),
                        modifier = Modifier.fillMaxWidth()
                    )

                    uiState.errorGeneral?.let { TextoError(it.resolver()) }

                    BotonCargando(
                        texto = stringResource(R.string.login_entrar),
                        textoCargando = stringResource(R.string.login_entrando),
                        cargando = uiState.cargando,
                        onClick = entrar
                    )
                    Text(
                        stringResource(R.string.login_demo),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@PreviewTamanos
@Composable
private fun LoginPreview() {
    SosAnimalesTheme(darkTheme = false) {
        LoginContenido(
            uiState = LoginUiState(correo = "marta@protectora.org", errorContrasena = texto(R.string.validacion_contrasena_corta, 4)),
            onCorreoCambiado = {},
            onContrasenaCambiada = {},
            onEntrar = {}
        )
    }
}
