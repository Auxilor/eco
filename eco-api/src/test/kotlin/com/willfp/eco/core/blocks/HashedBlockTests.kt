package com.willfp.eco.core.blocks

import io.mockk.every
import io.mockk.mockk
import org.bukkit.block.Block
import org.bukkit.block.data.BlockData
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

internal class HashedBlockTests {
    private fun blockAt(position: Int, data: BlockData): Block {
        val block = mockk<Block>()

        every { block.world.name } returns "world"
        every { block.x } returns position
        every { block.y } returns 64
        every { block.z } returns 0
        every { block.blockData } returns data

        return block
    }

    @Test
    fun `unchanged blocks are equal`() {
        val data = mockk<BlockData>()

        Assertions.assertEquals(HashedBlock.of(blockAt(0, data)), HashedBlock.of(blockAt(0, data)))
    }

    @Test
    fun `replaced blocks differ`() {
        val old = HashedBlock.of(blockAt(0, mockk<BlockData>()))
        val new = HashedBlock.of(blockAt(0, mockk<BlockData>()))

        Assertions.assertNotEquals(old, new)
    }

    @Test
    fun `other positions differ`() {
        val data = mockk<BlockData>()

        Assertions.assertNotEquals(HashedBlock.of(blockAt(0, data)), HashedBlock.of(blockAt(1, data)))
    }
}
