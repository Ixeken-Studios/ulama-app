package com.ixeken.ulama.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ixeken.ulama.ui.theme.DimExpandedRailWidth
import com.ixeken.ulama.ui.theme.DimExpandedThreePaneMinWidth
import com.ixeken.ulama.ui.theme.DimFoldMinHeight
import com.ixeken.ulama.ui.theme.DimFoldMinPaneWidth
import com.ixeken.ulama.ui.theme.DimMaxContentWidth
import com.ixeken.ulama.ui.theme.SpaceMedium
import com.ixeken.ulama.ui.theme.SpaceNormal
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Modalidades canonicas de composicion para Ulama segun factor de forma y presencia de bisagra.
 * Separa Fold desplegado del riel lateral de tablet y computadora para que ningun componente
 * cruce el pliegue fisico en plegables ni pierda ergonomia en pantallas grandes sin bisagra.
 */
enum class UlamaLayoutMode {
    COMPACT,
    FOLD_DUAL_PANE,
    EXPANDED_RAIL
}

/**
 * Estado inmutable de disposicion de ventana listo para consumo en Jetpack Compose.
 * Centraliza la modalidad activa, la postura fisica de Fold y el numero maximo de columnas
 * legibles que caben junto al riel lateral sin aplastar tablas ni tarjetas.
 *
 * @property mode Modalidad estructural activa para la pantalla principal.
 * @property foldPosture Geometria del pliegue cuando [mode] es [UlamaLayoutMode.FOLD_DUAL_PANE].
 * @property paneCount Cantidad maxima de columnas simultaneas admitidas por el ancho disponible.
 * @property paneGap Separacion horizontal aplicada entre columnas contiguas.
 */
@Immutable
data class UlamaWindowLayout(
    val mode: UlamaLayoutMode = UlamaLayoutMode.COMPACT,
    val foldPosture: FoldPosture = FoldPosture.Compact,
    val paneCount: Int = 1,
    val paneGap: Dp = 0.dp
) {
    companion object {
        val Compact = UlamaWindowLayout()
    }
}

/**
 * Resuelve de forma pura y determinista la modalidad adaptativa y el numero de columnas
 * para cualquier combinacion de ancho, alto y bisagra fisica.
 *
 * Prioriza [FoldPosture.isFoldDualPane] sobre el riel de tablet para respetar siempre el canal
 * central de la bisagra, y exige ancho minimo por columna para impedir que los nombres de clubes
 * en StandingsTable colapsen en tablets verticales o ventanas divididas estrechas.
 */
internal fun resolveWindowLayout(
    windowWidthDp: Dp,
    windowHeightDp: Dp,
    foldPosture: FoldPosture,
    minRailWindowWidthDp: Dp = DimMaxContentWidth,
    minRailWindowHeightDp: Dp = DimFoldMinHeight,
    minThreePaneWindowWidthDp: Dp = DimExpandedThreePaneMinWidth,
    minPaneWidthDp: Dp = DimFoldMinPaneWidth,
    railWidthDp: Dp = DimExpandedRailWidth,
    railStartPaddingDp: Dp = SpaceMedium,
    railContentGapDp: Dp = SpaceMedium,
    outerEndPaddingDp: Dp = SpaceNormal,
    paneGapDp: Dp = SpaceMedium
): UlamaWindowLayout {
    if (foldPosture.isFoldDualPane) {
        return UlamaWindowLayout(
            mode = UlamaLayoutMode.FOLD_DUAL_PANE,
            foldPosture = foldPosture,
            paneCount = 2,
            paneGap = foldPosture.hingeGutter
        )
    }

    if (windowWidthDp < minRailWindowWidthDp || windowHeightDp < minRailWindowHeightDp) {
        return UlamaWindowLayout.Compact
    }

    val railChromeWidth = railStartPaddingDp + railWidthDp + railContentGapDp + outerEndPaddingDp
    val availableContentWidth = (windowWidthDp - railChromeWidth).coerceAtLeast(0.dp)
    val threeColumnWidth = (availableContentWidth - paneGapDp * 2) / 3f
    val twoColumnWidth = (availableContentWidth - paneGapDp) / 2f

    val paneCount = when {
        windowWidthDp >= minThreePaneWindowWidthDp && threeColumnWidth >= minPaneWidthDp -> 3
        twoColumnWidth >= minPaneWidthDp -> 2
        else -> 1
    }

    return UlamaWindowLayout(
        mode = UlamaLayoutMode.EXPANDED_RAIL,
        foldPosture = FoldPosture.Compact,
        paneCount = paneCount,
        paneGap = paneGapDp
    )
}

/**
 * Observa en tiempo real el tamano de ventana y la postura Fold para entregar un
 * [UlamaWindowLayout] estable sin recomposiciones redundantes.
 */
@Composable
fun rememberUlamaWindowLayout(): UlamaWindowLayout {
    val foldPosture = rememberFoldPosture()
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val windowInfo = LocalWindowInfo.current

    val minRailWindowWidth = UlamaTheme.dimensions.maxContentWidth
    val minRailWindowHeight = UlamaTheme.dimensions.foldMinHeight
    val minThreePaneWindowWidth = UlamaTheme.dimensions.expandedThreePaneMinWidth
    val minPaneWidth = UlamaTheme.dimensions.foldMinPaneWidth
    val railWidth = UlamaTheme.dimensions.expandedRailWidth
    val railStartPadding = UlamaTheme.spacing.expandedRailHorizontalPadding
    val railContentGap = UlamaTheme.spacing.expandedRailContentGap
    val outerEndPadding = UlamaTheme.spacing.screenHorizontalCompact
    val paneGap = UlamaTheme.spacing.expandedPaneGap

    val windowWidthDp = if (windowInfo.containerSize.width > 0) {
        with(density) { windowInfo.containerSize.width.toDp() }
    } else {
        configuration.screenWidthDp.dp
    }
    val windowHeightDp = if (windowInfo.containerSize.height > 0) {
        with(density) { windowInfo.containerSize.height.toDp() }
    } else {
        configuration.screenHeightDp.dp
    }

    return remember(
        windowWidthDp,
        windowHeightDp,
        foldPosture,
        minRailWindowWidth,
        minRailWindowHeight,
        minThreePaneWindowWidth,
        minPaneWidth,
        railWidth,
        railStartPadding,
        railContentGap,
        outerEndPadding,
        paneGap
    ) {
        resolveWindowLayout(
            windowWidthDp = windowWidthDp,
            windowHeightDp = windowHeightDp,
            foldPosture = foldPosture,
            minRailWindowWidthDp = minRailWindowWidth,
            minRailWindowHeightDp = minRailWindowHeight,
            minThreePaneWindowWidthDp = minThreePaneWindowWidth,
            minPaneWidthDp = minPaneWidth,
            railWidthDp = railWidth,
            railStartPaddingDp = railStartPadding,
            railContentGapDp = railContentGap,
            outerEndPaddingDp = outerEndPadding,
            paneGapDp = paneGap
        )
    }
}
