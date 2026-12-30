package wiki.ecohub.modules.effectssystem.external.smartpets.impl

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
 * Passes when the level of the player's active SmartPets pet is at least the specified level.
 *
 * Registered as the `sp_pet_level_above` condition. Reads `level`.
 */
object ConditionSpPetLevelAbove : Condition<NoCompileData>("sp_pet_level_above") {
    override val description = "Passes when the level of the player's active SmartPets pet is at least the specified level."
    override val categories = setOf("pets")
    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val arguments = arguments {
        require(
            name = "level",
            message = "You must specify the level!",
            description = "The level to compare to.",
            type = ArgType.EXPRESSION,
            example = "10"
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

        return pet.level >= config.getDoubleFromExpression("level", player)
    }
}
