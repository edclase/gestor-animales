package com.sosanimales.app.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.ResumenDia
import com.sosanimales.app.presentation.AppViewModelFactory
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.columnasPara
import com.sosanimales.app.presentation.comun.formatoLargo
import com.sosanimales.app.presentation.comun.resolver
import com.sosanimales.app.presentation.componentes.IconoSeccion
import com.sosanimales.app.presentation.componentes.SeccionCard
import com.sosanimales.app.presentation.componentes.TextoError
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.EstiloCifra
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import com.sosanimales.app.presentation.theme.colorPrincipal
import java.time.LocalDate

@Composable
fun DashboardScreen(
    onAbrirSeccion: (Seccion) -> Unit,
    viewModel: DashboardViewModel = viewModel(factory = AppViewModelFactory.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardContenido(uiState = uiState, onAbrirSeccion = onAbrirSeccion, onReintentar = viewModel::cargar)
}

@Composable
fun DashboardContenido(
    uiState: DashboardUiState,
    onAbrirSeccion: (Seccion) -> Unit,
    onReintentar: () -> Unit,
    hoy: LocalDate = LocalDate.now()
) {
    // BoxWithConstraints da el ancho REAL del contenido (sin la barra lateral o el drawer).
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val margen = if (maxWidth < Dimens.corteMediano) Dimens.espacioL else Dimens.espacioXl
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnasPara(maxWidth)),
            contentPadding = PaddingValues(margen),
            horizontalArrangement = Arrangement.spacedBy(Dimens.espacioM),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioM)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(bottom = Dimens.espacioXs)) {
                    Text(
                        if (uiState.nombre.isBlank()) stringResource(R.string.dashboard_saludo_anonimo)
                        else stringResource(R.string.dashboard_saludo, uiState.nombre),
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(hoy.formatoLargo(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                ResumenDelDia(uiState, onAbrirSeccion, onReintentar)
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.dashboard_secciones),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = Dimens.espacioM).semantics { heading() }
                )
            }
            items(Seccion.tarjetas, key = { it.ruta }) { seccion ->
                val r = uiState.resumen
                SeccionCard(
                    seccion = seccion,
                    pendientes = when (seccion) {
                        Seccion.PASEOS -> r?.paseosPendientes
                        Seccion.ALIMENTACION -> r?.comidasPendientes
                        Seccion.CUIDADOS -> r?.cuidadosPendientes
                        Seccion.SALUD -> r?.vacunasEstaSemana
                        else -> null
                    },
                    onClick = { onAbrirSeccion(seccion) }
                )
            }
        }
    }
}

@Composable
private fun ResumenDelDia(
    uiState: DashboardUiState,
    onAbrirSeccion: (Seccion) -> Unit,
    onReintentar: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large
    ) {
        Column(Modifier.padding(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioM)) {
            Text(stringResource(R.string.dashboard_resumen), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            val resumen = uiState.resumen
            when {
                uiState.error != null -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.espacioM)) {
                    TextoError(uiState.error.resolver(), Modifier.weight(1f))
                    OutlinedButton(onClick = onReintentar, modifier = Modifier.heightIn(min = Dimens.areaTactilMin)) {
                        Text(stringResource(R.string.accion_reintentar))
                    }
                }
                uiState.cargando || resumen == null -> Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
                    repeat(3) { CifraResumen(Seccion.INICIO, "…", stringResource(R.string.estado_cargando), Modifier.weight(1f), onClick = null) }
                }
                else -> Row(horizontalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
                    CifraResumen(Seccion.PASEOS, "${resumen.paseosPendientes}", stringResource(R.string.resumen_paseos), Modifier.weight(1f)) {
                        onAbrirSeccion(Seccion.PASEOS)
                    }
                    CifraResumen(Seccion.SALUD, "${resumen.vacunasEstaSemana}", stringResource(R.string.resumen_vacunas), Modifier.weight(1f)) {
                        onAbrirSeccion(Seccion.SALUD)
                    }
                    CifraResumen(Seccion.ALIMENTACION, "${resumen.comidasPendientes}", stringResource(R.string.resumen_comidas), Modifier.weight(1f)) {
                        onAbrirSeccion(Seccion.ALIMENTACION)
                    }
                }
            }
        }
    }
}

/** Cifra del resumen. Si [onClick] no es null, la tarjeta entera lleva a su sección. */
@Composable
private fun CifraResumen(
    seccion: Seccion,
    cifra: String,
    etiqueta: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?
) {
    val descripcion = stringResource(R.string.resumen_cifra_desc, etiqueta, cifra)
    val contenido: @Composable () -> Unit = {
        Column(
            Modifier
                .heightIn(min = Dimens.alturaCifra)
                .padding(Dimens.espacioM)
                .semantics(mergeDescendants = true) { contentDescription = descripcion },
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioXs)
        ) {
            IconoSeccion(seccion, tamano = Dimens.espacioXxl)
            Text(cifra, style = EstiloCifra, color = seccion.colorPrincipal())
            Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        }
    }
    val colores = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    if (onClick != null) Card(onClick = onClick, modifier = modifier, colors = colores) { contenido() }
    else Card(modifier = modifier, colors = colores) { contenido() }
}

@PreviewTamanos
@Composable
private fun DashboardPreview() {
    SosAnimalesTheme(darkTheme = false) {
        DashboardContenido(
            uiState = DashboardUiState(nombre = "Marta", cargando = false, resumen = ResumenDia(4, 6, 2, 4, 2)),
            onAbrirSeccion = {},
            onReintentar = {},
            hoy = LocalDate.of(2026, 12, 14)
        )
    }
}
