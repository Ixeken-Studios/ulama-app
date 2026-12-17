package com.ixeken.ulama.ui.adaptive

import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
        assertFalse(layout.isCompactRail)
        assertFalse(layout.supportsTwoPaneSettings)
    }

    @Test
    fun phoneLandscapeResolvesCompactRailWithTwoColumns() {
        val layout = resolveWindowLayout(
            windowWidthDp = 915.dp,
            windowHeightDp = 412.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(2, layout.paneCount)
        assertTrue(layout.isCompactRail)
        assertFalse(layout.supportsTwoPaneSettings)
    }

    @Test
    fun ultraWidePhoneLandscapeCapsAtTwoColumns() {
        val layout = resolveWindowLayout(
            windowWidthDp = 980.dp,
            windowHeightDp = 412.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(2, layout.paneCount)
        assertTrue(layout.isCompactRail)
        assertFalse(layout.supportsTwoPaneSettings)
    }

    @Test
    fun narrowPhoneLandscapeFallsBackToSingleColumnWithCompactRail() {
        val layout = resolveWindowLayout(
            windowWidthDp = 600.dp,
            windowHeightDp = 360.dp,
            foldPosture = FoldPosture.Compact
        )

        assertEquals(UlamaLayoutMode.EXPANDED_RAIL, layout.mode)
        assertEquals(1, layout.paneCount)
        assertTrue(layout.isCompactRail)
        assertFalse(layout.supportsTwoPaneSettings)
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
        assertFalse(layout.isCompactRail)
        assertTrue(layout.supportsTwoPaneSettings)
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
        assertFalse(layout.isCompactRail)
        assertTrue(layout.supportsTwoPaneSettings)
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
        assertFalse(layout.isCompactRail)
        assertTrue(layout.supportsTwoPaneSettings)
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
        assertFalse(layout.isCompactRail)
        assertTrue(layout.supportsTwoPaneSettings)
    }

    @Test
    fun settingsPaneDirectiveStaysSinglePaneOnPhonePortraitAndLandscape() {
        val base = PaneScaffoldDirective(
            maxHorizontalPartitions = 2,
            horizontalPartitionSpacerSize = 24.dp,
            maxVerticalPartitions = 1,
            verticalPartitionSpacerSize = 0.dp,
            defaultPanePreferredWidth = 360.dp,
            excludedBounds = listOf(Rect(390f, 0f, 410f, 800f))
        )
        val portrait = resolveSettingsPaneDirective(base, UlamaWindowLayout.Compact)
        val phoneLandscape = resolveSettingsPaneDirective(
            baseDirective = base,
            windowLayout = resolveWindowLayout(
                windowWidthDp = 915.dp,
                windowHeightDp = 412.dp,
                foldPosture = FoldPosture.Compact
            )
        )

        assertEquals(1, portrait.maxHorizontalPartitions)
        assertTrue(portrait.excludedBounds.isEmpty())
        assertEquals(1, phoneLandscape.maxHorizontalPartitions)
        assertTrue(phoneLandscape.excludedBounds.isEmpty())
    }

    @Test
    fun settingsPaneDirectiveUsesFoldHingeGutterAndLeftPaneWidth() {
        val base = PaneScaffoldDirective(
            maxHorizontalPartitions = 1,
            horizontalPartitionSpacerSize = 0.dp,
            maxVerticalPartitions = 1,
            verticalPartitionSpacerSize = 0.dp,
            defaultPanePreferredWidth = 360.dp,
            excludedBounds = emptyList()
        )
        val foldLayout = resolveWindowLayout(
            windowWidthDp = 800.dp,
            windowHeightDp = 820.dp,
            foldPosture = FoldPosture(
                isFoldDualPane = true,
                leftPaneWidth = 392.dp,
                rightPaneWidth = 392.dp,
                hingeGutter = 16.dp
            )
        )

        val resolved = resolveSettingsPaneDirective(base, foldLayout)

        assertEquals(2, resolved.maxHorizontalPartitions)
        assertEquals(16.dp, resolved.horizontalPartitionSpacerSize)
        assertEquals(392.dp, resolved.defaultPanePreferredWidth)
    }

    @Test
    fun settingsPaneDirectiveUsesFixedListPaneWidthOnTabletAndDesktop() {
        val base = PaneScaffoldDirective(
            maxHorizontalPartitions = 1,
            horizontalPartitionSpacerSize = 0.dp,
            maxVerticalPartitions = 1,
            verticalPartitionSpacerSize = 0.dp,
            defaultPanePreferredWidth = 360.dp,
            excludedBounds = emptyList()
        )
        val tabletLayout = resolveWindowLayout(
            windowWidthDp = 1280.dp,
            windowHeightDp = 800.dp,
            foldPosture = FoldPosture.Compact
        )

        val resolved = resolveSettingsPaneDirective(
            baseDirective = base,
            windowLayout = tabletLayout,
            listPaneWidthDp = 340.dp,
            expandedPaneGapDp = 12.dp
        )

        assertEquals(2, resolved.maxHorizontalPartitions)
        assertEquals(12.dp, resolved.horizontalPartitionSpacerSize)
        assertEquals(340.dp, resolved.defaultPanePreferredWidth)
    }
}
