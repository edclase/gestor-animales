package com.sosanimales.app.presentation.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.colorFondo

/** Cabecera de cada sección con su icono y color. [progreso] (0..1) añade una barra de avance. */
@Composable
fun CabeceraSeccion(
    seccion: Seccion,
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    progreso: Float? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = seccion.colorFondo())
    ) {
        Column(Modifier.padding(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioM)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.espacioL)) {
                IconoSeccion(seccion)
                Column(Modifier.weight(1f)) {
                    Text(
                        titulo,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(texto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (progreso != null) {
                LinearProgressIndicator(
                    progress = { progreso },
                    color = seccion.colores.fuerte,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
