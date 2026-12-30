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
 * Passes when the evolution stage of the player's active SmartPets pet is at least the specified stage.
 *
 * Registered as the `sp_evolution_stage_above` condition. Reads `stage`.
 */
object ConditionSpEvolutionStageAbove : Condition<NoCompileData>("sp_evolution_stage_above") {
    override val description = "Passes when the evolution stage of the player's active SmartPets pet is at least the specified stage."
    override val categories = setOf("pets")
    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val arguments = arguments {
        require(
            name = "stage",
            message = "You must specify the stage!",
            description = "The evolution stage to compare to.",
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

        return pet.evolutionStage >= config.getDoubleFromExpression("stage", player)
    }
}
