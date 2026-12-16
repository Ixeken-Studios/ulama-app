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
}
