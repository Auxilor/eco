package wiki.ecohub.modules.effectssystem.internal.filter.block

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.game.block.Blocks
import wiki.ecohub.game.block.lookup.TestableBlock
import wiki.ecohub.game.block.matches
import wiki.ecohub.game.item.keyPath
import wiki.ecohub.game.item.materialOrNull
import wiki.ecohub.rules.filter.EnumNames
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.hasEnumName
import java.util.Locale

/**
 * Matches when the block type is in the given list.
 *
 * Registered as the `blocks` filter; its value is read from the `blocks` key.
 */
object FilterBlocks : Filter<Collection<TestableBlock>, Collection<String>>("blocks") {
    override val description = "Matches when the block type is in the given list."
    override val categories = setOf("world")
    override val valueType = ArgType.BLOCK_LIST
    override val additionalInfo = listOf("Passes automatically when no block is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = EnumNames(config.getStrings(key))

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: Collection<TestableBlock>): Boolean {
        val block = data.block ?: return true
        return value.hasEnumName(block.type.keyPath)
                || compileData.matches(block)
    }

    // Plain material names already match by name.
    override fun makeCompileData(
        config: Config, context: ViolationContext, values: Collection<String>
    ): Collection<TestableBlock> = values.filter { materialOrNull(it.uppercase(Locale.ROOT)) == null }.map { Blocks.lookup(it) }
}
