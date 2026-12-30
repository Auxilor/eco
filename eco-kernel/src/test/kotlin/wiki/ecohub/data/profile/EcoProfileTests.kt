package wiki.ecohub.data.profile

import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.storage.stubEcoConfigFactory
import wiki.ecohub.data.storage.unstubEcoConfigFactory
import java.util.UUID

private const val INVALIDATIONS = 20_000

/**
 * A value can be invalidated by another server at any moment, including halfway through a read.
 */
class EcoProfileTests {
    companion object {
        @JvmStatic
        @BeforeAll
        fun stubEco() {
            stubEcoConfigFactory()
        }

        @JvmStatic
        @AfterAll
        fun unstubEco() {
            unstubEcoConfigFactory()
        }
    }

    private val key = PersistentDataKey(namespacedKeyOf(namespace = "profile", key = "int"), PersistentDataKeyType.INT, 7)

    private val handler = mockk<ProfileHandler>(relaxed = true)

    private val profile = object : EcoProfile(UUID.randomUUID(), handler) {}

    init {
        every { handler.profileWriter.pendingValue(any(), key) } returns null
        every { handler.profileWriter.isPending(any(), any()) } returns false
    }

    @Test
    fun `reads survive invalidation`() {
        var remaining = INVALIDATIONS
        every { handler.defaultHandler.read(any(), key) } answers {
            if (remaining > 0) {
                remaining--
                profile.invalidate(key)
            }
            null
        }

        assertEquals(7, profile.read(key))
        assertEquals(0, remaining)
    }
}
