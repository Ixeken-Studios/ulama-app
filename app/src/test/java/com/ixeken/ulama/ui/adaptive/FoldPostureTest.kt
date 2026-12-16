package com.ixeken.ulama.ui.adaptive

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoldPostureTest {

    @Test
    fun compactPhoneWithoutFoldingFeatureReturnsCompact() {
        val posture = resolveFoldPosture(
            windowWidthDp = 412.dp,
            windowHeightDp = 915.dp,
            hasFoldingFeature = false,
            isVerticalFold = false,
            isFlatPosture = true
        )

        assertFalse(posture.isFoldDualPane)
        assertEquals(FoldPosture.Compact, posture)
    }

    @Test
    fun tabletWithoutFoldingFeatureReturnsCompactUntilTabletPhase() {
        val posture = resolveFoldPosture(
            windowWidthDp = 1280.dp,
            windowHeightDp = 800.dp,
            hasFoldingFeature = false,
            isVerticalFold = false,
            isFlatPosture = true
        )

        assertFalse(posture.isFoldDualPane)
    }

    @Test
    fun unfoldedBookFoldWithZeroWidthCreaseSplitsSymmetricallyAroundHinge() {
        val posture = resolveFoldPosture(
            windowWidthDp = 800.dp,
            windowHeightDp = 820.dp,
            hasFoldingFeature = true,
            isVerticalFold = true,
            isFlatPosture = true,
            hingeLeftDp = 400.dp,
            hingeRightDp = 400.dp
        )

        assertTrue(posture.isFoldDualPane)
        assertEquals(16.dp, posture.hingeGutter)
        assertEquals(392.dp, posture.leftPaneWidth)
        assertEquals(392.dp, posture.rightPaneWidth)
    }

    @Test
    fun unfoldedBookFoldWithPhysicalBezelPreservesExtraBreathingGutter() {
        val posture = resolveFoldPosture(
            windowWidthDp = 800.dp,
            windowHeightDp = 820.dp,
            hasFoldingFeature = true,
            isVerticalFold = true,
            isFlatPosture = false,
            hingeLeftDp = 388.dp,
            hingeRightDp = 412.dp
        )

        assertTrue(posture.isFoldDualPane)
        assertEquals(40.dp, posture.hingeGutter)
        assertEquals(380.dp, posture.leftPaneWidth)
        assertEquals(380.dp, posture.rightPaneWidth)
    }

    @Test
    fun foldedCoverScreenOrSplitScreenBelow600dpReturnsCompact() {
        val posture = resolveFoldPosture(
            windowWidthDp = 396.dp,
            windowHeightDp = 820.dp,
            hasFoldingFeature = true,
            isVerticalFold = true,
            isFlatPosture = true,
            hingeLeftDp = 198.dp,
            hingeRightDp = 198.dp
        )

        assertFalse(posture.isFoldDualPane)
    }

    @Test
    fun clamshellFlipInLandscapeBelow480dpHeightReturnsCompact() {
        val posture = resolveFoldPosture(
            windowWidthDp = 915.dp,
            windowHeightDp = 412.dp,
            hasFoldingFeature = true,
            isVerticalFold = true,
            isFlatPosture = true,
            hingeLeftDp = 457.dp,
            hingeRightDp = 457.dp
        )

        assertFalse(posture.isFoldDualPane)
    }

    @Test
    fun rotatedBookFoldHorizontalFlatSplits5050() {
        val posture = resolveFoldPosture(
            windowWidthDp = 820.dp,
            windowHeightDp = 790.dp,
            hasFoldingFeature = true,
            isVerticalFold = false,
            isFlatPosture = true
        )

        assertTrue(posture.isFoldDualPane)
        assertEquals(16.dp, posture.hingeGutter)
        assertEquals(402.dp, posture.leftPaneWidth)
        assertEquals(402.dp, posture.rightPaneWidth)
    }

    @Test
    fun horizontalTabletopHalfOpenedReturnsCompact() {
        val posture = resolveFoldPosture(
            windowWidthDp = 820.dp,
            windowHeightDp = 790.dp,
            hasFoldingFeature = true,
            isVerticalFold = false,
            isFlatPosture = false
        )

        assertFalse(posture.isFoldDualPane)
    }
}
