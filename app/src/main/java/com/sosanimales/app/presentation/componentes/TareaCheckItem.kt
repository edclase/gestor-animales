package com.sosanimales.app.presentation.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme
import com.sosanimales.app.presentation.theme.colorPrincipal

/**
 * Fila de checklist (paseos, comidas, cuidados).
 * - Toda la fila es clicable con Modifier.toggleable(role = Checkbox): TalkBack la anuncia como
 *   casilla con su estado y el área táctil es la fila entera (mínimo [Dimens.alturaFila]).
 * - La Checkbox no tiene onClick propio (null) para que no haya dos objetivos táctiles.
 * - Comunica el cambio hacia fuera con [onCambio]; el estado lo guarda el ViewModel (state hoisting).
 */
@Composable
fun TareaCheckItem(
    marcada: Boolean,
    onCambio: (Boolean) -> Unit,
    titulo: String,
    subtitulo: String,
    seccion: Seccion,
    modifier: Modifier = Modifier,
    habilitada: Boolean = true,
    detalle: String? = null
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (marcada) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .toggleable(value = marcada, enabled = habilitada, role = Role.Checkbox, onValueChange = onCambio)
                .heightIn(min = Dimens.alturaFila)
                .padding(horizontal = Dimens.espacioM, vertical = Dimens.espacioS),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.espacioM)
        ) {
            IconoSeccion(seccion, tamano = Dimens.iconoL)
            Column(Modifier.weight(1f)) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (marcada) TextDecoration.LineThrough else null,
                    color = if (marcada) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (detalle != null) {
                Text(detalle, style = MaterialTheme.typography.labelLarge, color = seccion.colorPrincipal())
            }
            Checkbox(checked = marcada, onCheckedChange = null, enabled = habilitada)
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TareaCheckItemPreview() {
    SosAnimalesTheme(darkTheme = false) {
        Column(Modifier.padding(Dimens.espacioL), verticalArrangement = Arrangement.spacedBy(Dimens.espacioS)) {
            TareaCheckItem(false, {}, "Toby · 08:30", "30 min con Marta", Seccion.PASEOS)
            TareaCheckItem(true, {}, "Luna · 09:00", "20 min con Marta", Seccion.PASEOS)
        }
    }
}
