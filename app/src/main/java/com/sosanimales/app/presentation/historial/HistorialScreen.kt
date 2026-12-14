package com.sosanimales.app.presentation.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.TipoCuidado
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.etiqueta
import com.sosanimales.app.presentation.comun.etiquetaTipoCita
import com.sosanimales.app.presentation.comun.formato
import com.sosanimales.app.presentation.comun.relativo
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.componentes.IconoSeccion
import com.sosanimales.app.presentation.componentes.TituloGrupo
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.LocalDate

@Composable
fun HistorialScreen(viewModel: HistorialViewModel = viewModel(factory = AppViewModelFactory.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HistorialContenido(uiState, viewModel::cargar)
}

@Composable
fun HistorialContenido(uiState: HistorialUiState, onReintentar: () -> Unit, hoy: LocalDate = LocalDate.now()) {
    EstadoContenido(
        cargando = uiState.cargando,
        error = uiState.error,
        vacio = uiState.eventos.isEmpty(),
        onReintentar = onReintentar,
        textoVacio = texto(R.string.historial_vacio)
    ) {
        // groupBy devuelve un Map<fecha, eventos> que conserva el orden (ya vienen ordenados).
        val porDia: Map<LocalDate, List<EventoHistorial>> = uiState.eventos.groupBy { it.fechaHora.toLocalDate() }
        ContenedorAncho {
            LazyColumn(contentPadding = PaddingValues(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioXs)) {
                item {
                    CabeceraSeccion(Seccion.HISTORIAL, stringResource(R.string.historial_titulo), stringResource(R.string.historial_texto))
                }
                porDia.forEach { (dia, eventos) ->
                    item(key = "dia-$dia") {
                        TituloGrupo(stringResource(R.string.historial_grupo, dia.relativo(hoy), dia.formato()))
                    }
                    items(eventos, key = { "${it.fechaHora}-${it.tipo}-${it.animal}-${it.detalle}" }) { FilaEvento(it) }
                }
            }
        }
    }
}

/** Frase de un evento montada desde strings.xml (el dominio solo guarda los datos). */
@Composable
private fun textoEvento(evento: EventoHistorial): String = when (evento.tipo) {
    TipoEvento.PASEO -> stringResource(R.string.evento_paseo, evento.animal, evento.detalle)
    TipoEvento.COMIDA -> stringResource(R.string.evento_comida, evento.animal, evento.detalle)
    TipoEvento.CUIDADO -> {
        val tipo = TipoCuidado.entries.find { it.name == evento.detalle }
        stringResource(R.string.evento_cuidado, tipo?.let { stringResource(it.etiqueta) } ?: evento.detalle, evento.animal)
    }
    TipoEvento.SALUD -> stringResource(R.string.evento_salud, evento.detalle, evento.animal)
    TipoEvento.CITA -> stringResource(R.string.evento_cita, stringResource(etiquetaTipoCita(evento.detalle)), evento.animal)
    TipoEvento.ANIMAL -> stringResource(R.string.evento_animal, evento.animal)
}

@Composable
private fun FilaEvento(evento: EventoHistorial) {
    val seccion = Seccion.deEvento(evento.tipo)
    Row(
        Modifier.heightIn(min = Dimens.alturaFila).padding(vertical = Dimens.espacioXs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.espacioL)
    ) {
        IconoSeccion(seccion, tamano = Dimens.iconoL)
        Column(Modifier.weight(1f)) {
            Text(textoEvento(evento), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.historial_hora_seccion, evento.fechaHora.toLocalTime().formato(), stringResource(seccion.titulo)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@PreviewTamanos
@Composable
private fun HistorialPreview() {
    val hoy = LocalDate.of(2026, 12, 14)
    SosAnimalesTheme(darkTheme = false) {
        HistorialContenido(
            uiState = HistorialUiState(
                cargando = false,
                eventos = listOf(
                    EventoHistorial(hoy.atTime(11, 45), TipoEvento.PASEO, "Rocky", "45"),
                    EventoHistorial(hoy.atTime(9, 10), TipoEvento.CUIDADO, "Luna", "CEPILLADO"),
                    EventoHistorial(hoy.minusDays(1).atTime(10, 30), TipoEvento.SALUD, "Toby", "Rabia")
                )
            ),
            onReintentar = {},
            hoy = hoy
        )
    }
}
