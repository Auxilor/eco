package wiki.ecohub.game.item

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.game.item.lookup.CustomItemTag
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.ItemTag
import wiki.ecohub.game.item.lookup.TestableStack

class ItemsTagLookupTests {
    companion object {
        private val eco = mockk<Eco>(relaxed = true)
        private val example = mockk<ItemStack>(relaxed = true)

        @JvmStatic
        @BeforeAll
        fun setUp() {
            mockkObject(Eco)
            every { Eco.get() } returns eco
            every { eco.createNamespacedKey(any(), any()) } answers {
                NamespacedKey(firstArg<String>(), secondArg<String>())
            }
            mockkObject(Material.STONE)
            every { Material.STONE.isAir } returns false

            Items.registerTag(object : CustomItemTag(NamespacedKey("eco", "test_tag")) {
                override fun matches(itemStack: ItemStack): Boolean = true
                override fun getExampleItem(): ItemStack = example
            })
            Items.registerTag(object : ItemTag {
                override fun getIdentifier(): String = "test_logs"
                override fun matches(itemStack: ItemStack): Boolean = true
                override fun getExampleItem(): ItemStack = example
            })
        }

        @JvmStatic
        @AfterAll
        fun tearDown() {
            unmockkObject(Eco)
            unmockkObject(Material.STONE)
        }
    }

    @Test
    fun `namespaced custom tag`() {
        assertFalse(Items.lookup("#eco:test_tag") is EmptyTestableItem)
    }

    @Test
    fun `plain tag`() {
        assertFalse(Items.lookup("#test_logs") is EmptyTestableItem)
    }

    @Test
    fun `plain tag with amount token`() {
        val item = Items.lookup("#test_logs 5")
        assertTrue(item is TestableStack)
        assertEquals(5, (item as TestableStack).amount)
    }

    @Test
    fun `custom tag with an amount`() {
        val item = Items.lookup("#eco:test_tag 3")
        assertTrue(item is TestableStack, "got $item")
    }
}
