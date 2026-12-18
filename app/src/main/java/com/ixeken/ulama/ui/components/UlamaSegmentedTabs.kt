package com.ixeken.ulama.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ixeken.ulama.ui.theme.UlamaTheme
import kotlinx.coroutines.launch

/**
 * Componente generico de pestanas segmentadas con estetica Material 3 Expressive.
 * Reutilizable tanto para filtros temporales principales como para selectores de modales
 * y rieles laterales verticales en tablet y escritorio.
 * Cada pestana aplica transicion de esquinas reactivas mediante rememberAnimatedShape,
 * respeta la regla Clip Before Click delimitando la ondulacion tactil y fondo al contorno,
 * y consume exclusivamente tokens semanticos de nivel 3 (primaryContainer / surfaceContainer).
 *
 * @param items Opciones ordenadas a mostrar.
 * @param selectedItem Opcion actualmente activa.
 * @param onItemSelected Callback invocado al pulsar una pestana.
 * @param label Proveedor de etiqueta localizada para cada opcion.
 * @param modifier Modificador base de Compose.
 * @param iconRes Proveedor opcional de recurso drawable Material Symbols para apilar sobre la etiqueta.
 * @param isVertical Cuando es verdadero apila las pestanas en columna para el riel lateral de tablet y computadora.
 * @param showLabels Cuando es falso oculta las etiquetas textuales mostrando solo el icono con descripcion accesible.
 */
@Composable
fun <T> UlamaSegmentedTabs(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    iconRes: ((T) -> Int?)? = null,
    isVertical: Boolean = false,
    showLabels: Boolean = true,
    wrapVerticalContent: Boolean = false
) {
    if (isVertical) {
        Column(
            verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.tabSpacing),
            modifier = if (wrapVerticalContent) modifier else modifier.fillMaxHeight()
        ) {
            items.forEach { item ->
                SegmentedTabItem(
                    item = item,
                    isSelected = item == selectedItem,
                    onItemSelected = onItemSelected,
                    label = label,
                    iconRes = iconRes,
                    isVertical = true,
                    showLabels = showLabels,
                    modifier = if (wrapVerticalContent) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    }
                )
            }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.tabSpacing),
            modifier = modifier.fillMaxWidth()
        ) {
            items.forEach { item ->
                SegmentedTabItem(
                    item = item,
                    isSelected = item == selectedItem,
                    onItemSelected = onItemSelected,
                    label = label,
                    iconRes = iconRes,
                    isVertical = false,
                    showLabels = showLabels,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun <T> SegmentedTabItem(
    item: T,
    isSelected: Boolean,
    onItemSelected: (T) -> Unit,
    label: @Composable (T) -> String,
    iconRes: ((T) -> Int?)?,
    isVertical: Boolean,
    showLabels: Boolean,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedShape = rememberAnimatedShape(
        isPressed = isPressed,
        isSelected = isSelected,
        restRadius = UlamaTheme.shapes.tabRestRadius,
        morphedRadius = UlamaTheme.shapes.tabMorphedRadius
    )

    val motion = UlamaTheme.motion
    val spatialSpec = motion.spatialSpec<Float>()
    val isExpressive = motion.isExpressive
    val squashX = remember { Animatable(1f) }
    val squashY = remember { Animatable(1f) }

    LaunchedEffect(isSelected, isVertical) {
        if (isExpressive && isSelected) {
            // Alineamos la deformacion elastica al eje principal de la barra (horizontal o riel vertical)
            val targetX = if (isVertical) 0.94f else 1.08f
            val targetY = if (isVertical) 1.06f else 0.92f
            squashX.snapTo(targetX)
            squashY.snapTo(targetY)
            launch { squashX.animateTo(1f, spatialSpec) }
            launch { squashY.animateTo(1f, spatialSpec) }
        }
    }

    val containerColorState = animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "SegmentedTabContainerColor"
    )

    val contentColorState = animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "SegmentedTabContentColor"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minHeight = UlamaTheme.dimensions.minTouchTarget)
            .bounceClick(
                enabled = true,
                interactionSource = interactionSource,
                motion = motion
            )
            .graphicsLayer {
                if (isExpressive) {
                    scaleX = squashX.value
                    scaleY = squashY.value
                }
            }
            .clip(animatedShape)
            // Lectura diferida a fase de dibujado para evitar recomposiciones durante la transicion de color
            .drawBehind { drawRect(containerColorState.value) }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = { onItemSelected(item) }
            )
            .padding(vertical = UlamaTheme.spacing.tabPaddingVertical)
    ) {
        val itemIconRes = iconRes?.invoke(item)
        if (itemIconRes != null && !showLabels) {
            Icon(
                painter = painterResource(itemIconRes),
                contentDescription = label(item),
                tint = { contentColorState.value },
                modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
            )
        } else if (itemIconRes != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.matrixGap),
                modifier = Modifier.padding(horizontal = UlamaTheme.spacing.extraSmall)
            ) {
                Icon(
                    painter = painterResource(itemIconRes),
                    contentDescription = null,
                    tint = { contentColorState.value },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label(item),
                    color = { contentColorState.value },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Text(
                text = label(item),
                color = { contentColorState.value },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = UlamaTheme.spacing.small)
            )
        }
    }
}
