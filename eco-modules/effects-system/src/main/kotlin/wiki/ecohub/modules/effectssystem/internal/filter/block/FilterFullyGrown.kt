package wiki.ecohub.modules.effectssystem.internal.filter.block

import org.bukkit.block.data.Ageable
import org.bukkit.block.data.type.CaveVinesPlant
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the block is (or is not) fully grown.
 *
 * Registered as the `fully_grown` filter; its value is read from the `fully_grown` key.
 */
object FilterFullyGrown : Filter<NoCompileData, Boolean>("fully_grown") {
    override val description = "Matches when the block is (or is not) fully grown."
    override val categories = setOf("world")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when no block is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val block = data.block ?: return true
        val isFullyGrown = when(val blockData = block.blockData) {
            is Ageable -> {
                blockData.age == blockData.maximumAge
            }
            is CaveVinesPlant -> {
                blockData.isBerries
            }
            else -> {
                true
            }
        }

        return isFullyGrown == value
    }
}
