package com.ixeken.ulama.ui.matches

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.Match
import com.ixeken.ulama.core.model.TemporalFilter
import com.ixeken.ulama.core.util.DateTimeUtils
import com.ixeken.ulama.ui.adaptive.FoldPosture
import com.ixeken.ulama.ui.adaptive.UlamaWindowLayout
import com.ixeken.ulama.ui.components.EmptyFavoritesCard
import com.ixeken.ulama.ui.components.EmptyMatchesCard
import com.ixeken.ulama.ui.components.EmptyMyLeaguesCard
import com.ixeken.ulama.ui.components.MatchesGroupCard
import com.ixeken.ulama.ui.components.RadialKnockoutBracket
import com.ixeken.ulama.ui.components.StandingsTable
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Agrupacion diaria precalculada para evitar formatear fechas durante el desplazamiento vertical.
 */
@Immutable
internal data class DatedMatchGroup(
    val dateKey: String,
    val dateLabel: String,
    val matches: List<Match>,
    val showDateHeader: Boolean = true
)

/**
 * Plan declarativo de distribucion de columnas para tablet y computadora.
 * Determina cuantas columnas reciben partidos y si se dedican paneles independientes
 * a llaves eliminatorias y tabla de posiciones.
 */
@Immutable
internal data class ExpandedPanePlan(
    val matchColumns: Int,
    val showBracketPane: Boolean,
    val showStandingsPane: Boolean
)

/**
 * Divide una lista plana de partidos en [columnCount] columnas contiguas preservando el orden cronologico.
 * Las primeras columnas reciben el excedente cuando el total no es divisible exactamente.
 */
internal fun partitionMatchesIntoColumns(
    matches: List<Match>,
    columnCount: Int
): List<List<Match>> {
    val safeCount = columnCount.coerceAtLeast(1)
    if (matches.isEmpty()) return List(safeCount) { emptyList() }
    if (safeCount == 1) return listOf(matches)

    val baseSize = matches.size / safeCount
    val remainder = matches.size % safeCount
    val result = ArrayList<List<Match>>(safeCount)
    var cursor = 0
    for (col in 0 until safeCount) {
        val count = baseSize + if (col < remainder) 1 else 0
        if (count == 0) {
            result.add(emptyList())
        } else {
            result.add(matches.subList(cursor, cursor + count))
            cursor += count
        }
    }
    return result
}

/**
 * Divide una lista plana de partidos en dos columnas contiguas preservando el orden cronologico.
 * Si solo existe un partido permanece en la columna izquierda para no cruzar el pliegue.
 */
internal fun partitionMatchesForTwoColumns(matches: List<Match>): Pair<List<Match>, List<Match>> {
    val columns = partitionMatchesIntoColumns(matches, columnCount = 2)
    return columns[0] to columns[1]
}

/**
 * Reparte grupos diarios de partidos entre [columnCount] columnas equilibrando el total de encuentros.
 * Cuando todos los partidos pertenecen a una sola fecha con multiples cruces, divide esa jornada
 * entre las columnas disponibles para aprovechar todo el ancho util de Fold, tablet o escritorio.
 */
internal fun partitionDateGroupsIntoColumns(
    groups: List<DatedMatchGroup>,
    columnCount: Int
): List<List<DatedMatchGroup>> {
    val safeCount = columnCount.coerceAtLeast(1)
    if (groups.isEmpty()) return List(safeCount) { emptyList() }
    if (safeCount == 1) return listOf(groups)

    if (groups.size == 1) {
        val single = groups.first()
        if (single.matches.size <= 1) {
            return List(safeCount) { index -> if (index == 0) listOf(single) else emptyList() }
        }
        return partitionMatchesIntoColumns(single.matches, safeCount).map { chunk ->
            if (chunk.isEmpty()) emptyList()
            else listOf(single.copy(matches = chunk, showDateHeader = true))
        }
    }

    val columns = List(safeCount) { mutableListOf<DatedMatchGroup>() }
    val matchCounts = IntArray(safeCount)

    for (group in groups) {
        var targetCol = 0
        for (col in 1 until safeCount) {
            if (matchCounts[col] < matchCounts[targetCol]) {
                targetCol = col
            }
        }
        columns[targetCol].add(group)
        matchCounts[targetCol] += group.matches.size
    }
    return columns
}

