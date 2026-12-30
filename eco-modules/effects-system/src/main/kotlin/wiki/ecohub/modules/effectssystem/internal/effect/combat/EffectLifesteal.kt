package wiki.ecohub.modules.effectssystem.internal.effect.combat

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Heals the player for a portion of the damage dealt to the victim.
 *
 * Reads `multiplier`.
 */
object EffectLifesteal : Effect<NoCompileData>("lifesteal") {
    override val description = "Heals the player for a portion of the damage dealt to the victim."
    override val categories = setOf("combat", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the heal multiplier!",
            description = "The fraction of damage dealt that is converted into healing. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "0.1 + %level% * 0.01"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val maxHealth = player.getAttributeValue("minecraft:max_health") ?: return false
        val heal = data.value * config.getDoubleFromExpression("multiplier", data)
        player.health = (player.health + heal)
            .coerceAtMost(maxHealth)
        return true
    }
}
