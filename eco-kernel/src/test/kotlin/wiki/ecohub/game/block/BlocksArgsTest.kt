package wiki.ecohub.game.block

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.block.data.BlockData
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.game.block.lookup.BlockArgParseResult
import wiki.ecohub.game.block.lookup.BlockArgParser

class BlocksArgsTest {
    companion object {
        private val eco = mockk<Eco>(relaxed = true)
        private lateinit var custom: CustomBlock

        @JvmStatic
        @BeforeAll
        fun setUp() {
            mockkObject(Eco)
            every { Eco.get() } returns eco
            every { eco.createNamespacedKey(any(), any()) } answers {
                NamespacedKey(firstArg<String>(), secondArg<String>())
            }

            custom = CustomBlock(
                key = NamespacedKey("eco", "args_test"),
                test = { true },
                provider = { mockk() },
                hardness = 3f
            )
            custom.register()
            Blocks.registerArgParser(LitParser)
        }

        @JvmStatic
        @AfterAll
        fun tearDown() {
            Blocks.removeCustom(custom.getKey())
            unmockkObject(Eco)
        }
    }

    private object LitParser : BlockArgParser {
        override fun parseArguments(args: Array<out String>, blockData: BlockData): BlockArgParseResult? = null

        override fun parseCustomArguments(args: Array<out String>, block: CustomBlock): BlockArgParseResult? =
            if ("test_lit" in args) BlockArgParseResult(test = { it.isBlockPowered }, modifier = {}) else null
    }

    @Test
    fun `custom blocks take arguments`() {
        val block = Blocks.lookup("eco:args_test test_lit")

        assertTrue(block.matches(mockk<Block> { every { isBlockPowered } returns true }))
        assertFalse(block.matches(mockk<Block> { every { isBlockPowered } returns false }))
        assertTrue(block.hardness() == 3f)
    }

    @Test
    fun `unknown arguments are ignored`() {
        assertSame(custom, Blocks.lookup("eco:args_test age:3"))
    }
}
