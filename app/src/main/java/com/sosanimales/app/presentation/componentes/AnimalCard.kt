package com.sosanimales.app.presentation.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sosanimales.app.R
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.presentation.theme.Dimens
import com.sosanimales.app.presentation.theme.Seccion
import com.sosanimales.app.presentation.theme.SosAnimalesTheme

/** Tarjeta de un animal en la lista. Avisa del toque con [onClick]. */
@Composable
fun AnimalCard(animal: Animal, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val resumenSalud = listOfNotNull(
        animal.alergias?.let { stringResource(R.string.animal_alergias_corto, it) },
        animal.medicamentos?.let { stringResource(R.string.animal_con_medicacion) }
    ).joinToString(" · ").ifEmpty { stringResource(R.string.animal_sin_alergias) }

    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            Modifier.heightIn(min = Dimens.alturaFila).padding(Dimens.espacioM),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.espacioL)
        ) {
            IconoSeccion(Seccion.ANIMALES)
            Column(Modifier.weight(1f)) {
                Text(animal.nombre, style = MaterialTheme.typography.titleMedium)
                Text(resumenSalud, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (animal.tieneChip) {
                // Icono informativo (no decorativo): lleva descripción para TalkBack.
                Icon(Icons.Filled.Memory, contentDescription = stringResource(R.string.animal_tiene_chip), tint = MaterialTheme.colorScheme.tertiary)
            }
            if (animal.adoptado) {
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(
                        Modifier.padding(horizontal = Dimens.espacioS, vertical = Dimens.espacioXs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.espacioXs)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, Modifier.size(Dimens.iconoS), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(
                            stringResource(R.string.animal_adoptado),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun AnimalCardPreview() {
    SosAnimalesTheme(darkTheme = false) {
        AnimalCard(Animal(4, "Nala", true, "Polen", null, 1, true), onClick = {})
    }
}
