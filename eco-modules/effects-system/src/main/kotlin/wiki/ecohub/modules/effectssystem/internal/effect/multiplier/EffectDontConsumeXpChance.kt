package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.enchantment.EnchantItemEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.ChanceMultiplierEffect

/**
 * Gives a percentage chance for the enchanting table to not consume experience levels.
 *
 * Reads `chance`.
 */
object EffectDontConsumeXpChance : ChanceMultiplierEffect("dont_consume_xp_chance") {
    override val description = "Gives a percentage chance for the enchanting table to not consume experience levels."
    override val categories = setOf("economy")
    /**
     * Implementation notes:
     * - `plugin.scheduler.onEntity(player).runLater(2)`: 2 Ticks because that's what I did in EcoSkills!
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: EnchantItemEvent) {
        val player = event.enchanter
        val cost = event.whichButton() + 1

        if (!passesChance(player.toDispatcher())) {
            return
        }

        plugin.scheduler.onEntity(player).runLater(2) {
            player.giveExpLevels(cost)
        }
    }
}
