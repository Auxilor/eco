package wiki.ecohub.internal.spigot.proxy.common.item

import net.minecraft.core.component.DataComponents
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.inventory.ItemFlag
import net.minecraft.world.item.ItemStack as NMSItemStack

/**
 * Item flags on 1.21.4, where each component carries its own tooltip toggle. The server's item
 * meta already maps every flag onto those toggles, so it is used through a mirror of the stack.
 *
 * Paper's item meta forgets to hide the attributes of an item without its own attribute modifiers, so that
 * toggle is always set directly.
 */
object TooltipFlags {
    /**
     * Add item flags through the item meta.
     *
     * @param handle The item.
     * @param hideFlags The flags to add.
     */
    fun add(handle: NMSItemStack, hideFlags: Array<out ItemFlag>) {
        val mirror = CraftItemStack.asCraftMirror(handle)
        val meta = mirror.itemMeta ?: return
        val hidesAttributes = ItemFlag.HIDE_ATTRIBUTES in hideFlags || hidesAttributes(handle)

        hideFlags.forEach { meta.addItemFlags(it) }
        mirror.itemMeta = meta

        if (hidesAttributes) {
            showAttributes(handle, false)
        }
    }

    /**
     * @return Whether the item had item meta to change.
     */
    fun remove(handle: NMSItemStack, hideFlags: Array<out ItemFlag>): Boolean {
        val mirror = CraftItemStack.asCraftMirror(handle)
        val meta = mirror.itemMeta ?: return false
        val hidesAttributes = ItemFlag.HIDE_ATTRIBUTES !in hideFlags && hidesAttributes(handle)

        hideFlags.forEach { meta.removeItemFlags(it) }
        mirror.itemMeta = meta
        showAttributes(handle, !hidesAttributes)

        return true
    }

    /**
     * Check if an item has an item flag.
     *
     * @param handle The item.
     * @param flag The flag.
     * @return If the item has the flag.
     */
    fun has(handle: NMSItemStack, flag: ItemFlag): Boolean =
        if (flag == ItemFlag.HIDE_ATTRIBUTES) {
            hidesAttributes(handle)
        } else {
            CraftItemStack.asCraftMirror(handle).itemMeta?.hasItemFlag(flag) == true
        }

    private fun hidesAttributes(handle: NMSItemStack): Boolean =
        handle.get(DataComponents.ATTRIBUTE_MODIFIERS)?.showInTooltip == false

    private fun showAttributes(handle: NMSItemStack, isShown: Boolean) {
        val modifiers = handle.get(DataComponents.ATTRIBUTE_MODIFIERS) ?: return

        if (modifiers.showInTooltip != isShown) {
            handle.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers.withTooltip(isShown))
        }
    }
}
