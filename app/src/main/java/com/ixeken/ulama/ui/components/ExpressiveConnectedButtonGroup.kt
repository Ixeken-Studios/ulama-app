package com.ixeken.ulama.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Grupo de botones conectados oficial de Material 3 Expressive para seleccion unica.
 * Reemplaza selectores ad-hoc con ToggleButtons conectados empleando formas asimetricas
 * adaptativas (connectedLeadingButtonShapes, connectedMiddleButtonShapes y connectedTrailingButtonShapes)
 * y separacion estandarizada ConnectedSpaceBetween.
 *
 * @param options Coleccion inmutable de opciones disponibles.
 * @param selectedOption Opcion actualmente seleccionada.
 * @param onOptionSelected Callback invocado al conmutar una opcion.
 * @param labelProvider Funcion que resuelve la cadena de texto de la opcion.
 * @param modifier Modificador base para la fila contenedora.
 */
@Composable
fun <T> ExpressiveConnectedButtonGroup(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    labelProvider: @Composable (T) -> String,
    modifier: Modifier = Modifier
) {
    val isCompact = options.size >= 4
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, option ->
            ConnectedOptionButton(
                label = labelProvider(option),
                isSelected = option == selectedOption,
                index = index,
                lastIndex = options.lastIndex,
                isCompact = isCompact,
                onClick = { onOptionSelected(option) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Boton individual reutilizable para grupos conectados de una o varias filas (ej. cuadricula 4x2).
 * Reduce padding horizontal y escala tipografica en filas densas de 4+ elementos para evitar truncamientos en 360dp.
 */
@Composable
internal fun ConnectedOptionButton(
    label: String,
    isSelected: Boolean,
    index: Int,
    lastIndex: Int,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shapes = when (index) {
        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
        lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
    }
    val contentPadding = PaddingValues(
        horizontal = if (isCompact) UlamaTheme.spacing.small else UlamaTheme.spacing.medium,
        vertical = UlamaTheme.spacing.small
    )

    ToggleButton(
        checked = isSelected,
        onCheckedChange = { onClick() },
        enabled = enabled,
        shapes = shapes,
        interactionSource = interactionSource,
        contentPadding = contentPadding,
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = modifier
            .semantics { role = Role.RadioButton }
            .bounceClick(enabled = enabled, interactionSource = interactionSource)
    ) {
        Text(
            text = label,
            style = if (isCompact) {
                MaterialTheme.typography.labelMedium
            } else {
                MaterialTheme.typography.labelLarge
            },
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
