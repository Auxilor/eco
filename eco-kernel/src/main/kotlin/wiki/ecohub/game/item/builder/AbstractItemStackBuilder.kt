package wiki.ecohub.game.item.builder

import com.google.common.base.Preconditions
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.config.Config
import wiki.ecohub.config.toPlainValues
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.addItemFlagNames
import wiki.ecohub.game.item.legacyDisplayName
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.modelData
import wiki.ecohub.game.item.setPersistentData
import wiki.ecohub.game.item.unbreakable
import wiki.ecohub.game.item.withComponents
import wiki.ecohub.ui.text.StringUtils
import java.util.Collections
import java.util.function.Supplier

/**
 * Abstract item builder class to build items.
 *
 * Prevents NPEs.
 *
 * @param U Itself.
 */
@Suppress("UNCHECKED_CAST")
open class AbstractItemStackBuilder<U : AbstractItemStackBuilder<U>> : ItemBuilder {
    /**
     * The ItemStack.
     */
    private val base: ItemStack

    /**
     * The data components to apply when building.
     */
    private val components: MutableMap<String, Any?> = Collections.synchronizedMap(LinkedHashMap())

    /**
     * Create a new ItemStackBuilder.
     *
     * @param material The material.
     */
    protected constructor(material: Material) : this(ItemStack(material))

    /**
     * Create a new ItemStackBuilder to modify an existing item.
     *
     * @param item The item to start with.
     */
    protected constructor(item: TestableItem) : this(item.getItem())

    /**
     * Create a new ItemStackBuilder to modify an existing item.
     *
     * @param base The ItemStack to start with.
     */
    protected constructor(base: ItemStack) {
        if (base.type.isAir) {
            base.type = materialOf("minecraft:stone")
        }

        this.base = base
    }

    override fun setAmount(amount: Int): U {
        Preconditions.checkArgument(amount >= 1)
        base.amount = amount
        return this as U
    }

    override fun setAmount(amount: Supplier<out Int?>): U = setAmount(amount.get())

    override fun addEnchantment(
        enchantment: Enchantment?,
        level: Int
    ): U {
        if (enchantment == null) {
            return this as U
        }

        base.addUnsafeEnchantment(enchantment, level)
        return this as U
    }

    override fun addEnchantment(
        enchantment: Supplier<Enchantment>,
        level: Supplier<Int>
    ): U = addEnchantment(enchantment.get(), level.get())

    override fun setDisplayName(name: String): U {
        base.legacyDisplayName = StringUtils.format(name)
        return this as U
    }

    override fun setDisplayName(name: Supplier<out String?>): U =
        name.get()?.let { setDisplayName(it) } ?: this as U

    override fun addLoreLine(line: String): U {

        val fis = FastItemStack.wrap(base)

        val lore = fis.getLore().toMutableList()
        lore.add(StringUtils.format(line))
        fis.setLore(lore)

        return this as U
    }

    override fun addLoreLine(line: Supplier<out String?>): U =
        line.get()?.let { addLoreLine(it) } ?: this as U

    override fun addLoreLines(lines: List<String>): U {

        val fis = FastItemStack.wrap(base)

        val lore = fis.getLore().toMutableList()

        for (line in lines) {
            lore.add(StringUtils.format(line))
        }

        fis.setLore(lore)

        return this as U
    }

    override fun addLoreLines(lines: Supplier<out List<String>?>): U =
        lines.get()?.let { addLoreLines(it) } ?: this as U

    override fun addItemFlag(vararg itemFlags: ItemFlag): U {
        itemFlags.forEach { base.addItemFlagNames(it.name) }

        return this as U
    }

    override fun addItemFlag(itemFlags: Supplier<out Array<ItemFlag>?>): U {
        itemFlags.get()?.forEach { addItemFlag(it) }

        return this as U
    }

    override fun <A, B : Any> writeMetaKey(
        key: NamespacedKey,
        type: PersistentDataType<A, B>,
        value: B
    ): U {
        base.setPersistentData(key.toString(), type.complexType.kotlin, value)

        return this as U
    }

    override fun <A, B : Any> writeMetaKey(
        key: Supplier<NamespacedKey>,
        type: Supplier<PersistentDataType<A, B>>,
        value: Supplier<B>
    ): U = writeMetaKey(key.get(), type.get(), value.get())

    override fun setUnbreakable(unbreakable: Boolean): U {
        base.unbreakable = unbreakable

        return this as U
    }

    override fun setUnbreakable(unbreakable: Supplier<out Boolean?>): U =
        unbreakable.get()?.let { setUnbreakable(it) } ?: this as U

    override fun setCustomModelData(data: Int?): U {
        base.modelData = data

        return this as U
    }

    override fun setCustomModelData(data: Supplier<out Int?>): U =
        data.get()?.let { setCustomModelData(it) } ?: this as U

    override fun setComponents(components: Map<String, Any?>): U {
        this.components.putAll(components)

        return this as U
    }

    override fun setComponents(components: Config): U = setComponents(components.toPlainValues())

    override fun build(): ItemStack {

        if (components.isEmpty()) {
            return base
        }

        return base.withComponents(components).item
    }

    /**
     * Get the base ItemStack.
     *
     * @return The base ItemStack.
     */
    protected open fun getBase(): ItemStack = base
}
