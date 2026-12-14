package com.sosanimales.app.presentation.cuidados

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
import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.model.TipoCuidado
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.etiqueta
import com.sosanimales.app.presentation.comun.relativo
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.componentes.TareaCheckItem
import com.sosanimales.app.presentation.componentes.TituloGrupo
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.LocalDate

@Composable
fun CuidadosScreen(viewModel: CuidadosViewModel = viewModel(factory = AppViewModelFactory.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CuidadosContenido(uiState, viewModel::onMarcarCuidado, viewModel::cargar)
}

@Composable
fun CuidadosContenido(
    uiState: CuidadosUiState,
    onMarcarCuidado: (TareaCuidado, Boolean) -> Unit,
    onReintentar: () -> Unit,
    hoy: LocalDate = LocalDate.now()
) {
    EstadoContenido(
        cargando = uiState.cargando,
        error = uiState.error,
        vacio = uiState.tareas.isEmpty(),
        onReintentar = onReintentar,
        textoVacio = texto(R.string.cuidados_vacio)
    ) {
        val (deHoy, proximas) = uiState.tareas.partition { !it.fecha.isAfter(hoy) }
        val pendientesHoy = deHoy.count { !it.hecha }
        ContenedorAncho {
            LazyColumn(contentPadding = PaddingValues(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
                item {
                    CabeceraSeccion(
                        seccion = Seccion.CUIDADOS,
                        titulo = stringResource(R.string.cuidados_titulo),
                        texto = if (pendientesHoy == 0) stringResource(R.string.cuidados_todo_hecho)
                        else stringResource(R.string.cuidados_pendientes, pendientesHoy),
                        progreso = if (deHoy.isEmpty()) null else (deHoy.size - pendientesHoy) / deHoy.size.toFloat()
                    )
                }
                listOf(R.string.fecha_hoy to deHoy, R.string.grupo_proximos to proximas).forEach { (titulo, grupo) ->
                    if (grupo.isNotEmpty()) {
                        item(key = "grupo-$titulo") { TituloGrupo(stringResource(titulo)) }
                        items(grupo, key = { it.id }) { tarea ->
                            TareaCheckItem(
                                marcada = tarea.hecha,
                                onCambio = { onMarcarCuidado(tarea, it) },
                                titulo = stringResource(R.string.item_tipo_animal, stringResource(tarea.tipo.etiqueta), tarea.nombreAnimal),
                                subtitulo = tarea.fecha.relativo(hoy),
                                seccion = Seccion.CUIDADOS,
                                habilitada = tarea.id !in uiState.guardando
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
private fun CuidadosPreview() {
    val hoy = LocalDate.of(2026, 12, 14)
    SosAnimalesTheme(darkTheme = false) {
        CuidadosContenido(
            uiState = CuidadosUiState(
                cargando = false,
                tareas = listOf(
                    TareaCuidado(1, "Rocky", TipoCuidado.DUCHA, hoy, false),
                    TareaCuidado(2, "Luna", TipoCuidado.CEPILLADO, hoy, true),
                    TareaCuidado(3, "Toby", TipoCuidado.OIDOS, hoy.plusDays(1), false)
                )
            ),
            onMarcarCuidado = { _, _ -> },
            onReintentar = {},
            hoy = hoy
        )
    }
}
