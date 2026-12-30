package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.inventory.FurnaceBurnEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.effectssystem.internal.trigger.workstation.WorkstationUsers
import wiki.ecohub.rules.effect.MultiplierEffect
import kotlin.math.roundToInt

/**
 * Multiplies how long fuel burns in furnaces, smokers and blast furnaces the player last used.
 *
 * Reads `multiplier`.
 */
object EffectFurnaceBurnTimeMultiplier : MultiplierEffect("furnace_burn_time_multiplier") {
    override val description = "Multiplies how long fuel burns in furnaces, smokers and blast furnaces the player last used."
    override val categories = setOf("inventory")

    /**
     * Scales the burn time of the burning fuel.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun handle(event: FurnaceBurnEvent) {
        val player = WorkstationUsers.userAt(event.block.location)?.takeUnless { event.fuel.type.isAir } ?: return

        event.burnTime = (event.burnTime * getMultiplier(player.toDispatcher())).roundToInt().coerceAtLeast(1)
    }
}
