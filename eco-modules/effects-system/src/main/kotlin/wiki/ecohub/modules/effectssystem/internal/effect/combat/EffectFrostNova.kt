package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.potionEffectOrNull
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Freezes all nearby entities within a radius, optionally also applying a slowness effect.
 *
 * Reads `radius`, `freeze_ticks`, `slow_duration` and `slow_amplifier`.
 */
object EffectFrostNova : Effect<NoCompileData>("frost_nova") {
    override val description = "Freezes all nearby entities within a radius, optionally also applying a slowness effect."
    override val categories = setOf("combat")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius around the trigger location in which entities are frozen. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        require(
            name = "freeze_ticks",
            message = "You must specify the freeze duration in ticks!",
            description = "How many ticks the affected entities are frozen for. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        optional(
            "slow_duration",
            description = "Duration in ticks of the slowness effect applied alongside freezing. Defaults to 0 (no slowness).",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "20 * %level%"
        )
        optional(
            "slow_amplifier",
            description = "Amplifier level of the slowness effect (0 = Slowness I). Defaults to 0.",
            type = ArgType.EXPRESSION,
            default = "0",
            example = "%level% / 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val player = data.player
        val radius = config.getDoubleFromExpression("radius", data)
        val freezeTicks = config.getIntFromExpression("freeze_ticks", data)
        val slowDuration = config.getOrNull("slow_duration") { getIntFromExpression(it, data) } ?: 0
        val slowAmplifier = config.getOrNull("slow_amplifier") { getIntFromExpression(it, data) } ?: 0

        if (!location.isReachable(radius)) {
            return false
        }

        location.world?.getNearbyEntities(location, radius, radius, radius).orEmpty()
            .asSequence()
            .filterIsInstance<LivingEntity>()
            .filter { it != player }
            .forEach { entity ->
                entity.freezeTicks = freezeTicks
                if (slowDuration > 0) {
                    potionEffectOrNull(type = "minecraft:slowness", duration = slowDuration, amplifier = slowAmplifier)?.let(entity::addPotionEffect)
                }
            }

        return true
    }
}
