package wiki.ecohub.modules.effectssystem.external.phantomdungeons.impl

import me.fergs.phantomdungeons.events.PlayerCurrencyGainEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.checkId
import wiki.ecohub.modules.effectssystem.external.phantomdungeons.economyApi
import wiki.ecohub.rules.effect.MultiMultiplierEffect

/**
 * Effect `pd_currency_multiplier`.
 *
 * Multiplies the PhantomDungeons currencies that the player gains.
 * Reads `multiplier` and `currencies`.
 */
object EffectPdCurrencyMultiplier : MultiMultiplierEffect<String>("pd_currency_multiplier") {
    override val description = "Multiplies the PhantomDungeons currencies that the player gains."
    override val categories = setOf("economy")
    override val additionalInfo = listOf(
        "Requires PhantomDungeons to be installed.",
        "Applies after the boosters of PhantomDungeons."
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply.",
            type = ArgType.EXPRESSION,
            example = "1.5"
        )
        optional(
            "currencies",
            description = "The PhantomDungeons currency IDs to multiply. Leave it out for all currencies.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "currencies"

    override fun getElement(key: String): String = key

    override fun getAllElements(): Collection<String> = economyApi?.allCurrencies.orEmpty()

    /**
     * Applies the multiplier to [PlayerCurrencyGainEvent].
     *
     * PhantomDungeons adds its own boosters at [EventPriority.HIGH], so this runs after them.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun handle(event: PlayerCurrencyGainEvent) {
        val player = event.player ?: return

        event.multiplier *= getMultiplier(player.toDispatcher(), event.currencyId).toBigDecimal()
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        for (currency in config.getStrings("currencies")) {
            context.checkId(element = this, param = "currencies", id = currency, validIds = economyApi?.allCurrencies)
        }

        return NoCompileData
    }
}
