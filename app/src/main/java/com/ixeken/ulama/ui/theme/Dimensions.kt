package com.ixeken.ulama.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Nivel 1: Tokens primitivos de dimensiones escalares y tamanos de componentes.
 */
val DimNone: Dp = 0.dp
val DimBorderThin: Dp = 1.dp
val DimIconSmall: Dp = 14.dp
val DimIconMedium: Dp = 20.dp
val DimIconNormal: Dp = 24.dp
val DimCrestSmall: Dp = 20.dp
val DimCrestNormal: Dp = 48.dp
val DimTouchTarget: Dp = 48.dp
val DimMaxContentWidth: Dp = 600.dp
val DimTeamNameHeight: Dp = 36.dp
val DimTableRankWidth: Dp = 22.dp
val DimTableGpWidth: Dp = 26.dp
val DimTableStatWidth: Dp = 22.dp
val DimTableGdWidth: Dp = 32.dp
val DimTablePtsWidth: Dp = 30.dp
val DimTopBarLogo: Dp = 44.dp
val DimPullToRefreshThreshold: Dp = 80.dp
val DimDisciplineCardWidth: Dp = 8.dp
val DimDisciplineCardHeight: Dp = 11.dp
val DimDisciplineCardBorder: Dp = 1.5.dp
val DimWorldMapHeight: Dp = 172.dp
val DimLeagueLogoList: Dp = 28.dp
val DimLeagueRowMinHeight: Dp = 56.dp
val DimLeagueActionMinWidth: Dp = 88.dp
val DimTeamGridCrest: Dp = 44.dp
val DimTeamGridCellMin: Dp = 152.dp
val DimPagerDotSize: Dp = 4.dp
val DimPagerActiveDotWidth: Dp = 12.dp
val DimPillSwipeThreshold: Dp = 28.dp
val DimPillMaxDragOffset: Dp = 36.dp
val DimShootoutMarkerSize: Dp = 22.dp
val DimFoldMinHeight: Dp = 480.dp
val DimFoldMinPaneWidth: Dp = 260.dp
val DimFoldTemporalTabsMaxWidth: Dp = 288.dp
val DimFoldLeaguePillMinWidth: Dp = 88.dp
val DimFoldLeaguePillMaxWidth: Dp = 148.dp
val DimFoldBottomBarMinHeight: Dp = 64.dp
val DimExpandedRailWidth: Dp = 92.dp
val DimCompactRailWidth: Dp = 64.dp
val DimExpandedThreePaneMinWidth: Dp = 840.dp
val DimMaxExpandedContentWidth: Dp = 1800.dp
val DimSettingsListPaneWidth: Dp = 340.dp
val DimControlCenterTileHeight: Dp = 60.dp
val DimControlCenterDragHandleWidth: Dp = 32.dp
val DimControlCenterDragHandleHeight: Dp = 4.dp
val DimControlCenterPeekFallbackHeight: Dp = 116.dp
val DimControlCenterSidePanelWidth: Dp = 320.dp
val DimControlCenterSidePanelWideWidth: Dp = 360.dp
val DimControlCenterCellHeight: Dp = 64.dp
val DimControlCenterRemoveBadgeSize: Dp = 22.dp
val DimControlCenterResizeHandleStroke: Dp = 3.dp
val DimPaletteSwatchTouchSize: Dp = 48.dp
val DimPaletteSwatchFrameSize: Dp = 44.dp
val DimPaletteSwatchCanvasSize: Dp = 36.dp
val DimPaletteSwatchCheckSize: Dp = 18.dp
val DimPaletteSwatchStrokeWidth: Dp = 2.dp
val DimPaletteSwatchInnerPadding: Dp = 2.dp
val DimSettingsIconBadgeSize: Dp = 40.dp

/**
 * Nivel 2: Tokens semanticos de dimensiones para componentes de UI.
 */
