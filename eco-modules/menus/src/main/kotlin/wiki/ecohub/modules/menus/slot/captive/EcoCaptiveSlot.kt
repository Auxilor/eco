package wiki.ecohub.modules.menus.slot.captive

import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.slot.EcoSlot
import wiki.ecohub.modules.menus.slot.SlotHandler
import wiki.ecohub.modules.menus.slot.SlotProvider

/**
 * A slot players can put items into and take items out of.
 *
 * Clicks are cancelled when the item fails the filter or the slot is not captive for the player.
 *
 * @param provider Provides the default item.
 * @param captiveFromEmpty If the slot starts empty rather than holding the default item.
 * @param notCaptiveFor Returns true for players this slot is not captive for.
 * @param filter Decides which items may be placed.
 */
class EcoCaptiveSlot(
    provider: SlotProvider,
    private val captiveFromEmpty: Boolean,
    private val notCaptiveFor: (Player) -> Boolean,
    private val filter: CaptiveFilter
) : EcoSlot(
    provider,
    ClickType.entries.associateWith {
        listOf(captiveWithTest(notCaptiveFor, filter))
    },
    { _, _, prev -> prev }
) {
    override fun isCaptive(player: Player, menu: Menu): Boolean = !notCaptiveFor(player)

    override fun isAllowedCaptive(player: Player, menu: Menu, itemStack: ItemStack?): Boolean = filter.isAllowed(player, menu, itemStack)

    override fun isCaptiveFromEmpty(): Boolean = captiveFromEmpty
}

private fun captiveWithTest(
    notCaptiveFor: (Player) -> Boolean,
    filter: CaptiveFilter
): SlotHandler = SlotHandler { event, _, menu ->
    val player = event.whoClicked as Player

    val item = event.currentItem.nullIfAir() ?: event.cursor.nullIfAir()

    event.isCancelled = !filter.isAllowed(player, menu, item) || notCaptiveFor(player)
}

private fun ItemStack?.nullIfAir(): ItemStack? =
    if (this?.run { type.isAir } == true) null else this
