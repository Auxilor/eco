package wiki.ecohub.modules.effectssystem.internal.effect.potion

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.potionEffectOrNull
import wiki.ecohub.game.entity.potionEffectTypeOrNull
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Applies a potion effect to the player or victim for a configurable duration and level.
 *
 * Reads `effect`, `level`, `duration`, `apply_to_player`, `particles` and `icon`.
 */
object EffectPotionEffect : Effect<NoCompileData>("potion_effect") {
    override val description = "Applies a potion effect to the player or victim for a configurable duration and level."
    override val categories = setOf("potion")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "effect",
            message = "You must specify a valid potion effect! See here: " +
                    "https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/potion/PotionEffectType.html",
            getter = Config::getString
        ) {
            potionEffectTypeOrNull(it) != null
        }
        describe(
            "effect",
            description = "The potion effect type to apply.",
            type = ArgType.POTION_EFFECT
        )
        require(
            name = "level",
            message = "You must specify the effect level!",
            description = "The level of the potion effect (1 = level I). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% / 10"
        )
        require(
            name = "duration",
            message = "You must specify the duration!",
            description = "How long the effect lasts in ticks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        optional(
            "apply_to_player",
            description = "If true, applies the effect to the player instead of the victim.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "particles",
            description = "Whether to show potion effect particles.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "icon",
            description = "Whether to show the effect icon in the HUD.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val toApply = if (config.getBoolOrNull("apply_to_player") == true) {
            data.player ?: return false
        } else {
            data.victim ?: return false
        }

        toApply.addPotionEffect(
            potionEffectOrNull(
                type = potionEffectTypeOrNull(config.getFormattedString("effect", data))
                    ?: "minecraft:luck",
                duration = config.getIntFromExpression("duration", data),
                amplifier = config.getIntFromExpression("level", data) - 1,
                ambient = true,
                particles = config.getBoolOrNull("particles") != false,
                icon = config.getBoolOrNull("icon") != false
            ) ?: return false
        )

        return true
    }
}
