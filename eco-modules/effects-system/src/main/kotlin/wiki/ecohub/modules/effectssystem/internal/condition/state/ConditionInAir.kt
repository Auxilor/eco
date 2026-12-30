package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.block.BlockFace
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

/**
 * Passes when the entity has no solid block directly below them.
 *
 * Registered as the `in_air` condition.
 */
object ConditionInAir : Condition<NoCompileData>("in_air") {
    override val description = "Passes when the entity has no solid block directly below them."
    override val categories = setOf("player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false
        return location.block.getRelative(BlockFace.DOWN).type.isAir
    }
}
