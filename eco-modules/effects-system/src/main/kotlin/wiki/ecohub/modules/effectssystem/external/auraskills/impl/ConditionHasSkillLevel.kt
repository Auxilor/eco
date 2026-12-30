package wiki.ecohub.modules.effectssystem.external.auraskills.impl

import dev.aurelium.auraskills.api.AuraSkillsApi
import dev.aurelium.auraskills.api.event.skill.SkillLevelUpEvent
import dev.aurelium.auraskills.api.skill.Skills
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Condition `has_skill_level`.
 *
 * Passes when the player has reached at least the specified level in a given AuraSkills skill.
 * Reads `skill` and `level`.
 */
object ConditionHasSkillLevel : Condition<NoCompileData>("has_skill_level") {
    override val description = "Passes when the player has reached at least the specified level in a given AuraSkills skill."
    override val categories = setOf("player", "economy")
    override val additionalInfo = listOf("Requires the AuraSkills plugin.")

    override val arguments = arguments {
        require(
            name = "skill",
            message = "You must specify the skill!",
            description = "The AuraSkills skill to check (e.g. FARMING, MINING).",
            type = ArgType.STRING
        )
        require(
            name = "level",
            message = "You must specify the level!",
            description = "The minimum skill level the player must have.",
            type = ArgType.EXPRESSION
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        val skill = enumValueOfOrNull<Skills>(config.getString("skill").uppercase()) ?: return false

        return AuraSkillsApi.get().getUser(player.uniqueId).getSkillLevel(skill) >= config.getIntFromExpression(
            "level",
            player
        )
    }

    /**
     * Re-evaluates the player's effects on [SkillLevelUpEvent] so this condition updates.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: SkillLevelUpEvent) {
        event.player.toDispatcher().updateEffects()
    }
}
