package wiki.ecohub.game.block

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CustomBlockBreakersTest {
    private val player = mockk<Player>()

    private val customBlock = mockk<Block>()

    private val otherBlock = mockk<Block>()

    private val breaker = mockk<CustomBlockBreaker>(relaxed = true) {
        every { handles(player, customBlock) } returns true
        every { handles(player, otherBlock) } returns false
    }

    @BeforeEach
    fun register() {
        CustomBlockBreakers.register(breaker)
    }

    @AfterEach
    fun unregister() {
        CustomBlockBreakers.unregister(breaker)
    }

    @Test
    fun `breaks a handled block`() {
        assertTrue(CustomBlockBreakers.breakBlock(player, customBlock, silent = true))

        verify(exactly = 1) { breaker.breakBlock(player, customBlock, silent = true) }
    }

    @Test
    fun `leaves other blocks`() {
        assertFalse(CustomBlockBreakers.breakBlock(player, otherBlock, silent = false))
    }

    @Test
    fun `stops after unregistering`() {
        CustomBlockBreakers.unregister(breaker)

        assertFalse(CustomBlockBreakers.handles(player, customBlock))
    }
}
