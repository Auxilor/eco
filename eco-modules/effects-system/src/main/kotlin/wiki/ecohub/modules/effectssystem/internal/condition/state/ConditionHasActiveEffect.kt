package wiki.ecohub.modules.effectssystem.internal.condition.state

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.providedActiveEffects

/**
 * Passes when the dispatcher has an active effect block that runs one of the specified effects.
 *
 * Registered as the `has_active_effect` condition. Reads `effect` (or `effects`).
 */
object ConditionHasActiveEffect : Condition<NoCompileData>("has_active_effect") {
    override val description = "Passes when the dispatcher has an active effect block that runs one of the specified effects."
    override val categories = setOf("meta")
    override val additionalInfo = listOf(
        "An effect block is active when its holder is held and its conditions are met, whether or not it has triggers.",
        "Permanent effects that use this condition update on the next holder refresh, about once a second."
    )

    override val arguments = arguments {
        require(
            listOf("effect", "effects"),
            "You must specify the effect!",
            description = "The effect ID(s) to check for.",
            type = ArgType.STRING_LIST,
            example = listOf("xp_multiplier", "damage_multiplier")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val effectIds = buildSet {
            config.getStringOrNull("effect")?.takeIf { it.isNotBlank() }?.let { add(it.lowercase()) }
            config.getStrings("effects").filter { it.isNotBlank() }.mapTo(this) { it.lowercase() }
        }

        if (effectIds.isEmpty()) {
            return false
        }

        return dispatcher.providedActiveEffects.any { provided ->
            provided.effect.effects.any { it.effect.id in effectIds }
        }
    }
}
