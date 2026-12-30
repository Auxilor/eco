package wiki.ecohub.modules.effectssystem.internal.effect.player.inventory

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val LAST_HOTBAR_SLOT = 8
private const val LAST_MAIN_SLOT = 35
private const val ARMOR_SLOTS = 4

/**
 * Clears a section of the player's inventory.
 *
 * Reads `type`.
 */
object EffectClearInventory : Effect<NoCompileData>("clear_inventory") {
    override val description = "Clears a section of the player's inventory."
    override val categories = setOf("inventory", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the inventory type (all/hotbar/main/armor)!",
            description = "Which section of the inventory to clear.",
            type = ArgType.STRING,
            choices = listOf("all", "hotbar", "main", "armor")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        when (config.getFormattedString("type", data).lowercase()) {
            "all" -> player.inventory.clear()
            "hotbar" -> clearSlots(player, 0..LAST_HOTBAR_SLOT)
            "main" -> clearSlots(player, LAST_HOTBAR_SLOT + 1..LAST_MAIN_SLOT)
            "armor" -> player.inventory.armorContents = arrayOfNulls(ARMOR_SLOTS)
            else -> return false
        }

        return true
    }

    private fun clearSlots(player: Player, slots: IntRange) {
        for (slot in slots) {
            player.inventory.setItem(slot, null)
        }
    }
}
