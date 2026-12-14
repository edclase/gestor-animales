package com.sosanimales.app.presentation.alimentacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.formato
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.componentes.TareaCheckItem
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.LocalTime

@Composable
fun AlimentacionScreen(
    onNuevaComida: () -> Unit,
    viewModel: AlimentacionViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AlimentacionContenido(uiState, viewModel::onMarcarComida, onNuevaComida, viewModel::cargar)
}

@Composable
fun AlimentacionContenido(
    uiState: AlimentacionUiState,
    onMarcarComida: (Comida, Boolean) -> Unit,
    onNuevaComida: () -> Unit,
    onReintentar: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        EstadoContenido(
            cargando = uiState.cargando,
            error = uiState.error,
            vacio = uiState.comidas.isEmpty(),
            onReintentar = onReintentar,
            textoVacio = texto(R.string.comidas_vacio)
        ) {
            ContenedorAncho {
                LazyColumn(
                    // Hueco abajo para que el botón flotante no tape la última fila.
                    contentPadding = PaddingValues(start = Dimens.espacioL, top = Dimens.espacioL, end = Dimens.espacioL, bottom = Dimens.huecoFab),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)
                ) {
                    item {
                        CabeceraSeccion(
                            seccion = Seccion.ALIMENTACION,
                            titulo = stringResource(R.string.comidas_titulo),
                            texto = stringResource(R.string.comidas_progreso, uiState.dadas, uiState.comidas.size),
                            progreso = uiState.dadas / uiState.comidas.size.toFloat()
                        )
                    }
                    items(uiState.comidas, key = { it.id }) { comida ->
                        TareaCheckItem(
                            marcada = comida.dada,
                            onCambio = { onMarcarComida(comida, it) },
                            titulo = stringResource(R.string.item_animal_hora, comida.nombreAnimal, comida.hora.formato()),
                            subtitulo = comida.alimento,
                            detalle = stringResource(R.string.comida_gramos, comida.cantidadGramos),
                            seccion = Seccion.ALIMENTACION,
                            habilitada = comida.id !in uiState.guardando
                        )
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onNuevaComida,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.accion_registrar_comida)) },
            containerColor = Seccion.ALIMENTACION.colores.suave,
            contentColor = Seccion.ALIMENTACION.colores.fuerte,
            modifier = Modifier.align(Alignment.BottomEnd).padding(Dimens.espacioL)
        )
    }
}

@PreviewTamanos
@Composable
private fun AlimentacionPreview() {
    SosAnimalesTheme(darkTheme = false) {
        AlimentacionContenido(
            uiState = AlimentacionUiState(
                cargando = false,
                comidas = listOf(
                    Comida(1, "Toby", LocalTime.of(8, 0), "Pienso adulto de cordero", 250, true),
                    Comida(2, "Luna", LocalTime.of(20, 0), "Lata de pescado", 120, false)
                )
            ),
            onMarcarComida = { _, _ -> },
            onNuevaComida = {},
            onReintentar = {}
        )
    }
}
