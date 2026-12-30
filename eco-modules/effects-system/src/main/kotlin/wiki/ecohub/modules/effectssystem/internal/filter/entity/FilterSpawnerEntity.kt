package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.entity.EntityType
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.spawnerEntityType
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Matches when the block is a spawner and its spawn type matches one of the given entity types.
 *
 * Registered as the `spawner_entity` filter; its value is read from the `spawner_entity` key.
 */
object FilterSpawnerEntity : Filter<NoCompileData, Collection<String>>("spawner_entity") {
    override val description = "Matches when the block is a spawner and its spawn type matches one of the given entity types."
    override val categories = setOf("world", "entity")
    override val valueType = ArgType.STRING_LIST
    override val valueEnumClass = EntityType::class

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val block = data.block ?: return true
        if (block.type != materialOf("minecraft:spawner")) return false

        val spawnerEntityType = block.spawnerEntityType?.substringAfter(':') ?: "null"

        return value.containsIgnoreCase(spawnerEntityType)
    }
}
