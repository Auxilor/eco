package wiki.ecohub.core.platform

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

private const val PREFIX = "ecoskills.xpmultiplier"

class NumericalPermissionsTest {
    /**
     * Implementation notes:
     * - `assertEquals(300.0, NumericalPermissions.highest(listOf("$PREFIX.150",...`: Permissions are unordered, so "first match" is a coin flip when a player holds two
     *   through different groups. This is the whole reason the shared version exists.
     */
    @Test
    fun takesTheHighestNotTheFirst() {
        assertEquals(300.0, NumericalPermissions.highest(listOf("$PREFIX.150", "$PREFIX.300"), PREFIX, 0.0))
        assertEquals(300.0, NumericalPermissions.highest(listOf("$PREFIX.300", "$PREFIX.150"), PREFIX, 0.0))
    }

    /**
     * Implementation notes:
     * - `assertEquals(-50.0, NumericalPermissions.highest(listOf("$PREFIX.-50")...`: The copies this replaces seeded with Double.MIN_VALUE - the smallest *positive*
     *   double - so every negative grant lost to the seed and silently did nothing.
     */
    @Test
    fun honoursNegativeValues() {
        assertEquals(-50.0, NumericalPermissions.highest(listOf("$PREFIX.-50"), PREFIX, 0.0))
        assertEquals(-50.0, NumericalPermissions.highest(listOf("$PREFIX.-50", "$PREFIX.-100"), PREFIX, 0.0))
    }

    /**
     * Implementation notes:
     * - `assertEquals(0.0, NumericalPermissions.highest(listOf("$PREFIX.abc"), ...`: A typo must contribute nothing rather than resolving to some default.
     */
    @Test
    fun skipsUnparseableSuffixes() {
        assertEquals(0.0, NumericalPermissions.highest(listOf("$PREFIX.abc"), PREFIX, 0.0))
        assertEquals(150.0, NumericalPermissions.highest(listOf("$PREFIX.abc", "$PREFIX.150"), PREFIX, 0.0))
    }

    /**
     * Implementation notes:
     * - `assertEquals(0.0, NumericalPermissions.highest(listOf("$PREFIX.double"...`: The named tiers are checked separately by each plugin and must not be read here.
     */
    @Test
    fun namedTiersDoNotCountAsNumbers() {
        assertEquals(0.0, NumericalPermissions.highest(listOf("$PREFIX.double", "$PREFIX.quadruple"), PREFIX, 0.0))
    }

    @Test
    fun unrelatedPermissionsAreIgnored() {
        assertEquals(
            0.0,
            NumericalPermissions.highest(listOf("ecojobs.xpmultiplier.500", "someplugin.other.900"), PREFIX, 0.0)
        )
    }

    /**
     * Implementation notes:
     * - `val held = listOf("ecojobs.xpmultiplier.500", "ecoskills.xpmultiplier....`: Nodes stay per-plugin: holding the jobs multiplier must not affect skills.
     */
    @Test
    fun oneScopeDoesNotLeakIntoAnother() {
        val held = listOf("ecojobs.xpmultiplier.500", "ecoskills.xpmultiplier.100")

        assertEquals(100.0, NumericalPermissions.highest(held, "ecoskills.xpmultiplier", 0.0))
        assertEquals(500.0, NumericalPermissions.highest(held, "ecojobs.xpmultiplier", 0.0))
    }

    @Test
    @DisplayName("default is used when nothing matches")
    fun `default used nothing matches`() {
        assertEquals(42.0, NumericalPermissions.highest(emptyList(), PREFIX, 42.0))
        assertEquals(42.0, NumericalPermissions.highest(listOf("unrelated.node"), PREFIX, 42.0))
    }

    @Test
    fun zeroIsAValueNotAnAbsence() {
        assertEquals(0.0, NumericalPermissions.highest(listOf("$PREFIX.0"), PREFIX, 99.0))
    }

    @Test
    fun deeperNodesAreOtherScopes() {
        val held = listOf("ecojobs.limit.3", "ecojobs.limit.mining.5")

        assertEquals(3.0, NumericalPermissions.highest(held, "ecojobs.limit", 0.0))
    }

    @Test
    fun decimalsAreReadWhole() {
        assertEquals(1.5, NumericalPermissions.highest(listOf("$PREFIX.1.5"), PREFIX, 0.0))
    }

    @Test
    fun prefixIsMatchedWithoutCase() {
        assertEquals(listOf(4.0), NumericalPermissions.values(listOf("EcoSkills.XpMultiplier.4"), PREFIX))
    }
}
