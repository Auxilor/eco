package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.event.entity.EntityPotionEffectEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the potion effect being applied matches one of the given effect types.
 *
 * Registered as the `potion_effect` filter; its value is read from the `potion_effect` key.
 */
object FilterPotionEffect : Filter<NoCompileData, Collection<String>>("potion_effect") {
    override val description = "Matches when the potion effect being applied matches one of the given effect types."
    override val categories = setOf("player", "entity")
    override val valueType = ArgType.POTION_EFFECT_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a potion effect event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event as? EntityPotionEffectEvent ?: return true

        return value.containsIgnoreCase(event.newEffect?.run { type.key.key }.orEmpty())
    }
}
