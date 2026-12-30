package wiki.ecohub.modules.effectssystem.internal.effect.player.inventory

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.keyPath
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sorts items in the player's inventory by material name and stack size.
 *
 * Reads `type`.
 */
object EffectSortInventory : Effect<NoCompileData>("sort_inventory") {
    override val description = "Sorts items in the player's inventory by material name and stack size."
    override val categories = setOf("inventory", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the inventory type (all/hotbar/main)!",
            description = "Which section of the inventory to sort: all, hotbar, or main.",
            type = ArgType.STRING,
            choices = listOf("all", "hotbar", "main")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val slots = when (config.getFormattedString("type", data).lowercase()) {
            "all" -> 0..35
            "hotbar" -> 0..8
            "main" -> 9..35
            else -> return false
        }

        val sorted = slots.map { player.inventory.getItem(it) }
            .sortedWith(compareBy({ it?.run { type.keyPath } ?: "￿" }, { -(it?.amount ?: 0) }))

        slots.zip(sorted).forEach { (slot, item) -> player.inventory.setItem(slot, item) }

        return true
    }
}
