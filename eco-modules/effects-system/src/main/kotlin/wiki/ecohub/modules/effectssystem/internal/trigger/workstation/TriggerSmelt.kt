package wiki.ecohub.modules.effectssystem.internal.trigger.workstation

import wiki.ecohub.rules.RequiresModule
import org.bukkit.Location
import org.bukkit.block.Furnace
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.inventory.FurnaceSmeltEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.inventory.FurnaceInventory
import wiki.ecohub.core.plugin
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.locationOrNull
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.modules.menus.helper.player
import java.time.Duration

/**
 * Trigger `smelt`, which fires when the player smelts an item in a furnace.
 *
 * Only loaded when the `menus` module is present.
 */
@RequiresModule("menus")
object TriggerSmelt : Trigger("smelt") {
    private val playerCache = EcoCache.builder<Location, Player>()
        // Arbitrary long time
        .expireAfterWrite(Duration.ofMinutes(15))
        .build()

    override val description = "Fires when the player smelts an item in a furnace."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.LOCATION to "The location of the furnace.",
        TriggerParameter.ITEM to "The resulting item.",
        TriggerParameter.VALUE to "The number of items produced."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM,
        TriggerParameter.VALUE
    )

    /**
     * Remembers the player as the user of the furnace they have open when a click changes its contents
     * shortly after, so a later smelt can be credited to them.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: InventoryClickEvent) {
        val inventory = event.player.openInventory.topInventory as? FurnaceInventory ?: return
        val player = event.player
        val location = inventory.locationOrNull ?: return
        val oldContents = inventory.contents

        plugin.scheduler.atLocation(location).runLater(2) {
            val newContents = inventory.contents

            if (!oldContents.contentEquals(newContents)) {
                playerCache.put(location, player)
            }
        }
    }

    /**
     * Dispatches this trigger for the player last remembered at the furnace, if they are
     * still online, and refreshes that memory.
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: FurnaceSmeltEvent) {
        if (event.block.state !is Furnace) {
            return
        }

        val player = playerCache[event.block.location] ?: return
        if (!player.isOnline) {
            return
        }

        playerCache.put(event.block.location, player)

        val item = event.result

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = item,
                value = item.amount.toDouble(),
            )
        )
    }
}
