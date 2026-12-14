package com.sosanimales.app.presentation.paseos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.formato
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.componentes.TareaCheckItem
import com.sosanimales.app.presentation.componentes.TituloGrupo
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.LocalTime

@Composable
fun PaseosScreen(viewModel: PaseosViewModel = viewModel(factory = AppViewModelFactory.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PaseosContenido(uiState = uiState, onMarcarPaseo = viewModel::onMarcarPaseo, onReintentar = viewModel::cargar)
}

/** Hora a partir de la cual un paseo se agrupa en "Tarde". */
private val INICIO_TARDE: LocalTime = LocalTime.of(14, 0)

@Composable
fun PaseosContenido(
    uiState: PaseosUiState,
    onMarcarPaseo: (Paseo, Boolean) -> Unit,
    onReintentar: () -> Unit
) {
    EstadoContenido(
        cargando = uiState.cargando,
        error = uiState.error,
        vacio = uiState.paseos.isEmpty(),
        onReintentar = onReintentar,
        textoVacio = texto(R.string.paseos_vacio)
    ) {
        val (manana, tarde) = uiState.paseos.partition { it.hora.isBefore(INICIO_TARDE) }
        ContenedorAncho {
            LazyColumn(contentPadding = PaddingValues(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
                item {
                    CabeceraSeccion(
                        seccion = Seccion.PASEOS,
                        titulo = stringResource(R.string.paseos_titulo),
                        texto = stringResource(R.string.paseos_progreso, uiState.completados, uiState.paseos.size),
                        progreso = uiState.completados / uiState.paseos.size.toFloat()
                    )
                }
                listOf(R.string.grupo_manana to manana, R.string.grupo_tarde to tarde).forEach { (titulo, grupo) ->
                    if (grupo.isNotEmpty()) {
                        item(key = "grupo-$titulo") { TituloGrupo(stringResource(titulo)) }
                        items(grupo, key = { it.id }) { paseo ->
                            TareaCheckItem(
                                marcada = paseo.completado,
                                onCambio = { onMarcarPaseo(paseo, it) },
                                titulo = stringResource(R.string.item_animal_hora, paseo.nombreAnimal, paseo.hora.formato()),
                                subtitulo = stringResource(R.string.paseo_subtitulo, paseo.duracionMin, paseo.voluntario),
                                seccion = Seccion.PASEOS,
                                habilitada = paseo.id !in uiState.guardando
                            )
                        }
                    }
                }
            }
        }
    }
}

@PreviewTamanos
@Composable
private fun PaseosPreview() {
    SosAnimalesTheme(darkTheme = false) {
        PaseosContenido(
            uiState = PaseosUiState(
                cargando = false,
                paseos = listOf(
                    Paseo(1, 1, "Toby", LocalTime.of(8, 30), 30, "Marta", true),
                    Paseo(2, 2, "Luna", LocalTime.of(9, 0), 20, "Marta", false),
                    Paseo(3, 3, "Rocky", LocalTime.of(18, 0), 45, "Jorge", false)
                )
            ),
            onMarcarPaseo = { _, _ -> },
            onReintentar = {}
        )
    }
}
