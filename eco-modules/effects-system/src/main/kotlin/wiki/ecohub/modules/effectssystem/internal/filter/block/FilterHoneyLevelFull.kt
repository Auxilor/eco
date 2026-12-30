package wiki.ecohub.modules.effectssystem.internal.filter.block

import org.bukkit.block.data.type.Beehive
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

private const val MAX_HONEY_LEVEL = 5

/**
 * Matches when the beehive or bee nest block has a full honey level.
 *
 * Registered as the `honey_level_full` filter; its value is read from the `honey_level_full` key.
 */
object FilterHoneyLevelFull : Filter<NoCompileData, Boolean>("honey_level_full") {
    override val description = "Matches when the beehive or bee nest block has a full honey level."
    override val categories = setOf("world")
    override val valueType = ArgType.BOOLEAN

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val block = data.block ?: return false

        if (block.type == materialOf("minecraft:beehive") || block.type == materialOf("minecraft:bee_nest")) {
            val beehiveData = block.blockData as? Beehive ?: return false
            val isFull = beehiveData.honeyLevel == MAX_HONEY_LEVEL
            return isFull == value
        }

        return false
    }
}
