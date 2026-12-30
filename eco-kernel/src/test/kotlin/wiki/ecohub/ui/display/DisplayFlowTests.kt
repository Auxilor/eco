package wiki.ecohub.ui.display

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.FastItemStack
import java.util.concurrent.CopyOnWriteArrayList

class DisplayFlowTests {
    private class FakeRecorder : DisplayRecorder {
        var lore: List<Component> = emptyList()
        var writes = 0
        var restores = 0
        var recorded: IntArray? = null
        var reads = 0
        var maybeDisplayed = false

        override fun mirror(itemStack: ItemStack): ItemStack = itemStack

        override fun getLoreState(itemStack: ItemStack): Any = lore

        override fun getLore(loreState: Any?): List<Component> {
            reads++
            return (loreState as? List<*>).orEmpty().filterIsInstance<Component>()
        }

        override fun mayHaveDisplayLines(itemStack: ItemStack): Boolean = maybeDisplayed

        override fun setLore(itemStack: ItemStack, lore: List<Component>) {
            writes++
            this.lore = ArrayList(lore)
        }

        override fun record(itemStack: ItemStack, snapshot: ItemStack, displayLines: IntArray) {
            recorded = displayLines
        }

        override fun restore(itemStack: ItemStack): Boolean {
            restores++
            return false
        }
    }

    private val plugin = mockk<EcoPlugin>(relaxed = true)
    private val recorder = FakeRecorder()
    private val modules = CopyOnWriteArrayList<DisplayModule>()
    private val foreign = Component.text("Foreign")
    private val stone = mockk<Material> { every { isAir } returns false }
    private var fastReads = 0
    private val fastWrites = CopyOnWriteArrayList<List<Component>>()
    private val air = mockk<Material> { every { isAir } returns true }

    @BeforeEach
    fun mockEco() {
        val fastItemStack = mockk<FastItemStack>(relaxed = true)
        every { fastItemStack.getLoreComponents() } answers {
            fastReads++
            recorder.lore
        }
        every { fastItemStack.setLoreComponents(any()) } answers {
            fastWrites += firstArg<List<Component>>()
        }

        val eco = mockk<Eco>(relaxed = true)
        every { eco.getDisplayRecorder() } returns recorder
        every { eco.createFastItemStack(any()) } returns fastItemStack

        mockkObject(Eco)
        every { Eco.get() } returns eco

        recorder.lore = listOf(foreign)
    }

    @AfterEach
    fun cleanUp() {
        modules.forEach { Display.unregisterDisplayModule(it) }
        unmockkObject(Eco)
    }

    private fun register(module: DisplayModule) {
        modules += module
        Display.registerDisplayModule(module)
    }

    private fun item(material: Material = stone): ItemStack {
        val itemStack = mockk<ItemStack>(relaxed = true)
        every { itemStack.type } returns material
        every { itemStack.amount } returns 1
        every { itemStack.hasItemMeta() } returns true
        every { itemStack.clone() } returns mockk(relaxed = true)
        return itemStack
    }

    @Test
    @DisplayName("lines from the new api are written once next to untouched foreign lore")
    fun `lines from new api written`() {
        register(object : DisplayModule(plugin, 1) {
            override fun display(context: DisplayContext) {
                context.getLore().append(listOf(Component.text("Eco")))
            }
        })

        Display.render(item())

        assertEquals(1, recorder.writes)
        assertSame(foreign, recorder.lore[0])
        assertTrue(Display.isDisplayLine(recorder.lore[1]))
        assertArrayEquals(intArrayOf(1), recorder.recorded)
    }

    @Test
    @DisplayName("a legacy module that changes nothing writes no lore")
    fun `legacy module changes nothing`() {
        register(object : DisplayModule(plugin, 1) {
            override fun display(itemStack: ItemStack, player: Player?, args: Array<out Any>)= Unit
        })

        Display.render(item())

        assertEquals(0, recorder.writes)
        assertEquals(listOf(foreign), recorder.lore)
        assertArrayEquals(intArrayOf(), recorder.recorded)
    }

