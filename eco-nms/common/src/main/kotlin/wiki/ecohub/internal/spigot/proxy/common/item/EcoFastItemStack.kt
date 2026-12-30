package wiki.ecohub.internal.spigot.proxy.common.item

import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.format.TextDecoration
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ItemLore
import net.minecraft.world.item.enchantment.ItemEnchantments
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.craftbukkit.enchantments.CraftEnchantment
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.internal.spigot.proxy.common.SpigotInternals
import wiki.ecohub.internal.spigot.proxy.common.asNMSStack
import wiki.ecohub.internal.spigot.proxy.common.makePdc
import wiki.ecohub.internal.spigot.proxy.common.mergeIfNeeded
import wiki.ecohub.internal.spigot.proxy.common.setPdc
import wiki.ecohub.internal.spigot.proxy.common.toAdventure
import wiki.ecohub.internal.spigot.proxy.common.toItem
import wiki.ecohub.internal.spigot.proxy.common.toMaterial
import wiki.ecohub.internal.spigot.proxy.common.toNMS
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.toComponent
import wiki.ecohub.ui.text.toLegacy
import kotlin.math.max
import net.minecraft.network.chat.Component as NMSComponent
import net.minecraft.world.item.ItemStack as NMSItemStack

private val unstyledComponent = Component.empty().style {
    it.color(null).decoration(TextDecoration.ITALIC, false)
}

/**
 * Resets the implicit client-side italic on names/lore.
 *
 * With `use-vanilla-item-name-format` enabled, this only touches styled (colored/formatted)
 * components, leaving bare ones untouched so they keep vanilla's compact custom_name format
 * (needed for resource packs keyed off custom_name, and correct anvil rename behavior).
 *
 * With it disabled (default), every component - styled or bare - is wrapped so italics are
 * always forced off, matching eco's pre-vanilla-accurate-components behavior. This avoids a
 * regression where bare lore/name lines, which previously never rendered italic, pick up the
 * client's implicit italic default.
 *
 * Implementation notes:
 * - `if (style().insertion(null) == Style.empty())`: Compared, as `isEmpty` is only true for the one empty style.
 *   Display lines are plain text or styled text inside a component that only has eco's marker as its insertion,
 *   so the text inside decides.
 * - `if (this is TextComponent && content().isEmpty() && style() == unstyle...`: Already wrapped, don't nest another wrapper around it on every display cycle.
 */
fun Component.unstyled(): Component {
    val useVanillaFormat = Eco.get().getEcoPlugin().configYml.getBool("use-vanilla-item-name-format")

    if (!useVanillaFormat) {
        if (this is TextComponent && content().isEmpty() && style() == unstyledComponent.style()) {
            return this
        }

        return unstyledComponent.append(this)
    }

    if (style().isEmpty) return this
    if (style().insertion(null) == Style.empty()) return this.children(children().map { it.unstyled() })
    return this.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)
}

/**
 * A [FastItemStack] that writes its changes back to the item on demand.
 */
interface ImplementedFIS : FastItemStack {
    /**
     * Write pending changes, including the persistent data container, back to the item.
     */
    fun apply()
}

/**
 * Persistent data container that applies its [ImplementedFIS] after every write or removal.
 *
 * @property handle The container that is delegated to.
 * @param fis The item to apply after changes.
 */
class ContinuallyAppliedPersistentDataContainer(
    val handle: PersistentDataContainer,
    private val fis: ImplementedFIS
) : PersistentDataContainer by handle {
    override fun <T : Any, Z : Any> set(key: NamespacedKey, type: PersistentDataType<T, Z>, value: Z) {
        handle.set(key, type, value)
        fis.apply()
    }

    override fun remove(key: NamespacedKey) {
        handle.remove(key)
        fis.apply()
    }

    override fun readFromBytes(bytes: ByteArray) {
        handle.readFromBytes(bytes)
    }

    // Abstract on PersistentDataContainerView since 1.21.10, which this module doesn't compile
    // against, so it can't be an override or delegated; without it the call is an AbstractMethodError.
    /**
     * Get the number of keys in the container.
     *
     * @return The key count.
     */
    // Called by newer servers.
    @Suppress("U002")
    fun getSize(): Int = handle.keys.size

    // Abstract since Paper 26.3 build 227, and absent from this module's API, so it is reached by reflection.
    /**
     * Get the primitive storage type of a key, read from the handle by reflection.
     *
     * @param key The key.
     * @return The storage type, or null if there is none.
     */
    fun getPrimitiveStorageType(key: Key): PersistentDataType<*, *>? =
        handle.javaClass.getMethod("getPrimitiveStorageType", Key::class.java)
            .invoke(handle, key) as? PersistentDataType<*, *>
}

/**
 * [FastItemStack] that reads and writes the NMS item's data components directly.
 *
 * Changes are applied to the backing item straight away; non-CraftBukkit items are merged back with `mergeIfNeeded`.
 *
 * @param item The item to wrap.
 */
