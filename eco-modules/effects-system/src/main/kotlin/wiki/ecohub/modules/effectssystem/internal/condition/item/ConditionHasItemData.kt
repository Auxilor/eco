package wiki.ecohub.modules.effectssystem.internal.condition.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.itemData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.getProvider

/**
 * Passes when the held item has the specified custom item data key set.
 *
 * Registered as the `has_item_data` condition. Reads `key`.
 */
object ConditionHasItemData : Condition<NoCompileData>("has_item_data") {
    override val description = "Passes when the held item has the specified custom item data key set."
    override val categories = setOf("inventory")

    override val arguments = arguments {
        require(
            name = "key",
            message = "You must specify the data key!",
            description = "The item data key to check for.",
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

        return item.itemData[key] != null
    }
}
