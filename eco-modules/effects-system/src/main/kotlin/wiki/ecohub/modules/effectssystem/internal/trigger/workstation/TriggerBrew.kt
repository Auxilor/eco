package wiki.ecohub.modules.effectssystem.internal.trigger.workstation

import wiki.ecohub.rules.RequiresModule
import org.bukkit.Location
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.inventory.BrewEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.BrewerInventory
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.locationOrNull
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.modules.menus.helper.player
import java.time.Duration

/**
 * Trigger `brew`, which fires when the player brews potions in a brewing stand.
 *
 * Only loaded when the `menus` module is present.
 */
@RequiresModule("menus")
object TriggerBrew : Trigger("brew") {
    private val playerCache = EcoCache.builder<Location, Player>()
        // Arbitrary long time
        .expireAfterWrite(Duration.ofMinutes(15))
        .build()

    override val description = "Fires when the player brews potions in a brewing stand."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the brewing stand.",
        TriggerParameter.ITEM to "One of the potion items that was brewed.",
        TriggerParameter.VALUE to "The number of potions brewed."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Remembers the player as the user of the brewing stand they have open when a click changes its contents
     * shortly after, so a later brew can be credited to them.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: InventoryClickEvent) {
        val inventory = event.player.openInventory.topInventory as? BrewerInventory ?: return
        val player = event.player
        val location = inventory.locationOrNull ?: return
        val oldContents = inventory.contents

        plugin.scheduler.atLocation(location).runLater(2) {
            val newContents = inventory.contents

            if (!oldContents.contentMatches(newContents)) {
                playerCache.put(location, player)
            }
        }
    }

    /**
     * Dispatches this trigger for the player last remembered at the brewing stand, if they
     * are still online, then forgets them.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BrewEvent) {

        val location = event.block.location

        val player = playerCache[location] ?: return

        if (!player.isOnline) {
            playerCache.invalidate(location)
            return
        }

        val item = (0..2).map { event.contents.getItem(it) }
            .filterNot { EmptyTestableItem().matches(it) }
            .firstOrNull()

        val amount = (0..2).map { event.contents.getItem(it) }
            .count { !EmptyTestableItem().matches(it) }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = item,
                value = amount.toDouble()
            )
        )

        playerCache.invalidate(location)
    }

    // Same as ItemStack equality: same amount and otherwise similar.
    private fun Array<ItemStack?>.contentMatches(other: Array<ItemStack?>): Boolean =
        size == other.size && zip(other).all { (a, b) ->
            if (a == null || b == null) a == b else a.amount == b.amount && a.isSimilar(b)
        }
}
