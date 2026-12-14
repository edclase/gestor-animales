package com.sosanimales.app.presentation.comun

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.window.core.layout.WindowWidthSizeClass
import com.sosanimales.app.presentation.theme.Dimens

/**
 * Ancho de la ventana (clases de tamaño de Material 3) y la navegación que le toca:
 * COMPACTO  < 600dp  móvil                 -> barra inferior
 * MEDIANO   600-839  tablet vertical       -> NavigationRail
 * EXPANDIDO 840-1199 tablet horizontal     -> NavigationRail
 * GRANDE    >= 1200  ordenador             -> drawer permanente
 */
enum class TamanoVentana { COMPACTO, MEDIANO, EXPANDIDO, GRANDE }

/** Tamaño real de la ventana, con WindowSizeClass de material3-adaptive. */
@Composable
fun calcularTamanoVentana(): TamanoVentana {
    // WindowSizeClass llega hasta EXPANDED; el escalón GRANDE se saca del ancho en dp.
    val anchoDp = LocalConfiguration.current.screenWidthDp
    return when (currentWindowAdaptiveInfo().windowSizeClass.windowWidthSizeClass) {
        WindowWidthSizeClass.EXPANDED ->
            if (anchoDp >= Dimens.corteGrande.value) TamanoVentana.GRANDE else TamanoVentana.EXPANDIDO
        WindowWidthSizeClass.MEDIUM -> TamanoVentana.MEDIANO
        else -> TamanoVentana.COMPACTO
    }
}

/** Para las previews, que dicen su ancho en vez de medir la ventana. */
fun tamanoParaAncho(ancho: Dp): TamanoVentana = when {
    ancho >= Dimens.corteGrande -> TamanoVentana.GRANDE
    ancho >= Dimens.corteExpandido -> TamanoVentana.EXPANDIDO
    ancho >= Dimens.corteMediano -> TamanoVentana.MEDIANO
    else -> TamanoVentana.COMPACTO
}

/**
 * Columnas del dashboard según el ancho que de verdad le queda al contenido
 * (ya descontados la barra lateral o el drawer): 1-2 en móvil, 3-4 en pantallas grandes.
 */
fun columnasPara(ancho: Dp): Int = when {
    ancho < Dimens.corteMediano / 2 + Dimens.espacioXxl -> 1
    ancho < Dimens.corteMediano -> 2
    ancho < Dimens.corteExpandido -> 3
    else -> 4
}

/** Centra el contenido y limita su ancho, para que en ordenador no se estire de lado a lado. */
@Composable
fun ContenedorAncho(
    modifier: Modifier = Modifier,
    anchoMax: Dp = Dimens.anchoLista,
    contenido: @Composable BoxScope.() -> Unit
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = anchoMax).fillMaxWidth(), content = contenido)
    }
}

/** Previews en los tres tamaños de la historia de usuario: móvil, tablet y escritorio. */
@Preview(name = "Móvil 360dp", widthDp = 360, heightDp = 780, showBackground = true)
@Preview(name = "Móvil 360dp, fuente 1.5x", widthDp = 360, heightDp = 780, showBackground = true, fontScale = 1.5f)
@Preview(name = "Tablet 840dp", widthDp = 840, heightDp = 1100, showBackground = true)
@Preview(name = "Escritorio 1280dp", widthDp = 1280, heightDp = 800, showBackground = true)
annotation class PreviewTamanos
