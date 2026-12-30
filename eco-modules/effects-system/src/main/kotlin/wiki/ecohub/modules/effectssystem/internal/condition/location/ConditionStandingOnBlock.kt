package wiki.ecohub.modules.effectssystem.internal.condition.location

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.item.keyPath
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is standing on or inside the specified block type.
 *
 * Registered as the `standing_on_block` condition. Reads `block`.
 */
object ConditionStandingOnBlock : Condition<NoCompileData>("standing_on_block") {
    override val description = "Passes when the player is standing on or inside the specified block type."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "block",
            message = "You must specify the type of block!",
            description = "The block type (material name) the player must be standing on.",
            type = ArgType.BLOCK
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        val tests = setOf(
            player.location.block,
            player.location.clone().add(0.0, -1.0, 0.0).block
        )

        return tests.any { it.type.keyPath.equals(config.getString("block"), ignoreCase = true) }
    }
}
