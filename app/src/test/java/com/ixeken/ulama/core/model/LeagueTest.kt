package com.ixeken.ulama.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias para la definicion inmutable del enum League y sus agrupaciones.
 * Valida la correcta categorizacion de torneos internacionales, llaves eliminatorias
 * y resolucion de logotipos optimizados para temas claros y oscuros.
 */
class LeagueTest {

    @Test
    fun standardLeagues_containsAllClubAndInternationalLeagues() {
        assertEquals(26, League.clubLeagues.size)
        assertEquals(8, League.internationalLeagues.size)
        assertEquals(34, League.standardLeagues.size)

        League.clubLeagues.forEach { league ->
            assertFalse(league.isInternational)
            assertFalse(league.isVirtual)
            assertTrue(league.code.isNotBlank())
            val hasRemoteLogos = league.lightLogoUrl.isNotBlank() && league.darkLogoUrl.isNotBlank()
            val hasLocalLogos = league.lightLogoRes != null && league.darkLogoRes != null
            assertTrue("Missing light/dark logos for ${league.name}", hasRemoteLogos || hasLocalLogos)
        }

        League.internationalLeagues.forEach { league ->
            assertTrue(league.isInternational)
            assertFalse(league.isVirtual)
            assertTrue(league.code.isNotBlank())
            assertTrue(league.lightLogoUrl.isNotBlank())
            assertTrue(league.darkLogoUrl.isNotBlank())
        }
    }

    @Test
    fun internationalTournaments_codesMatchEspnEndpoints() {
        assertEquals("fifa.world", League.WORLD_CUP.code)
        assertEquals("uefa.nations", League.UEFA_NATIONS_LEAGUE.code)
        assertEquals("concacaf.nations.league", League.CONCACAF_NATIONS_LEAGUE.code)
        assertEquals("fifa.friendly", League.FRIENDLIES.code)
        assertEquals("concacaf.gold", League.GOLD_CUP.code)
        assertEquals("caf.nations", League.AFCON.code)
        assertEquals("afc.asian.cup", League.ASIAN_CUP.code)
        assertEquals("fifa.wwc", League.WOMENS_WORLD_CUP.code)
    }

    @Test
    fun phaseOneClubLeagues_codesAndFormatsMatchEspn() {
        assertEquals("bra.1", League.BRAZILEIRAO.code)
        assertEquals("por.1", League.PRIMEIRA_LIGA.code)
        assertEquals("eng.w.1", League.WSL.code)
        assertEquals("uefa.europa", League.EUROPA_LEAGUE.code)
        assertEquals("uefa.europa.conf", League.CONFERENCE_LEAGUE.code)
        assertEquals("uefa.wchampions", League.WOMENS_CHAMPIONS_LEAGUE.code)

        assertTrue(League.EUROPA_LEAGUE.isTournament)
        assertEquals(16, League.EUROPA_LEAGUE.knockoutBracketTeams)
        assertTrue(League.CONFERENCE_LEAGUE.isTournament)
        assertEquals(16, League.CONFERENCE_LEAGUE.knockoutBracketTeams)
        assertTrue(League.WOMENS_CHAMPIONS_LEAGUE.isTournament)
        assertEquals(8, League.WOMENS_CHAMPIONS_LEAGUE.knockoutBracketTeams)
        assertFalse(League.BRAZILEIRAO.isTournament)
        assertFalse(League.PRIMEIRA_LIGA.isTournament)
        assertFalse(League.WSL.isTournament)
    }

    @Test
    fun phaseTwoLeagues_configureGroupsMergeAndCutoffsDeclaratively() {
        assertEquals("afc.champions", League.AFC_CHAMPIONS.code)
        assertEquals(LeagueRegion.ASIA, League.AFC_CHAMPIONS.region)
        assertEquals(8, League.AFC_CHAMPIONS.groupCutoffs.first().rankAfter)

        assertEquals("caf.champions", League.CAF_CHAMPIONS.code)
        assertEquals(LeagueRegion.AFRICA, League.CAF_CHAMPIONS.region)
        assertEquals(8, League.CAF_CHAMPIONS.knockoutBracketTeams)

        assertEquals("conmebol.libertadores", League.LIBERTADORES.code)
        assertEquals(listOf(2, 3), League.LIBERTADORES.groupCutoffs.map { it.rankAfter })

        assertEquals("mex.w.1", League.LIGA_MX_FEMENIL.code)
        assertTrue(League.LIGA_MX_FEMENIL.mergeStandingsGroups)
        assertEquals("", League.LIGA_MX_FEMENIL.lightLogoUrl)
        assertNotNull(League.LIGA_MX_FEMENIL.getLogoRes(false))
        assertNotNull(League.LIGA_MX_FEMENIL.getLogoRes(true))
        assertEquals(8, League.LIGA_MX_FEMENIL.knockoutBracketTeams)
    }

