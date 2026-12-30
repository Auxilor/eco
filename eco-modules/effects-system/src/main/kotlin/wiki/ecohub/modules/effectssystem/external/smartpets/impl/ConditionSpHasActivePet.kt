package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.smartpets.activePet
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has an active SmartPets pet.
 *
 * Registered as the `sp_has_active_pet` condition.
 */
object ConditionSpHasActivePet : Condition<NoCompileData>("sp_has_active_pet") {
    override val description = "Passes when the player has an active SmartPets pet."
    override val categories = setOf("pets")
    override val additionalInfo = listOf("Requires SmartPets Pro to be installed.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean = dispatcher.get<Player>()?.activePet != null
}
