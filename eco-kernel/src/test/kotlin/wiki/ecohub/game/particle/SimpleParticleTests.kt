package wiki.ecohub.game.particle

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.verify
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.util.Vector
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.game.entity.player.spawnParticleWithOffset
import wiki.ecohub.game.world.spawnParticleWithOffset

class SimpleParticleTests {
    init {
        mockkStatic("wiki.ecohub.game.world.WorldsKt", "wiki.ecohub.game.entity.player.PlayersKt")
    }

    private val flame = mockk<Particle> {
        every { dataType } returns Void::class.java
    }
    private val world = mockk<World>(relaxed = true)
    private val location = mockk<Location>().also {
        every { it.world } returns world
    }

    /** A targeted particle is for one player only - leaking it to the world defeats the point. */
    @Test
    @DisplayName("spawning to a player does not spawn the particle for everyone")
    fun `spawning player does not spawn`() {
        val player = mockk<Player>(relaxed = true)

        SimpleParticle(flame).spawnTo(player, location, 2)

        verify(exactly = 1) { player.spawnParticleWithOffset(flame, location, 2, Vector(), 0.0) }
        verify(exactly = 0) { world.spawnParticleWithOffset(any<Particle>(), any<Location>(), any(), Vector(), any()) }
    }

    @Test
    @DisplayName("spawning without a player still spawns for everyone")
    fun `spawning without player spawns`() {
        SimpleParticle(flame).spawn(location, 2)

        verify(exactly = 1) { world.spawnParticleWithOffset(flame, location, 2, Vector(), 0.0) }
    }
}