/**
 * Reparte grupos diarios de partidos entre dos columnas equilibrando el total de encuentros.
 */
internal fun partitionDateGroupsForTwoColumns(
    groups: List<DatedMatchGroup>
): Pair<List<DatedMatchGroup>, List<DatedMatchGroup>> {
    val columns = partitionDateGroupsIntoColumns(groups, columnCount = 2)
    return columns[0] to columns[1]
}

/**
 * Determina de forma declarativa si una competicion requiere panel secundario de tabla o llaves en Fold.
 * Evita parpadeos durante el arranque progresivo mientras /standings llega en segundo plano.
 */
internal fun leagueUsesFoldSecondaryPane(league: League, uiState: MatchesUiState): Boolean {
    if (league == League.DEBUG) return true
    if (!league.isVirtual && (league.hasStandings || league.knockoutBracketTeams > 0)) return true
    return uiState.standings.isNotEmpty() || uiState.groups.isNotEmpty() || uiState.radialBracket != null
}

/**
 * Resuelve de forma declarativa cuantas columnas reciben partidos y que paneles secundarios se despliegan
 * en tablet y escritorio sin condicionales especificos por liga.
 *
 * Cuando el torneo carece de tabla, eliminatorias o ambas en modo de 3 columnas, las columnas vacantes
 * se sustituyen automaticamente con partidos para aprovechar todo el lienzo horizontal.
 */
internal fun resolveExpandedPanes(
    league: League,
    uiState: MatchesUiState,
    totalColumns: Int
): ExpandedPanePlan {
    val safeColumns = totalColumns.coerceIn(1, 3)
    if (safeColumns == 1) {
        return ExpandedPanePlan(
            matchColumns = 1,
            showBracketPane = false,
            showStandingsPane = false
        )
    }

    val hasBracket = league == League.DEBUG ||
        (!league.isVirtual && league.knockoutBracketTeams > 0) ||
        uiState.radialBracket != null
    val hasStandings = league == League.DEBUG ||
        (!league.isVirtual && league.hasStandings) ||
        uiState.standings.isNotEmpty() ||
        uiState.groups.isNotEmpty()

    return when (safeColumns) {
        2 -> {
            val hasSecondary = hasBracket || hasStandings
            ExpandedPanePlan(
                matchColumns = if (hasSecondary) 1 else 2,
                showBracketPane = hasBracket,
                showStandingsPane = hasStandings
            )
        }
        else -> {
            val secondaryCount = (if (hasBracket) 1 else 0) + (if (hasStandings) 1 else 0)
            ExpandedPanePlan(
                matchColumns = (3 - secondaryCount).coerceIn(1, 3),
                showBracketPane = hasBracket,
                showStandingsPane = hasStandings
            )
        }
    }
}

/**
 * Contenido desplazable verticalmente para una pestana temporal en formato compacto de una columna.
 * Aisla su propio LazyListState por pestana y comparte las secciones de partidos, llaves y tabla.
 */
@Composable
internal fun MatchesCompactPageContent(
    league: League,
    pageFilter: TemporalFilter,
    matches: List<Match>,
    uiState: MatchesUiState,
    horizontalContentPadding: Dp,
    bottomContentPadding: Dp,
    onMatchClick: (Match) -> Unit,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit
) {
    val bracketTitle = stringResource(league.bracketTitleRes)
    val groupedMatches = rememberGroupedMatches(matches = matches, pageFilter = pageFilter)

    LazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
        contentPadding = PaddingValues(
            start = horizontalContentPadding,
            end = horizontalContentPadding,
            top = UlamaTheme.spacing.listTopPadding,
            bottom = UlamaTheme.spacing.listBottomPadding + bottomContentPadding
        )
    ) {
        matchCardsSection(
            league = league,
            pageFilter = pageFilter,
            matches = matches,
            groupedMatches = groupedMatches,
            uiState = uiState,
            onMatchClick = onMatchClick,
            onManageFavorites = onManageFavorites,
            onManageMyLeagues = onManageMyLeagues
        )

        standingsAndBracketSection(
            league = league,
            uiState = uiState,
            bracketTitle = bracketTitle
        )
    }
}

