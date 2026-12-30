package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is flying.
 *
 * Registered as the `is_flying` condition.
 */
object ConditionIsFlying : Condition<NoCompileData>("is_flying") {
    override val description = "Passes when the player is flying."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires a player dispatcher — elytra gliding is not considered flying by this condition."
    )

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.isFlying
    }
}
