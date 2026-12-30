package wiki.ecohub.modules.effectssystem.internal.condition.stat

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.EntityRegainHealthEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

private const val PERCENT = 100

/**
 * Passes when the entity's health is at or below the given percentage of its maximum.
 *
 * Registered as the `below_health_percent` condition. Reads `percent`.
 */
object ConditionBelowHealthPercent : Condition<NoCompileData>("below_health_percent") {
    override val description = "Passes when the entity's health is at or below the given percentage of its maximum."
    override val categories = setOf("combat")

    override val arguments = arguments {
        require(
            name = "percent",
            message = "You must specify the health percentage!",
            description = "The maximum health percentage (0–100).",
            type = ArgType.EXPRESSION,
            example = "25 + %level% * 0.5"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val livingEntity = dispatcher.get<LivingEntity>() ?: return false

        val maxHealth = livingEntity.getAttributeValue("minecraft:max_health") ?: return false
        val health = livingEntity.health

        return health / maxHealth <= config.getDoubleFromExpression("percent", livingEntity as? Player) / PERCENT
    }

    /**
     * Re-evaluates the affected entity's effects when [EntityRegainHealthEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityRegainHealthEvent) {
        event.entity.toDispatcher().updateEffects()
    }

    /**
     * Re-evaluates the affected entity's effects when [EntityDamageEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityDamageEvent) {
        event.entity.toDispatcher().updateEffects()
    }
}
