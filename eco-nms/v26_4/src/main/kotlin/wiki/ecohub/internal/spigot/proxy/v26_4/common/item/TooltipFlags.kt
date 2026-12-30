package wiki.ecohub.internal.spigot.proxy.v26_4.common.item

import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.component.TooltipDisplay
import org.bukkit.inventory.ItemFlag
import net.minecraft.world.item.ItemStack as NMSItemStack

/**
 * Same as the common implementation, except 26.4 added `splitLines` to [TooltipDisplay].
 */
object TooltipFlags {
    // By name, as Spigot has no HIDE_STORED_ENCHANTS and naming the constant would fail to load there.
    private val COMPONENTS: Map<String, DataComponentType<*>> = mapOf(
        "HIDE_ENCHANTS" to DataComponents.ENCHANTMENTS,
        "HIDE_ATTRIBUTES" to DataComponents.ATTRIBUTE_MODIFIERS,
        "HIDE_UNBREAKABLE" to DataComponents.UNBREAKABLE,
        "HIDE_DESTROYS" to DataComponents.CAN_BREAK,
        "HIDE_PLACED_ON" to DataComponents.CAN_PLACE_ON,
        "HIDE_DYE" to DataComponents.DYED_COLOR,
        "HIDE_ARMOR_TRIM" to DataComponents.TRIM,
        "HIDE_STORED_ENCHANTS" to DataComponents.STORED_ENCHANTMENTS
    )

    /**
     * Adds [hideFlags] to [handle].
     */
    fun add(handle: NMSItemStack, hideFlags: Array<out ItemFlag>) {
        val tooltip = handle.get(DataComponents.TOOLTIP_DISPLAY) ?: TooltipDisplay.DEFAULT
        handle.set(DataComponents.TOOLTIP_DISPLAY, tooltip.withFlags(hideFlags, isHidden = true))
    }

    /**
     * Removes [hideFlags] from [handle].
     *
     * @return If the item had any tooltip settings to change.
     */
    fun remove(handle: NMSItemStack, hideFlags: Array<out ItemFlag>): Boolean {
        val tooltip = handle.get(DataComponents.TOOLTIP_DISPLAY) ?: return false
        handle.set(DataComponents.TOOLTIP_DISPLAY, tooltip.withFlags(hideFlags, isHidden = false))
        return true
    }

    /**
     * If [handle] has [flag].
     */
    fun has(handle: NMSItemStack, flag: ItemFlag): Boolean {
        val tooltip = handle.get(DataComponents.TOOLTIP_DISPLAY) ?: return false

        if (flag == ItemFlag.HIDE_ADDITIONAL_TOOLTIP) {
            return tooltip.hideTooltip
        }

        return COMPONENTS[flag.name]?.let { !tooltip.shows(it) } == true
    }

    private fun TooltipDisplay.withFlags(flags: Array<out ItemFlag>, isHidden: Boolean): TooltipDisplay =
        flags.fold(this) { tooltip, flag ->
            if (flag == ItemFlag.HIDE_ADDITIONAL_TOOLTIP) {
                TooltipDisplay(tooltip.splitLines, isHidden, tooltip.hiddenComponents)
            } else {
                COMPONENTS[flag.name]?.let { tooltip.withHidden(it, isHidden) } ?: tooltip
            }
        }
}
