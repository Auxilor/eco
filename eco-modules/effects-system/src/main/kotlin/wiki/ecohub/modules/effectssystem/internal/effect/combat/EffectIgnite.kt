package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sets the victim on fire for a specified number of ticks with custom damage per tick.
 *
 * Reads `damage_per_tick` and `ticks`.
 */
object EffectIgnite : Effect<NoCompileData>("ignite") {
    override val description = "Sets the victim on fire for a specified number of ticks with custom damage per tick."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.VICTIM,
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "damage_per_tick",
            message = "You must specify the damage per fire tick!",
            description = "The amount of damage dealt per fire tick. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level%"
        )
        require(
            name = "ticks",
            message = "You must specify the duration!",
            description = "The number of fire ticks to apply to the victim. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val victim = data.victim ?: return false
        val damage = config.getDoubleFromExpression("damage_per_tick", data)
        val duration = config.getIntFromExpression("ticks", data)

        victim.fireTicks = duration
        victim.setPluginMetadata("libreforge-ignite", damage)

        return true
    }

    /**
     * Sets fire tick damage on entities set alight by this effect to the stored damage value.
     *
     * @param event The damage event.
     */
    @EventHandler
    fun onBurn(event: EntityDamageEvent) {
        if (event.cause != EntityDamageEvent.DamageCause.FIRE_TICK) {
            return
        }
        if (!event.entity.hasMetadata("libreforge-ignite")) {
            return
        }

        event.damage = event.entity.getMetadata("libreforge-ignite")[0].asDouble()
    }
}
