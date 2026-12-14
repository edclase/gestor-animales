package com.sosanimales.app.presentation.nuevacomida

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.formato
import com.sosanimales.app.presentation.comun.resolver
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.BotonCargando
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.DialogoHora
import com.sosanimales.app.presentation.componentes.SelectorDesplegable
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.LocalTime

@Composable
fun NuevaComidaScreen(
    onGuardada: () -> Unit,
    viewModel: NuevaComidaViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.guardada) { if (uiState.guardada) onGuardada() }
    NuevaComidaContenido(
        uiState = uiState,
        onAnimal = viewModel::onAnimal,
        onAlimento = viewModel::onAlimento,
        onGramos = viewModel::onGramos,
        onHora = viewModel::onHora,
        onGuardar = viewModel::onGuardar
    )
}

@Composable
fun NuevaComidaContenido(
    uiState: NuevaComidaUiState,
    onAnimal: (String) -> Unit,
    onAlimento: (String) -> Unit,
    onGramos: (String) -> Unit,
    onHora: (LocalTime) -> Unit,
    onGuardar: () -> Unit
) {
    var elegirHora by rememberSaveable { mutableStateOf(false) }

    // Ancho máximo: en tablet u ordenador el formulario no se estira de lado a lado.
    ContenedorAncho(anchoMax = Dimens.anchoFormulario) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(Dimens.espacioL),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioM)
        ) {
            CabeceraSeccion(Seccion.ALIMENTACION, stringResource(R.string.nueva_comida_titulo), stringResource(R.string.nueva_comida_texto))
            SelectorDesplegable(
                etiqueta = stringResource(R.string.campo_animal),
                opciones = uiState.animales,
                seleccionada = uiState.animal,
                onSeleccion = onAnimal,
                texto = { it },
                error = uiState.errorAnimal?.resolver(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.alimento,
                onValueChange = onAlimento,
                label = { Text(stringResource(R.string.campo_alimento)) },
                placeholder = { Text(stringResource(R.string.campo_alimento_ejemplo)) },
                isError = uiState.errorAlimento != null,
                supportingText = uiState.errorAlimento?.let { { Text(it.resolver()) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.gramos,
                onValueChange = onGramos,
                label = { Text(stringResource(R.string.campo_cantidad)) },
                isError = uiState.errorGramos != null,
                supportingText = uiState.errorGramos?.let { { Text(it.resolver()) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(onClick = { elegirHora = true }, modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.alturaBoton)) {
                Icon(Icons.Filled.Schedule, contentDescription = null)
                Spacer(Modifier.size(Dimens.espacioS))
                Text(stringResource(R.string.campo_hora_valor, uiState.hora.formato()))
            }
            BotonCargando(
                texto = stringResource(R.string.accion_guardar),
                textoCargando = stringResource(R.string.accion_guardando),
                cargando = uiState.guardando,
                onClick = onGuardar
            )
        }
    }

    if (elegirHora) {
        DialogoHora(
            titulo = stringResource(R.string.dialogo_hora_comida),
            inicial = uiState.hora,
            onElegida = {
                onHora(it)
                elegirHora = false
            },
            onCerrar = { elegirHora = false }
        )
    }
}

@PreviewTamanos
@Composable
private fun NuevaComidaPreview() {
    SosAnimalesTheme(darkTheme = false) {
        NuevaComidaContenido(
            uiState = NuevaComidaUiState(
                animales = listOf("Toby", "Luna"),
                animal = "Luna",
                errorGramos = texto(R.string.validacion_cantidad),
                hora = LocalTime.of(20, 0)
            ),
            onAnimal = {}, onAlimento = {}, onGramos = {}, onHora = {}, onGuardar = {}
        )
    }
}
