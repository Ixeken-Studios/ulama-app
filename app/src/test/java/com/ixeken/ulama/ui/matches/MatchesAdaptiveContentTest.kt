package com.ixeken.ulama.ui.matches

import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.Match
import com.ixeken.ulama.core.model.MatchState
import com.ixeken.ulama.core.model.MatchStatus
import com.ixeken.ulama.core.model.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchesAdaptiveContentTest {

    private fun sampleMatch(id: String, league: League = League.LIGA_MX): Match {
        return Match(
            id = id,
            league = league,
            dateUtc = "2026-12-16T20:00Z",
            venueName = null,
            homeTeam = Team(
                id = "${id}_h",
                name = "Home $id",
                shortName = "Home $id",
                abbreviation = "HOM",
                logoUrl = null,
                isHome = true,
                score = 1,
                isWinner = false
            ),
            awayTeam = Team(
                id = "${id}_a",
                name = "Away $id",
                shortName = "Away $id",
                abbreviation = "AWY",
                logoUrl = null,
                isHome = false,
                score = 0,
                isWinner = false
            ),
            status = MatchStatus(
                state = MatchState.SCHEDULED,
                displayClock = "",
                detail = "",
                isCompleted = false
            )
        )
    }

    @Test
    fun partitionMatchesForTwoColumnsKeepsSingleMatchOnLeft() {
        val single = listOf(sampleMatch("1"))
        val (left, right) = partitionMatchesForTwoColumns(single)

        assertEquals(listOf("1"), left.map { it.id })
        assertTrue(right.isEmpty())
    }

    @Test
    fun partitionMatchesForTwoColumnsBalancesOddListChronologically() {
        val matches = (1..5).map { sampleMatch(it.toString()) }
        val (left, right) = partitionMatchesForTwoColumns(matches)

        assertEquals(listOf("1", "2", "3"), left.map { it.id })
        assertEquals(listOf("4", "5"), right.map { it.id })
    }

    @Test
    fun partitionDateGroupsSplitsSingleDayWithMultipleMatchesAcrossBothColumns() {
        val singleDay = DatedMatchGroup(
            dateKey = "2026-12-16",
            dateLabel = "Hoy",
            matches = (1..4).map { sampleMatch(it.toString()) }
        )

        val (left, right) = partitionDateGroupsForTwoColumns(listOf(singleDay))

        assertEquals(1, left.size)
        assertEquals(1, right.size)
        assertEquals(listOf("1", "2"), left.first().matches.map { it.id })
        assertEquals(listOf("3", "4"), right.first().matches.map { it.id })
    }

    @Test
    fun partitionDateGroupsBalancesMultipleDaysByTotalMatchCount() {
        val day1 = DatedMatchGroup("2026-12-16", "Día 1", (1..4).map { sampleMatch("a$it") })
        val day2 = DatedMatchGroup("2026-12-17", "Día 2", (1..2).map { sampleMatch("b$it") })
        val day3 = DatedMatchGroup("2026-12-18", "Día 3", (1..2).map { sampleMatch("c$it") })

        val (left, right) = partitionDateGroupsForTwoColumns(listOf(day1, day2, day3))

        assertEquals(listOf("2026-12-16"), left.map { it.dateKey })
        assertEquals(listOf("2026-12-17", "2026-12-18"), right.map { it.dateKey })
    }

    @Test
    fun leagueUsesFoldSecondaryPaneDistinguishesVirtualAndFriendliesFromStandardAndCups() {
        val emptyState = MatchesUiState()

        assertFalse(leagueUsesFoldSecondaryPane(League.FAVORITES, emptyState))
        assertFalse(leagueUsesFoldSecondaryPane(League.MY_LEAGUES, emptyState))
        assertFalse(leagueUsesFoldSecondaryPane(League.FRIENDLIES, emptyState))
        assertTrue(leagueUsesFoldSecondaryPane(League.PREMIER_LEAGUE, emptyState))
        assertTrue(leagueUsesFoldSecondaryPane(League.COPA_DEL_REY, emptyState))
        assertTrue(leagueUsesFoldSecondaryPane(League.LIGA_MX, emptyState))
    }

    @Test
    fun partitionMatchesIntoThreeColumnsDistributesChronologicallyAndHandlesSmallCounts() {
        val twoMatches = (1..2).map { sampleMatch(it.toString()) }
        val twoCols = partitionMatchesIntoColumns(twoMatches, columnCount = 3)
        assertEquals(listOf("1"), twoCols[0].map { it.id })
        assertEquals(listOf("2"), twoCols[1].map { it.id })
        assertTrue(twoCols[2].isEmpty())

        val sevenMatches = (1..7).map { sampleMatch(it.toString()) }
        val sevenCols = partitionMatchesIntoColumns(sevenMatches, columnCount = 3)
        assertEquals(listOf("1", "2", "3"), sevenCols[0].map { it.id })
        assertEquals(listOf("4", "5"), sevenCols[1].map { it.id })
        assertEquals(listOf("6", "7"), sevenCols[2].map { it.id })
    }

    @Test
    fun partitionDateGroupsIntoThreeColumnsSplitsSingleDayAndBalancesMultipleDays() {
        val singleDay = DatedMatchGroup(
            dateKey = "2026-12-16",
            dateLabel = "Hoy",
            matches = (1..6).map { sampleMatch(it.toString()) }
        )
        val splitSingle = partitionDateGroupsIntoColumns(listOf(singleDay), columnCount = 3)
        assertEquals(listOf("1", "2"), splitSingle[0].first().matches.map { it.id })
        assertEquals(listOf("3", "4"), splitSingle[1].first().matches.map { it.id })
        assertEquals(listOf("5", "6"), splitSingle[2].first().matches.map { it.id })

        val day1 = DatedMatchGroup("2026-12-16", "Día 1", (1..4).map { sampleMatch("a$it") })
        val day2 = DatedMatchGroup("2026-12-17", "Día 2", (1..2).map { sampleMatch("b$it") })
        val day3 = DatedMatchGroup("2026-12-18", "Día 3", (1..2).map { sampleMatch("c$it") })
        val day4 = DatedMatchGroup("2026-12-19", "Día 4", (1..1).map { sampleMatch("d$it") })
        val multiCols = partitionDateGroupsIntoColumns(listOf(day1, day2, day3, day4), columnCount = 3)
        assertEquals(listOf("2026-12-16"), multiCols[0].map { it.dateKey })
        assertEquals(listOf("2026-12-17", "2026-12-19"), multiCols[1].map { it.dateKey })
        assertEquals(listOf("2026-12-18"), multiCols[2].map { it.dateKey })
    }

    @Test
    fun resolveExpandedPanesCoversAllFourLeagueArchetypesInThreeColumns() {
        val emptyState = MatchesUiState()

        val withBoth = resolveExpandedPanes(League.LIGA_MX, emptyState, totalColumns = 3)
        assertEquals(ExpandedPanePlan(matchColumns = 1, showBracketPane = true, showStandingsPane = true), withBoth)

        val standingsOnly = resolveExpandedPanes(League.PREMIER_LEAGUE, emptyState, totalColumns = 3)
        assertEquals(ExpandedPanePlan(matchColumns = 2, showBracketPane = false, showStandingsPane = true), standingsOnly)

        val bracketOnly = resolveExpandedPanes(League.COPA_DEL_REY, emptyState, totalColumns = 3)
        assertEquals(ExpandedPanePlan(matchColumns = 2, showBracketPane = true, showStandingsPane = false), bracketOnly)

        val neitherVirtual = resolveExpandedPanes(League.FAVORITES, emptyState, totalColumns = 3)
        assertEquals(ExpandedPanePlan(matchColumns = 3, showBracketPane = false, showStandingsPane = false), neitherVirtual)

        val neitherFriendlies = resolveExpandedPanes(League.FRIENDLIES, emptyState, totalColumns = 3)
        assertEquals(ExpandedPanePlan(matchColumns = 3, showBracketPane = false, showStandingsPane = false), neitherFriendlies)
    }

    @Test
    fun resolveExpandedPanesAdaptsForTwoColumnPortraitTablet() {
        val emptyState = MatchesUiState()

        val withSecondary = resolveExpandedPanes(League.LIGA_MX, emptyState, totalColumns = 2)
        assertEquals(ExpandedPanePlan(matchColumns = 1, showBracketPane = true, showStandingsPane = true), withSecondary)

        val matchesOnly = resolveExpandedPanes(League.MY_LEAGUES, emptyState, totalColumns = 2)
        assertEquals(ExpandedPanePlan(matchColumns = 2, showBracketPane = false, showStandingsPane = false), matchesOnly)
    }
}