class EcoFastItemStack(
    private val item: ItemStack,
) : ImplementedFIS {
    private val bukkit: ItemStack = item

    private val handle = bukkit.asNMSStack()

    private val pdcDelegate = lazy { (handle.get(DataComponents.CUSTOM_DATA)?.copyTag() ?: CompoundTag()).makePdc() }

    private val pdc by pdcDelegate

    override fun getEnchants(checkStored: Boolean): Map<Enchantment, Int> {
        val enchantments = handle.get(DataComponents.ENCHANTMENTS) ?: ItemEnchantments.EMPTY

        val map = mutableMapOf<Enchantment, Int>()

        for ((enchantment, level) in enchantments.entrySet()) {
            val bukkit = CraftEnchantment.minecraftHolderToBukkit(enchantment)

            map[bukkit] = level
        }

        if (checkStored) {
            val stored = handle.get(DataComponents.STORED_ENCHANTMENTS) ?: return map

            for ((enchantment, level) in stored.entrySet()) {
                val bukkit = CraftEnchantment.minecraftHolderToBukkit(enchantment)

                map[bukkit] = max(a = map.getOrDefault(bukkit, 0), b = level)
            }
        }

        return map
    }

    override fun getEnchantmentLevel(
        enchantment: Enchantment,
        checkStored: Boolean
    ): Int {
        val minecraft = CraftEnchantment.bukkitToMinecraftHolder(enchantment)

        val enchantments = handle.get(DataComponents.ENCHANTMENTS) ?: return 0
        var level = enchantments.getLevel(minecraft)

        if (checkStored) {
            val storedEnchantments = handle.get(DataComponents.STORED_ENCHANTMENTS) ?: return level
            level = max(a = level, b = storedEnchantments.getLevel(minecraft))
        }

        return level
    }

    override fun setLore(lore: List<String>?) {
        setLoreComponents(lore?.map { it.toComponent() })
    }

    override fun setLoreComponents(lore: List<Component>?) {
        if (lore == null) {
            handle.set<ItemLore>(DataComponents.LORE, null)
        } else {
            val components = lore
                .map { it.unstyled() }
                .map { it.toNMS() }

            handle.set(
                DataComponents.LORE, ItemLore(
                    components,
                    components
                )
            )
        }

        apply()
    }

    override fun getLoreComponents(): List<Component> = handle.get(DataComponents.LORE)?.run { lines.map { it.toAdventure() } }.orEmpty()

    override fun getLore(): List<String> =
        getLoreComponents().map { StringUtils.toLegacy(it) }

    override fun setDisplayName(name: Component?) {
        if (name == null) {
            handle.set<NMSComponent>(DataComponents.ITEM_NAME, null)
            handle.set<NMSComponent>(DataComponents.CUSTOM_NAME, null)
        } else {
            handle.set(
                DataComponents.CUSTOM_NAME,
                name.unstyled().toNMS()
            )
        }

        apply()
    }

    override fun setDisplayName(name: String?) {
        setDisplayName(name?.toComponent())
    }

    override fun getDisplayNameComponent(): Component {
        return handle.get(DataComponents.CUSTOM_NAME)?.toAdventure()
            ?: handle.get(DataComponents.ITEM_NAME)?.toAdventure()
            ?: Component.translatable(bukkit.type.toItem().descriptionId)
    }

    override fun getDisplayName(): String = getDisplayNameComponent().toLegacy()

    override fun addItemFlags(vararg hideFlags: ItemFlag) {
        TooltipFlags.add(handle, hideFlags)
        apply()
    }

    override fun removeItemFlags(vararg hideFlags: ItemFlag) {
        if (TooltipFlags.remove(handle, hideFlags)) {
            apply()
        }
    }

    override fun getItemFlags(): Set<ItemFlag> {
        val currentFlags = mutableSetOf<ItemFlag>()
        for (f in ItemFlag.entries) {
            if (hasItemFlag(f)) {
                currentFlags.add(f)
            }
        }
        return currentFlags
    }

    override fun hasItemFlag(flag: ItemFlag): Boolean = TooltipFlags.has(handle, flag)

    override fun getRepairCost(): Int = handle.get(DataComponents.REPAIR_COST) ?: 0

    override fun setRepairCost(cost: Int) {
        handle.set(DataComponents.REPAIR_COST, cost)

        apply()
    }

    override fun getPersistentDataContainer(): PersistentDataContainer = ContinuallyAppliedPersistentDataContainer(this.pdc, this)

    override fun getAmount(): Int = handle.count

    override fun setAmount(amount: Int) {
        handle.count = amount
        apply()
    }

    override fun setType(material: Material) {
        if (Platform.current.isPaper) {
            @Suppress("DEPRECATION")
            handle.item = material.toItem()
        } else {
            SpigotInternals.setItem(handle, material.toItem())
        }
        apply()
    }

    override fun getType(): Material = handle.item.toMaterial()

    /*
    Custom model data doesn't work based on an integer since 1.21.3, so these methods do nothing
     */

    override fun getCustomModelData(): Int? =
        null

    override fun setCustomModelData(data: Int?) {
        if (data == null) {
            handle.remove(DataComponents.CUSTOM_MODEL_DATA)
        }

        apply()
    }

    // END

    override fun equals(other: Any?): Boolean {
        if (other !is EcoFastItemStack) {
            return false
        }

        return other.hashCode() == this.hashCode()
    }

    override fun hashCode(): Int = NMSItemStack.hashItemAndComponents(handle)

    override fun apply() {
        if (pdcDelegate.isInitialized()) {
            val customData = handle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
            val updated = customData.update {
                it.setPdc(pdc)
            }

            if (updated.isEmpty) {
                handle.remove(DataComponents.CUSTOM_DATA)
            } else {
                handle.set(DataComponents.CUSTOM_DATA, updated)
            }
        }

        bukkit.mergeIfNeeded(handle)
    }

    override fun unwrap(): ItemStack = item
}
