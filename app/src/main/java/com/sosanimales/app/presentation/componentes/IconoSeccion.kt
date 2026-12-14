package com.sosanimales.app.presentation.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.colorFondo
import com.sosanimales.app.presentation.theme.colorPrincipal

/**
 * Icono redondo con el color de su sección. Es decorativo (contentDescription = null):
 * siempre va junto a un texto que ya dice lo mismo, y así TalkBack no lo lee dos veces.
 */
@Composable
fun IconoSeccion(seccion: Seccion, modifier: Modifier = Modifier, tamano: Dp = Dimens.iconoXl) {
    Box(
        modifier = modifier.size(tamano).clip(CircleShape).background(seccion.colorFondo()),
        contentAlignment = Alignment.Center
    ) {
        Icon(seccion.icono, contentDescription = null, tint = seccion.colorPrincipal(), modifier = Modifier.size(tamano * 0.5f))
    }
}