    @Test
    @DisplayName("legacy and new modules combine without restyling foreign lore")
    fun `legacy new modules combine`() {
        register(object : DisplayModule(plugin, 1) {
            override fun display(context: DisplayContext) {
                context.getLore().append(listOf(Component.text("Eco")))
            }
        })

        register(object : DisplayModule(plugin, 2) {
            override fun display(itemStack: ItemStack, args: Array<out Any>) {
                recorder.setLore(itemStack, recorder.lore.map { Component.text().append(it).build() } + Component.text("§zLegacy"))
            }
        })

        Display.render(item())

        assertSame(foreign, recorder.lore[0])
        assertEquals(3, recorder.lore.size)
        assertTrue(Display.isDisplayLine(recorder.lore[1]))
        assertTrue(Display.isDisplayLine(recorder.lore[2]))
        assertArrayEquals(intArrayOf(1, 2), recorder.recorded)
    }

    @Test
    @DisplayName("consecutive legacy modules render the lore once after all modules")
    fun `consecutive legacy modules`() {
        for (weight in 1..2) {
            register(object : DisplayModule(plugin, weight) {
                override fun display(itemStack: ItemStack, args: Array<out Any>) {
                    recorder.setLore(itemStack, recorder.lore + Component.text("§zLegacy $weight"))
                }
            })
        }

        Display.render(item())

        assertEquals(3, recorder.writes)
        assertSame(foreign, recorder.lore[0])
        assertArrayEquals(intArrayOf(1, 2), recorder.recorded)
    }

    @Test
    @DisplayName("display restores an already displayed item first")
    fun `display restores already`() {
        Display.render(item())

        assertTrue(recorder.restores > 0)
    }

    @Test
    @DisplayName("lore is not read when no module touches it")
    fun `untouched lore is not read`() {
        register(object : DisplayModule(plugin, 1) {
            override fun display(context: DisplayContext) {
                context.getLore().append(emptyList())
            }
        })

        Display.render(item())

        assertEquals(0, recorder.reads)
        assertEquals(0, fastReads)
        assertEquals(0, recorder.writes)
        assertSame(foreign, recorder.lore[0])
        assertArrayEquals(intArrayOf(), recorder.recorded)
    }

    @Test
    @DisplayName("lore is read once when a module adds lines")
    fun `changed lore is read once`() {
        register(object : DisplayModule(plugin, 1) {
            override fun display(context: DisplayContext) {
                context.getLore().append(listOf(Component.text("Eco")))
            }
        })

        Display.render(item())

        assertEquals(1, recorder.reads)
        assertEquals(0, fastReads)
        assertEquals(1, recorder.writes)
    }

    @Test
    @DisplayName("a legacy module is matched against the lore from before it ran")
    fun `legacy matched to old lore`() {
        val replaced = Component.text("Replaced")

        register(object : DisplayModule(plugin, 1) {
            override fun display(itemStack: ItemStack, args: Array<out Any>) {
                recorder.setLore(itemStack, listOf(replaced, Component.text().append(foreign).build()))
            }
        })

        Display.render(item())

        assertEquals(2, recorder.lore.size)
        assertSame(replaced, recorder.lore[0])
        assertSame(foreign, recorder.lore[1])
    }

    @Test
    @DisplayName("revert reads no lore on an item without display lines")
    fun `revert skips clean lore`() {
        Display.revert(item())

        assertEquals(0, fastReads)
        assertTrue(fastWrites.isEmpty())
    }

    @Test
    @DisplayName("revert strips display lines and nothing else")
    fun `revert strips display lines`() {
        recorder.maybeDisplayed = true
        recorder.lore = listOf(foreign, Component.text("Eco").insertion("eco:display"))

        Display.revert(item())

        assertEquals(listOf(listOf<Component>(foreign)), fastWrites)
    }

    @Test
    fun `air is left alone`() {
        register(object : DisplayModule(plugin, 1) {
            override fun display(context: DisplayContext) {
                context.getLore().append(listOf(Component.text("Eco")))
            }
        })

        Display.render(item(air))

        assertEquals(0, recorder.writes)
        assertEquals(0, recorder.restores)
        assertNull(recorder.recorded)
        assertFalse(recorder.lore.any { Display.isDisplayLine(it) })
    }
}
