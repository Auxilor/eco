package wiki.ecohub.modules.effectssystem.internal.condition.location

import org.bukkit.entity.LivingEntity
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
 * Passes when the entity's head or feet are inside the specified block type.
 *
 * Registered as the `in_block` condition. Reads `block`.
 */
object ConditionInBlock : Condition<NoCompileData>("in_block") {
    override val description = "Passes when the entity's head or feet are inside the specified block type."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "block",
            message = "You must specify the block!",
            description = "The block material name to check (e.g. WATER).",
            type = ArgType.BLOCK
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<LivingEntity>() ?: return false

        val world = entity.world
        val head = world.getBlockAt(entity.eyeLocation).type
        val feet = world.getBlockAt(entity.eyeLocation.clone().subtract(0.0, 1.0, 0.0)).type
        val block = config.getString("block")
        return head.keyPath.equals(block, ignoreCase = true) || feet.keyPath.equals(block, ignoreCase = true)
    }
}
