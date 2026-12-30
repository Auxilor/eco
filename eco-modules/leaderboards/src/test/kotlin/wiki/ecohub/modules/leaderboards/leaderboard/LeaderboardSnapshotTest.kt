package wiki.ecohub.modules.leaderboards.leaderboard

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.UUID

private val FIRST: UUID = UUID.nameUUIDFromBytes("first".toByteArray())

private val SECOND: UUID = UUID.nameUUIDFromBytes("second".toByteArray())

private val THIRD: UUID = UUID.nameUUIDFromBytes("third".toByteArray())

private val UNKNOWN: UUID = UUID.nameUUIDFromBytes("unknown".toByteArray())

class LeaderboardSnapshotTest {
    private fun snapshot(): LeaderboardSnapshot {
        val entries = mutableListOf(
            LeaderboardEntry(1, FIRST, 300.0),
            LeaderboardEntry(2, SECOND, 200.0),
            LeaderboardEntry(3, THIRD, 100.0)
        )

        val ranks = hashMapOf(FIRST to 1, SECOND to 2, THIRD to 3)

        return LeaderboardSnapshot(entries, ranks, 3, 1234L)
    }

    @Test
    fun positionsAreOneIndexed() {
        val snapshot = snapshot()

        val first = snapshot.getEntry(1)
        Assertions.assertNotNull(first)
        Assertions.assertEquals(FIRST, first!!.uuid)
        Assertions.assertEquals(1, first.position)
        Assertions.assertEquals(300.0, first.value)

        val third = snapshot.getEntry(3)
        Assertions.assertNotNull(third)
        Assertions.assertEquals(THIRD, third!!.uuid)
    }

    @Test
    fun outOfRangePositionsAreNull() {
        val snapshot = snapshot()

        Assertions.assertNull(snapshot.getEntry(0))
        Assertions.assertNull(snapshot.getEntry(4))
        Assertions.assertNull(snapshot.getEntry(-1))
        Assertions.assertNull(snapshot.getEntry(Int.MIN_VALUE))
        Assertions.assertNull(snapshot.getEntry(Int.MAX_VALUE))
    }

    @Test
    fun knownUuidsHaveRanks() {
        val snapshot = snapshot()

        Assertions.assertEquals(2, snapshot.getRank(SECOND))
    }

    @Test
    fun unknownUuidHasNoRank() {
        Assertions.assertNull(snapshot().getRank(UNKNOWN))
    }

    @Test
    @DisplayName("tracked players and built at are exposed")
    fun `tracked players built at`() {
        val snapshot = snapshot()

        Assertions.assertEquals(3, snapshot.trackedPlayers)
        Assertions.assertEquals(1234L, snapshot.builtAt)
        Assertions.assertFalse(snapshot.isEmpty())
    }

    @Test
    fun ranksMayExceedRetainedEntries() {
        val entries = listOf(LeaderboardEntry(1, FIRST, 300.0))

        val ranks = hashMapOf(FIRST to 1, SECOND to 2)

        val snapshot = LeaderboardSnapshot(entries, ranks, 2, 1L)

        Assertions.assertNull(snapshot.getEntry(2))
        Assertions.assertEquals(2, snapshot.getRank(SECOND))
    }

    @Test
    fun emptySnapshotAnswersEveryRead() {
        val empty = LeaderboardSnapshot.EMPTY

        Assertions.assertEquals(0, empty.trackedPlayers)
        Assertions.assertEquals(0L, empty.builtAt)
        Assertions.assertTrue(empty.isEmpty())
        Assertions.assertTrue(empty.entries.isEmpty())
        Assertions.assertNull(empty.getEntry(1))
        Assertions.assertNull(empty.getEntry(0))
        Assertions.assertNull(empty.getEntry(-1))
        Assertions.assertNull(empty.getRank(FIRST))
    }

    @Test
    fun entriesListIsUnmodifiable() {
        val snapshot = snapshot()

        Assertions.assertThrows(UnsupportedOperationException::class.java) {
            val entries: Any = snapshot.entries
            @Suppress("UNCHECKED_CAST")
            (entries as MutableList<LeaderboardEntry>).add(LeaderboardEntry(4, UNKNOWN, 0.0))
        }
    }

    @Test
    @DisplayName("mutating the source collections does not affect the snapshot")
    fun `mutating source collections`() {
        val entries = mutableListOf(LeaderboardEntry(1, FIRST, 100.0))

        val ranks = hashMapOf(FIRST to 1)

        val snapshot = LeaderboardSnapshot(entries, ranks, 1, 0L)

        entries.add(LeaderboardEntry(2, SECOND, 50.0))
        ranks[SECOND] = 2

        Assertions.assertEquals(1, snapshot.entries.size)
        Assertions.assertNull(snapshot.getEntry(2))
        Assertions.assertNull(snapshot.getRank(SECOND))
    }
}
