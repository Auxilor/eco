package wiki.ecohub.modules.effectssystem.internal.condition.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.lookup.EmptyTestableEntity
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the specified number of matching entities are within the given radius.
 *
 * Registered as the `near_entity` condition. Reads `entities`, `radius` and `amount`.
 */
object ConditionNearEntity : Condition<Lazy<List<TestableEntity>>>("near_entity") {
    override val description = "Passes when the specified number of matching entities are within the given radius."
    override val categories = setOf("entity")

    override val arguments = arguments {
        require(
            name = "entities",
            message = "You must specify the list of allowed entities!",
            description = "The list of entity types to look for nearby.",
            type = ArgType.ENTITY_LIST
        )
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius in blocks to search for nearby entities.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        optional(
            "amount",
            description = "The minimum number of matching entities required (defaults to 1).",
            type = ArgType.INT,
            default = "1"
        )
    }

    /**
     * Implementation notes:
     * - `val nearbyEntityMinimumRequirement = config.getIntFromExpression("amou...`: Default to require there to be at least 1 entity if no minimum is defined by the user.
     */
    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: Lazy<List<TestableEntity>>
    ): Boolean {
        val location = dispatcher.location ?: return false
        val radius = config.getDoubleFromExpression("radius", dispatcher.get())

        if (!location.isReachable(radius)) {
            return false
        }

        val nearbyEntityMinimumRequirement = config.getIntFromExpression("amount", dispatcher.get()).coerceAtLeast(1)
        val nearbyEntitiesWhichMatchCriteria = location.world.getNearbyEntities(location, radius, radius, radius).count {
            compileData.value.any { test -> test.matches(it) }
        }

        return nearbyEntitiesWhichMatchCriteria >= nearbyEntityMinimumRequirement
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Lazy<List<TestableEntity>> {
        return lazy {
            config.getStrings("entities").map { Entities.lookup(it) }.filterNot { it is EmptyTestableEntity }
        }
    }
}
