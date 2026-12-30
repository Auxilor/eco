package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.itemData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider
import wiki.ecohub.ui.placeholder.placeholderContext

/**
 * Passes when the held item's custom data value for a given key equals the specified value.
 *
 * Registered as the `item_data_equals` condition. Reads `key` and `value`.
 */
object ConditionItemDataEquals : Condition<NoCompileData>("item_data_equals") {
    override val description = "Passes when the held item's custom data value for a given key equals the specified value."
    override val categories = setOf("inventory")

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the data key!",
            description = "The custom item data key to read from the item.",
            type = ArgType.STRING
        )
        require(
            name = "value",
            message = "You must specify the data value to equal!",
            description = "The value that the data key must equal.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val item = holder.getProvider<ItemStack>() ?: return false
        val key = config.getString("key")
        val value = config.getFormattedString("value", placeholderContext(player = dispatcher.get<Player>()))

        return item.itemData[key] == value
    }
}
