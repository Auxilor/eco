package wiki.ecohub.modules.effectssystem.internal.effect.potion

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.potionEffectTypeOrNull
import wiki.ecohub.game.entity.removePotionEffectByKey
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Removes a specified potion effect from the player or victim.
 *
 * Reads `effect` and `apply_to_player`.
 */
object EffectRemovePotionEffect : Effect<NoCompileData>("remove_potion_effect") {
    override val description = "Removes a specified potion effect from the player or victim."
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
            description = "The potion effect type to remove.",
            type = ArgType.POTION_EFFECT
        )
        optional(
            "apply_to_player",
            description = "If true, removes the effect from the player instead of the victim.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val toApply = if (config.getBoolOrNull("apply_to_player") == true) {
            data.player ?: return false
        } else {
            data.victim ?: return false
        }

        plugin.scheduler.onEntity(toApply).run {
            toApply.removePotionEffectByKey(
                potionEffectTypeOrNull(config.getFormattedString("effect", data))
                    ?: "minecraft:luck"
            )
        }

        return true
    }
}
