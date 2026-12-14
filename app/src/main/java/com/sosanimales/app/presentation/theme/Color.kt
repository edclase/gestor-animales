package com.sosanimales.app.presentation.theme

import androidx.compose.ui.graphics.Color

// Paleta propia de la app. Todos los colores se definen aquí y se usan a través de
// MaterialTheme.colorScheme o de ColoresSeccion; ninguna pantalla escribe un Color(0x...).

// Verde azulado (primario: protectora, cuidado)
val Verde10 = Color(0xFF002019)
val Verde30 = Color(0xFF005140)
val Verde40 = Color(0xFF006B55)
val Verde80 = Color(0xFF6CDBBA)
val Verde90 = Color(0xFF89F8D5)

// Naranja cálido (secundario: acento)
val Naranja10 = Color(0xFF331200)
val Naranja30 = Color(0xFF773200)
val Naranja40 = Color(0xFF9C4300)
val Naranja80 = Color(0xFFFFB68D)
val Naranja90 = Color(0xFFFFDBC9)

// Azul (terciario)
val Azul10 = Color(0xFF001B3D)
val Azul40 = Color(0xFF3F5F90)
val Azul80 = Color(0xFFA9C7FF)
val Azul90 = Color(0xFFD6E3FF)

// Error
val Rojo40 = Color(0xFFBA1A1A)
val Rojo80 = Color(0xFFFFB4AB)
val Rojo90 = Color(0xFFFFDAD6)

// Neutros
val Neutro99 = Color(0xFFF7FBF8)
val Neutro95 = Color(0xFFEBF2EE)
val Neutro90 = Color(0xFFDDE5E0)
val Neutro10 = Color(0xFF171D1B)
val Neutro6 = Color(0xFF0F1513)
val NeutroVar30 = Color(0xFF3F4945)
val NeutroVar50 = Color(0xFF6F7975)
val NeutroVar80 = Color(0xFFBFC9C4)
val NeutroVar90 = Color(0xFFDBE5E0)

/**
 * Color fijo de cada sección: [fuerte] para iconos y texto destacado, [suave] para fondos.
 * Todos los "fuerte" tienen contraste de al menos 4.5:1 sobre su "suave" (WCAG AA).
 */
data class ColorSeccion(val fuerte: Color, val suave: Color)

object ColoresSeccion {
    val inicio = ColorSeccion(Color(0xFF006B55), Color(0xFFCFF5E8))
    val animales = ColorSeccion(Color(0xFF7A4F2A), Color(0xFFF6E2CF))
    val paseos = ColorSeccion(Color(0xFF2E6B30), Color(0xFFD7F0D5))
    val alimentacion = ColorSeccion(Color(0xFF8F4700), Color(0xFFFFE3C7))
    val cuidados = ColorSeccion(Color(0xFF00627A), Color(0xFFCDEEF6))
    val salud = ColorSeccion(Color(0xFFA4231C), Color(0xFFFADCD9))
    val citas = ColorSeccion(Color(0xFF5B4DB2), Color(0xFFE5E0FF))
    val historial = ColorSeccion(Color(0xFF46525A), Color(0xFFE0E6EA))
}
