package com.ixeken.ulama.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.ControlCenterBuiltinTile
import com.ixeken.ulama.core.model.ControlCenterCategory
import com.ixeken.ulama.core.model.ControlCenterTileSize
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.leagueTileId
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Vista de lista segmentada Material 3 Expressive para agregar ligas favoritas, accesos directos
 * e interruptores reales de AppSettings con animaciones en cascada y lectura completa sin recortes.
 */
@Composable
internal fun ControlCenterCatalogView(
    activeTileIds: Set<String>,
    runtimeState: ControlCenterRuntimeState,
    onAddTile: (tileId: String, defaultSize: ControlCenterTileSize) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteLeagues = remember(runtimeState.myLeagueCodes) {
        League.entries.filter { !it.isVirtual && it.code in runtimeState.myLeagueCodes }
    }
    val shortcutItems = remember {
        ControlCenterBuiltinTile.entries.filter { it.category == ControlCenterCategory.SHORTCUTS }
    }
    val toggleItems = remember {
        ControlCenterBuiltinTile.entries.filter { it.category == ControlCenterCategory.TOGGLES }
    }

    val leagueTileIds = remember(favoriteLeagues) { favoriteLeagues.map { leagueTileId(it.code) } }
    val shortcutTileIds = remember(shortcutItems) { shortcutItems.map { it.id } }
    val toggleTileIds = remember(toggleItems) { toggleItems.map { it.id } }

    Column(
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.medium),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.medium),
            modifier = Modifier
                .fillMaxWidth()
                .animateListEntry(index = 0, key = "catalog_header")
        ) {
            val backSource = remember { MutableInteractionSource() }
            val backDesc = stringResource(R.string.cd_control_center_back_to_edit)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(UlamaTheme.dimensions.minTouchTarget)
                    .bounceClick(interactionSource = backSource, motion = UlamaTheme.motion)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = backSource,
                        indication = ripple(),
                        onClick = onBackClick
                    )
                    .semantics {
                        role = Role.Button
                        contentDescription = backDesc
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = null,
                        modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
                    )
                }
            }

            Text(
                text = stringResource(R.string.control_center_add_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        CatalogSegmentedSection(
            titleRes = R.string.control_center_category_leagues,
            iconRes = R.drawable.ic_trophy,
            tileIds = leagueTileIds,
            activeTileIds = activeTileIds,
            runtimeState = runtimeState,
            baseEntryIndex = 1,
            emptyMessageRes = R.string.control_center_no_favorite_leagues,
            defaultSizeFor = { ControlCenterTileSize.ONE_BY_TWO },
            onAddTile = onAddTile
        )

        CatalogSegmentedSection(
            titleRes = R.string.control_center_category_shortcuts,
            iconRes = R.drawable.ic_public,
            tileIds = shortcutTileIds,
            activeTileIds = activeTileIds,
            runtimeState = runtimeState,
            baseEntryIndex = 2 + leagueTileIds.size.coerceAtLeast(1),
            emptyMessageRes = null,
            defaultSizeFor = { id ->
                ControlCenterBuiltinTile.fromId(id)?.defaultSize ?: ControlCenterTileSize.ONE_BY_TWO
            },
            onAddTile = onAddTile
        )

        CatalogSegmentedSection(
            titleRes = R.string.control_center_category_toggles,
            iconRes = R.drawable.ic_dark_mode,
            tileIds = toggleTileIds,
            activeTileIds = activeTileIds,
            runtimeState = runtimeState,
            baseEntryIndex = 3 + leagueTileIds.size.coerceAtLeast(1) + shortcutTileIds.size,
            emptyMessageRes = null,
            defaultSizeFor = { id ->
                ControlCenterBuiltinTile.fromId(id)?.defaultSize ?: ControlCenterTileSize.ONE_BY_ONE
            },
            onAddTile = onAddTile
        )
    }
}

/**
 * Seccion conectada con esquinas exteriores pronunciadas y separacion minima de lista segmentada.
 * Cada fila entra en cascada mediante [animateListEntry].
 */
