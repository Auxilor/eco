package wiki.ecohub.modules.effectssystem.internal.effect.economy

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.price.Prices
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Deducts a price of the specified type from the player.
 *
 * Reads `value` and `type`.
 */
object EffectPayPrice : Effect<NoCompileData>("pay_price") {
    override val description = "Deducts a price of the specified type from the player."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "value",
            message = "You must specify the value of the price to pay!",
            description = "The amount to deduct from the player. Supports expressions and placeholders.",
            type = ArgType.STRING,
            example = "%level% * 10"
        )
        require(
            name = "type",
            message = "You must specify the type of price (coins, xpl, etc.)!",
            description = "The price type identifier (e.g. coins, xp, xpl, item).",
            type = ArgType.STRING,
            example = "coins"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        Prices.create(
            expression = config.getFormattedString("value", data),
            priceName = config.getFormattedString("type", data),
            context = config.toPlaceholderContext(data)
        ).pay(player)

        return true
    }
}
