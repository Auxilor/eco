package wiki.ecohub.ui.display

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.ui.display.lore.DisplayLore
import wiki.ecohub.ui.placeholder.PlaceholderContext

/**
 * The display context eco passes to modules.
 *
 * @param itemStack  The item.
 * @param player     The player, or null for no player context.
 * @param properties The display properties.
 * @param varArgs    The module's varargs.
 * @param lore       The lore.
 */
internal data class EcoDisplayContext(
    private val itemStack: ItemStack,
    private val player: Player?,
    private val properties: DisplayProperties,
    private val varArgs: Array<Any>,
    private val lore: DisplayLore
) : DisplayContext {
    override fun getItemStack(): ItemStack = this.itemStack

    override fun getPlayer(): Player? = this.player

    override fun getProperties(): DisplayProperties = this.properties

    override fun getVarArgs(): Array<Any> = this.varArgs

    override fun getPlaceholderContext(): PlaceholderContext = PlaceholderContext(this.player, this.itemStack, null, emptyList())

    override fun getLore(): DisplayLore = this.lore
}