/**
 * Contenedor adaptativo de dos paneles para Fold desplegado.
 * Cuando la competicion dispone de tabla o llaves, fija el panel derecho fuera del HorizontalPager
 * para permitir scroll y navegacion de fechas independientes. Cuando la competicion carece de tabla
 * y eliminatorias (Mis equipos, Mis ligas o Amistosos), los partidos ocupan ambas columnas del pliegue.
 */
@Composable
internal fun MatchesFoldDualPaneContent(
    league: League,
    uiState: MatchesUiState,
    foldPosture: FoldPosture,
    pagerState: PagerState,
    pagerSnapSpec: AnimationSpec<Float>,
    outerHorizontalPadding: Dp,
    onMatchClick: (Match) -> Unit,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit,
    bottomContentPadding: Dp = UlamaTheme.spacing.none,
    modifier: Modifier = Modifier
) {
    val usesSecondaryPane = leagueUsesFoldSecondaryPane(league, uiState)

    if (usesSecondaryPane) {
        Row(modifier = modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 0,
                key = { TemporalFilter.entries[it].name },
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = pagerSnapSpec
                ),
                modifier = Modifier
                    .width(foldPosture.leftPaneWidth)
                    .fillMaxHeight()
            ) { page ->
                val pageFilter = TemporalFilter.entries[page]
                val pageMatches = uiState.matchesByFilter[pageFilter]
                    ?: if (pageFilter == uiState.selectedFilter) uiState.matches else emptyList()

                MatchesOnlyPane(
                    league = league,
                    pageFilter = pageFilter,
                    matches = pageMatches,
                    uiState = uiState,
                    startPadding = outerHorizontalPadding,
                    endPadding = UlamaTheme.spacing.none,
                    bottomContentPadding = bottomContentPadding,
                    onMatchClick = onMatchClick,
                    onManageFavorites = onManageFavorites,
                    onManageMyLeagues = onManageMyLeagues
                )
            }

            Spacer(modifier = Modifier.width(foldPosture.hingeGutter))

            StandingsAndBracketPane(
                league = league,
                uiState = uiState,
                startPadding = UlamaTheme.spacing.none,
                endPadding = outerHorizontalPadding,
                bottomContentPadding = bottomContentPadding,
                modifier = Modifier
                    .width(foldPosture.rightPaneWidth)
                    .fillMaxHeight()
            )
        }
    } else {
        val leftColumnWidth = (foldPosture.leftPaneWidth - outerHorizontalPadding).coerceAtLeast(0.dp)
        val rightColumnWidth = (foldPosture.rightPaneWidth - outerHorizontalPadding).coerceAtLeast(0.dp)
        val foldColumnWidths = remember(leftColumnWidth, rightColumnWidth) {
            listOf(leftColumnWidth, rightColumnWidth)
        }

        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            key = { TemporalFilter.entries[it].name },
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                snapAnimationSpec = pagerSnapSpec
            ),
            modifier = modifier.fillMaxSize()
        ) { page ->
            val pageFilter = TemporalFilter.entries[page]
            val pageMatches = uiState.matchesByFilter[pageFilter]
                ?: if (pageFilter == uiState.selectedFilter) uiState.matches else emptyList()

            MultiColumnMatchesPane(
                league = league,
                pageFilter = pageFilter,
                matches = pageMatches,
                uiState = uiState,
                columnWidths = foldColumnWidths,
                columnGap = foldPosture.hingeGutter,
                startPadding = outerHorizontalPadding,
                endPadding = outerHorizontalPadding,
                bottomContentPadding = bottomContentPadding,
                onMatchClick = onMatchClick,
                onManageFavorites = onManageFavorites,
                onManageMyLeagues = onManageMyLeagues
            )
        }
    }
}

/**
 * Contenedor adaptativo multipanel para tablet y computadora acompañado del riel izquierdo.
 * En 3 columnas dedica paneles independientes a Partidos, Llaves Eliminatorias y Tabla de Posiciones,
 * sustituyendo automaticamente cualquier panel ausente por columnas adicionales de partidos.
 * En 2 columnas (tablet vertical o ventana dividida) conserva la ergonomia dual-pane con scroll independiente.
 */
