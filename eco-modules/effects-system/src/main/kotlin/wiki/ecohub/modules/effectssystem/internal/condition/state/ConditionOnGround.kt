package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.block.BlockFace
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

/**
 * Passes when the entity is standing on solid ground.
 *
 * Registered as the `on_ground` condition.
 */
object ConditionOnGround : Condition<NoCompileData>("on_ground") {
    override val description = "Passes when the entity is standing on solid ground."
    override val categories = setOf("player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false
        return location.block.getRelative(BlockFace.DOWN).type.isSolid
    }
}
