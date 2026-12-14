package com.sosanimales.app.presentation.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.sosanimales.app.R
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import com.sosanimales.app.presentation.theme.colorFondo

/**
 * Tarjeta de una sección en el dashboard: icono, título, descripción y un contador opcional.
 * Avisa del toque con [onClick]; no sabe nada de navegación.
 */
@Composable
fun SeccionCard(
    seccion: Seccion,
    pendientes: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titulo = stringResource(seccion.titulo)
    val descripcion = stringResource(seccion.descripcion)
    val textoPendientes = pendientes?.takeIf { it > 0 }?.let {
        pluralStringResource(R.plurals.pendientes, it, it)
    }
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = seccion.colorFondo()),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.alturaTarjetaSeccion)
            // Una sola frase para TalkBack: "Paseos. Checklist del día. 4 pendientes".
            .semantics(mergeDescendants = true) {
                contentDescription = listOfNotNull(titulo, descripcion, textoPendientes).joinToString(". ")
            }
    ) {
        Column(Modifier.padding(Dimens.espacioL)) {
            Row(verticalAlignment = Alignment.Top) {
                IconoSeccion(seccion)
                Spacer(Modifier.weight(1f))
                if (pendientes != null && pendientes > 0) {
                    Badge(containerColor = seccion.colores.fuerte, contentColor = MaterialTheme.colorScheme.surface) {
                        Text("$pendientes", modifier = Modifier.widthIn(min = Dimens.espacioL))
                    }
                }
            }
            Spacer(Modifier.height(Dimens.espacioM))
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun SeccionCardPreview() {
    SosAnimalesTheme(darkTheme = false) {
        SeccionCard(Seccion.PASEOS, pendientes = 4, onClick = {})
    }
}
