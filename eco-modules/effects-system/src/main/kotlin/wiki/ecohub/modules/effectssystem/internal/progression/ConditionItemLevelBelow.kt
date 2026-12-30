package wiki.ecohub.modules.effectssystem.internal.progression

import wiki.ecohub.rules.RequiresModule
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.modules.progression.level.LevelTypes
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.progression.item.levels
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider

/**
 * Passes when the held item's level for a given level type is below the specified value.
 *
 * Registered as the `item_level_below` condition. Reads `id` and `level`.
 */
@RequiresModule("progression")
object ConditionItemLevelBelow : Condition<NoCompileData>("item_level_below") {
    override val description = "Passes when the held item's level for a given level type is below the specified value."
    override val categories = setOf("inventory")

    override val arguments = arguments {
        require(
            name = "id",
            message = "You must specify the level ID to check for!",
            description = "The ID of the level type to check on the held item.",
            type = ArgType.STRING
        )
        require(
            name = "level",
            message = "You must specify the maximum level!",
            description = "The maximum level the item must be below.",
            type = ArgType.EXPRESSION,
            example = "5 + %level%"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val item = holder.getProvider<ItemStack>() ?: return false
        val type = LevelTypes[config.getString("id")]
        val level = config.getIntFromExpression("level", dispatcher.get<Player>())

        return item.levels[type].level < level
    }
}
