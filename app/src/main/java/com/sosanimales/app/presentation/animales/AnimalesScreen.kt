package com.sosanimales.app.presentation.animales

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.FiltroAnimales
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.etiqueta
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.AnimalCard
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.SosAnimalesTheme

@Composable
fun AnimalesScreen(
    onAbrirAnimal: (Int) -> Unit,
    viewModel: AnimalesViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AnimalesContenido(uiState, viewModel::onFiltroCambiado, onAbrirAnimal, viewModel::cargar)
}

@Composable
fun AnimalesContenido(
    uiState: AnimalesUiState,
    onFiltroCambiado: (FiltroAnimales) -> Unit,
    onAbrirAnimal: (Int) -> Unit,
    onReintentar: () -> Unit
) {
    Column {
        FiltrosAnimales(uiState.filtro, onFiltroCambiado)
        EstadoContenido(
            cargando = uiState.cargando,
            error = uiState.error,
            vacio = uiState.animales.isEmpty(),
            onReintentar = onReintentar,
            textoVacio = texto(R.string.animales_vacio)
        ) {
            ContenedorAncho {
                LazyColumn(
                    contentPadding = PaddingValues(start = Dimens.espacioL, end = Dimens.espacioL, bottom = Dimens.espacioL),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)
                ) {
                    items(uiState.animales, key = { it.idA }) { animal ->
                        AnimalCard(animal, onClick = { onAbrirAnimal(animal.idA) })
                    }
                }
            }
        }
    }
}

/** Chips de filtro. FlowRow: si no caben en una línea bajan a la siguiente, sin scroll horizontal. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FiltrosAnimales(filtro: FiltroAnimales, onFiltroCambiado: (FiltroAnimales) -> Unit) {
    ContenedorAncho {
        FlowRow(
            modifier = Modifier.padding(horizontal = Dimens.espacioL, vertical = Dimens.espacioS),
            horizontalArrangement = Arrangement.spacedBy(Dimens.espacioS)
        ) {
            FiltroAnimales.entries.forEach { opcion ->
                val seleccionado = filtro == opcion
                FilterChip(
                    selected = seleccionado,
                    onClick = { onFiltroCambiado(opcion) },
                    label = { Text(stringResource(opcion.etiqueta)) },
                    leadingIcon = if (seleccionado) {
                        { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    modifier = Modifier.heightIn(min = Dimens.areaTactilMin)
                )
            }
        }
    }
}

@PreviewTamanos
@Composable
private fun AnimalesPreview() {
    SosAnimalesTheme(darkTheme = false) {
        AnimalesContenido(
            uiState = AnimalesUiState(
                filtro = FiltroAnimales.TODOS,
                cargando = false,
                animales = listOf(
                    Animal(2, "Luna", true, "Pollo", "Apoquel", 22222222, false),
                    Animal(4, "Nala", false, "Polen", null, null, true),
                    Animal(1, "Toby", true, null, null, 11111111, false)
                )
            ),
            onFiltroCambiado = {},
            onAbrirAnimal = {},
            onReintentar = {}
        )
    }
}
