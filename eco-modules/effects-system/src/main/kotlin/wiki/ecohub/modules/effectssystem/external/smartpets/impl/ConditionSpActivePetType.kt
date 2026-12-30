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
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Passes when the player's active SmartPets pet is one of the specified types.
 *
 * Registered as the `sp_active_pet_type` condition. Reads `types`.
 */
object ConditionSpActivePetType : Condition<NoCompileData>("sp_active_pet_type") {
    override val description = "Passes when the player's active SmartPets pet is one of the specified types."
    override val categories = setOf("pets")
    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override val arguments = arguments {
        require(
            name = "types",
            message = "You must specify the pet types!",
            description = "The pet types to check for.",
            type = ArgType.STRING_LIST,
            example = "[\"wolf\", \"cat\"]"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val pet = dispatcher.get<Player>()?.activePet ?: return false

        return config.getStrings("types").containsIgnoreCase(pet.type)
    }
}
