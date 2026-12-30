package wiki.ecohub.modules.effectssystem.internal.effect.world

import org.bukkit.entity.AreaEffectCloud
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.potionEffectOrNull
import wiki.ecohub.game.entity.potionEffectTypeOrNull
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Spawns a lingering potion cloud at the trigger location that applies a potion effect.
 *
 * Reads `effect`, `level` and `duration`.
 */
object EffectSpawnPotionCloud : Effect<NoCompileData>("spawn_potion_cloud") {
    override val description = "Spawns a lingering potion cloud at the trigger location that applies a potion effect."
    override val categories = setOf("potion", "visual")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "effect",
            message = "You must specify the potion effect!",
            description = "The potion effect to apply to entities in the cloud.",
            type = ArgType.POTION_EFFECT
        )
        require(
            name = "level",
            message = "You must specify the effect level!",
            description = "The amplifier level of the potion effect. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% / 10"
        )
        require(
            name = "duration",
            message = "You must specify the duration of the effect applied!",
            description = "How long the cloud and its applied effect last, in ticks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false

        val effect = potionEffectTypeOrNull(config.getFormattedString("effect", data)) ?: return false
        val level = config.getIntFromExpression("level", data)
        val duration = config.getIntFromExpression("duration", data)

        val cloud = world.spawnEntityByKey("minecraft:area_effect_cloud", location) as? AreaEffectCloud ?: return false
        cloud.addCustomEffect(
            potionEffectOrNull(
                effect,
                duration,
                level - 1
            ) ?: return false,
            true
        )

        cloud.source = data.player
        cloud.duration = duration

        return true
    }
}
