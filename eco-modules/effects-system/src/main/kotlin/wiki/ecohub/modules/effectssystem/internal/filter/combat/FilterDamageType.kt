package wiki.ecohub.modules.effectssystem.internal.filter.combat

import io.lumine.mythic.bukkit.events.MythicDamageEvent
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.damageType
import wiki.ecohub.provider.DisabledIntegrations
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the damage was dealt by an effect with one of the given custom damage types.
 *
 * Registered as the `damage_type` filter; its value is read from the `damage_type` key.
 */
object FilterDamageType : Filter<NoCompileData, Collection<String>>("damage_type") {
    override val description = "Matches when the damage was dealt by an effect with one of the given custom damage types."
    override val categories = setOf("combat")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf(
        "Damage types are IDs you choose yourself, set with the damage_type argument on effects such as damage_victim. " +
            "The bleed effect uses the type bleed by default.",
        "Normal hits, fall damage, fire and other vanilla damage have no damage type, so they never match. " +
            "To filter by how the server dealt the damage, such as FALL or ENTITY_ATTACK, use the damage_cause filter.",
        "These are not Minecraft's own damage types from datapacks.",
        "Passes automatically when the event is not a damage event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val event = data.event ?: data.damageEvent

        if (event is EntityDamageEvent) {
            return value.any { it.equals(event.damageType, ignoreCase = true) }
        }

        return !DisabledIntegrations.isEnabled("MythicMobs") || event !is MythicDamageEvent
    }
}
