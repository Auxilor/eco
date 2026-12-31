package wiki.ecohub.game.entity.ai

import org.bukkit.NamespacedKey
import wiki.ecohub.config.Config

/**
 * Deserializes a target goal, to register in [TargetGoals].
 *
 * @param T The type of goal.
 * @param key The key of the goal, as used in configs.
 */
abstract class TargetGoalDeserializer<T : TargetGoal<*>>(key: NamespacedKey) : GoalDeserializer<T>(key) {
    abstract override fun create(config: Config): T?
}
