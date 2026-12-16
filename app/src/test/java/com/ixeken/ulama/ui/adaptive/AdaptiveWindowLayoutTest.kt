package com.ixeken.ulama.ui.adaptive

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class AdaptiveWindowLayoutTest {

    @Test
    fun compactPhonePortraitResolvesCompactMode() {
        val layout = resolveWindowLayout(
            windowWidthDp = 412.dp,
            windowHeightDp = 915.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.COMPACT, layout.mode)
        assertEquals(1, layout.paneCount)
    }

    @Test
    fun phoneLandscapeBelow480dpHeightResolvesCompactMode() {
        val layout = resolveWindowLayout(
            windowWidthDp = 915.dp,
            windowHeightDp = 412.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.COMPACT, layout.mode)
        assertEquals(1, layout.paneCount)
    }

    @Test
    fun unfoldedFoldTakesPrecedenceOverExpandedRail() {
        val fold = FoldPosture(
            isFoldDualPane = true,
            leftPaneWidth = 392.dp,
            rightPaneWidth = 392.dp,
            hingeGutter = 16.dp
        )
        val layout = resolveWindowLayout(
            windowWidthDp = 800.dp,
            windowHeightDp = 820.dp,
            foldPosture = fold
        )

        assertEquals(UlamaLayoutMode.FOLD_DUAL_PANE, layout.mode)
        assertEquals(2, layout.paneCount)
        assertEquals(fold, layout.foldPosture)
        assertEquals(16.dp, layout.paneGap)
    }

    @Test
    fun portraitTabletResolvesExpandedRailWithTwoColumns() {
        val layout = resolveWindowLayout(
            windowWidthDp = 800.dp,
            windowHeightDp = 1280.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(2, layout.paneCount)
    }

    @Test
    fun narrowExpandedWindowProtectsColumnReadabilityWithTwoColumns() {
        val layout = resolveWindowLayout(
            windowWidthDp = 850.dp,
            windowHeightDp = 800.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(2, layout.paneCount)
    }

    @Test
    fun compactSplitScreenAbove600dpFallsBackToSingleColumnWithRail() {
        val layout = resolveWindowLayout(
            windowWidthDp = 620.dp,
            windowHeightDp = 900.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(1, layout.paneCount)
    }

    @Test
    fun landscapeTabletResolvesExpandedRailWithThreeColumns() {
        val layout = resolveWindowLayout(
            windowWidthDp = 1280.dp,
            windowHeightDp = 800.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(3, layout.paneCount)
    }

    @Test
    fun desktopWindowResolvesExpandedRailWithThreeColumns() {
        val layout = resolveWindowLayout(
            windowWidthDp = 1920.dp,
            windowHeightDp = 1080.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(3, layout.paneCount)
    }
}
