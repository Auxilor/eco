package wiki.ecohub.modules.effectssystem.external.xiaomomiplugins.customfishing.impl

import net.momirealms.customfishing.api.event.FishingLootSpawnEvent
import net.momirealms.customfishing.api.event.FishingResultEvent
import org.bukkit.entity.Item
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.keyPath
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filter `custom_fish_type`.
 *
 * Matches when the caught fish type matches one of the given IDs.
 * Reads the `custom_fish_type` filter value.
 */
object FilterCustomFishType : Filter<NoCompileData, Collection<String>>("custom_fish_type") {
    override val description = "Matches when the caught fish type matches one of the given IDs."
    override val categories = setOf("player")
    override val valueType = ArgType.STRING_LIST

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val caught = when (val event = data.event) {
            is FishingLootSpawnEvent -> caughtType(event)
            is FishingResultEvent -> event.loot?.id()
            else -> null
        } ?: return false

        return value.any { it.equals(caught, ignoreCase = true) }
    }

    private fun caughtType(event: FishingLootSpawnEvent): String? {
        val lootId = event.loot.id()
        return if (lootId == "vanilla") (event.entity as? Item)?.run { itemStack.type.keyPath } else lootId
    }
}
