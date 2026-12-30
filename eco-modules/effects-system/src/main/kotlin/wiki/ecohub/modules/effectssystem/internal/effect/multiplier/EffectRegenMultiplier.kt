package wiki.ecohub.modules.effectssystem.internal.effect.multiplier

import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityRegainHealthEvent
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

/**
 * Multiplies the amount of health regenerated.
 *
 * Reads `multiplier`.
 */
object EffectRegenMultiplier : MultiMultiplierEffect<RegainReason>("regen_multiplier") {
    override val description = "Multiplies the amount of health regenerated."
    override val categories = setOf("player", "combat")
    override val key: String = "reason"

    override fun getElement(key: String): RegainReason? =
        enumValueOfOrNull<RegainReason>(key.uppercase())

    override fun getAllElements(): Collection<RegainReason> =
        RegainReason.entries

    /**
     * Multiplies regenerated health by the multiplier for the regain reason.
     *
     * @param event The regain health event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityRegainHealthEvent) {
        event.amount *= getMultiplier(event.entity.toDispatcher(), event.regainReason)
    }
}
