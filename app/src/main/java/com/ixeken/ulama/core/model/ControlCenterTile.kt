package com.ixeken.ulama.core.model

import androidx.compose.runtime.Immutable

/**
 * Tamano de un bloque en la cuadricula de cuatro columnas del Centro de control.
 * Se persiste por [code] para mantener compatibilidad entre versiones de la aplicacion.
 */
enum class ControlCenterTileSize(
    val code: String,
    val colSpan: Int,
    val rowSpan: Int
) {
    ONE_BY_ONE("1x1", colSpan = 1, rowSpan = 1),
    ONE_BY_TWO("1x2", colSpan = 2, rowSpan = 1),
    ONE_BY_FOUR("1x4", colSpan = 4, rowSpan = 1),
    TWO_BY_TWO("2x2", colSpan = 2, rowSpan = 2);

    /**
     * Devuelve el siguiente tamano en orden ascendente para soportar cambio accesible con un toque.
     */
    fun next(): ControlCenterTileSize = when (this) {
        ONE_BY_ONE -> ONE_BY_TWO
        ONE_BY_TWO -> ONE_BY_FOUR
        ONE_BY_FOUR -> TWO_BY_TWO
        TWO_BY_TWO -> ONE_BY_ONE
    }

    companion object {
        fun fromCode(code: String): ControlCenterTileSize? {
            return entries.firstOrNull { it.code == code }
        }
    }
}

/**
 * Categoria visual en el catalogo Agregar controles.
 */
enum class ControlCenterCategory {
    FAVORITE_LEAGUES,
    SHORTCUTS,
    TOGGLES
}

/**
 * Tipo de comportamiento de un bloque del Centro de control.
 * Determina si el bloque muestra estado encendido/apagado, flecha de navegacion o seleccion de liga.
 */
enum class ControlCenterTileKind {
    LEAGUE,
    SHORTCUT,
    TOGGLE
}

/**
 * Catalogo declarativo de bloques integrados del Centro de control.
 * Centraliza identificadores, proteccion ante retiro y tamano inicial siguiendo Open-Closed.
 */
enum class ControlCenterBuiltinTile(
    val id: String,
    val kind: ControlCenterTileKind,
    val category: ControlCenterCategory,
    val defaultSize: ControlCenterTileSize,
    val isProtected: Boolean = false
) {
    FAVORITES(
        id = "favorites",
        kind = ControlCenterTileKind.LEAGUE,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO,
        isProtected = true
    ),
    MY_LEAGUES(
        id = "my_leagues",
        kind = ControlCenterTileKind.LEAGUE,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO,
        isProtected = true
    ),
    COMPETITIONS(
        id = "competitions",
        kind = ControlCenterTileKind.SHORTCUT,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO,
        isProtected = true
    ),
    SETTINGS(
        id = "settings",
        kind = ControlCenterTileKind.SHORTCUT,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO,
        isProtected = true
    ),
    APPEARANCE(
        id = "appearance",
        kind = ControlCenterTileKind.SHORTCUT,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO
    ),
    LANGUAGE(
        id = "language",
        kind = ControlCenterTileKind.SHORTCUT,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO
    ),
    NOTIFICATIONS(
        id = "notifications",
        kind = ControlCenterTileKind.SHORTCUT,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO
    ),
    PERMISSIONS(
        id = "permissions",
        kind = ControlCenterTileKind.SHORTCUT,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO
    ),
    ABOUT(
        id = "about",
        kind = ControlCenterTileKind.SHORTCUT,
        category = ControlCenterCategory.SHORTCUTS,
        defaultSize = ControlCenterTileSize.ONE_BY_TWO
    ),
    DARK_MODE(
        id = "dark_mode",
        kind = ControlCenterTileKind.TOGGLE,
        category = ControlCenterCategory.TOGGLES,
        defaultSize = ControlCenterTileSize.ONE_BY_ONE
    ),
    MOTION_EXPRESSIVE(
        id = "motion_expressive",
        kind = ControlCenterTileKind.TOGGLE,
        category = ControlCenterCategory.TOGGLES,
        defaultSize = ControlCenterTileSize.ONE_BY_ONE
    ),
    DATA_SAVER(
        id = "data_saver",
        kind = ControlCenterTileKind.TOGGLE,
        category = ControlCenterCategory.TOGGLES,
        defaultSize = ControlCenterTileSize.ONE_BY_ONE
    ),
    AUTO_FOLLOW(
        id = "auto_follow",
        kind = ControlCenterTileKind.TOGGLE,
        category = ControlCenterCategory.TOGGLES,
        defaultSize = ControlCenterTileSize.ONE_BY_ONE
    );

    companion object {
        private val byId: Map<String, ControlCenterBuiltinTile> = entries.associateBy { it.id }

        fun fromId(id: String): ControlCenterBuiltinTile? = byId[id]
    }
}

/**
 * Configuracion inmutable de un bloque activo dentro del Centro de control.
 */
@Immutable
data class ControlCenterTileConfig(
    val id: String,
    val size: ControlCenterTileSize
)

/**
 * Coordenadas logicas calculadas sobre la cuadricula para evitar usar SubcomposeLayout.
 */
@Immutable
data class ControlCenterPlacement(
    val config: ControlCenterTileConfig,
    val column: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int
)

/**
 * Resultado completo del empaquetado de la cuadricula con el total de filas ocupadas.
 */
@Immutable
data class ControlCenterGridLayout(
    val placements: List<ControlCenterPlacement>,
    val rowCount: Int
)

const val CONTROL_CENTER_GRID_COLUMNS = 4
const val CONTROL_CENTER_LEAGUE_PREFIX = "league:"

/**
 * Construye el identificador unico de un acceso rapido a una liga favorita.
 */
