package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.block.BrewingStartEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.effectssystem.internal.trigger.workstation.WorkstationUsers
import wiki.ecohub.rules.effect.MultiplierEffect
import kotlin.math.roundToInt

/**
 * Multiplies the time taken to brew potions while the holder is active.
 *
 * Reads `multiplier`.
 */
object EffectBrewTimeMultiplier : MultiplierEffect("brew_time_multiplier") {
    override val description = "Multiplies the time taken to brew potions while the holder is active."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Applies to brewing stands the player last used.")

    // Paper splits the time left from the length of the recipe, but not in its first 1.21 builds.
    private val hasSeparateBrewTimes =
        BrewingStartEvent::class.java.methods.any { it.name == "setRecipeBrewTime" }

    /**
     * Scales the brew time of a brewing stand the player last used.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BrewingStartEvent) {
        val player = WorkstationUsers.userAt(event.block.location) ?: return
        val multiplier = getMultiplier(player.toDispatcher())

        if (hasSeparateBrewTimes) {
            event.brewingTime = (event.brewingTime * multiplier).roundToInt().coerceAtLeast(1)
            event.recipeBrewTime = (event.recipeBrewTime * multiplier).roundToInt().coerceAtLeast(1)
        } else {
            event.totalBrewTime = (event.totalBrewTime * multiplier).roundToInt().coerceAtLeast(1)
        }
    }
}
