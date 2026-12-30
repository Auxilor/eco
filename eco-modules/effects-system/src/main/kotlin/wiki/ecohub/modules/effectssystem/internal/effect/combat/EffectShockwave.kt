package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.dealDamage
import wiki.ecohub.game.entity.withDamageType
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Creates an expanding shockwave that knocks back and damages nearby entities.
 *
 * Reads `radius`, `pulses`, `damage`, `knockback`, `true_damage` and `use_source`.
 */
object EffectShockwave : Effect<NoCompileData>("shockwave") {
    override val description = "Creates an expanding shockwave that knocks back and damages nearby entities."
    override val categories = setOf("combat", "movement")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the shockwave radius!",
            description = "The maximum radius the shockwave expands to. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        require(
            name = "pulses",
            message = "You must specify the number of pulses!",
            description = "How many pulses the shockwave expands over before reaching its full radius. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "damage",
            message = "You must specify the damage per entity!",
            description = "The amount of damage dealt to each entity caught in the shockwave. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
        require(
            name = "knockback",
            message = "You must specify the knockback force!",
            description = "The knockback force applied to each entity hit. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
        optional(
            "true_damage",
            description = "If true, damage bypasses armor and resistance effects.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "use_source",
            description = "If true, the player is attributed as the damage source.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        damageType()
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val origin = player.location.clone()
        val radius = config.getDoubleFromExpression("radius", data)
        val pulses = config.getIntFromExpression("pulses", data)
        val damage = config.getDoubleFromExpression("damage", data)
        val knockback = config.getDoubleFromExpression("knockback", data)
        val trueDamage = config.getBool("true_damage")
        val source = if (config.getBool("use_source")) player else null
        val damageType = config.getDamageType()

        if (!origin.isReachable(radius)) {
            return false
        }

        val hit = mutableSetOf<LivingEntity>()
        var pulse = 0

        plugin.scheduler.atLocation(origin).runTimer(runnable = { task ->
            pulse++
            val currentRadius = radius * pulse / pulses

            origin.world?.getNearbyEntities(origin, currentRadius, currentRadius, currentRadius).orEmpty()
                .asSequence()
                .filterIsInstance<LivingEntity>()
                .filter { it !in hit && it != player }
                .forEach { entity ->
                    hit.add(entity)
                    val dir = entity.location.toVector()
                        .subtract(origin.toVector())
                        .normalize()
                    entity.velocity = dir.multiply(knockback)
                    entity.withDamageType(damageType) { dealDamage(damage, source, trueDamage) }
                }

            if (pulse >= pulses) task.cancel()
        }, delay = 0L, repeat = 3L)

        return true
    }
}