@Composable
internal fun MatchesExpandedMultiPaneContent(
    league: League,
    uiState: MatchesUiState,
    windowLayout: UlamaWindowLayout,
    pagerState: PagerState,
    pagerSnapSpec: AnimationSpec<Float>,
    bottomContentPadding: Dp,
    onMatchClick: (Match) -> Unit,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalColumns = windowLayout.paneCount.coerceIn(1, 3)
    val paneGap = windowLayout.paneGap
    val plan = remember(
        league,
        uiState.standings.isNotEmpty(),
        uiState.groups.isNotEmpty(),
        uiState.radialBracket != null,
        totalColumns
    ) {
        resolveExpandedPanes(league = league, uiState = uiState, totalColumns = totalColumns)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        when (totalColumns) {
            1 -> {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 0,
                    key = { TemporalFilter.entries[it].name },
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = pagerState,
                        snapAnimationSpec = pagerSnapSpec
                    ),
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val pageFilter = TemporalFilter.entries[page]
                    val pageMatches = uiState.matchesByFilter[pageFilter]
                        ?: if (pageFilter == uiState.selectedFilter) uiState.matches else emptyList()

                    MatchesCompactPageContent(
                        league = league,
                        pageFilter = pageFilter,
                        matches = pageMatches,
                        uiState = uiState,
                        horizontalContentPadding = UlamaTheme.spacing.none,
                        bottomContentPadding = bottomContentPadding,
                        onMatchClick = onMatchClick,
                        onManageFavorites = onManageFavorites,
                        onManageMyLeagues = onManageMyLeagues
                    )
                }
            }

            2 -> {
                val colWidth = ((maxWidth - paneGap) / 2f).coerceAtLeast(0.dp)
                val hasSecondary = plan.showBracketPane || plan.showStandingsPane

                if (hasSecondary) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = 0,
                            key = { TemporalFilter.entries[it].name },
                            flingBehavior = PagerDefaults.flingBehavior(
                                state = pagerState,
                                snapAnimationSpec = pagerSnapSpec
                            ),
                            modifier = Modifier
                                .width(colWidth)
                                .fillMaxHeight()
                        ) { page ->
                            val pageFilter = TemporalFilter.entries[page]
                            val pageMatches = uiState.matchesByFilter[pageFilter]
                                ?: if (pageFilter == uiState.selectedFilter) uiState.matches else emptyList()

                            MatchesOnlyPane(
                                league = league,
                                pageFilter = pageFilter,
                                matches = pageMatches,
                                uiState = uiState,
                                startPadding = UlamaTheme.spacing.none,
                                endPadding = UlamaTheme.spacing.none,
                                bottomContentPadding = bottomContentPadding,
                                onMatchClick = onMatchClick,
                                onManageFavorites = onManageFavorites,
                                onManageMyLeagues = onManageMyLeagues
                            )
                        }

                        Spacer(modifier = Modifier.width(paneGap))

                        StandingsAndBracketPane(
                            league = league,
                            uiState = uiState,
                            startPadding = UlamaTheme.spacing.none,
                            endPadding = UlamaTheme.spacing.none,
                            bottomContentPadding = bottomContentPadding,
                            modifier = Modifier
                                .width(colWidth)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    val columnWidths = remember(colWidth) { listOf(colWidth, colWidth) }
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 0,
                        key = { TemporalFilter.entries[it].name },
                        flingBehavior = PagerDefaults.flingBehavior(
                            state = pagerState,
                            snapAnimationSpec = pagerSnapSpec
                        ),
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val pageFilter = TemporalFilter.entries[page]
                        val pageMatches = uiState.matchesByFilter[pageFilter]
                            ?: if (pageFilter == uiState.selectedFilter) uiState.matches else emptyList()

                        MultiColumnMatchesPane(
                            league = league,
                            pageFilter = pageFilter,
                            matches = pageMatches,
                            uiState = uiState,
                            columnWidths = columnWidths,
                            columnGap = paneGap,
                            startPadding = UlamaTheme.spacing.none,
                            endPadding = UlamaTheme.spacing.none,
                            bottomContentPadding = bottomContentPadding,
                            onMatchClick = onMatchClick,
                            onManageFavorites = onManageFavorites,
                            onManageMyLeagues = onManageMyLeagues
                        )
                    }
                }
            }

            else -> {
                // Calculamos el ancho exacto por columna para que 1, 2 o 3 columnas de partidos
                // mantengan el mismo calibre que las columnas de Llaves y Tabla sin saltos visuales.
                val colWidth = ((maxWidth - paneGap * 2) / 3f).coerceAtLeast(0.dp)
                val matchesAreaWidth = colWidth * plan.matchColumns + paneGap * (plan.matchColumns - 1)
                val matchColumnWidths = remember(colWidth, plan.matchColumns) {
                    List(plan.matchColumns) { colWidth }
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 0,
                        key = { TemporalFilter.entries[it].name },
                        flingBehavior = PagerDefaults.flingBehavior(
                            state = pagerState,
                            snapAnimationSpec = pagerSnapSpec
                        ),
                        modifier = Modifier
                            .width(matchesAreaWidth)
                            .fillMaxHeight()
                    ) { page ->
                        val pageFilter = TemporalFilter.entries[page]
                        val pageMatches = uiState.matchesByFilter[pageFilter]
                            ?: if (pageFilter == uiState.selectedFilter) uiState.matches else emptyList()

                        if (plan.matchColumns == 1) {
                            MatchesOnlyPane(
                                league = league,
                                pageFilter = pageFilter,
                                matches = pageMatches,
                                uiState = uiState,
                                startPadding = UlamaTheme.spacing.none,
                                endPadding = UlamaTheme.spacing.none,
                                bottomContentPadding = bottomContentPadding,
                                onMatchClick = onMatchClick,
                                onManageFavorites = onManageFavorites,
                                onManageMyLeagues = onManageMyLeagues
                            )
                        } else {
                            MultiColumnMatchesPane(
                                league = league,
                                pageFilter = pageFilter,
                                matches = pageMatches,
                                uiState = uiState,
                                columnWidths = matchColumnWidths,
                                columnGap = paneGap,
                                startPadding = UlamaTheme.spacing.none,
                                endPadding = UlamaTheme.spacing.none,
                                bottomContentPadding = bottomContentPadding,
                                onMatchClick = onMatchClick,
                                onManageFavorites = onManageFavorites,
                                onManageMyLeagues = onManageMyLeagues
                            )
                        }
                    }

                    if (plan.showBracketPane) {
                        Spacer(modifier = Modifier.width(paneGap))

                        BracketOnlyPane(
                            league = league,
                            uiState = uiState,
                            bottomContentPadding = bottomContentPadding,
                            modifier = Modifier
                                .width(colWidth)
                                .fillMaxHeight()
                        )
                    }

                    if (plan.showStandingsPane) {
                        Spacer(modifier = Modifier.width(paneGap))

                        StandingsOnlyPane(
                            league = league,
                            uiState = uiState,
                            bottomContentPadding = bottomContentPadding,
                            modifier = Modifier
                                .width(colWidth)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchesOnlyPane(
    league: League,
    pageFilter: TemporalFilter,
    matches: List<Match>,
    uiState: MatchesUiState,
    startPadding: Dp,
    endPadding: Dp,
    bottomContentPadding: Dp,
    onMatchClick: (Match) -> Unit,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit
) {
    val groupedMatches = rememberGroupedMatches(matches = matches, pageFilter = pageFilter)

    LazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
        contentPadding = PaddingValues(
            start = startPadding,
            end = endPadding,
            top = UlamaTheme.spacing.listTopPadding,
            bottom = UlamaTheme.spacing.listBottomPadding + bottomContentPadding
        )
    ) {
        matchCardsSection(
            league = league,
            pageFilter = pageFilter,
            matches = matches,
            groupedMatches = groupedMatches,
            uiState = uiState,
            onMatchClick = onMatchClick,
            onManageFavorites = onManageFavorites,
            onManageMyLeagues = onManageMyLeagues
        )
    }
}

@Composable
private fun StandingsAndBracketPane(
    league: League,
    uiState: MatchesUiState,
    startPadding: Dp,
    endPadding: Dp,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val bracketTitle = stringResource(league.bracketTitleRes)
    val listState = rememberLazyListState()
    val hasActiveTopBracket = league != League.DEBUG && uiState.radialBracket?.hasAnyScheduledMatch == true

    // Si las llaves eliminatorias llegan despues de la tabla mientras el usuario aun no ha hecho scroll,
    // anclamos al inicio para que el cuadro aparezca visible arriba de la tabla.
    LaunchedEffect(league, hasActiveTopBracket) {
        if (hasActiveTopBracket && listState.firstVisibleItemIndex <= 1 && listState.firstVisibleItemScrollOffset == 0) {
            listState.scrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
        contentPadding = PaddingValues(
            start = startPadding,
            end = endPadding,
            top = UlamaTheme.spacing.listTopPadding,
            bottom = UlamaTheme.spacing.listBottomPadding + bottomContentPadding
        )
    ) {
        standingsAndBracketSection(
            league = league,
            uiState = uiState,
            bracketTitle = bracketTitle
        )
    }
}

/**
 * Panel dedicado para llaves eliminatorias en formato de 3 columnas.
 * Centra verticalmente el cuadro cuando cabe en la altura disponible y permite scroll natural
 * en cuadros extensos de 32 equipos o en la coleccion de pruebas Debug.
 */
@Composable
private fun BracketOnlyPane(
    league: League,
    uiState: MatchesUiState,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val bracketTitle = stringResource(league.bracketTitleRes)

    LazyColumn(
        state = rememberLazyListState(),
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing, Alignment.CenterVertically),
        contentPadding = PaddingValues(
            top = UlamaTheme.spacing.listTopPadding,
            bottom = UlamaTheme.spacing.listBottomPadding + bottomContentPadding
        )
    ) {
        bracketOnlySection(
            league = league,
            uiState = uiState,
            bracketTitle = bracketTitle
        )
    }
}

/**
 * Panel dedicado para tabla general y tablas de grupos en formato de 3 columnas.
 */
@Composable
private fun StandingsOnlyPane(
    league: League,
    uiState: MatchesUiState,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        state = rememberLazyListState(),
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
        contentPadding = PaddingValues(
            top = UlamaTheme.spacing.listTopPadding,
            bottom = UlamaTheme.spacing.listBottomPadding + bottomContentPadding
        )
    ) {
        standingsOnlySection(
            league = league,
            uiState = uiState
        )
    }
}

/**
 * Distribuye los partidos en 2 o 3 columnas con anchos exactos y separacion uniforme.
 * Compartido entre Fold (alrededor de la bisagra) y tablet o computadora (2 o 3 columnas iguales).
 */
@Composable
private fun MultiColumnMatchesPane(
    league: League,
    pageFilter: TemporalFilter,
    matches: List<Match>,
    uiState: MatchesUiState,
    columnWidths: List<Dp>,
    columnGap: Dp,
    startPadding: Dp,
    endPadding: Dp,
    bottomContentPadding: Dp,
    onMatchClick: (Match) -> Unit,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit
) {
    val columnCount = columnWidths.size.coerceAtLeast(1)
    val isGroupedFilter = pageFilter == TemporalFilter.PAST || pageFilter == TemporalFilter.UPCOMING
    val groupedMatches = rememberGroupedMatches(matches = matches, pageFilter = pageFilter)

    LazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
        contentPadding = PaddingValues(
            start = startPadding,
            end = endPadding,
            top = UlamaTheme.spacing.listTopPadding,
            bottom = UlamaTheme.spacing.listBottomPadding + bottomContentPadding
        )
    ) {
        if (matches.isEmpty()) {
            item(key = "multi_col_empty_matches_card", contentType = "empty_matches_card") {
                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.widthIn(max = UlamaTheme.dimensions.maxContentWidth)) {
                        EmptyMatchesSectionCard(
                            league = league,
                            pageFilter = pageFilter,
                            uiState = uiState,
                            onManageFavorites = onManageFavorites,
                            onManageMyLeagues = onManageMyLeagues
                        )
                    }
                }
            }
        } else if (isGroupedFilter) {
            item(key = "multi_col_${columnCount}_grouped_${pageFilter.name}", contentType = "multi_col_grouped") {
                val columnGroups = remember(groupedMatches, columnCount) {
                    partitionDateGroupsIntoColumns(groupedMatches, columnCount)
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    columnGroups.forEachIndexed { index, groupsForColumn ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.width(columnGap))
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
                            modifier = Modifier.width(columnWidths[index])
                        ) {
                            groupsForColumn.forEach { group ->
                                DatedMatchesColumnBlock(
                                    group = group,
                                    showLeagueBadge = league.isVirtual,
                                    onMatchClick = onMatchClick
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item(key = "multi_col_${columnCount}_flat_${pageFilter.name}", contentType = "multi_col_flat") {
                val columnMatches = remember(matches, columnCount) {
                    partitionMatchesIntoColumns(matches, columnCount)
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    columnMatches.forEachIndexed { index, matchesForColumn ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.width(columnGap))
                        }
                        Box(modifier = Modifier.width(columnWidths[index])) {
                            if (matchesForColumn.isNotEmpty()) {
                                MatchesGroupCard(
                                    matches = matchesForColumn,
                                    onMatchClick = onMatchClick,
                                    showLeagueBadge = league.isVirtual
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DatedMatchesColumnBlock(
    group: DatedMatchGroup,
    showLeagueBadge: Boolean,
    onMatchClick: (Match) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall)) {
        if (group.showDateHeader) {
            MatchDateHeaderText(dateLabel = group.dateLabel)
        }
        MatchesGroupCard(
            matches = group.matches,
            onMatchClick = onMatchClick,
            showLeagueBadge = showLeagueBadge
        )
    }
}

@Composable
private fun rememberGroupedMatches(
    matches: List<Match>,
    pageFilter: TemporalFilter
): List<DatedMatchGroup> {
    val isGroupedFilter = pageFilter == TemporalFilter.PAST || pageFilter == TemporalFilter.UPCOMING
    return remember(matches, isGroupedFilter) {
        if (isGroupedFilter) {
            matches
                .groupBy { match -> DateTimeUtils.getLocalDateKey(match.dateUtc) }
                .map { (dateKey, dayMatches) ->
                    val dateLabel = DateTimeUtils.formatDateHeader(
                        dayMatches.firstOrNull()?.dateUtc ?: dateKey
                    )
                    DatedMatchGroup(
                        dateKey = dateKey,
                        dateLabel = dateLabel,
                        matches = dayMatches
                    )
                }
        } else {
            emptyList()
        }
    }
}

private fun LazyListScope.matchCardsSection(
    league: League,
    pageFilter: TemporalFilter,
    matches: List<Match>,
    groupedMatches: List<DatedMatchGroup>,
    uiState: MatchesUiState,
    onMatchClick: (Match) -> Unit,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit
) {
    val isGroupedFilter = pageFilter == TemporalFilter.PAST || pageFilter == TemporalFilter.UPCOMING

    if (matches.isEmpty()) {
        item(key = "empty_matches_card", contentType = "empty_matches_card") {
            EmptyMatchesSectionCard(
                league = league,
                pageFilter = pageFilter,
                uiState = uiState,
                onManageFavorites = onManageFavorites,
                onManageMyLeagues = onManageMyLeagues
            )
        }
    } else if (isGroupedFilter) {
        groupedMatches.forEach { group ->
            item(key = "date_header_${group.dateKey}", contentType = "date_header") {
                MatchDateHeaderText(dateLabel = group.dateLabel)
            }
            item(key = "matches_group_${group.dateKey}", contentType = "matches_group_card") {
                MatchesGroupCard(
                    matches = group.matches,
                    onMatchClick = onMatchClick,
                    showLeagueBadge = league.isVirtual
                )
            }
        }
    } else {
        item(key = "matches_group_card", contentType = "matches_group_card") {
            MatchesGroupCard(
                matches = matches,
                onMatchClick = onMatchClick,
                showLeagueBadge = league.isVirtual
            )
        }
    }
}

private fun LazyListScope.standingsOnlySection(
    league: League,
    uiState: MatchesUiState
) {
    if (uiState.standings.isNotEmpty()) {
        item(key = "standings_table", contentType = "standings_table") {
            StandingsTable(
                standings = uiState.standings,
                cutoffs = league.tableCutoffs,
                legend = league.tableLegend
            )
        }
    }

    if (uiState.groups.isNotEmpty()) {
        items(
            items = uiState.groups,
            key = { group -> "group_${group.name}" },
            contentType = { "group_standings" }
        ) { group ->
            val groupTitle = if (group.name.length <= 4) {
                stringResource(R.string.group_table_title_format, group.name)
            } else {
                group.name
            }
            StandingsTable(
                standings = group.standings,
                title = groupTitle,
                cutoffs = group.cutoffs,
                legend = group.legend
            )
        }
    }
}

private fun LazyListScope.bracketOnlySection(
    league: League,
    uiState: MatchesUiState,
    bracketTitle: String
) {
    val isDebug = league == League.DEBUG
    val bracket = uiState.radialBracket

    if (!isDebug && bracket != null) {
        item(key = "radial_bracket_dedicated", contentType = "radial_bracket") {
            RadialKnockoutBracket(
                tree = bracket,
                title = bracketTitle
            )
        }
    }

    if (isDebug) {
        debugBracketsSection(uiState = uiState)
    }
}

private fun LazyListScope.standingsAndBracketSection(
    league: League,
    uiState: MatchesUiState,
    bracketTitle: String
) {
    val isDebug = league == League.DEBUG
    val bracket = uiState.radialBracket

    // Si la competicion real tiene cruces programados en ESPN, el cuadro de eliminatorias
    // se posiciona prioritariamente arriba de la tabla general y los grupos.
    if (!isDebug && bracket != null && bracket.hasAnyScheduledMatch) {
        item(key = "radial_bracket_active", contentType = "radial_bracket") {
            RadialKnockoutBracket(
                tree = bracket,
                title = bracketTitle
            )
        }
    }

    standingsOnlySection(league = league, uiState = uiState)

    // Si la competicion real no tiene cruces programados aun, el cuadro vacio
    // se despliega al pie de la tabla y los grupos en espera de clasificados oficiales.
    if (!isDebug && bracket != null && !bracket.hasAnyScheduledMatch) {
        item(key = "radial_bracket_empty_wait", contentType = "radial_bracket") {
            RadialKnockoutBracket(
                tree = bracket,
                title = bracketTitle
            )
        }
    }

    // En modo DEBUG se exponen los cuadros de desarrollo secuenciales
    if (isDebug) {
        debugBracketsSection(uiState = uiState)
    }
}

private fun LazyListScope.debugBracketsSection(uiState: MatchesUiState) {
    uiState.radialBracket32?.let { bracket32 ->
        item(key = "radial_bracket_32", contentType = "radial_bracket") {
            RadialKnockoutBracket(
                tree = bracket32,
                title = stringResource(R.string.title_radial_bracket_32)
            )
        }
    }
    uiState.radialBracket?.let { b ->
        item(key = "radial_bracket_completed", contentType = "radial_bracket") {
            RadialKnockoutBracket(
                tree = b,
                title = stringResource(R.string.title_radial_bracket_completed)
            )
        }
    }
    uiState.radialBracketSemis?.let { bracketSemis ->
        item(key = "radial_bracket_semis", contentType = "radial_bracket") {
            RadialKnockoutBracket(
                tree = bracketSemis,
                title = stringResource(R.string.title_radial_bracket_semis)
            )
        }
    }
    uiState.radialBracketEmpty?.let { bracketEmpty ->
        item(key = "radial_bracket_empty", contentType = "radial_bracket") {
            RadialKnockoutBracket(
                tree = bracketEmpty,
                title = stringResource(R.string.title_radial_bracket_empty)
            )
        }
    }
}

@Composable
private fun EmptyMatchesSectionCard(
    league: League,
    pageFilter: TemporalFilter,
    uiState: MatchesUiState,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit
) {
    when {
        league == League.FAVORITES && uiState.favoriteTeamIds.isEmpty() -> {
            EmptyFavoritesCard(onManageFavorites = onManageFavorites)
        }
        league == League.MY_LEAGUES && uiState.myLeagueCodes.isEmpty() -> {
            EmptyMyLeaguesCard(onManageMyLeagues = onManageMyLeagues)
        }
        else -> {
            EmptyMatchesCard(filter = pageFilter)
        }
    }
}

@Composable
private fun MatchDateHeaderText(dateLabel: String) {
    Text(
        text = dateLabel,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = UlamaTheme.spacing.medium,
                top = UlamaTheme.spacing.small,
                bottom = UlamaTheme.spacing.extraSmall
            )
    )
}
