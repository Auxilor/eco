package wiki.ecohub.modules.leaderboards.leaderboard

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.CompletableFuture

private val FIRST: UUID = UUID.nameUUIDFromBytes("first".toByteArray())

private val SECOND: UUID = UUID.nameUUIDFromBytes("second".toByteArray())

private val UNKNOWN: UUID = UUID.nameUUIDFromBytes("unknown".toByteArray())

class LeaderboardTest {
    /**
     * A leaderboard backed by a fixed snapshot, to exercise the default methods without a
     * running server. Only the retained top entry is kept, while both players are ranked, so the
     * capped-entries / uncapped-ranks split is covered too.
     */
    private class FixedLeaderboard(private val snapshot: LeaderboardSnapshot) : Leaderboard {
        override fun getId(): String = "test:fixed"

        override fun getPlugin(): EcoPlugin = throw UnsupportedOperationException("No plugin in tests")

        override fun getSnapshot(): LeaderboardSnapshot = snapshot

        override fun getRank(uuid: UUID): LeaderboardRank =
            LeaderboardRank.from(rank = snapshot.getRank(uuid), trackedPlayers = snapshot.trackedPlayers, exactCutoff = 0, decimalPlaces = 1)

        override fun refresh(): CompletableFuture<Unit> = CompletableFuture.completedFuture(Unit)
    }

    private fun leaderboard(): Leaderboard =
        FixedLeaderboard(
            LeaderboardSnapshot(
                listOf(LeaderboardEntry(1, FIRST, 300.0)),
                mapOf(FIRST to 1, SECOND to 2),
                2,
                1234L
            )
        )

    @Test
    fun getTopReadsFromTheSnapshot() {
        val top = leaderboard().getTop(1)

        Assertions.assertNotNull(top)
        Assertions.assertEquals(FIRST, top!!.uuid)
        Assertions.assertEquals(300.0, top.value)
    }

    @Test
    @DisplayName("get top is null outside the retained entries")
    fun `get top null outside retained`() {
        val leaderboard = leaderboard()

        Assertions.assertNull(leaderboard.getTop(0))
        Assertions.assertNull(leaderboard.getTop(2))
        Assertions.assertNull(leaderboard.getTop(-1))
    }

    /**
     * Implementation notes:
     * - `Assertions.assertNull(leaderboard.getTop(2))`: Not a retained entry, but still ranked.
     */
    @Test
    fun getPositionIsUncapped() {
        val leaderboard = leaderboard()

        Assertions.assertEquals(1, leaderboard.getPosition(FIRST))

        Assertions.assertNull(leaderboard.getTop(2))
        Assertions.assertEquals(2, leaderboard.getPosition(SECOND))
    }

    @Test
    @DisplayName("get position is null for unranked players")
    fun `get position null unranked`() {
        Assertions.assertNull(leaderboard().getPosition(UNKNOWN))
    }

    @Test
    fun emptySnapshotAnswersEveryRead() {
        val leaderboard: Leaderboard = FixedLeaderboard(LeaderboardSnapshot.EMPTY)

        Assertions.assertNull(leaderboard.getTop(1))
        Assertions.assertNull(leaderboard.getPosition(FIRST))
        Assertions.assertTrue(leaderboard.getRank(FIRST).isUnranked)
    }
}
