package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.Entity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the entity is in contact with water.
 *
 * Registered as the `in_water` condition.
 */
object ConditionInWater : Condition<NoCompileData>("in_water") {
    override val description = "Passes when the entity is in contact with water."

    override val categories = setOf("player", "world")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<Entity>() ?: return false

        return entity.isInWater
    }
}
