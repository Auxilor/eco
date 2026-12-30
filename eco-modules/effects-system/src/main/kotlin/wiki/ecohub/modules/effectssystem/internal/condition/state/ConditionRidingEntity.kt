package wiki.ecohub.modules.effectssystem.internal.condition.state

import org.bukkit.entity.Entity
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDismountEvent
import org.bukkit.event.entity.EntityMountEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects

/**
 * Passes when the entity is riding one of the specified entity types.
 *
 * Registered as the `riding_entity` condition. Reads `entities`.
 */
object ConditionRidingEntity : Condition<Collection<TestableEntity>>("riding_entity") {
    override val description = "Passes when the entity is riding one of the specified entity types."
    override val categories = setOf("entity")

    override val arguments = arguments {
        require(
            name = "entities",
            message = "You must specify the list of allowed entities!",
            description = "The list of entity types the player must be riding.",
            type = ArgType.ENTITY_LIST
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: Collection<TestableEntity>
    ): Boolean {
        val entity = dispatcher.get<Entity>() ?: return false

        return compileData.any { it.matches(entity.vehicle) }
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Collection<TestableEntity> {
        return config.getStrings("entities").map {
            Entities.lookup(it)
        }
    }

    /**
     * Re-evaluates the affected entity's effects when [EntityDismountEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityDismountEvent) {
        event.entity.toDispatcher().updateEffects()
    }

    /**
     * Re-evaluates the affected entity's effects when [EntityMountEvent] fires, so this condition updates straight away.
     *
     * @param event The event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: EntityMountEvent) {
        event.entity.toDispatcher().updateEffects()
    }
}
