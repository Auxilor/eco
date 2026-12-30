package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.points
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider

/**
 * Passes when the held item's points of a given type are at or above the specified amount.
 *
 * Registered as the `item_points_above` condition. Reads `type` and `amount`.
 */
object ConditionItemPointsAbove : Condition<NoCompileData>("item_points_above") {
    override val description = "Passes when the held item's points of a given type are at or above the specified amount."
    override val categories = setOf("inventory")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of points to check for!",
            description = "The points type to read from the held item.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify minimum amount of points!",
            description = "The minimum number of points the item must have.",
            type = ArgType.EXPRESSION,
            example = "%level% * 10"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val item = holder.getProvider<ItemStack>() ?: return false
        val type = config.getString("type")
        val amount = config.getDoubleFromExpression("amount", dispatcher.get<Player>())

        return item.points[type] >= amount
    }
}
