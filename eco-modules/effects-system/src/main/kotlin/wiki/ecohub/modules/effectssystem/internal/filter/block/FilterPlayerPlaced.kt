package wiki.ecohub.modules.effectssystem.internal.filter.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.isPlayerPlaced
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the block was (or was not) placed by a player.
 *
 * Registered as the `player_placed` filter; its value is read from the `player_placed` key.
 */
object FilterPlayerPlaced : Filter<NoCompileData, Boolean>("player_placed") {
    override val description = "Matches when the block was (or was not) placed by a player."
    override val categories = setOf("world")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when no block is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val block = data.block ?: return true

        return block.isPlayerPlaced == value
    }
}
