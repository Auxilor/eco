package wiki.ecohub.modules.menus.slot

import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.slot.captive.CaptiveFilter
import java.util.function.Predicate

/**
 * Builder to create slots.
 */
interface SlotBuilder : SlotSpecialClickBuilder {
    /**
     * Prevent captive for players that match a predicate.
     *
     * @param predicate The predicate. Returns true when the slot should not be captive.
     * @return The builder.
     */
    fun notCaptiveFor(predicate: Predicate<Player>): SlotBuilder

    /**
     * Set a whitelist for allowed captive items.
     *
     * @param filter The filter.
     * @return The builder.
     */
    fun setCaptiveFilter(filter: CaptiveFilter): SlotBuilder = this

    /**
     * Set the ItemStack updater.
     *
     * @param updater The updater.
     * @return The builder.
     */
    fun setUpdater(updater: SlotUpdater): SlotBuilder

    /**
     * Set slot to be a captive slot.
     *
     * @return The builder.
     */
    fun setCaptive(): SlotBuilder = setCaptive(false)

    /**
     * Set slot to be a captive slot.
     *
     * @param fromEmpty If an item with the same output as the rendered item counts as captive.
     * @return The builder.
     */
    fun setCaptive(fromEmpty: Boolean): SlotBuilder

    /**
     * Build the slot.
     *
     * @return The slot.
     */
    fun build(): Slot

    /**
     * Modify the ItemStack.
     *
     * @param modifier The modifier.
     * @return The builder.
     */
    @Suppress("DEPRECATION")
    @Deprecated("Use setUpdater(SlotUpdater) instead.")
    fun setModifier(modifier: SlotModifier): SlotBuilder {
        return setUpdater { player, menu, previous ->
            modifier.modify(player, menu, previous)
            previous
        }
    }
}
