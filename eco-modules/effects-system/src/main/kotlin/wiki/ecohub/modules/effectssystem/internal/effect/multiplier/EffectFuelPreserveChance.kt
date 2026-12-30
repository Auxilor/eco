package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.Location
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.BrewingStandFuelEvent
import org.bukkit.event.inventory.FurnaceBurnEvent
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.effectssystem.internal.trigger.workstation.WorkstationUsers
import wiki.ecohub.rules.effect.ChanceMultiplierEffect

/**
 * Effect `fuel_preserve_chance`.
 *
 * Gives a percentage chance for brewing stands and furnaces the player last used to burn fuel
 * without using it up.
 */
object EffectFuelPreserveChance : ChanceMultiplierEffect("fuel_preserve_chance") {
    override val description = "Gives a percentage chance for brewing stands and furnaces the player last used to burn fuel without using it up."
    override val categories = setOf("inventory")
    override val additionalInfo = listOf("Furnaces need Paper; brewing stands work on any server.")

    /**
     * Keeps the brewing fuel when the chance passes.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: BrewingStandFuelEvent) {
        if (passes(event.block.location)) {
            event.isConsuming = false
        }
    }

    /**
     * Keeps the furnace fuel when the chance passes, on Paper only.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: FurnaceBurnEvent) {
        if (Platform.current.isPaper && !event.fuel.type.isAir && passes(event.block.location)) {
            event.setConsumeFuel(false)
        }
    }

    private fun passes(location: Location): Boolean =
        WorkstationUsers.userAt(location)?.let { passesChance(it.toDispatcher()) } == true
}
