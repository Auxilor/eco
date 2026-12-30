package wiki.ecohub.modules.effectssystem.internal.filter.combat

import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.EnumNames
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.hasEnumName

/**
 * Matches when the damage cause matches one of the given causes.
 *
 * Registered as the `damage_cause` filter; its value is read from the `damage_cause` key.
 */
object FilterDamageCause : Filter<NoCompileData, Collection<String>>("damage_cause") {
    override val description = "Matches when the server's damage cause, such as FALL or ENTITY_ATTACK, is one of the given causes."
    override val categories = setOf("combat")
    override val valueType = ArgType.STRING_LIST
    override val valueEnumClass = EntityDamageEvent.DamageCause::class
    override val additionalInfo = listOf(
        "The server sets the cause and the list of causes is fixed, so you cannot add your own. " +
            "To filter by a type you choose yourself, such as bleed or ice, use the damage_type filter.",
        "Damage dealt by effects has the cause CUSTOM, or ENTITY_ATTACK when use_source is true.",
        "Passes automatically when the event is not a damage event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = EnumNames(config.getStrings(key))

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val cause = (data.event as? EntityDamageEvent)?.cause ?: return true
        return value.hasEnumName(cause.name)
    }
}
