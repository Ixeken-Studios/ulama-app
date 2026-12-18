package com.ixeken.ulama.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias del modelo declarativo, codec sin reflexion y empaquetado de cuatro columnas
 * del Centro de control.
 */
class ControlCenterTileTest {

    @Test
    fun encodeAndDecode_roundTripPreservesOrderSizesAndLeagues() {
        val original = listOf(
            ControlCenterTileConfig(leagueTileId("mex.1"), ControlCenterTileSize.ONE_BY_FOUR),
            ControlCenterTileConfig(ControlCenterBuiltinTile.FAVORITES.id, ControlCenterTileSize.TWO_BY_TWO),
            ControlCenterTileConfig(ControlCenterBuiltinTile.DARK_MODE.id, ControlCenterTileSize.ONE_BY_ONE),
            ControlCenterTileConfig(ControlCenterBuiltinTile.DATA_SAVER.id, ControlCenterTileSize.ONE_BY_TWO)
        )

        val encoded = encodeControlCenterTiles(original)
        val decoded = decodeControlCenterTiles(encoded)

        assertEquals(original, decoded)
    }

    @Test
    fun decode_nullReturnsDefaultsAndBlankReturnsEmpty() {
        assertEquals(defaultControlCenterTiles(), decodeControlCenterTiles(null))
        assertEquals(emptyList<ControlCenterTileConfig>(), decodeControlCenterTiles(""))
        assertEquals(emptyList<ControlCenterTileConfig>(), decodeControlCenterTiles("   "))
    }

    @Test
    fun decode_skipsCorruptDuplicatesAndUnknownTiles() {
        val raw = "favorites|1x2,unknown_tile|1x2,favorites|2x2,corrupt_entry,league:mex.1|invalid,dark_mode|1x1"
        val decoded = decodeControlCenterTiles(raw)

        assertEquals(
            listOf(
                ControlCenterTileConfig("favorites", ControlCenterTileSize.ONE_BY_TWO),
                ControlCenterTileConfig("league:mex.1", ControlCenterTileSize.ONE_BY_TWO),
                ControlCenterTileConfig("dark_mode", ControlCenterTileSize.ONE_BY_ONE)
            ),
            decoded
        )
    }

    @Test
    fun isProtected_matchesOnlyTheFourStandardTiles() {
        assertTrue(isProtectedControlCenterTile("favorites"))
        assertTrue(isProtectedControlCenterTile("my_leagues"))
        assertTrue(isProtectedControlCenterTile("competitions"))
        assertTrue(isProtectedControlCenterTile("settings"))

        assertFalse(isProtectedControlCenterTile("dark_mode"))
        assertFalse(isProtectedControlCenterTile("data_saver"))
        assertFalse(isProtectedControlCenterTile("language"))
        assertFalse(isProtectedControlCenterTile(leagueTileId("mex.1")))
    }

    @Test
    fun leagueIdHelpers_roundTripCode() {
        val id = leagueTileId("eng.1")
        assertEquals("eng.1", extractControlCenterLeagueCode(id))
        assertNull(extractControlCenterLeagueCode("favorites"))
        assertNull(extractControlCenterLeagueCode("league:   "))
    }

    @Test
    fun sizeNext_cyclesThroughAllFourSizes() {
        assertEquals(ControlCenterTileSize.ONE_BY_TWO, ControlCenterTileSize.ONE_BY_ONE.next())
        assertEquals(ControlCenterTileSize.ONE_BY_FOUR, ControlCenterTileSize.ONE_BY_TWO.next())
        assertEquals(ControlCenterTileSize.TWO_BY_TWO, ControlCenterTileSize.ONE_BY_FOUR.next())
        assertEquals(ControlCenterTileSize.ONE_BY_ONE, ControlCenterTileSize.TWO_BY_TWO.next())
    }

    @Test
    fun resolvePlacements_densePacksMixedSizesIntoFourColumns() {
        val tiles = listOf(
            ControlCenterTileConfig(leagueTileId("mex.1"), ControlCenterTileSize.ONE_BY_FOUR),
            ControlCenterTileConfig("favorites", ControlCenterTileSize.TWO_BY_TWO),
            ControlCenterTileConfig("dark_mode", ControlCenterTileSize.ONE_BY_ONE),
            ControlCenterTileConfig("data_saver", ControlCenterTileSize.ONE_BY_ONE),
            ControlCenterTileConfig("competitions", ControlCenterTileSize.ONE_BY_TWO),
            ControlCenterTileConfig("settings", ControlCenterTileSize.ONE_BY_ONE)
        )

        val layout = resolveControlCenterPlacements(tiles, columns = 4)

        assertEquals(4, layout.rowCount)
        assertEquals(6, layout.placements.size)
        // Fila 0: barra 1x4
        assertEquals(0, layout.placements[0].row)
        assertEquals(0, layout.placements[0].column)
        // Filas 1-2: 2x2 a la izquierda, 1x1 + 1x1 arriba a la derecha, 1x2 abajo a la derecha
        assertEquals(1, layout.placements[1].row)
        assertEquals(0, layout.placements[1].column)
        assertEquals(1, layout.placements[2].row)
        assertEquals(2, layout.placements[2].column)
        assertEquals(1, layout.placements[3].row)
        assertEquals(3, layout.placements[3].column)
        assertEquals(2, layout.placements[4].row)
        assertEquals(2, layout.placements[4].column)
        // Fila 3: settings cabe en (3, 0)
        assertEquals(3, layout.placements[5].row)
        assertEquals(0, layout.placements[5].column)
    }

    @Test
    fun resolvePlacements_emptyListReturnsZeroRows() {
        val layout = resolveControlCenterPlacements(emptyList())
        assertEquals(0, layout.rowCount)
        assertTrue(layout.placements.isEmpty())
    }
}
