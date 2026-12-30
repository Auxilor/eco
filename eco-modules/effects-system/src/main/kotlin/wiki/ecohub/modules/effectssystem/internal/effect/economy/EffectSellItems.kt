package wiki.ecohub.modules.effectssystem.internal.effect.economy

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.getUnitValue
import wiki.ecohub.game.item.isSellable
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.EditableDropEvent
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Sells sellable items from the drop trigger.
 *
 * Reads `multiplier` and `whitelist`.
 */
object EffectSellItems : Effect<Collection<TestableItem>?>("sell_items") {
    override val description = "Sells sellable items from the drop trigger."
    override val categories = setOf("economy", "inventory")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        optional(
            "multiplier",
            description = "A multiplier applied to the sell price of each item. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "1.0",
            example = "1 + %level% * 0.05"
        )
        optional(
            "whitelist",
            description = "A list of item types that are allowed to be sold. If omitted, all sellable items are sold.",
            type = ArgType.ITEM_LIST
        )
    }

    override val runOrder = RunOrder.END

    override fun onTrigger(config: Config, data: TriggerData, compileData: Collection<TestableItem>?): Boolean {
        val player = data.player ?: return false
        val event = data.event as? EditableDropEvent
        val item = data.item

        val multiplier = config.getOrElse("multiplier", 1.0) { getDoubleFromExpression(it, data) }

        val items = (event?.run { items.map { it.item } } ?: listOf(item))
            .filterNotNull()
            .filter { compileData?.any { t -> t.matches(it) } != false }

        val sold = sell(player, items, multiplier)

        for (soldItem in sold) {
            if (item == soldItem) {
                item.amount = 0
            }
            event?.removeItem(soldItem)
        }

        return true
    }

    private fun sell(player: Player, items: Iterable<ItemStack>, multiplier: Double): Collection<ItemStack> {
        val sold = mutableListOf<ItemStack>()

        for (item in items) {
            if (!item.isSellable(player)) {
                continue
            }

            val price = item.getUnitValue(player)
            price.giveTo(player, item.amount * multiplier)
            sold.add(item)
        }

        return sold
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Collection<TestableItem>? {
        return config.getStringsOrNull("whitelist")
            ?.map { Items.lookup(it) }
    }
}
