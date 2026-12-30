package wiki.ecohub.modules.menus.slot

import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.helper.openMenu
import wiki.ecohub.modules.menus.menu.Menu

/**
 * The default [Slot] implementation.
 *
 * @param provider Provides the base item for each player.
 * @param handlers The click handlers, by click type.
 * @param updater Updates the base item before it is shown.
 */
open class EcoSlot(
    private val provider: SlotProvider,
    private val handlers: Map<ClickType, List<SlotHandler>>,
    private val updater: SlotUpdater
) : Slot {
    private fun List<SlotHandler>.handle(event: InventoryClickEvent, slot: Slot, menu: Menu) =
        this.forEach { it.handle(event, slot, menu) }

    /**
     * Run the handlers registered for the click type of an inventory click.
     *
     * @param event The click event.
     * @param menu The menu.
     */
    fun handleInventoryClick(
        event: InventoryClickEvent,
        menu: Menu
    ) {
        handlers[event.click]?.handle(event, this, menu)
    }

    override fun getItemStack(player: Player): ItemStack {
        val menu = player.openMenu ?: return ItemStack(Material.AIR)
        val base = provider.provide(player, menu) ?: return ItemStack(Material.AIR)
        return updater.update(player, menu, base) ?: return ItemStack(Material.AIR)
    }

    override fun getActionableSlot(player: Player, menu: Menu): EcoSlot = this

    override fun shouldRenderOnClick(clickType: ClickType) = !handlers[clickType].isNullOrEmpty()
}
