package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.datatypes.skills.PrimarySkillType
import com.gmail.nossr50.events.experience.McMMOPlayerLevelChangeEvent
import com.gmail.nossr50.util.player.UserManager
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
 * Condition `has_mcmmo_skill_level`.
 *
 * Passes when the player's mcMMO skill level meets or exceeds the specified level.
 * Reads `skill` and `level`.
 */
object ConditionHasMcMMOLevel : Condition<NoCompileData>("has_mcmmo_skill_level") {
    override val description = "Passes when the player's mcMMO skill level meets or exceeds the specified level."
    override val categories = setOf("player", "economy")
    override val additionalInfo = listOf("Requires the mcMMO plugin.")

    override val arguments = arguments {
        require(
            name = "skill",
            message = "You must specify the skill!",
            description = "The mcMMO primary skill name (e.g. MINING, WOODCUTTING).",
            type = ArgType.STRING
        )
        require(
            name = "level",
            message = "You must specify the skill level!",
            description = "The minimum skill level required.",
            type = ArgType.INT
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val mcmmoPlayer = UserManager.getPlayer(player) ?: return false

        val skillName = config.getString("skill").uppercase()
        val skill = try {
            PrimarySkillType.valueOf(skillName)
        } catch (_: IllegalArgumentException) {
            return false
        }

        return mcmmoPlayer.getSkillLevel(skill) >= config.getInt("level")
    }

    /**
     * Re-evaluates the player's effects on [McMMOPlayerLevelChangeEvent] so this condition updates.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: McMMOPlayerLevelChangeEvent) {
        event.player.toDispatcher().updateEffects()
    }
}
