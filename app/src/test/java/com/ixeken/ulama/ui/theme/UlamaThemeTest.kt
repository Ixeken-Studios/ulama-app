package com.ixeken.ulama.ui.theme

import androidx.compose.material3.darkColorScheme
import com.ixeken.ulama.core.model.ColorPalette
import com.ixeken.ulama.core.model.ColorSchemeStyle
import com.ixeken.ulama.core.model.ContrastLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias JVM para las decisiones puras de resolucion de esquemas en UlamaTheme.
 */
class UlamaThemeTest {

    @Test
    fun shouldUseCuratedScheme_preservesLegacyPalettesAtDefaults() {
        assertTrue(shouldUseCuratedScheme(ColorPalette.DYNAMIC, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertTrue(shouldUseCuratedScheme(ColorPalette.ULAMA, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertTrue(shouldUseCuratedScheme(ColorPalette.MONOCHROME, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertTrue(shouldUseCuratedScheme(ColorPalette.PURPLE, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertTrue(shouldUseCuratedScheme(ColorPalette.BLUE, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertTrue(shouldUseCuratedScheme(ColorPalette.AMBER, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
    }

    @Test
    fun shouldUseCuratedScheme_usesGeneratorForNewPalettesOrCustomStyleOrContrast() {
        assertFalse(shouldUseCuratedScheme(ColorPalette.TERRACOTTA, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertFalse(shouldUseCuratedScheme(ColorPalette.TEAL, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertFalse(shouldUseCuratedScheme(ColorPalette.RASPBERRY, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertFalse(shouldUseCuratedScheme(ColorPalette.WINE, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.STANDARD))
        assertFalse(shouldUseCuratedScheme(ColorPalette.ULAMA, ColorSchemeStyle.VIBRANT, ContrastLevel.STANDARD))
        assertFalse(shouldUseCuratedScheme(ColorPalette.ULAMA, ColorSchemeStyle.TONAL_SPOT, ContrastLevel.HIGH))
    }

    @Test
    fun resolvePaletteSeedColor_returnsExpectedSeeds() {
        assertEquals(DarkGreen, resolvePaletteSeedColor(ColorPalette.DYNAMIC, null))
        assertEquals(BluePrimary, resolvePaletteSeedColor(ColorPalette.DYNAMIC, BluePrimary))
        assertEquals(TerracottaSeed, resolvePaletteSeedColor(ColorPalette.TERRACOTTA, null))
        assertEquals(TealSeed, resolvePaletteSeedColor(ColorPalette.TEAL, null))
        assertEquals(RaspberrySeed, resolvePaletteSeedColor(ColorPalette.RASPBERRY, null))
        assertEquals(WineSeed, resolvePaletteSeedColor(ColorPalette.WINE, null))
    }

    @Test
    fun applyAmoledSurface_setsBaseSurfacesToPureBlackAndKeepsContainers() {
        val base = darkColorScheme(
            background = DarkBackground,
            surface = DarkBackground,
            surfaceContainer = DarkSurfaceContainer
        )
        val amoled = base.applyAmoledSurface()

        assertEquals(ScrimBlack, amoled.background)
        assertEquals(ScrimBlack, amoled.surface)
        assertEquals(ScrimBlack, amoled.surfaceContainerLowest)
        assertEquals(DarkSurfaceContainer, amoled.surfaceContainer)
    }
}
