package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the entity has the specified potion effect active.
 *
 * Registered as the `has_potion_effect` condition. Reads `effect` (or `effects`) and `level`.
 */
object ConditionHasPotionEffect : Condition<NoCompileData>("has_potion_effect") {
    override val description = "Passes when the entity has the specified potion effect active."
    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            listOf("effect", "effects"),
            "You must specify the potion effect!",
            description = "The potion effect(s) to check for.",
            type = ArgType.POTION_EFFECT_LIST,
            example = listOf("speed", "strength")
        )
        optional(
            "level",
            description = "The minimum amplifier level required (1-based).",
            type = ArgType.INT,
            default = "1"
        )
    }

    /**
     * Will return 0 if not set, but we check with `config.has`.
     */
    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val livingEntity = dispatcher.get<LivingEntity>() ?: return false

        val targetEffects = buildList {
            config.getStringOrNull("effect")?.takeIf { it.isNotBlank() }?.let { add(it.lowercase()) }
            addAll(config.getStrings("effects").filter { it.isNotBlank() }.map { it.lowercase() })
        }

        if (targetEffects.isEmpty()) return false

        val requiredLevel = config.getInt("level")

        return livingEntity.activePotionEffects.any { effect ->
            val matchesEffect = effect.typeKey.substringAfter(':').lowercase() in targetEffects
            val matchesLevel = !config.has("level") || effect.amplifier + 1 >= requiredLevel

            matchesEffect && matchesLevel
        }
    }
}
