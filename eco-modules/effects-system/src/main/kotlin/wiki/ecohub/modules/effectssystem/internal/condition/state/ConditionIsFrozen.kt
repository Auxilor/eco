package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the entity is fully frozen from standing in powdered snow.
 *
 * Registered as the `is_frozen` condition.
 */
object ConditionIsFrozen : Condition<NoCompileData>("is_frozen") {
    override val description = "Passes when the entity is fully frozen from standing in powdered snow."

    override val categories = setOf("player")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<LivingEntity>() ?: return false

        return entity.isFrozen
    }
}
