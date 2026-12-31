package wiki.ecohub.game.entity.ai.target

import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.ai.TargetGoal
import wiki.ecohub.game.entity.ai.TargetGoalDeserializer
import wiki.ecohub.game.entity.lookup.TestableEntity

/**
 * Allows an entity to target whatever hurt it.
 *
 * @property blacklist The entities not to target when hurt by them.
 */
data class TargetGoalHurtBy(
    val blacklist: TestableEntity
) : TargetGoal<Mob> {
    /**
     * Deserialize configs into the goal.
     */
    private class Deserializer : TargetGoalDeserializer<TargetGoalHurtBy>(NamespacedKey.minecraft("hurt_by")) {
        override val description = "Makes an entity target whatever hurt it."

        override val arguments = arguments {
            require(
                name = "blacklist",
                message = "You must specify the blacklist!",
                description = "An entity lookup string for the entities not to target when hurt by them.",
                type = ArgType.ENTITY,
                example = "player"
            )
        }

        override fun create(config: Config): TargetGoalHurtBy {
            return TargetGoalHurtBy(
                Entities.lookup(config.getString("blacklist"))
            )
        }
    }

    /** Holds the goal deserializer. */
    companion object {
        /**
         * The deserializer for the goal.
         */
        @JvmField
        val DESERIALIZER: KeyedDeserializer<TargetGoalHurtBy> = Deserializer()
    }
}
