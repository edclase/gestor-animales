package com.sosanimales.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EsquemaClaro = lightColorScheme(
    primary = Verde40,
    onPrimary = Color.White,
    primaryContainer = Verde90,
    onPrimaryContainer = Verde10,
    secondary = Naranja40,
    onSecondary = Color.White,
    secondaryContainer = Naranja90,
    onSecondaryContainer = Naranja10,
    tertiary = Azul40,
    onTertiary = Color.White,
    tertiaryContainer = Azul90,
    onTertiaryContainer = Azul10,
    error = Rojo40,
    errorContainer = Rojo90,
    background = Neutro99,
    onBackground = Neutro10,
    surface = Neutro99,
    onSurface = Neutro10,
    surfaceVariant = NeutroVar90,
    onSurfaceVariant = NeutroVar30,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F5F2),
    surfaceContainer = Neutro95,
    surfaceContainerHigh = Color(0xFFE5ECE8),
    surfaceContainerHighest = Neutro90,
    outline = NeutroVar50,
    outlineVariant = NeutroVar80
)

private val EsquemaOscuro = darkColorScheme(
    primary = Verde80,
    onPrimary = Color(0xFF00382C),
    primaryContainer = Verde30,
    onPrimaryContainer = Verde90,
    secondary = Naranja80,
    onSecondary = Color(0xFF552100),
    secondaryContainer = Naranja30,
    onSecondaryContainer = Naranja90,
    tertiary = Azul80,
    tertiaryContainer = Color(0xFF26477A),
    onTertiaryContainer = Azul90,
    error = Rojo80,
    background = Neutro6,
    onBackground = Neutro90,
    surface = Neutro6,
    onSurface = Neutro90,
    surfaceVariant = NeutroVar30,
    onSurfaceVariant = NeutroVar80,
    outline = Color(0xFF89938E),
    outlineVariant = NeutroVar30
)

val FormasApp = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/** Tema único de la app: paleta, tipografía y formas propias. Sin color dinámico, para verse igual en todos los móviles. */
@Composable
fun SosAnimalesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = TipografiaApp,
        shapes = FormasApp,
        content = content
    )
}
