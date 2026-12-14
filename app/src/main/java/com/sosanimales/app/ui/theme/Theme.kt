package com.sosanimales.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta propia: verde azulado (protectora, cuidado) + naranja cálido como acento.
// Sin color dinámico, para que la app se vea igual en todos los dispositivos.

private val Verde10 = Color(0xFF002019)
private val Verde30 = Color(0xFF005140)
private val Verde40 = Color(0xFF006B55)
private val Verde80 = Color(0xFF6CDBBA)
private val Verde90 = Color(0xFF89F8D5)
private val Naranja10 = Color(0xFF331200)
private val Naranja30 = Color(0xFF773200)
private val Naranja40 = Color(0xFF9C4300)
private val Naranja80 = Color(0xFFFFB68D)
private val Naranja90 = Color(0xFFFFDBC9)
private val Azul40 = Color(0xFF3F5F90)
private val Azul90 = Color(0xFFD6E3FF)
private val Azul80 = Color(0xFFA9C7FF)
private val Azul10 = Color(0xFF001B3D)
private val Rojo40 = Color(0xFFBA1A1A)
private val Rojo90 = Color(0xFFFFDAD6)
private val Rojo80 = Color(0xFFFFB4AB)
private val Neutro99 = Color(0xFFF7FBF8)
private val Neutro95 = Color(0xFFEBF2EE)
private val Neutro90 = Color(0xFFDDE5E0)
private val Neutro10 = Color(0xFF171D1B)
private val Neutro6 = Color(0xFF0F1513)
private val NeutroVar30 = Color(0xFF3F4945)
private val NeutroVar50 = Color(0xFF6F7975)
private val NeutroVar80 = Color(0xFFBFC9C4)
private val NeutroVar90 = Color(0xFFDBE5E0)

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

private val base = Typography()

/** Títulos algo más gruesos que los de serie; el resto, la tipografía Material por defecto. */
val TipografiaApp = Typography(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall,
    bodyLarge = base.bodyLarge,
    bodyMedium = base.bodyMedium,
    bodySmall = base.bodySmall,
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = base.labelMedium,
    labelSmall = base.labelSmall
)

/** Estilo de las cifras grandes del resumen del dashboard. */
val EstiloCifra = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Bold,
    fontSize = 32.sp,
    lineHeight = 36.sp
)

val FormasApp = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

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
