package wiki.ecohub.modules.effectssystem.external.paper.impl

import org.bukkit.entity.Entity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `in_lava`.
 *
 * Passes when the entity is submerged in lava.
 */
object ConditionInLava : Condition<NoCompileData>("in_lava") {
    override val description = "Passes when the entity is submerged in lava."
    override val categories = setOf("world", "player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<Entity>() ?: return false
        return entity.isInLava
    }
}
