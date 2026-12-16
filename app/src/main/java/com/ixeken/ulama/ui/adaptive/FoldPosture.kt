package com.ixeken.ulama.ui.adaptive

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import com.ixeken.ulama.ui.theme.DimFoldMinHeight
import com.ixeken.ulama.ui.theme.DimFoldMinPaneWidth
import com.ixeken.ulama.ui.theme.DimMaxContentWidth
import com.ixeken.ulama.ui.theme.SpaceNormal
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Estado inmutable de postura para dispositivos plegables tipo libro.
 * Concentra las dimensiones calculadas de ambos paneles y el canal del pliegue fisico
 * para evitar que tarjetas o tablas crucen la bisagra.
 *
 * @property isFoldDualPane Verdadero solo cuando el dispositivo es un Fold desplegado apto para dos paneles.
 * @property leftPaneWidth Ancho util del panel izquierdo respecto al pliegue.
 * @property rightPaneWidth Ancho util del panel derecho respecto al pliegue.
 * @property hingeGutter Separacion central reservada sobre el pliegue fisico.
 */
@Immutable
data class FoldPosture(
    val isFoldDualPane: Boolean = false,
    val leftPaneWidth: Dp = 0.dp,
    val rightPaneWidth: Dp = 0.dp,
    val hingeGutter: Dp = 0.dp
) {
    companion object {
        val Compact = FoldPosture()
    }
}

/**
 * Calcula de forma pura y determinista si la ventana actual corresponde a un Fold desplegado
 * de dos paneles y resuelve el ancho exacto de cada mitad alrededor del pliegue.
 *
 * Exige altura minima equivalente a WindowHeightSizeClass Medium para impedir que plegables
 * tipo concha en horizontal activen por error el modo de dos paneles.
 */
internal fun resolveFoldPosture(
    windowWidthDp: Dp,
    windowHeightDp: Dp,
    hasFoldingFeature: Boolean,
    isVerticalFold: Boolean,
    isFlatPosture: Boolean,
    hingeLeftDp: Dp = 0.dp,
    hingeRightDp: Dp = 0.dp,
    minDualPaneWidthDp: Dp = DimMaxContentWidth,
    minDualPaneHeightDp: Dp = DimFoldMinHeight,
    minPaneWidthDp: Dp = DimFoldMinPaneWidth,
    minGutterDp: Dp = SpaceNormal
): FoldPosture {
    if (!hasFoldingFeature || windowWidthDp < minDualPaneWidthDp || windowHeightDp < minDualPaneHeightDp) {
        return FoldPosture.Compact
    }
    if (!isVerticalFold && !isFlatPosture) {
        return FoldPosture.Compact
    }

    val leftWidth: Dp
    val rightWidth: Dp
    val effectiveGutter: Dp

    if (isVerticalFold && hasUsableHingeBounds(hingeLeftDp, hingeRightDp, windowWidthDp)) {
        val rawHingeWidth = (hingeRightDp - hingeLeftDp).coerceAtLeast(0.dp)
        // Sumamos el margen minimo al ancho fisico de la bisagra para dar respiro visual en pliegues 0dp y con marco
        effectiveGutter = rawHingeWidth + minGutterDp
        val hingeCenter = (hingeLeftDp + hingeRightDp) / 2f
        leftWidth = (hingeCenter - effectiveGutter / 2f).coerceAtLeast(0.dp)
        rightWidth = (windowWidthDp - leftWidth - effectiveGutter).coerceAtLeast(0.dp)
    } else {
        effectiveGutter = minGutterDp
        leftWidth = ((windowWidthDp - effectiveGutter) / 2f).coerceAtLeast(0.dp)
        rightWidth = (windowWidthDp - leftWidth - effectiveGutter).coerceAtLeast(0.dp)
    }

    if (leftWidth < minPaneWidthDp || rightWidth < minPaneWidthDp) {
        return FoldPosture.Compact
    }

    return FoldPosture(
        isFoldDualPane = true,
        leftPaneWidth = leftWidth,
        rightPaneWidth = rightWidth,
        hingeGutter = effectiveGutter
    )
}

private fun hasUsableHingeBounds(
    hingeLeftDp: Dp,
    hingeRightDp: Dp,
    windowWidthDp: Dp
): Boolean {
    return hingeLeftDp >= 0.dp &&
        hingeRightDp >= hingeLeftDp &&
        hingeRightDp <= windowWidthDp &&
        (hingeLeftDp > 0.dp || hingeRightDp < windowWidthDp)
}

/**
 * Observa en tiempo real el flujo de Jetpack WindowManager para la actividad anfitriona
 * y devuelve un [FoldPosture] estable listo para consumo en Compose.
 */
@Composable
fun rememberFoldPosture(): FoldPosture {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val windowInfo = LocalWindowInfo.current
    val minDualPaneWidth = UlamaTheme.dimensions.maxContentWidth
    val minDualPaneHeight = UlamaTheme.dimensions.foldMinHeight
    val minPaneWidth = UlamaTheme.dimensions.foldMinPaneWidth
    val minGutter = UlamaTheme.spacing.foldHingeMinGutter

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

    val activity = remember(context, view.isInEditMode) {
        if (view.isInEditMode) null else context.findActivity()
    }

    val foldingFeature by produceState<FoldingFeature?>(initialValue = null, key1 = activity) {
        if (activity == null) {
            value = null
            return@produceState
        }
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .collect { layoutInfo ->
                value = layoutInfo.displayFeatures
                    .filterIsInstance<FoldingFeature>()
                    .firstOrNull()
            }
    }

    return remember(
        foldingFeature,
        windowWidthDp,
        windowHeightDp,
        density,
        minDualPaneWidth,
        minDualPaneHeight,
        minPaneWidth,
        minGutter
    ) {
        val feature = foldingFeature ?: return@remember FoldPosture.Compact
        val hingeLeftDp = with(density) { feature.bounds.left.toDp() }
        val hingeRightDp = with(density) { feature.bounds.right.toDp() }
        resolveFoldPosture(
            windowWidthDp = windowWidthDp,
            windowHeightDp = windowHeightDp,
            hasFoldingFeature = true,
            isVerticalFold = feature.orientation == FoldingFeature.Orientation.VERTICAL,
            isFlatPosture = feature.state == FoldingFeature.State.FLAT,
            hingeLeftDp = hingeLeftDp,
            hingeRightDp = hingeRightDp,
            minDualPaneWidthDp = minDualPaneWidth,
            minDualPaneHeightDp = minDualPaneHeight,
            minPaneWidthDp = minPaneWidth,
            minGutterDp = minGutter
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
