package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.model.PetStatType
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.smartpets.activePet
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when a stat of the player's active SmartPets pet is at least the specified amount.
 *
 * Registered as the `sp_stat_above` condition. Reads `stat` and `amount`.
 */
object ConditionSpStatAbove : Condition<NoCompileData>("sp_stat_above") {
    override val description = "Passes when a stat of the player's active SmartPets pet is at least the specified amount."
    override val categories = setOf("pets")
    override val additionalInfo = listOf(
        "Requires SmartPets Pro to be installed.",
        "Stats are TRUST, LOYALTY, HUNGER, ENERGY, AFFECTION, HAPPINESS, FEAR and ANGER, from 0 to 100."
    )

    override val arguments = arguments {
        require(
            name = "stat",
            message = "You must specify the stat!",
            description = "The stat to check.",
            type = ArgType.STRING,
            example = "loyalty"
        )
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The amount to compare the stat to.",
            type = ArgType.EXPRESSION,
            example = "50"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val pet = player.activePet ?: return false
        val stat = PetStatType.fromString(config.getString("stat")) ?: return false

        return pet.stats.get(stat) >= config.getDoubleFromExpression("amount", player)
    }
}
