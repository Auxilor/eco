package wiki.ecohub.modules.effectssystem.external.huskintegration.husktowns.impl

import net.william278.husktowns.events.ClaimEvent
import net.william278.husktowns.events.MemberJoinEvent
import net.william278.husktowns.events.MemberLeaveEvent
import net.william278.husktowns.events.MemberRoleChangeEvent
import net.william278.husktowns.events.PlayerEnterTownEvent
import net.william278.husktowns.events.PlayerLeaveTownEvent
import net.william278.husktowns.events.TownCreateEvent
import net.william278.husktowns.events.TownDisbandEvent
import net.william278.husktowns.events.UnClaimEvent
import org.bukkit.event.Event
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the HuskTowns town name from the event matches one of the given names.
 *
 * Registered as the `town_name` filter. Reads the `town_name` key as the filter value.
 */
object FilterTownName : Filter<NoCompileData, Collection<String>>("town_name") {
    override val description = "Matches when the HuskTowns town name from the event matches one of the given names."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST
    override val additionalInfo = listOf("Passes automatically when the event is not a HuskTowns town event.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val town = townNameOf(data.event) ?: return true
        return value.containsIgnoreCase(town)
    }

    private fun townNameOf(event: Event?): String? = when (event) {
        is MemberJoinEvent -> event.town.name
        is MemberLeaveEvent -> event.town.name
        is MemberRoleChangeEvent -> event.town.name
        is TownCreateEvent -> event.townName
        is TownDisbandEvent -> event.townName
        is ClaimEvent -> event.townClaim.town.name
        is UnClaimEvent -> event.townClaim.town.name
        is PlayerEnterTownEvent -> event.enteredTownClaim.town.name
        is PlayerLeaveTownEvent -> event.leftTownClaim.town.name
        else -> null
    }
}
