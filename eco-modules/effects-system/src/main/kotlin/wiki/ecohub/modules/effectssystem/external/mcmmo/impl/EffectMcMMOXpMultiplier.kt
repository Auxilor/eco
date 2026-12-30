package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.datatypes.skills.PrimarySkillType
import com.gmail.nossr50.events.experience.McMMOPlayerXpGainEvent
import com.gmail.nossr50.mcMMO
import org.bukkit.event.EventHandler
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.arguments
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect

/**
 * Effect `mcmmo_xp_multiplier`.
 *
 * Multiplies McMMO XP gained for one or all skills while the holder is active.
 * Reads `multiplier` and `skills`.
 */
object EffectMcMMOXpMultiplier : MultiMultiplierEffect<PrimarySkillType>("mcmmo_xp_multiplier") {
    override val description = "Multiplies McMMO XP gained for one or all skills while the holder is active."
    override val categories = setOf("economy")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The XP multiplier. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "skills",
            description = "List of McMMO skill names to apply the multiplier to. If omitted, applies to all skills.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "skills"

    override fun getElement(key: String): PrimarySkillType? = mcMMO.p.skillTools.matchSkill(key)

    override fun getAllElements(): Collection<PrimarySkillType> = PrimarySkillType.entries

    /**
     * Applies the active multiplier to [McMMOPlayerXpGainEvent].
     *
     * @param event The event.
     */
    @EventHandler(ignoreCancelled = true)
    fun handle(event: McMMOPlayerXpGainEvent) {
        val player = event.player

        event.rawXpGained *= getMultiplier(player.toDispatcher(), event.skill).toFloat()
    }
}
