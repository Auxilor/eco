package wiki.ecohub.modules.effectssystem.internal.trigger.block

import org.bukkit.event.EventHandler
import org.bukkit.event.block.BlockFertilizeEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Trigger `bonemeal_crop`, which fires when the player uses bone meal to fertilize a crop.
 */
object TriggerBoneMealCrop : Trigger("bonemeal_crop") {
    override val description = "Fires when the player uses bone meal to fertilize a crop."

    override val categories = setOf("world", "interaction")

    override val parameterDescriptions = mapOf(
        TriggerParameter.BLOCK to "The crop block that was fertilized.",
        TriggerParameter.LOCATION to "The location of the fertilized block."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION
    )

    /**
     * Dispatches this trigger from [BlockFertilizeEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: BlockFertilizeEvent) {
        val player = event.player ?: return

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                block = event.block,
                event = event
            )
        )
    }
}
