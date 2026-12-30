package wiki.ecohub.game.block

import io.mockk.every
import io.mockk.mockk
import org.bukkit.block.Block
import org.bukkit.block.data.BlockData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class HashedBlockTest {
    private fun blockAt(position: Int, data: BlockData): Block = mockk {
        every { world.name } returns "world"
        every { x } returns position
        every { y } returns 64
        every { z } returns 0
        every { blockData } returns data
    }

    @Test
    fun `unchanged blocks are equal`() {
        val data = mockk<BlockData>()

        assertEquals(HashedBlock.from(blockAt(0, data)), HashedBlock.from(blockAt(0, data)))
    }

    @Test
    fun `replaced blocks differ`() {
        val old = HashedBlock.from(blockAt(0, mockk<BlockData>()))
        val new = HashedBlock.from(blockAt(0, mockk<BlockData>()))

        assertNotEquals(old, new)
    }

    @Test
    fun `other positions differ`() {
        val data = mockk<BlockData>()

        assertNotEquals(HashedBlock.from(blockAt(0, data)), HashedBlock.from(blockAt(1, data)))
    }
}
