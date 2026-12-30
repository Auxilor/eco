package wiki.ecohub.modules.effectssystem.external.auraskills.impl

import dev.aurelium.auraskills.api.AuraSkillsApi
import dev.aurelium.auraskills.api.event.mana.ManaRegenerateEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Condition `has_mana`.
 *
 * Passes when the player has at least a specified amount of AuraSkills mana.
 * Reads `amount`.
 */
object ConditionHasMana : Condition<NoCompileData>("has_mana") {
    override val description = "Passes when the player has at least a specified amount of AuraSkills mana."
    override val categories = setOf("economy", "player")
    override val additionalInfo = listOf("Requires the AuraSkills plugin.")

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of mana!",
            description = "The minimum amount of mana the player must have.",
            type = ArgType.EXPRESSION
        )
    }

    /**
     * Re-evaluates the player's effects on [ManaRegenerateEvent] so this condition updates.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: ManaRegenerateEvent) {
        event.player.toDispatcher().updateEffects()
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return AuraSkillsApi.get().getUser(player.uniqueId).mana > config.getDoubleFromExpression("amount", player)
    }
}
