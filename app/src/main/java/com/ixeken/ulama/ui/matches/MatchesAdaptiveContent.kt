package com.ixeken.ulama.ui.matches

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.animation.core.AnimationSpec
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
 * Divide una lista plana de partidos en dos columnas contiguas preservando el orden cronologico.
 * Si solo existe un partido permanece en la columna izquierda para no cruzar el pliegue.
 */
internal fun partitionMatchesForTwoColumns(matches: List<Match>): Pair<List<Match>, List<Match>> {
    if (matches.size <= 1) return matches to emptyList()
    val splitIndex = (matches.size + 1) / 2
    return matches.subList(0, splitIndex) to matches.subList(splitIndex, matches.size)
}

/**
 * Reparte grupos diarios de partidos entre dos columnas equilibrando el total de encuentros.
 * Cuando todos los partidos pertenecen a una sola fecha con al menos dos cruces, divide esa
 * jornada entre ambas columnas para aprovechar todo el ancho util del Fold.
 */
internal fun partitionDateGroupsForTwoColumns(
    groups: List<DatedMatchGroup>
): Pair<List<DatedMatchGroup>, List<DatedMatchGroup>> {
    if (groups.isEmpty()) return emptyList<DatedMatchGroup>() to emptyList()
    if (groups.size == 1) {
        val single = groups.first()
        if (single.matches.size <= 1) return listOf(single) to emptyList()
        val (leftMatches, rightMatches) = partitionMatchesForTwoColumns(single.matches)
        return listOf(single.copy(matches = leftMatches)) to
            listOf(single.copy(matches = rightMatches, showDateHeader = true))
    }

    val left = mutableListOf<DatedMatchGroup>()
    val right = mutableListOf<DatedMatchGroup>()
    var leftCount = 0
    var rightCount = 0

    for (group in groups) {
        if (leftCount <= rightCount) {
            left.add(group)
            leftCount += group.matches.size
        } else {
            right.add(group)
            rightCount += group.matches.size
        }
    }
    return left to right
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
                modifier = Modifier
                    .width(foldPosture.rightPaneWidth)
                    .fillMaxHeight()
            )
        }
    } else {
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

            TwoColumnMatchesPane(
                league = league,
                pageFilter = pageFilter,
                matches = pageMatches,
                uiState = uiState,
                foldPosture = foldPosture,
                outerHorizontalPadding = outerHorizontalPadding,
                onMatchClick = onMatchClick,
                onManageFavorites = onManageFavorites,
                onManageMyLeagues = onManageMyLeagues
            )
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
            bottom = UlamaTheme.spacing.listBottomPadding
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
            bottom = UlamaTheme.spacing.listBottomPadding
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
 * Distribuye los partidos en dos columnas respetando el canal central del pliegue
 * para competiciones sin tabla ni llaves eliminatorias.
 */
@Composable
private fun TwoColumnMatchesPane(
    league: League,
    pageFilter: TemporalFilter,
    matches: List<Match>,
    uiState: MatchesUiState,
    foldPosture: FoldPosture,
    outerHorizontalPadding: Dp,
    onMatchClick: (Match) -> Unit,
    onManageFavorites: () -> Unit,
    onManageMyLeagues: () -> Unit
) {
    val isGroupedFilter = pageFilter == TemporalFilter.PAST || pageFilter == TemporalFilter.UPCOMING
    val groupedMatches = rememberGroupedMatches(matches = matches, pageFilter = pageFilter)
    val leftColumnWidth = (foldPosture.leftPaneWidth - outerHorizontalPadding).coerceAtLeast(0.dp)
    val rightColumnWidth = (foldPosture.rightPaneWidth - outerHorizontalPadding).coerceAtLeast(0.dp)

    LazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
        contentPadding = PaddingValues(
            start = outerHorizontalPadding,
            end = outerHorizontalPadding,
            top = UlamaTheme.spacing.listTopPadding,
            bottom = UlamaTheme.spacing.listBottomPadding
        )
    ) {
        if (matches.isEmpty()) {
            item(key = "fold_empty_matches_card", contentType = "empty_matches_card") {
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
            item(key = "fold_two_col_grouped_${pageFilter.name}", contentType = "two_col_grouped") {
                val (leftGroups, rightGroups) = remember(groupedMatches) {
                    partitionDateGroupsForTwoColumns(groupedMatches)
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
                        modifier = Modifier.width(leftColumnWidth)
                    ) {
                        leftGroups.forEach { group ->
                            DatedMatchesColumnBlock(
                                group = group,
                                showLeagueBadge = league.isVirtual,
                                onMatchClick = onMatchClick
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(foldPosture.hingeGutter))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.listSpacing),
                        modifier = Modifier.width(rightColumnWidth)
                    ) {
                        rightGroups.forEach { group ->
                            DatedMatchesColumnBlock(
                                group = group,
                                showLeagueBadge = league.isVirtual,
                                onMatchClick = onMatchClick
                            )
                        }
                    }
                }
            }
        } else {
            item(key = "fold_two_col_flat_${pageFilter.name}", contentType = "two_col_flat") {
                val (leftMatches, rightMatches) = remember(matches) {
                    partitionMatchesForTwoColumns(matches)
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.width(leftColumnWidth)) {
                        MatchesGroupCard(
                            matches = leftMatches,
                            onMatchClick = onMatchClick,
                            showLeagueBadge = league.isVirtual
                        )
                    }

                    Spacer(modifier = Modifier.width(foldPosture.hingeGutter))

                    Box(modifier = Modifier.width(rightColumnWidth)) {
                        if (rightMatches.isNotEmpty()) {
                            MatchesGroupCard(
                                matches = rightMatches,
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
        uiState.radialBracket32?.let { bracket32 ->
            item(key = "radial_bracket_32", contentType = "radial_bracket") {
                RadialKnockoutBracket(
                    tree = bracket32,
                    title = stringResource(R.string.title_radial_bracket_32)
                )
            }
        }
        bracket?.let { b ->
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