fun leagueTileId(leagueCode: String): String = "$CONTROL_CENTER_LEAGUE_PREFIX$leagueCode"

/**
 * Extrae el codigo de liga cuando el identificador corresponde a un bloque de liga favorita.
 */
fun extractControlCenterLeagueCode(tileId: String): String? {
    if (!tileId.startsWith(CONTROL_CENTER_LEAGUE_PREFIX)) return null
    return tileId.removePrefix(CONTROL_CENTER_LEAGUE_PREFIX).takeIf { it.isNotBlank() }
}

/**
 * Devuelve true cuando el bloque pertenece a los cuatro accesos estandar que piden confirmacion
 * antes de devolverse al catalogo.
 */
fun isProtectedControlCenterTile(tileId: String): Boolean {
    return ControlCenterBuiltinTile.fromId(tileId)?.isProtected == true
}

/**
 * Configuracion inicial por defecto con los cuatro accesos estandar en formato 1x2.
 */
fun defaultControlCenterTiles(): List<ControlCenterTileConfig> = listOf(
    ControlCenterTileConfig(ControlCenterBuiltinTile.FAVORITES.id, ControlCenterTileSize.ONE_BY_TWO),
    ControlCenterTileConfig(ControlCenterBuiltinTile.MY_LEAGUES.id, ControlCenterTileSize.ONE_BY_TWO),
    ControlCenterTileConfig(ControlCenterBuiltinTile.COMPETITIONS.id, ControlCenterTileSize.ONE_BY_TWO),
    ControlCenterTileConfig(ControlCenterBuiltinTile.SETTINGS.id, ControlCenterTileSize.ONE_BY_TWO)
)

/**
 * Serializa la lista en formato compacto sin reflexion para evitar costo en arranque en frio
 * y prevenir fallos por ofuscacion de R8.
 */
fun encodeControlCenterTiles(tiles: List<ControlCenterTileConfig>): String {
    return tiles.joinToString(separator = ",") { tile -> "${tile.id}|${tile.size.code}" }
}

/**
 * Decodifica una cadena persistida en [SharedPreferences].
 * Retorna [defaultControlCenterTiles] solo ante ausencia de valor o datos totalmente invalidos;
 * una cadena vacia intencional conserva el panel vacio si el usuario retiro todos los bloques.
 */
fun decodeControlCenterTiles(raw: String?): List<ControlCenterTileConfig> {
    if (raw == null) return defaultControlCenterTiles()
    if (raw.isBlank()) return emptyList()

    val seenIds = mutableSetOf<String>()
    val result = mutableListOf<ControlCenterTileConfig>()
    val entries = raw.split(",")

    for (entry in entries) {
        val separatorIndex = entry.lastIndexOf('|')
        if (separatorIndex <= 0) continue

        val id = entry.substring(0, separatorIndex).trim()
        val sizeCode = entry.substring(separatorIndex + 1).trim()
        if (id.isEmpty() || !seenIds.add(id)) continue

        val builtin = ControlCenterBuiltinTile.fromId(id)
        val leagueCode = extractControlCenterLeagueCode(id)
        if (builtin == null && leagueCode == null) continue

        val parsedSize = ControlCenterTileSize.fromCode(sizeCode)
            ?: builtin?.defaultSize
            ?: ControlCenterTileSize.ONE_BY_TWO

        result.add(ControlCenterTileConfig(id = id, size = parsedSize))
    }

    return result
}

/**
 * Resuelve el empaquetado denso de bloques sobre una cuadricula de [columns] columnas.
 * El algoritmo pure-Kotlin mantiene las pruebas en JVM sin depender de Compose UI.
 */
fun resolveControlCenterPlacements(
    tiles: List<ControlCenterTileConfig>,
    columns: Int = CONTROL_CENTER_GRID_COLUMNS
): ControlCenterGridLayout {
    if (tiles.isEmpty() || columns <= 0) {
        return ControlCenterGridLayout(placements = emptyList(), rowCount = 0)
    }

    val occupied = mutableListOf<BooleanArray>()
    val placements = mutableListOf<ControlCenterPlacement>()

    fun ensureRow(rowIndex: Int) {
        while (occupied.size <= rowIndex) {
            occupied.add(BooleanArray(columns))
        }
    }

    fun fitsAt(row: Int, col: Int, colSpan: Int, rowSpan: Int): Boolean {
        if (col + colSpan > columns) return false
        for (r in row until row + rowSpan) {
            ensureRow(r)
            for (c in col until col + colSpan) {
                if (occupied[r][c]) return false
            }
        }
        return true
    }

    fun markOccupied(row: Int, col: Int, colSpan: Int, rowSpan: Int) {
        for (r in row until row + rowSpan) {
            ensureRow(r)
            for (c in col until col + colSpan) {
                occupied[r][c] = true
            }
        }
    }

    var maxRow = 0
    for (tile in tiles) {
        val colSpan = tile.size.colSpan.coerceAtMost(columns)
        val rowSpan = tile.size.rowSpan
        var placed = false
        var row = 0

        while (!placed) {
            for (col in 0..(columns - colSpan)) {
                if (fitsAt(row, col, colSpan, rowSpan)) {
                    markOccupied(row, col, colSpan, rowSpan)
                    placements.add(
                        ControlCenterPlacement(
                            config = tile,
                            column = col,
                            row = row,
                            colSpan = colSpan,
                            rowSpan = rowSpan
                        )
                    )
                    maxRow = maxOf(maxRow, row + rowSpan)
                    placed = true
                    break
                }
            }
            if (!placed) row++
        }
    }

    return ControlCenterGridLayout(placements = placements, rowCount = maxRow)
}
