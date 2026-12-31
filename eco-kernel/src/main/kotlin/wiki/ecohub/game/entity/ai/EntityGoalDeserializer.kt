package wiki.ecohub.game.entity.ai

import org.bukkit.NamespacedKey
import wiki.ecohub.config.Config

/**
 * Deserializes an entity goal, to register in [EntityGoals].
 *
 * @param T The type of goal.
 * @param key The key of the goal, as used in configs.
 */
abstract class EntityGoalDeserializer<T : EntityGoal<*>>(key: NamespacedKey) : GoalDeserializer<T>(key) {
    abstract override fun create(config: Config): T?
}
