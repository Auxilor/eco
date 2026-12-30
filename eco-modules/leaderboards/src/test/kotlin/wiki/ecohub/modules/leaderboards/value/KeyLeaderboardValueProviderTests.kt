package wiki.ecohub.modules.leaderboards.value

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.math.BigDecimal
import java.util.UUID

/**
 * Pins the no-progress rule: a player is ranked only if their stored value is strictly greater
 * than the key's default.
 *
 * Every plugin ranks through this one provider, so the rule is tested once here rather than four
 * times over in four repositories.
 */
class KeyLeaderboardValueProviderTests {
    companion object {
        /** Constructing a [PersistentDataKey] registers it through the eco singleton. */
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            mockkObject(Eco)
            every { Eco.get() } returns mockk(relaxed = true)
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unmockkObject(Eco)
        }
    }

    private val alice: UUID = UUID.randomUUID()
    private val bob: UUID = UUID.randomUUID()
    private val carol: UUID = UUID.randomUUID()

    private var counter = 0

    /** A fresh key per call: constructing one registers it, so ids must not collide. */
    private fun intKey(default: Int) = PersistentDataKey(
        namespacedKeyOf(namespace = "kvptest", key = "level_${counter++}"),
        PersistentDataKeyType.INT,
        default
    )

    @Test
    @DisplayName("a value above the default is ranked")
    fun `value above default ranked`() {
        val provider = KeyLeaderboardValueProvider(intKey(1))

        assertEquals(mapOf(alice to 5.0), provider.convert(mapOf(alice to 5)))
    }

    @Test
    @DisplayName("a value exactly at the default is unranked")
    fun `value exactly at default`() {
        val provider = KeyLeaderboardValueProvider(intKey(1))

        assertTrue(provider.convert(mapOf(alice to 1)).isEmpty())
    }

    @Test
    @DisplayName("a value below the default is unranked")
    fun `value below default unranked`() {
        val provider = KeyLeaderboardValueProvider(intKey(1))

        assertTrue(provider.convert(mapOf(alice to 0)).isEmpty())
    }

    @Test
    fun `an absent value is unranked`() {
        val provider = KeyLeaderboardValueProvider(intKey(1))

        assertFalse(bob in provider.convert(mapOf(alice to 5)))
    }

    @Test
    @DisplayName("a zero default excludes zero and negatives, matching the collections filter")
    fun `zero default excludes zero`() {
        val provider = KeyLeaderboardValueProvider(
            PersistentDataKey(
                namespacedKeyOf(namespace = "kvptest", key = "count"),
                PersistentDataKeyType.DOUBLE,
                0.0
            )
        )

        val values = provider.convert(mapOf(alice to 0.0, bob to -3.0, carol to 2.0))

        assertEquals(mapOf(carol to 2.0), values)
    }

    @Test
    @DisplayName("a non-zero default excludes players sitting on it")
    fun `non-zero default excludes`() {
        val provider = KeyLeaderboardValueProvider(
            PersistentDataKey(
                namespacedKeyOf(namespace = "kvptest", key = "balance"),
                PersistentDataKeyType.BIG_DECIMAL,
                BigDecimal.valueOf(100)
            )
        )

        val values = provider.convert(
            mapOf(alice to BigDecimal.valueOf(100), bob to BigDecimal.valueOf(101))
        )

        assertEquals(mapOf(bob to 101.0), values)
    }

    @Test
    @DisplayName("a non-numeric stored value is unranked rather than ranked as zero")
    fun `non-numeric stored value`() {
        val provider = KeyLeaderboardValueProvider(intKey(0))

        assertTrue(provider.convert(mapOf(alice to "not a number")).isEmpty())
    }

    @Test
    @DisplayName("the ranked key is exposed so a batched sweep can read it")
    fun `ranked key exposed so batched`() {
        val key = intKey(1)

        assertEquals(key, KeyLeaderboardValueProvider(key).rankedKey)
    }

    @Test
    @DisplayName("a key that can never yield a number is rejected at registration")
    fun `key can never yield number`() {
        assertThrows(IllegalArgumentException::class.java) {
            KeyLeaderboardValueProvider(
                PersistentDataKey(
                    namespacedKeyOf(namespace = "kvptest", key = "flag"),
                    PersistentDataKeyType.BOOLEAN,
                    false
                )
            )
        }
    }
}