@Composable
private fun CatalogSegmentedSection(
    @StringRes titleRes: Int,
    @DrawableRes iconRes: Int,
    tileIds: List<String>,
    activeTileIds: Set<String>,
    runtimeState: ControlCenterRuntimeState,
    baseEntryIndex: Int,
    @StringRes emptyMessageRes: Int?,
    defaultSizeFor: (String) -> ControlCenterTileSize,
    onAddTile: (tileId: String, defaultSize: ControlCenterTileSize) -> Unit
) {
    val outerRadius = UlamaTheme.shapes.cardRestRadius
    val innerRadius = UlamaTheme.shapes.cardConnectedInnerRadius

    val singleShape = remember(outerRadius) { RoundedCornerShape(outerRadius) }
    val topShape = remember(outerRadius, innerRadius) {
        RoundedCornerShape(
            topStart = outerRadius,
            topEnd = outerRadius,
            bottomStart = innerRadius,
            bottomEnd = innerRadius
        )
    }
    val middleShape = remember(innerRadius) { RoundedCornerShape(innerRadius) }
    val bottomShape = remember(outerRadius, innerRadius) {
        RoundedCornerShape(
            topStart = innerRadius,
            topEnd = innerRadius,
            bottomStart = outerRadius,
            bottomEnd = outerRadius
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
            modifier = Modifier
                .padding(horizontal = UlamaTheme.spacing.extraSmall)
                .animateListEntry(index = baseEntryIndex, key = "catalog_cat_$titleRes")
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
            )
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (tileIds.isEmpty() && emptyMessageRes != null) {
            Surface(
                shape = singleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateListEntry(index = baseEntryIndex + 1, key = "catalog_empty_$titleRes")
            ) {
                Text(
                    text = stringResource(emptyMessageRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(UlamaTheme.spacing.cardPadding)
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.connectedCardSpacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                tileIds.forEachIndexed { index, id ->
                    val spec = resolveControlCenterTileSpec(tileId = id, state = runtimeState)
                    if (spec != null) {
                        val rowShape = when {
                            tileIds.size == 1 -> singleShape
                            index == 0 -> topShape
                            index == tileIds.lastIndex -> bottomShape
                            else -> middleShape
                        }
                        CatalogSegmentedRow(
                            spec = spec,
                            shape = rowShape,
                            isAdded = id in activeTileIds,
                            onClick = { onAddTile(id, defaultSizeFor(id)) },
                            modifier = Modifier.animateListEntry(
                                index = baseEntryIndex + 1 + index,
                                key = "catalog_row_$id"
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Fila segmentada individual con glifo limpio sin contenedor extra, nombre completo legible
 * y accion '+' a la derecha cuando el control esta disponible.
 */
@Composable
private fun CatalogSegmentedRow(
    spec: ControlCenterTileSpec,
    shape: RoundedCornerShape,
    isAdded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val addDescription = stringResource(R.string.cd_control_center_add_tile, spec.title)

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = UlamaTheme.dimensions.minTouchTarget + 8.dp)
            .alpha(if (isAdded) 0.52f else 1f)
            .then(
                if (!isAdded) {
                    Modifier
                        .bounceClick(interactionSource = interactionSource, motion = UlamaTheme.motion)
                        .clip(shape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                                onClick()
                            }
                        )
                } else {
                    Modifier.clip(shape)
                }
            )
            .semantics {
                role = Role.Button
                contentDescription = if (isAdded) spec.title else addDescription
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.medium),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = UlamaTheme.spacing.normal, vertical = UlamaTheme.spacing.medium)
        ) {
            ControlCenterTileGlyph(
                spec = spec,
                tint = MaterialTheme.colorScheme.onSurface,
                useDarkCrest = UlamaTheme.isDark,
                glyphSize = UlamaTheme.dimensions.iconNormal
            )

            Text(
                text = spec.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (isAdded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(UlamaTheme.dimensions.iconSmall)
                    )
                    Text(
                        text = stringResource(R.string.control_center_added),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(UlamaTheme.dimensions.iconSmall + 4.dp)
                    )
                }
            }
        }
    }
}
