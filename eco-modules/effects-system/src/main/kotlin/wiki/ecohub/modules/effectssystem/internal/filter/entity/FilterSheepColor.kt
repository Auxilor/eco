package wiki.ecohub.modules.effectssystem.internal.filter.entity

import org.bukkit.DyeColor
import org.bukkit.entity.Sheep
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the victim sheep's wool color matches one of the given colors.
 *
 * Registered as the `sheep_color` filter; its value is read from the `sheep_color` key.
 */
object FilterSheepColor : Filter<NoCompileData, Collection<String>>("sheep_color") {
    override val description = "Matches when the victim sheep's wool color matches one of the given colors."
    override val categories = setOf("entity")
    override val valueType = ArgType.STRING_LIST
    override val valueEnumClass = DyeColor::class

    override fun getValue(config: Config, data: TriggerData?, key: String): Collection<String> = config.getStrings(key)

    override fun isMet(data: TriggerData, value: Collection<String>, compileData: NoCompileData): Boolean {
        val entity = data.victim as? Sheep ?: return false
        val sheepColor = colorName(entity)

        return value.any { it.equals(sheepColor, ignoreCase = true) }
    }

    /**
     * The dye colour of [sheep]'s wool, such as `WHITE` or `LIGHT_BLUE`.
     */
    private fun colorName(sheep: Sheep): String = (sheep.color ?: DyeColor.WHITE).name
}
