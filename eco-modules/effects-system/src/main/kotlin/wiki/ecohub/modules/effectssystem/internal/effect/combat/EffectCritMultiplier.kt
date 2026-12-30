package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.entity.Player
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

private const val FALLING_VELOCITY = -0.1

/**
 * Multiplies damage when the player lands a critical hit (falling attack).
 *
 * Reads `multiplier`.
 */
object EffectCritMultiplier : Effect<NoCompileData>("crit_multiplier") {
    override val description = "Multiplies damage when the player lands a critical hit (falling attack)."
    override val categories = setOf("combat")
    override val additionalInfo = listOf("Requires a trigger that provides both PLAYER and EVENT.")

    override val supportsDelay = false

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.EVENT
    )

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the crit damage multiplier!",
            description = "The damage multiplier applied on a critical hit. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1.5 + %level% * 0.05"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val event = data.event as? EntityDamageEvent ?: return false
        val player = data.player ?: return false

        if (!isFalling(player)) {
            return false
        }

        event.damage *= config.getDoubleFromExpression("multiplier", data)
        return true
    }

    /** The server does not always know how fast a player moves, but it does track how far they fell. */
    private fun isFalling(player: Player) =
        player.fallDistance > 0 || player.velocity.y < FALLING_VELOCITY
}
