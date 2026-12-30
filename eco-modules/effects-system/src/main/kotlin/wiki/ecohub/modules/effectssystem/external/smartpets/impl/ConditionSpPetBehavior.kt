package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.smartpets.smartPets
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Passes when the player's active SmartPets pet is doing one of the specified behaviors.
 *
 * Registered as the `sp_pet_behavior` condition. Reads `behaviors`.
 */
object ConditionSpPetBehavior : Condition<NoCompileData>("sp_pet_behavior") {
    override val description = "Passes when the player's active SmartPets pet is doing one of the specified behaviors."
    override val categories = setOf("pets")
    override val additionalInfo = listOf(
        "Requires SmartPets Pro to be installed.",
        "Behaviors: ALERT, ASSIST, ATTACK, FLEE, FOLLOW, GUARD, HUNT, MIMIC, PATROL, PERCH, PLAY, REST, SCOUT, SEARCH_FOOD, NONE.",
        "NONE means the pet is idle or not spawned."
    )

    override val arguments = arguments {
        require(
            name = "behaviors",
            message = "You must specify the behaviors!",
            description = "The behaviors to check for.",
            type = ArgType.STRING_LIST,
            example = "[\"guard\", \"hunt\"]"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val behavior = smartPets?.getActivePetBehavior(player.uniqueId) ?: return false

        return config.getStrings("behaviors").containsIgnoreCase(behavior)
    }
}
