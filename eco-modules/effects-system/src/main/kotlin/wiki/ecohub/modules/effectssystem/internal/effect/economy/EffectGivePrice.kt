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
 * Gives the player a reward using the eco Price system, supporting any registered price type.
 *
 * Reads `value` and `type`.
 */
object EffectGivePrice : Effect<NoCompileData>("give_price") {
    override val description = "Gives the player a reward using the eco Price system, supporting any registered price type."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "value",
            message = "You must specify the value of the price to give!",
            description = "The amount to give, as an expression string (may reference placeholders).",
            type = ArgType.EXPRESSION,
            example = "%level% * 100"
        )
        require(
            name = "type",
            message = "You must specify the value of the price (coins, xpl, etc.)!",
            description = "The eco price type identifier (e.g. coins, xp, points:mytype).",
            type = ArgType.STRING,
            example = "points:mytype"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        Prices.create(
            expression = config.getFormattedString("value", data),
            priceName = config.getFormattedString("type", data),
            context = config.toPlaceholderContext(data)
        ).giveTo(player)

        return true
    }
}
