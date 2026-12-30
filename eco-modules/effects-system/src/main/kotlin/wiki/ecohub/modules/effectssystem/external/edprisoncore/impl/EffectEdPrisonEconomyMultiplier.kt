package wiki.ecohub.modules.effectssystem.external.edprisoncore.impl

import com.edwardbelt.edprison.events.EdPrisonAddMultiplierCurrency
import com.edwardbelt.edprison.utils.EconomyUtils
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

/**
 * Effect `edprison_economy_multiplier`.
 *
 * Multiplies EdPrison economy earnings for one or all economy types while the holder is active.
 * Reads `multiplier` and `economies`.
 */
object EffectEdPrisonEconomyMultiplier : MultiMultiplierEffect<String>("edprison_economy_multiplier") {
    override val description = "Multiplies EdPrison economy earnings for one or all economy types while the holder is active."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The economy earnings multiplier. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "economies",
            description = "List of EdPrison economy types to apply the multiplier to. If omitted, applies to all economies.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "economies"

    override fun getElement(key: String): String? {
        val allEconomies = EconomyUtils.getAllEconomies()
        return if (allEconomies.contains(key)) key else null
    }

    override fun getAllElements(): Collection<String> = EconomyUtils.getAllEconomies()

    /**
     * Applies the active multiplier to [EdPrisonAddMultiplierCurrency].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: EdPrisonAddMultiplierCurrency) {
        val player = Bukkit.getServer().getPlayer(event.uuid) ?: return
        val economy = event.currency ?: return

        event.multiplier = getMultiplier(player.toDispatcher(), economy)
    }

    override fun makeCompileData(config: Config, context: ViolationContext): NoCompileData {
        val currencies = config.getStrings("economies")
        val validCurrencies = EconomyUtils.getAllEconomies()

        val invalidCurrencies = currencies.filter { it !in validCurrencies }
        if (invalidCurrencies.isNotEmpty()) {
            context.log(
                this,
                ConfigViolation(
                    param = "economies",
                    message = "Invalid economy types specified: ${invalidCurrencies.joinToString(", ")}. Valid currencies are: ${validCurrencies.joinToString(", ")}"
                )
            )
            return NoCompileData
        }
        return NoCompileData
    }
}
