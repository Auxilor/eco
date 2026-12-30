package wiki.ecohub.internal.spigot.proxy.v26_2

import com.mojang.brigadier.exceptions.CommandSyntaxException
import com.mojang.serialization.Dynamic
import net.minecraft.SharedConstants
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.SnbtPrinterTagVisitor
import net.minecraft.nbt.TagParser
import net.minecraft.server.MinecraftServer
import net.minecraft.util.datafix.fixes.References
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.craftbukkit.util.CraftMagicNumbers
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.nms.item.SNBTConverterProxy
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.lookup.TestableStack
import wiki.ecohub.internal.spigot.proxy.v26_1_2.common.asBukkitStack
import net.minecraft.world.item.ItemStack as NMSItemStack

// The 1.20.4 data version.
private const val DEFAULT_DATA_VERSION = 3700

/**
 * This version's [SNBTConverterProxy], converting items to and from SNBT.
 */
class SNBTConverter : SNBTConverterProxy {
    // Implementation notes:
    // - `if (dataVersion == CraftMagicNumbers.INSTANCE.dataVersion)`: If the data version is the same as the server's data version, we don't need to fix it
    private fun parseItemSNBT(snbt: String): CompoundTag? {
        val nbt = runCatching { TagParser.parseCompoundFully(snbt) }.getOrNull() ?: return null
        val dataVersion = if (nbt.contains("DataVersion")) {
            nbt.getInt("DataVersion").get()
        } else {
            null
        }

        if (dataVersion == CraftMagicNumbers.INSTANCE.dataVersion) {
            return nbt
        }

        return MinecraftServer.getServer().fixerUpper.update(
            References.ITEM_STACK,
            Dynamic(NbtOps.INSTANCE, nbt),
            dataVersion ?: DEFAULT_DATA_VERSION,
            CraftMagicNumbers.INSTANCE.dataVersion
        ).value as CompoundTag
    }

    override fun fromSNBT(snbt: String): ItemStack? {
        try {
            val parsed = TagParser.parseCompoundFully(snbt)
            val dataVersion = parsed.getIntOr("DataVersion", 0)
            val converted = MinecraftServer.getServer().fixerUpper.update(
                References.ITEM_STACK,
                Dynamic(NbtOps.INSTANCE, parsed),
                dataVersion,
                SharedConstants.getCurrentVersion().dataVersion().version()
            ).getValue() as? CompoundTag
            val minecraftStack = NMSItemStack.CODEC.parse(
                MinecraftServer.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE),
                converted
            ).getOrThrow()
            return minecraftStack.asBukkitStack()
        } catch (_: CommandSyntaxException) {
            return null
        }
    }

    override fun toSNBT(itemStack: ItemStack): String {
        val compoundTag = NMSItemStack.CODEC.encodeStart(
            MinecraftServer.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE),
            CraftItemStack.asNMSCopy(itemStack)
        ).getOrThrow() as CompoundTag
        compoundTag.putInt("DataVersion", SharedConstants.getCurrentVersion().dataVersion().version())
        return SnbtPrinterTagVisitor().visit(compoundTag)
    }

    override fun makeSNBTTestable(snbt: String): TestableItem {
        try {
            val tag = parseItemSNBT(snbt) ?: return EmptyTestableItem()
            val exact = tag.contains("DataVersion")
            tag.remove("Count")
            val minecraftStack = NMSItemStack.CODEC.parse(
                MinecraftServer.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE),
                tag
            ).getOrThrow()
            val item = minecraftStack.asBukkitStack()

            if (exact) {
                tag.remove("DataVersion")
                tag.remove("count")
                val testable = SNBTTestableItem(item, tag, true)
                return if (item.amount > 1) TestableStack(testable, item.amount) else testable
            }

            return SNBTTestableItem(item, tag)
        } catch (_: CommandSyntaxException) {
            return EmptyTestableItem()
        }

    }

    /**
     * With [exact], every value in the tag must be on the item. Without it only the tag's
     * keys are checked, which is what configs written by hand have always had.
     */
    class SNBTTestableItem(
        private val item: ItemStack,
        private val tag: CompoundTag,
        private val exact: Boolean = false
    ) : TestableItem {
        override fun matches(itemStack: ItemStack?): Boolean {
            if (itemStack == null) {
                return false
            }

            val bukkitStack = itemStack
            val nmsTag = NMSItemStack.CODEC.encodeStart(
                MinecraftServer.getServer().registryAccess().createSerializationContext(NbtOps.INSTANCE),
                CraftItemStack.asNMSCopy(bukkitStack)
            ).getOrThrow() as CompoundTag
            nmsTag.remove("Count")
            val merged = if (exact) nmsTag.copy().merge(tag) else tag.copy().merge(nmsTag)
            return merged == nmsTag && bukkitStack.type == item.type
        }

        override fun getItem(): ItemStack = item
    }
}
