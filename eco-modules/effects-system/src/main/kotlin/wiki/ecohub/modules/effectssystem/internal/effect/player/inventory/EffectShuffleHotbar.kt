package wiki.ecohub.modules.effectssystem.internal.effect.player.inventory

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Randomly shuffles the items in the victim's hotbar.
 */
object EffectShuffleHotbar : Effect<NoCompileData>("shuffle_hotbar") {
    override val description = "Randomly shuffles the items in the victim's hotbar."
    override val categories = setOf("inventory", "player")

    override val parameters = setOf(
        TriggerParameter.VICTIM
    )

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim as? Player ?: return false

        val hotbar = (0..8)
            .map { victim.inventory.getItem(it) }
            .shuffled()

        for ((index, item) in hotbar.withIndex()) {
            victim.inventory.setItem(index, item)
        }

        return true
    }
}
