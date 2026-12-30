package wiki.ecohub.modules.leaderboards.playerbase

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class TallyCountsTest {
    private fun counts(): TallyCounts = TallyCounts.from(hashMapOf("miner" to 3, "farmer" to 2))

    @Test
    fun knownBucketsReadBackTheirCount() {
        val counts = counts()

        Assertions.assertEquals(3, counts.get("miner"))
        Assertions.assertEquals(2, counts.get("farmer"))
    }

    @Test
    fun unknownBucketIsZero() {
        Assertions.assertEquals(0, counts().get("fisher"))
    }

    @Test
    fun totalIsTheSumOfEveryBucket() {
        Assertions.assertEquals(5, counts().total)
    }

    /**
     * Implementation notes:
     * - `val buckets = hashMapOf("miner" to 1, "farmer" to 1)`: The same player being in both buckets is not visible here, and must not be: each
     *   count means "players in this bucket", so the total is a sum of memberships.
     */
    @Test
    @DisplayName("total counts memberships not distinct players")
    fun `total counts memberships not`() {
        val buckets = hashMapOf("miner" to 1, "farmer" to 1)

        Assertions.assertEquals(2, TallyCounts.from(buckets).total)
    }

    @Test
    fun emptyCountsAnswerEveryRead() {
        Assertions.assertEquals(0, TallyCounts.EMPTY.get("miner"))
        Assertions.assertEquals(0, TallyCounts.EMPTY.total)
        Assertions.assertTrue(TallyCounts.EMPTY.buckets.isEmpty())
    }

    @Test
    fun bucketsAreUnmodifiable() {
        val buckets: Any = counts().buckets

        Assertions.assertThrows(UnsupportedOperationException::class.java) {
            @Suppress("UNCHECKED_CAST")
            (buckets as MutableMap<String, Int>)["fisher"] = 1
        }
    }

    @Test
    @DisplayName("mutating the source map does not affect the counts")
    fun `mutating source map does not`() {
        val source = hashMapOf("miner" to 3)

        val counts = TallyCounts.from(source)

        source["farmer"] = 9
        source["miner"] = 100

        Assertions.assertEquals(3, counts.get("miner"))
        Assertions.assertEquals(0, counts.get("farmer"))
        Assertions.assertEquals(3, counts.total)
        Assertions.assertEquals(1, counts.buckets.size)
    }
}
