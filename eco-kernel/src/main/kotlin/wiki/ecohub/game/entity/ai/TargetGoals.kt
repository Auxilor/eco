package wiki.ecohub.game.entity.ai

import com.google.common.collect.HashBiMap
import com.google.common.collect.Maps
import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.target.TargetGoalDefendVillage
import wiki.ecohub.game.entity.ai.target.TargetGoalHurtBy
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestAttackable
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestAttackableWitch
import wiki.ecohub.game.entity.ai.target.TargetGoalNearestHealableRaider
import wiki.ecohub.game.entity.ai.target.TargetGoalNonTameRandom
import wiki.ecohub.game.entity.ai.target.TargetGoalOwnerHurtBy
import wiki.ecohub.game.entity.ai.target.TargetGoalOwnerTarget
import wiki.ecohub.game.entity.ai.target.TargetGoalResetUniversalAnger

/**
 * Class to manage target goals.
 */
object TargetGoals {
    /**
     * All registered deserializers.
     */
    private val BY_KEY: MutableMap<NamespacedKey, KeyedDeserializer<out TargetGoal<*>>> =
        Maps.synchronizedBiMap(HashBiMap.create<NamespacedKey, KeyedDeserializer<out TargetGoal<*>>>())

    init {
        register(TargetGoalDefendVillage.DESERIALIZER)
        register(TargetGoalHurtBy.DESERIALIZER)
        register(TargetGoalNearestAttackable.DESERIALIZER)
        register(TargetGoalNearestAttackableWitch.DESERIALIZER)
        register(TargetGoalNearestHealableRaider.DESERIALIZER)
        register(TargetGoalNonTameRandom.DESERIALIZER)
        register(TargetGoalOwnerTarget.DESERIALIZER)
        register(TargetGoalOwnerHurtBy.DESERIALIZER)
        register(TargetGoalResetUniversalAnger.DESERIALIZER)
    }

    /**
     * Get deserializer by key.
     *
     * @param key The key.
     * @return The deserializer, or null if not found.
     */
    @JvmStatic
    fun getByKey(key: NamespacedKey): KeyedDeserializer<out TargetGoal<out Mob>>? = BY_KEY[key]

    /**
     * Get deserializer by key, with a defined type (to prevent cluttering code with unsafe casts).
     *
     * @param T     The type of mob the goal can be applied to.
     * @param key   The key.
     * @param clazz The class of the mob that the goal can be applied to.
     * @return The deserializer, or null if not found.
     */
    @JvmStatic
    @Suppress("UNCHECKED_CAST", "UNUSED_PARAMETER")
    fun <T : Mob> getByKeyOfType(
        key: NamespacedKey,
        clazz: Class<T>
    ): KeyedDeserializer<TargetGoal<T>>? = BY_KEY[key] as KeyedDeserializer<TargetGoal<T>>?

    /**
     * Apply goal to entity given key and config.
     *
     * If the key or config are invalid, the goal will not be applied.
     *
     * @param T        The entity type.
     * @param entity   The entity.
     * @param key      The key.
     * @param config   The config.
     * @param priority The priority.
     * @return The entity, modified if the goal was applied.
     */
    @JvmStatic
    fun <T : Mob> applyToEntity(
        entity: T,
        key: NamespacedKey,
        config: Config,
        priority: Int
    ): T {
        val deserializer = getByKeyOfType(key, entity.javaClass) ?: return entity

        val goal = deserializer.deserialize(config) ?: return entity

        return goal.addToEntity(entity, priority)
    }

    /**
     * Register a deserializer for a target goal.
     *
     * @param T          The type of deserializer.
     * @param toRegister The deserializer to register.
     * @return The registered deserializer.
     */
    @JvmStatic
    fun <T : KeyedDeserializer<out TargetGoal<*>>> register(toRegister: T): T {
        BY_KEY[toRegister.key] = toRegister
        return toRegister
    }
}
