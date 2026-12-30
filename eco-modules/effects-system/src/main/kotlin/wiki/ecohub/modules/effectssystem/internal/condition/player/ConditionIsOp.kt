package wiki.ecohub.modules.effectssystem.internal.condition.player

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has operator status on the server.
 *
 * Registered as the `is_op` condition.
 */
object ConditionIsOp : Condition<NoCompileData>("is_op") {
    override val description = "Passes when the player has operator status on the server."

    override val categories = setOf("permission")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.isOp
    }
}
