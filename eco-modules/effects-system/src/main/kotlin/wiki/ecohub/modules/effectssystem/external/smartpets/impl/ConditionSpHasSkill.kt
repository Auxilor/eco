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
 * Passes when the player's active SmartPets pet has the specified skill unlocked.
 *
 * Registered as the `sp_has_skill` condition. Reads `skill`.
 */
object ConditionSpHasSkill : Condition<NoCompileData>("sp_has_skill") {
    override val description = "Passes when the player's active SmartPets pet has the specified skill unlocked."
    override val categories = setOf("pets")
    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val arguments = arguments {
        require(
            name = "skill",
            message = "You must specify the skill!",
            description = "The ID of the skill.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val pet = dispatcher.get<Player>()?.activePet ?: return false

        return pet.hasSkill(config.getString("skill").lowercase())
    }
}
