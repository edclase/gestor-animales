package com.sosanimales.app.presentation.navegacion

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.ResumenDia
import com.sosanimales.app.presentation.comun.LocalSnackbar
import com.sosanimales.app.presentation.comun.PreviewTamanos
import com.sosanimales.app.presentation.comun.SnackbarApp
import com.sosanimales.app.presentation.comun.TamanoVentana
import com.sosanimales.app.presentation.comun.tamanoParaAncho
import com.sosanimales.app.presentation.dashboard.DashboardContenido
import com.sosanimales.app.presentation.dashboard.DashboardUiState
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import java.time.LocalDate

/** Tipo de navegación según el ancho: barra inferior, NavigationRail o drawer permanente. */
fun tipoNavegacion(tamano: TamanoVentana): NavigationSuiteType = when (tamano) {
    TamanoVentana.COMPACTO -> NavigationSuiteType.NavigationBar
    TamanoVentana.MEDIANO, TamanoVentana.EXPANDIDO -> NavigationSuiteType.NavigationRail
    TamanoVentana.GRANDE -> NavigationSuiteType.NavigationDrawer
}

/**
 * Marco de la app: navegación adaptable + barra superior + Snackbar.
 * Es "stateless": recibe la sección actual y avisa con callbacks, así se puede previsualizar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarcoNavegacion(
    tamano: TamanoVentana,
    seccionActual: Seccion?,
    @StringRes titulo: Int,
    puedeVolver: Boolean,
    onSeccion: (Seccion) -> Unit,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit,
    contenido: @Composable (PaddingValues) -> Unit
) {
    val tipo = tipoNavegacion(tamano)
    // En móvil la barra inferior solo admite unos pocos destinos; el resto se abre desde el dashboard.
    val destinos = if (tipo == NavigationSuiteType.NavigationBar) Seccion.entries.filter { it.enBarraMovil } else Seccion.entries

    NavigationSuiteScaffold(
        layoutType = tipo,
        navigationSuiteItems = {
            destinos.forEach { seccion ->
                item(
                    selected = seccion == seccionActual,
                    onClick = { onSeccion(seccion) },
                    // El texto de la etiqueta ya nombra el destino: el icono es decorativo.
                    icon = { Icon(seccion.icono, contentDescription = null) },
                    label = { Text(stringResource(seccion.titulo), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(titulo), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        if (puedeVolver) {
                            IconButton(onClick = onVolver) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.accion_volver))
                            }
                        }
                    },
                    actions = {
                        if (tamano == TamanoVentana.COMPACTO) {
                            IconButton(onClick = onCerrarSesion) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.accion_cerrar_sesion))
                            }
                        } else {
                            // Con más espacio, botón con texto: más claro que un icono solo.
                            TextButton(onClick = onCerrarSesion) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                Text(stringResource(R.string.accion_cerrar_sesion), modifier = Modifier.padding(start = Dimens.espacioS))
                            }
                        }
                    }
                )
            },
            snackbarHost = { SnackbarApp(LocalSnackbar.current) },
            // Con barra inferior, ella ya deja hueco a la barra de gestos; con rail o drawer lo hace el contenido.
            contentWindowInsets = if (tipo == NavigationSuiteType.NavigationBar) WindowInsets(0)
            else WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)
        ) { padding ->
            contenido(padding)
        }
    }
}

/** Preview del marco completo con el dashboard dentro, en móvil, tablet y escritorio. */
@PreviewTamanos
@Composable
private fun MarcoNavegacionPreview() {
    SosAnimalesTheme(darkTheme = false) {
        BoxWithConstraints {
            MarcoNavegacion(
                tamano = tamanoParaAncho(maxWidth),
                seccionActual = Seccion.INICIO,
                titulo = Seccion.INICIO.titulo,
                puedeVolver = false,
                onSeccion = {},
                onVolver = {},
                onCerrarSesion = {}
            ) { padding ->
                androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
                    DashboardContenido(
                        uiState = DashboardUiState(nombre = "Marta", cargando = false, resumen = ResumenDia(4, 6, 2, 4, 2)),
                        onAbrirSeccion = {},
                        onReintentar = {},
                        hoy = LocalDate.of(2026, 12, 14)
                    )
                }
            }
        }
    }
}
