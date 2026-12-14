package com.sosanimales.app.presentation.citas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Cita
import com.sosanimales.app.domain.model.CitaDetallada
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.ContenedorAncho
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.etiquetaTipoCita
import com.sosanimales.app.presentation.comun.formato
import com.sosanimales.app.presentation.comun.relativo
import com.sosanimales.app.presentation.comun.texto
import com.sosanimales.app.presentation.componentes.CabeceraSeccion
import com.sosanimales.app.presentation.componentes.EstadoContenido
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import com.sosanimales.app.presentation.theme.colorPrincipal
import java.time.LocalDateTime

@Composable
fun CitasScreen(
    onNuevaCita: () -> Unit,
    viewModel: CitasViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Se recarga al entrar en la pantalla, así aparece la cita recién creada.
    LaunchedEffect(Unit) { viewModel.cargar() }
    CitasContenido(uiState, onNuevaCita, viewModel::cargar)
}

/** Icono de cada tipo de cita del E/R. */
fun iconoTipoCita(tipo: String): ImageVector = when (tipo.lowercase()) {
    "paseo" -> Icons.AutoMirrored.Filled.DirectionsWalk
    "ducha" -> Icons.Filled.Shower
    else -> Icons.Filled.MedicalServices
}

@Composable
fun CitasContenido(
    uiState: CitasUiState,
    onNuevaCita: () -> Unit,
    onReintentar: () -> Unit,
    ahora: LocalDateTime = LocalDateTime.now()
) {
    Box(Modifier.fillMaxSize()) {
        EstadoContenido(
            cargando = uiState.cargando,
            error = uiState.error,
            vacio = uiState.citas.isEmpty(),
            onReintentar = onReintentar,
            textoVacio = texto(R.string.citas_vacio)
        ) {
            val proximas = uiState.citas.count { !it.cita.fechaHora.isBefore(ahora) }
            ContenedorAncho {
                LazyColumn(
                    contentPadding = PaddingValues(start = Dimens.espacioL, top = Dimens.espacioL, end = Dimens.espacioL, bottom = Dimens.huecoFab),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)
                ) {
                    item {
                        CabeceraSeccion(Seccion.CITAS, stringResource(R.string.citas_titulo), stringResource(R.string.citas_texto, proximas))
                    }
                    items(uiState.citas, key = { it.cita.id }) { cita ->
                        TarjetaCita(cita, pasada = cita.cita.fechaHora.isBefore(ahora), ahora = ahora)
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onNuevaCita,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.accion_nueva_cita)) },
            containerColor = Seccion.CITAS.colores.suave,
            contentColor = Seccion.CITAS.colores.fuerte,
            modifier = Modifier.align(Alignment.BottomEnd).padding(Dimens.espacioL)
        )
    }
}

@Composable
private fun TarjetaCita(detallada: CitaDetallada, pasada: Boolean, ahora: LocalDateTime) {
    val cita = detallada.cita
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (pasada) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            Modifier.heightIn(min = Dimens.alturaFila).padding(Dimens.espacioL),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.espacioL)
        ) {
            // Decorativo: el tipo de cita ya aparece escrito en el título.
            Icon(iconoTipoCita(cita.tipoCita), contentDescription = null, tint = Seccion.CITAS.colorPrincipal())
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.item_tipo_animal, stringResource(etiquetaTipoCita(cita.tipoCita)), detallada.nombreAnimal),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(R.string.cita_subtitulo, detallada.nombreVeterinario, cita.duracionMin),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(cita.fechaHora.toLocalDate().relativo(ahora.toLocalDate()), style = MaterialTheme.typography.labelLarge)
                Text(
                    cita.fechaHora.toLocalTime().formato(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@PreviewTamanos
@Composable
private fun CitasPreview() {
    val ahora = LocalDateTime.of(2026, 12, 14, 9, 0)
    SosAnimalesTheme(darkTheme = false) {
        CitasContenido(
            uiState = CitasUiState(
                cargando = false,
                citas = listOf(
                    CitaDetallada(Cita(1, ahora.plusDays(2), 30, 1, 1, "paseo", 1001), "Toby", "Dra. Marta Soler"),
                    CitaDetallada(Cita(2, ahora.plusDays(5), 45, 1, 2, "consulta", 1002), "Luna", "Dr. Pablo Ferrer")
                )
            ),
            onNuevaCita = {},
            onReintentar = {},
            ahora = ahora
        )
    }
}