    @Test
    fun knockoutConfiguration_handlesInternationalBracketsCorrectly() {
        assertTrue(League.WORLD_CUP.hasKnockoutBracket)
        assertEquals(32, League.WORLD_CUP.knockoutBracketTeams)
        assertTrue(League.WORLD_CUP.hasThirdPlaceMatch)

        assertTrue(League.AFCON.hasKnockoutBracket)
        assertEquals(16, League.AFCON.knockoutBracketTeams)
        assertTrue(League.AFCON.hasThirdPlaceMatch)

        assertTrue(League.UEFA_NATIONS_LEAGUE.hasKnockoutBracket)
        assertEquals(8, League.UEFA_NATIONS_LEAGUE.knockoutBracketTeams)
        assertTrue(League.UEFA_NATIONS_LEAGUE.hasThirdPlaceMatch)

        assertTrue(League.CONCACAF_NATIONS_LEAGUE.hasKnockoutBracket)
        assertEquals(8, League.CONCACAF_NATIONS_LEAGUE.knockoutBracketTeams)
        assertTrue(League.CONCACAF_NATIONS_LEAGUE.hasThirdPlaceMatch)

        assertTrue(League.GOLD_CUP.hasKnockoutBracket)
        assertEquals(8, League.GOLD_CUP.knockoutBracketTeams)
        assertFalse(League.GOLD_CUP.hasThirdPlaceMatch)

        assertTrue(League.WOMENS_WORLD_CUP.hasKnockoutBracket)
        assertEquals(16, League.WOMENS_WORLD_CUP.knockoutBracketTeams)
        assertTrue(League.WOMENS_WORLD_CUP.hasThirdPlaceMatch)

        assertFalse(League.FRIENDLIES.hasKnockoutBracket)
        assertEquals(0, League.FRIENDLIES.knockoutBracketTeams)
    }

    @Test
    fun hasStandings_onlyTrueForStandardCompetitionsExcludingFriendlies() {
        assertTrue(League.LIGA_MX.hasStandings)
        assertTrue(League.PREMIER_LEAGUE.hasStandings)
        assertTrue(League.WORLD_CUP.hasStandings)
        assertFalse(League.FRIENDLIES.hasStandings)
        assertFalse(League.FAVORITES.hasStandings)
        assertFalse(League.MY_LEAGUES.hasStandings)
    }

    @Test
    fun fromCode_resolvesCorrectLeagueOrFallback() {
        assertEquals(League.WORLD_CUP, League.fromCode("fifa.world"))
        assertEquals(League.UEFA_NATIONS_LEAGUE, League.fromCode("uefa.nations"))
        assertEquals(League.LIGA_MX, League.fromCode("unknown.league.code"))
    }

    @Test
    fun tournamentConfiguration_identifiesStagesAndQueryYearsDeclaratively() {
        assertTrue(League.CHAMPIONS_LEAGUE.isTournament)
        assertTrue(League.WORLD_CUP.isTournament)
        assertTrue(League.AFCON.isTournament)
        assertFalse(League.PREMIER_LEAGUE.isTournament)
        assertFalse(League.LA_LIGA.isTournament)
        assertFalse(League.LIGA_MX.isTournament)
        assertFalse(League.FRIENDLIES.isTournament)

        assertEquals("2027", League.GOLD_CUP.defaultTournamentYear(2026))
        assertEquals("2027", League.AFCON.defaultTournamentYear(2026))
        assertEquals("2027", League.ASIAN_CUP.defaultTournamentYear(2026))
        assertEquals("2027", League.WOMENS_WORLD_CUP.defaultTournamentYear(2026))
        assertEquals("2026", League.CHAMPIONS_LEAGUE.defaultTournamentYear(2026))
        assertEquals("2026", League.WORLD_CUP.defaultTournamentYear(2026))
    }

