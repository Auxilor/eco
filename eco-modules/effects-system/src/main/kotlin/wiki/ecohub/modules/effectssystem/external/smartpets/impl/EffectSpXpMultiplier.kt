package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.events.PetExperienceGainEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.arguments
import wiki.ecohub.modules.effectssystem.external.smartpets.owner
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect
import kotlin.math.roundToInt

/**
 * Multiplies the experience the player's SmartPets pets gain, for one or all sources.
 *
 * Registered as the `sp_xp_multiplier` effect. Reads `multiplier` and `sources`.
 */
object EffectSpXpMultiplier : MultiMultiplierEffect<PetExperienceGainEvent.Source>("sp_xp_multiplier") {
    override val description = "Multiplies the experience the player's SmartPets pets gain, for one or all sources."
    override val categories = setOf("pets")
    override val additionalInfo = listOf(
        "Requires SmartPets Pro to be installed.",
        "Sources: FEED, PET, PLAY, FOLLOW, DEFEND, ASSIST, GUARD, SCOUT, HUNT, PERCH, MIMIC, PLUGIN."
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The experience multiplier. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "sources",
            description = "The experience sources to multiply. If omitted, applies to all sources.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "sources"

    override fun getElement(key: String): PetExperienceGainEvent.Source? = PetExperienceGainEvent.Source.entries.firstOrNull { it.name.equals(key, ignoreCase = true) }

    override fun getAllElements(): Collection<PetExperienceGainEvent.Source> = PetExperienceGainEvent.Source.entries

    /**
     * Handles `PetExperienceGainEvent` and dispatches this trigger.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    fun handle(event: PetExperienceGainEvent) {
        val player = event.owner ?: return

        event.amount = (event.amount * getMultiplier(player.toDispatcher(), event.source)).roundToInt()
    }
}
