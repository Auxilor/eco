package wiki.ecohub.modules.leaderboards.leaderboard

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class LeaderboardRankTest {
    @Test
    fun nullRankIsUnranked() {
        val rank = LeaderboardRank.from(rank = null, trackedPlayers = 200, exactCutoff = 10, decimalPlaces = 2)

        Assertions.assertTrue(rank.isUnranked)
        Assertions.assertFalse(rank.isExact)
        Assertions.assertFalse(rank.isPercent)
        Assertions.assertNull(rank.rank)
        Assertions.assertNull(rank.percent)
    }

    @Test
    fun unrankedIsASharedSingleton() {
        Assertions.assertSame(LeaderboardRank.unranked(), LeaderboardRank.unranked())
        Assertions.assertSame(LeaderboardRank.unranked(), LeaderboardRank.from(rank = null, trackedPlayers = 200, exactCutoff = 10, decimalPlaces = 2))
    }

    @Test
    fun rankInsideCutoffIsExact() {
        val rank = LeaderboardRank.from(rank = 7, trackedPlayers = 200, exactCutoff = 10, decimalPlaces = 2)

        Assertions.assertTrue(rank.isExact)
        Assertions.assertFalse(rank.isPercent)
        Assertions.assertFalse(rank.isUnranked)
        Assertions.assertNotNull(rank.rank)
        Assertions.assertEquals(7, rank.rank!!.toInt())
        Assertions.assertNull(rank.percent)
    }

    @Test
    fun rankOnTheCutoffIsExact() {
        val rank = LeaderboardRank.from(rank = 10, trackedPlayers = 200, exactCutoff = 10, decimalPlaces = 2)

        Assertions.assertTrue(rank.isExact)
        Assertions.assertNotNull(rank.rank)
        Assertions.assertEquals(10, rank.rank!!.toInt())
    }

    @Test
    fun zeroCutoffIsAlwaysExact() {
        val rank = LeaderboardRank.from(rank = 4182, trackedPlayers = 1_000_000, exactCutoff = 0, decimalPlaces = 2)

        Assertions.assertTrue(rank.isExact)
        Assertions.assertNotNull(rank.rank)
        Assertions.assertEquals(4182, rank.rank!!.toInt())
        Assertions.assertNull(rank.percent)
    }

    @Test
    fun rankOutsideCutoffIsAPercentile() {
        val rank = LeaderboardRank.from(rank = 50, trackedPlayers = 200, exactCutoff = 10, decimalPlaces = 2)

        Assertions.assertTrue(rank.isPercent)
        Assertions.assertFalse(rank.isExact)
        Assertions.assertFalse(rank.isUnranked)
        Assertions.assertNull(rank.rank)
        Assertions.assertNotNull(rank.percent)
        Assertions.assertEquals(25.0, rank.percent!!.toDouble(), 1.0E-9)
    }

    @Test
    @DisplayName("percentile respects decimal places")
    fun `percentile respects decimal`() {
        val twoPlaces = LeaderboardRank.from(rank = 100, trackedPlayers = 300, exactCutoff = 10, decimalPlaces = 2)
        Assertions.assertNotNull(twoPlaces.percent)
        Assertions.assertEquals(33.33, twoPlaces.percent!!.toDouble(), 1.0E-9)

        val onePlace = LeaderboardRank.from(rank = 100, trackedPlayers = 300, exactCutoff = 10, decimalPlaces = 1)
        Assertions.assertNotNull(onePlace.percent)
        Assertions.assertEquals(33.3, onePlace.percent!!.toDouble(), 1.0E-9)

        val noPlaces = LeaderboardRank.from(rank = 100, trackedPlayers = 300, exactCutoff = 10, decimalPlaces = 0)
        Assertions.assertNotNull(noPlaces.percent)
        Assertions.assertEquals(33.0, noPlaces.percent!!.toDouble(), 1.0E-9)
    }

    @Test
    @DisplayName("no tracked players outside cutoff is unranked")
    fun `no tracked players outside`() {
        Assertions.assertTrue(LeaderboardRank.from(rank = 50, trackedPlayers = 0, exactCutoff = 10, decimalPlaces = 2).isUnranked)
        Assertions.assertTrue(LeaderboardRank.from(rank = 50, trackedPlayers = -1, exactCutoff = 10, decimalPlaces = 2).isUnranked)
    }

    @Test
    fun factoriesBuildTheExpectedKinds() {
        val exact = LeaderboardRank.exact(3)
        Assertions.assertTrue(exact.isExact)
        Assertions.assertNotNull(exact.rank)
        Assertions.assertEquals(3, exact.rank!!.toInt())
        Assertions.assertNull(exact.percent)

        val percent = LeaderboardRank.percent(12.5)
        Assertions.assertTrue(percent.isPercent)
        Assertions.assertNotNull(percent.percent)
        Assertions.assertEquals(12.5, percent.percent!!.toDouble(), 1.0E-9)
        Assertions.assertNull(percent.rank)
    }
}
