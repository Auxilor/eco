package wiki.ecohub.core

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.profile.PlayerProfile
import wiki.ecohub.game.entity.player.PlayerUtils
import java.util.UUID

internal class PlayerUtilsSavedNameTests {
    private lateinit var eco: Eco
    private lateinit var profile: PlayerProfile

    /**
     * Implementation notes:
     * - `every { profile.read(any<PersistentDataKey<Any>>()) } answers`: Nothing has ever been saved for the player, so every key reads back its default.
     */
    @BeforeEach
    fun setUp() {
        eco = mockk(relaxed = true)
        profile = mockk(relaxed = true)

        mockkObject(Eco)
        every { Eco.get() } returns eco
        every { eco.loadPlayerProfile(any()) } returns profile

        every { profile.read(any<PersistentDataKey<Any>>()) } answers {
            firstArg<PersistentDataKey<Any>>().defaultValue
        }
    }

    @AfterEach
    fun tearDown() {
        unmockkObject(Eco)
    }

    /**
     * A player the server has never seen: their profile was migrated in from another server, so
     * the UUID resolves but Bukkit has no name cached for it.
     */
    private fun unknownPlayer(): OfflinePlayer = mockk(relaxed = true) {
        every { uniqueId } returns UUID.randomUUID()
        every { name } returns null
    }

    /**
     * Implementation notes:
     * - `val defaults = registered.map { it.defaultValue }.distinct()`: The keys are namespaced through Bukkit, which isn't running here, so they're identified
     *   by what they hold: a name, a display name, and health.
     */
    @Test
    @DisplayName("the keys eco saves on profiles can be registered up front")
    fun `keys eco saves profiles can be`() {
        PlayerUtils.registerDataKeys()

        val registered = mutableListOf<PersistentDataKey<*>>()
        verify { eco.registerPersistentKey(capture(registered)) }

        val defaults = registered.map { it.defaultValue }.distinct()

        Assertions.assertTrue(defaults.contains("Unknown Player"), "registered: $defaults")
        Assertions.assertTrue(defaults.contains(20.0), "registered: $defaults")
    }

    @Test
    @DisplayName("saved display name falls back to a placeholder when the player has no name")
    fun `saved display name falls back`() {
        Assertions.assertEquals("Unknown Player", PlayerUtils.getSavedDisplayName(unknownPlayer()))
    }

    @Test
    @DisplayName("saved name falls back to a placeholder when the player has no name")
    fun `saved name falls back`() {
        Assertions.assertEquals("Unknown Player", PlayerUtils.getSavedName(unknownPlayer()))
    }
}
