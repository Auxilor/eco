package wiki.ecohub.modules.effectssystem.internal.filter.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.block.BonemealedBlocks
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the block was (or was not) grown or changed by bone meal.
 *
 * Registered as the `bonemealed` filter; its value is read from the `bonemealed` key.
 */
object FilterBonemealed : Filter<NoCompileData, Boolean>("bonemealed") {
    override val description = "Matches when the block was (or was not) grown or changed by bone meal."
    override val categories = setOf("world")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf(
        "Set to false to stop rewards for crops and other blocks grown with bone meal, including from dispensers.",
        "Bone meal used before this eco version is not tracked.",
        "The mark is cleared when the block is broken or replaced by a placed block.",
        "Passes automatically when no block is present in the trigger data."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean =
        data.block?.let { BonemealedBlocks.isBonemealedAfter(it, data.event) == value } != false
}
