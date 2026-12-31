package wiki.ecohub.game.entity.ai

import org.bukkit.NamespacedKey
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigArguments
import wiki.ecohub.config.arguments
import wiki.ecohub.config.serial.KeyedDeserializer

/**
 * Deserializes a goal from its `args`, and describes the goal for the wiki and config builders.
 *
 * Extend [EntityGoalDeserializer] or [TargetGoalDeserializer] rather than this, as they say which list the goal goes in.
 *
 * @param T The type of goal.
 * @param key The key of the goal, as used in configs.
 */
abstract class GoalDeserializer<T : Goal<*>>(
    private val key: NamespacedKey
) : KeyedDeserializer<T> {
    /**
     * Human-readable description of what the goal does, shown on the wiki.
     */
    open val description: String = ""

    /**
     * Additional notes or constraints shown on the wiki, e.g. the mobs that the goal can be applied to.
     */
    open val additionalInfo: List<String> = emptyList()

    /**
     * The arguments that the goal needs. The goal is not created without the required ones.
     */
    open val arguments: ConfigArguments = arguments { }

    /**
     * Create the goal from a config that has every required argument.
     *
     * @param config The config.
     * @return The goal, or null if the config is invalid.
     */
    protected abstract fun create(config: Config): T?

    final override fun deserialize(config: Config): T? = if (arguments.test(config).isEmpty()) create(config) else null

    final override fun getKey(): NamespacedKey = key
}