@Immutable
data class UlamaDimensions(
    val borderThin: Dp = DimBorderThin,
    val iconSmall: Dp = DimIconSmall,
    val iconMedium: Dp = DimIconMedium,
    val iconNormal: Dp = DimIconNormal,
    val crestSmall: Dp = DimCrestSmall,
    val crestNormal: Dp = DimCrestNormal,
    val minTouchTarget: Dp = DimTouchTarget,
    val maxContentWidth: Dp = DimMaxContentWidth,
    val teamNameBoxHeight: Dp = DimTeamNameHeight,
    val tableRankWidth: Dp = DimTableRankWidth,
    val tableGpWidth: Dp = DimTableGpWidth,
    val tableStatWidth: Dp = DimTableStatWidth,
    val tableGdWidth: Dp = DimTableGdWidth,
    val tablePtsWidth: Dp = DimTablePtsWidth,
    val topBarLogo: Dp = DimTopBarLogo,
    val pullToRefreshThreshold: Dp = DimPullToRefreshThreshold,
    val disciplineCardWidth: Dp = DimDisciplineCardWidth,
    val disciplineCardHeight: Dp = DimDisciplineCardHeight,
    val disciplineCardBorder: Dp = DimDisciplineCardBorder,
    val worldMapHeight: Dp = DimWorldMapHeight,
    val leagueLogoList: Dp = DimLeagueLogoList,
    val leagueRowMinHeight: Dp = DimLeagueRowMinHeight,
    val leagueActionMinWidth: Dp = DimLeagueActionMinWidth,
    val teamGridCrest: Dp = DimTeamGridCrest,
    val teamGridCellMin: Dp = DimTeamGridCellMin,
    val pagerDotSize: Dp = DimPagerDotSize,
    val pagerActiveDotWidth: Dp = DimPagerActiveDotWidth,
    val pillSwipeThreshold: Dp = DimPillSwipeThreshold,
    val pillMaxDragOffset: Dp = DimPillMaxDragOffset,
    val shootoutMarkerSize: Dp = DimShootoutMarkerSize,
    val foldMinHeight: Dp = DimFoldMinHeight,
    val foldMinPaneWidth: Dp = DimFoldMinPaneWidth,
    val foldTemporalTabsMaxWidth: Dp = DimFoldTemporalTabsMaxWidth,
    val foldLeaguePillMinWidth: Dp = DimFoldLeaguePillMinWidth,
    val foldLeaguePillMaxWidth: Dp = DimFoldLeaguePillMaxWidth,
    val foldBottomBarMinHeight: Dp = DimFoldBottomBarMinHeight,
    val expandedRailWidth: Dp = DimExpandedRailWidth,
    val compactRailWidth: Dp = DimCompactRailWidth,
    val expandedThreePaneMinWidth: Dp = DimExpandedThreePaneMinWidth,
    val maxExpandedContentWidth: Dp = DimMaxExpandedContentWidth,
    val settingsListPaneWidth: Dp = DimSettingsListPaneWidth,
    val controlCenterTileHeight: Dp = DimControlCenterTileHeight,
    val controlCenterDragHandleWidth: Dp = DimControlCenterDragHandleWidth,
    val controlCenterDragHandleHeight: Dp = DimControlCenterDragHandleHeight,
    val controlCenterPeekFallbackHeight: Dp = DimControlCenterPeekFallbackHeight,
    val controlCenterSidePanelWidth: Dp = DimControlCenterSidePanelWidth,
    val controlCenterSidePanelWideWidth: Dp = DimControlCenterSidePanelWideWidth,
    val controlCenterCellHeight: Dp = DimControlCenterCellHeight,
    val controlCenterRemoveBadgeSize: Dp = DimControlCenterRemoveBadgeSize,
    val controlCenterResizeHandleStroke: Dp = DimControlCenterResizeHandleStroke,
    val paletteSwatchTouchSize: Dp = DimPaletteSwatchTouchSize,
    val paletteSwatchFrameSize: Dp = DimPaletteSwatchFrameSize,
    val paletteSwatchCanvasSize: Dp = DimPaletteSwatchCanvasSize,
    val paletteSwatchCheckSize: Dp = DimPaletteSwatchCheckSize,
    val paletteSwatchStrokeWidth: Dp = DimPaletteSwatchStrokeWidth,
    val paletteSwatchInnerPadding: Dp = DimPaletteSwatchInnerPadding,
    val settingsIconBadgeSize: Dp = DimSettingsIconBadgeSize
)

val LocalUlamaDimensions = staticCompositionLocalOf { UlamaDimensions() }
