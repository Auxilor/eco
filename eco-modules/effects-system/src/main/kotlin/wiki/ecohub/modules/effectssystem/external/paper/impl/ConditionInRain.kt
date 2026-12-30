package wiki.ecohub.modules.effectssystem.external.paper.impl

import org.bukkit.entity.Entity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `in_rain`.
 *
 * Passes when the entity is currently being rained on.
 */
object ConditionInRain : Condition<NoCompileData>("in_rain") {
    override val description = "Passes when the entity is currently being rained on."
    override val categories = setOf("world", "player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<Entity>() ?: return false

        return entity.isInRain
    }
}