    @Test
    fun phaseThreeLeagues_configureMlsAndOceaniaBracketDeclaratively() {
        assertEquals("usa.1", League.MLS.code)
        assertEquals(LeagueRegion.AMERICAS, League.MLS.region)
        assertEquals(16, League.MLS.knockoutBracketTeams)
        assertEquals(listOf(7, 9), League.MLS.groupCutoffs.map { it.rankAfter })

        assertEquals("aus.1", League.A_LEAGUE_MEN.code)
        assertEquals(LeagueRegion.OCEANIA, League.A_LEAGUE_MEN.region)
        assertEquals(6, League.A_LEAGUE_MEN.knockoutBracketTeams)
        assertEquals(listOf(2, 6), League.A_LEAGUE_MEN.tableCutoffs.map { it.rankAfter })

        assertEquals("esp.w.1", League.LIGA_F.code)
        assertEquals(LeagueRegion.EUROPE, League.LIGA_F.region)
        assertEquals(listOf(1, 3, 14), League.LIGA_F.tableCutoffs.map { it.rankAfter })
        assertEquals("", League.LIGA_F.lightLogoUrl)
        assertNotNull(League.LIGA_F.getLogoRes(false))
        assertNotNull(League.LIGA_F.getLogoRes(true))

        assertEquals("tur.1", League.SUPER_LIG.code)
        assertEquals(LeagueRegion.EUROPE, League.SUPER_LIG.region)
        assertEquals(com.ixeken.ulama.R.string.subregion_turkey, League.SUPER_LIG.subRegionRes)
        assertEquals(listOf(1, 2, 3, 4, 15), League.SUPER_LIG.tableCutoffs.map { it.rankAfter })
        assertFalse(League.SUPER_LIG.isTournament)
        assertTrue(League.SUPER_LIG.lightLogoUrl.isNotBlank())
        assertTrue(League.SUPER_LIG.darkLogoUrl.isNotBlank())

        assertEquals("esp.copa_del_rey", League.COPA_DEL_REY.code)
        assertEquals(LeagueRegion.EUROPE, League.COPA_DEL_REY.region)
        assertEquals(com.ixeken.ulama.R.string.subregion_spain, League.COPA_DEL_REY.subRegionRes)
        assertTrue(League.COPA_DEL_REY.isTournament)
        assertEquals(32, League.COPA_DEL_REY.knockoutBracketTeams)
        assertFalse(League.COPA_DEL_REY.hasThirdPlaceMatch)
        assertFalse(League.COPA_DEL_REY.hasStandings)
        assertTrue(League.COPA_DEL_REY.lightLogoUrl.isNotBlank())
        assertTrue(League.COPA_DEL_REY.darkLogoUrl.isNotBlank())

        assertEquals("eng.fa", League.FA_CUP.code)
        assertEquals(LeagueRegion.EUROPE, League.FA_CUP.region)
        assertEquals(com.ixeken.ulama.R.string.subregion_england, League.FA_CUP.subRegionRes)
        assertTrue(League.FA_CUP.isTournament)
        assertEquals(32, League.FA_CUP.knockoutBracketTeams)
        assertEquals(4, League.FA_CUP.firstBracketRoundNumber)
        assertFalse(League.FA_CUP.hasThirdPlaceMatch)
        assertFalse(League.FA_CUP.hasStandings)
        assertTrue(League.FA_CUP.lightLogoUrl.isNotBlank())
        assertTrue(League.FA_CUP.darkLogoUrl.isNotBlank())

        assertEquals("eng.league_cup", League.CARABAO_CUP.code)
        assertEquals(LeagueRegion.EUROPE, League.CARABAO_CUP.region)
        assertEquals(com.ixeken.ulama.R.string.subregion_england, League.CARABAO_CUP.subRegionRes)
        assertTrue(League.CARABAO_CUP.isTournament)
        assertEquals(32, League.CARABAO_CUP.knockoutBracketTeams)
        assertEquals(3, League.CARABAO_CUP.firstBracketRoundNumber)
        assertFalse(League.CARABAO_CUP.hasThirdPlaceMatch)
        assertFalse(League.CARABAO_CUP.hasStandings)
        assertTrue(League.CARABAO_CUP.lightLogoUrl.isNotBlank())
        assertTrue(League.CARABAO_CUP.darkLogoUrl.isNotBlank())
    }

    @Test
    fun regionsAndSubRegions_coverAllStandardLeaguesDeclaratively() {
        League.standardLeagues.forEach { league ->
            org.junit.Assert.assertNotEquals(LeagueRegion.ALL, league.region)
            assertTrue(league.subRegionRes != 0)
        }
        val oceania = League.standardLeagues.filter { it.region == LeagueRegion.OCEANIA }
        assertEquals(setOf(League.A_LEAGUE_MEN), oceania.toSet())

        val european = League.standardLeagues.filter { it.region == LeagueRegion.EUROPE }
        val england = european.filter { it.subRegionRes == com.ixeken.ulama.R.string.subregion_england }
        val europeanComps = european.filter {
            it.subRegionRes == com.ixeken.ulama.R.string.subregion_european_competitions
        }

        assertEquals(
            setOf(
                League.CARABAO_CUP,
                League.CHAMPIONSHIP,
                League.FA_CUP,
                League.PREMIER_LEAGUE,
                League.WSL
            ),
            england.toSet()
        )
        assertEquals(
            setOf(
                League.CHAMPIONS_LEAGUE,
                League.UEFA_NATIONS_LEAGUE,
                League.EUROPA_LEAGUE,
                League.CONFERENCE_LEAGUE,
                League.WOMENS_CHAMPIONS_LEAGUE
            ),
            europeanComps.toSet()
        )
        assertEquals(5, LeagueRegion.continents.size)
    }
}
