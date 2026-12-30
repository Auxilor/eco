package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.BrewingStandFuelEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.effectssystem.internal.trigger.workstation.WorkstationUsers
import wiki.ecohub.rules.effect.MultiplierEffect
import kotlin.math.roundToInt

/**
 * Multiplies the brews each fuel item gives in brewing stands the player last used.
 *
 * Reads `multiplier`.
 */
object EffectBrewingFuelMultiplier : MultiplierEffect("brewing_fuel_multiplier") {
    override val description = "Multiplies the brews each fuel item gives in brewing stands the player last used."
    override val categories = setOf("inventory")

    /**
     * Scales the fuel power of the burning fuel.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BrewingStandFuelEvent) {
        val player = WorkstationUsers.userAt(event.block.location) ?: return

        event.fuelPower = (event.fuelPower * getMultiplier(player.toDispatcher())).roundToInt().coerceAtLeast(1)
    }
}
