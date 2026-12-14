package com.sosanimales.app.presentation.salud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.DatosSalud
import com.sosanimales.app.domain.model.Medicacion
import com.sosanimales.app.domain.model.VacunaProxima
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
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
import com.sosanimales.app.presentation.theme.colorFondo
import com.sosanimales.app.presentation.theme.colorPrincipal
import java.time.LocalDate

@Composable
fun SaludScreen(viewModel: SaludViewModel = viewModel(factory = AppViewModelFactory.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SaludContenido(uiState, viewModel::cargar)
}

@Composable
fun SaludContenido(uiState: SaludUiState, onReintentar: () -> Unit, hoy: LocalDate = LocalDate.now()) {
    EstadoContenido(
        cargando = uiState.cargando,
        error = uiState.error,
        vacio = uiState.vacio,
        onReintentar = onReintentar,
        textoVacio = texto(R.string.salud_vacio)
    ) {
        uiState.datos?.let { ListaSalud(it, hoy) }
    }
}

@Composable
private fun ListaSalud(datos: DatosSalud, hoy: LocalDate) {
    ContenedorAncho {
        LazyColumn(contentPadding = PaddingValues(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
            item {
                CabeceraSeccion(
                    seccion = Seccion.SALUD,
                    titulo = stringResource(R.string.salud_titulo),
                    texto = stringResource(R.string.salud_texto, datos.vacunas.size, datos.medicacion.size)
                )
            }
            if (datos.vacunas.isNotEmpty()) {
                item { TituloGrupo(stringResource(R.string.salud_proximas_vacunas)) }
                items(datos.vacunas, key = { "v-${it.nombreAnimal}-${it.vacuna}" }) { FilaVacuna(it, hoy) }
            }
            if (datos.medicacion.isNotEmpty()) {
                item { TituloGrupo(stringResource(R.string.salud_medicacion)) }
                items(datos.medicacion, key = { "m-${it.nombreAnimal}-${it.medicamento}" }) { FilaMedicacion(it) }
            }
        }
    }
}

@Composable
private fun FilaVacuna(vacuna: VacunaProxima, hoy: LocalDate) {
    val seccion = Seccion.SALUD
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            Modifier.heightIn(min = Dimens.alturaFila).padding(Dimens.espacioM),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.espacioM)
        ) {
            IconoSeccion(seccion, tamano = Dimens.iconoL)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.item_tipo_animal, vacuna.vacuna, vacuna.nombreAnimal), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.vacuna_subtitulo, vacuna.fecha.formato(), vacuna.dosis),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(shape = MaterialTheme.shapes.small, color = seccion.colorFondo()) {
                Text(
                    vacuna.fecha.relativo(hoy),
                    style = MaterialTheme.typography.labelLarge,
                    color = seccion.colorPrincipal(),
                    modifier = Modifier.padding(horizontal = Dimens.espacioS, vertical = Dimens.espacioXs)
                )
            }
        }
    }
}

@Composable
private fun FilaMedicacion(med: Medicacion) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            Modifier.heightIn(min = Dimens.alturaFila).padding(Dimens.espacioL),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.espacioL)
        ) {
            Icon(Icons.Filled.Medication, contentDescription = null, tint = Seccion.SALUD.colorPrincipal())
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.item_tipo_animal, med.medicamento, med.nombreAnimal), style = MaterialTheme.typography.titleSmall)
                Text(med.pauta, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    med.hasta?.let { stringResource(R.string.medicacion_hasta, it.formato()) } ?: stringResource(R.string.medicacion_continua),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@PreviewTamanos
@Composable
private fun SaludPreview() {
    val hoy = LocalDate.of(2026, 12, 14)
    SosAnimalesTheme(darkTheme = false) {
        SaludContenido(
            uiState = SaludUiState(
                cargando = false,
                datos = DatosSalud(
                    vacunas = listOf(VacunaProxima("Luna", "Rabia (refuerzo)", hoy.plusDays(3), 2)),
                    medicacion = listOf(Medicacion("Luna", "Apoquel 16 mg", "1 comprimido cada 24 h", hoy.plusDays(10)))
                )
            ),
            onReintentar = {},
            hoy = hoy
        )
    }
}
