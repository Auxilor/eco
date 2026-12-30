package wiki.ecohub.internal.spigot.proxy.v1_21_8

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import net.kyori.adventure.text.Component
import net.minecraft.SharedConstants
import net.minecraft.core.RegistryAccess
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.server.Bootstrap
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemLore
import org.bukkit.craftbukkit.CraftRegistry
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import wiki.ecohub.core.Eco
import wiki.ecohub.internal.spigot.proxy.common.CommonsProvider
import wiki.ecohub.internal.spigot.proxy.common.item.EcoFastItemStack
import wiki.ecohub.internal.spigot.proxy.common.toAdventure
import wiki.ecohub.internal.spigot.proxy.common.toNMS
import wiki.ecohub.ui.display.Display
import java.io.File
import java.nio.file.Files
import java.util.Random
import net.minecraft.network.chat.Component as NMSComponent
import net.minecraft.world.item.ItemStack as NMSItemStack

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DisplayRecordsTests {
    private val keyFile: File = Files.createTempDirectory("eco-display-records").resolve("display-keys.dat").toFile()

    private val registries by lazy { RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY) }

    private val records by lazy { newRecords() }

    private val foreign = Component.text("Foreign")

    private val displayLine = Component.text("Eco").insertion("eco:display")

    @BeforeAll
    fun bootstrap() {
        SharedConstants.tryDetectVersion()
        Bootstrap.bootStrap()
        CraftRegistry.setMinecraftRegistry(registries)
        CommonsProvider.setIfNeeded(CommonsInitializer.CommonsProviderImpl)

        val eco = mockk<Eco>(relaxed = true)
        every { eco.getDisplayRecorder() } answers { records }
        every { eco.createFastItemStack(any()) } answers { EcoFastItemStack(firstArg()) }
        mockkObject(Eco)
        every { Eco.get() } returns eco
    }

    @AfterAll
    fun cleanUp() {
        unmockkObject(Eco)
        keyFile.parentFile.deleteRecursively()
    }

    private fun newRecords() = DisplayRecords(keyFile) { registries.createSerializationContext(NbtOps.INSTANCE) }

    private fun item(): ItemStack =
        CraftItemStack.asCraftMirror(NMSItemStack(Items.DIAMOND_SWORD).apply {
            set(DataComponents.LORE, ItemLore(listOf(foreign.toNMS())))
        })

    private fun lore(vararg lines: NMSComponent): ItemStack =
        CraftItemStack.asCraftMirror(NMSItemStack(Items.DIAMOND_SWORD).apply {
            set(DataComponents.LORE, ItemLore(lines.toList()))
        })

    private fun marked(text: String): MutableComponent =
        NMSComponent.literal(text).withStyle(Style.EMPTY.withInsertion("eco:display"))

    private fun randomLine(random: Random, depth: Int = 0): MutableComponent {
        val line = when (random.nextInt(9)) {
            0, 1, 2 -> NMSComponent.literal("")
            3 -> NMSComponent.empty()
            4 -> NMSComponent.literal("Text")
            5 -> NMSComponent.literal("§zPrefixed")
            6 -> NMSComponent.literal("x§z")
            7 -> NMSComponent.translatable("§z.key")
            else -> NMSComponent.keybind("key.jump")
        }

        when (random.nextInt(6)) {
            0 -> line.withStyle(Style.EMPTY.withInsertion("eco:display"))
            1 -> line.withStyle(Style.EMPTY.withInsertion("other"))
            2 -> line.withStyle(Style.EMPTY.withItalic(false))
            3 -> line.withStyle(Style.EMPTY.withBold(true).withInsertion("eco:display"))
        }

        if (depth < 4) {
            repeat(intArrayOf(0, 1, 1, 1, 2, 3)[random.nextInt(6)]) {
                line.append(randomLine(random, depth + 1))
            }
        }

        return line
    }

    private fun displayed(original: ItemStack, recorder: DisplayRecords = records): ItemStack {
        val displayed = original.clone()
        recorder.setLore(displayed, listOf(foreign, displayLine))
        CraftItemStack.unwrap(displayed).set(DataComponents.CUSTOM_NAME, Component.text("Name").toNMS())
        recorder.record(itemStack = displayed, snapshot = original, displayLines = intArrayOf(1))
        return displayed
    }

    private fun ItemStack.handle(): NMSItemStack = CraftItemStack.unwrap(this)

    private fun ItemStack.sealedRecord(): CompoundTag? =
        handle().get(DataComponents.CUSTOM_DATA)?.run { copyTag().getCompound("eco_display").orElse(null) }

    private fun ItemStack.withRecord(record: CompoundTag): ItemStack {
        val tag = CompoundTag()
        tag.put("eco_display", record)
        handle().set(DataComponents.CUSTOM_DATA, CustomData.of(tag))

        return this
    }

    @Test
    @DisplayName("restore gives back the exact original item")
    fun `restore gives back exact`() {
        val original = item()
        val displayed = displayed(original)

        assertNotNull(displayed.sealedRecord())
        assertTrue(records.restore(displayed))
        assertTrue(NMSItemStack.matches(original.handle(), displayed.handle()))
    }

    @Test
    @DisplayName("sealed records hide the original values")
    fun `sealed records hide original`() {
        val sealed = displayed(item()).sealedRecord()!!

        assertEquals(setOf("data", "signature"), sealed.keySet())
        assertFalse(String(sealed.getByteArray("data").orElseThrow(), Charsets.ISO_8859_1).contains("Foreign"))
    }

    @Test
    @DisplayName("a tampered record is removed without restoring")
    fun `tampered record removed`() {
        val displayed = displayed(item())
        val sealed = displayed.sealedRecord()!!
        val data = sealed.getByteArray("data").orElseThrow()
        data[data.size - 1] = (data[data.size - 1] + 1).toByte()
        sealed.putByteArray("data", data)
        displayed.withRecord(sealed)

        assertFalse(records.restore(displayed))
        assertNull(displayed.handle().get(DataComponents.CUSTOM_DATA))
        assertEquals(2, displayed.handle().get(DataComponents.LORE)!!.lines.size)
    }

    @Test
    @DisplayName("a forged record is removed without restoring")
    fun `forged record removed without`() {
        val displayed = displayed(item()).withRecord(CompoundTag().apply {
            putByteArray("data", ByteArray(32))
            putByteArray("signature", ByteArray(32))
        })

        assertFalse(records.restore(displayed))
        assertNull(displayed.sealedRecord())
    }

    @Test
    @DisplayName("records stay valid with keys read from the same file")
    fun `records stay valid keys read`() {
        val original = item()
        val displayed = displayed(original)

        assertTrue(newRecords().restore(displayed))
        assertTrue(NMSItemStack.matches(original.handle(), displayed.handle()))
    }

    @Test
    @DisplayName("nothing is recorded when display changed nothing")
    fun `nothing recorded display`() {
        val original = item()
        val displayed = original.clone()
        records.record(itemStack = displayed, snapshot = original, displayLines = intArrayOf())

        assertNull(displayed.sealedRecord())
    }

    @Test
    @DisplayName("the check on server components never misses a display line")
    fun `no display line is missed`() {
        val random = Random(20_261_106)
        var displayLines = 0
        var skipped = 0

        repeat(20_000) {
            val line = randomLine(random)
            val mayBe = records.mayHaveDisplayLines(lore(line))

            if (Display.isDisplayLine(line.toAdventure())) {
                displayLines++
                assertTrue(mayBe, line.toString())
            } else if (!mayBe) {
                skipped++
            }
        }

        assertTrue(displayLines > 2_000)
        assertTrue(skipped > 2_000)
    }

    @Test
    @DisplayName("adventure backed lines are checked the same way")
    fun `adventure lines are checked`() {
        assertTrue(records.mayHaveDisplayLines(lore(foreign.toNMS(), displayLine.toNMS())))
        assertTrue(records.mayHaveDisplayLines(lore(Component.text("§zLine").toNMS())))
        assertFalse(records.mayHaveDisplayLines(lore(foreign.toNMS())))
        assertFalse(records.mayHaveDisplayLines(CraftItemStack.asCraftMirror(NMSItemStack(Items.DIAMOND_SWORD))))
    }

    @Test
    @DisplayName("a lore state keeps standing for the lore it was taken from")
    fun `lore state keeps its lore`() {
        val item = lore(NMSComponent.literal("Before"))
        val state = records.getLoreState(item)

        records.setLore(item, listOf(Component.text("After")))

        assertEquals(listOf(Component.text("Before")), records.getLore(state))
        assertEquals(emptyList<Component>(), records.getLore(null))
    }

    @Test
    @DisplayName("display lines on an item without a record are stripped by revert")
    fun `revert strips stored lines`() {
        val item = lore(
            NMSComponent.literal("Foreign"),
            NMSComponent.empty().append(NMSComponent.empty()).append(marked("Eco")),
            NMSComponent.empty().append(NMSComponent.literal("§zLegacy"))
        )

        Display.revert(item)

        assertEquals(listOf("Foreign"), item.handle().get(DataComponents.LORE)!!.lines.map { it.string })
    }

    @Test
    @DisplayName("records over the maximum size are not written")
    fun `records over maximum size not`() {
        val original = item()
        val displayed = original.clone()
        displayed.handle().set(
            DataComponents.CUSTOM_NAME,
            Component.text("x".repeat(10_000)).toNMS()
        )
        original.handle().set(
            DataComponents.CUSTOM_NAME,
            Component.text("y".repeat(10_000)).toNMS()
        )
        records.record(itemStack = displayed, snapshot = original, displayLines = intArrayOf())

        assertNull(displayed.sealedRecord())
    }
}
