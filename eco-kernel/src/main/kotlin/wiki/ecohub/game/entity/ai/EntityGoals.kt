package wiki.ecohub.game.entity.ai

import com.google.common.collect.HashBiMap
import com.google.common.collect.Maps
import org.bukkit.NamespacedKey
import org.bukkit.entity.Mob
import wiki.ecohub.config.Config
import wiki.ecohub.config.serial.KeyedDeserializer
import wiki.ecohub.game.entity.ai.goal.EntityGoalAvoidEntity
import wiki.ecohub.game.entity.ai.goal.EntityGoalBreakDoors
import wiki.ecohub.game.entity.ai.goal.EntityGoalBreatheAir
import wiki.ecohub.game.entity.ai.goal.EntityGoalBreed
import wiki.ecohub.game.entity.ai.goal.EntityGoalCatLieOnBed
import wiki.ecohub.game.entity.ai.goal.EntityGoalCatSitOnBed
import wiki.ecohub.game.entity.ai.goal.EntityGoalEatGrass
import wiki.ecohub.game.entity.ai.goal.EntityGoalFleeSun
import wiki.ecohub.game.entity.ai.goal.EntityGoalFloat
import wiki.ecohub.game.entity.ai.goal.EntityGoalFollowBoats
import wiki.ecohub.game.entity.ai.goal.EntityGoalFollowMobs
import wiki.ecohub.game.entity.ai.goal.EntityGoalIllusionerBlindnessSpell
import wiki.ecohub.game.entity.ai.goal.EntityGoalIllusionerMirrorSpell
import wiki.ecohub.game.entity.ai.goal.EntityGoalInteract
import wiki.ecohub.game.entity.ai.goal.EntityGoalLeapAtTarget
import wiki.ecohub.game.entity.ai.goal.EntityGoalLookAtPlayer
import wiki.ecohub.game.entity.ai.goal.EntityGoalMeleeAttack
import wiki.ecohub.game.entity.ai.goal.EntityGoalMoveBackToVillage
import wiki.ecohub.game.entity.ai.goal.EntityGoalMoveThroughVillage
import wiki.ecohub.game.entity.ai.goal.EntityGoalMoveTowardsRestriction
import wiki.ecohub.game.entity.ai.goal.EntityGoalMoveTowardsTarget
import wiki.ecohub.game.entity.ai.goal.EntityGoalOcelotAttack
import wiki.ecohub.game.entity.ai.goal.EntityGoalOpenDoors
import wiki.ecohub.game.entity.ai.goal.EntityGoalPanic
import wiki.ecohub.game.entity.ai.goal.EntityGoalRandomLookAround
import wiki.ecohub.game.entity.ai.goal.EntityGoalRandomStroll
import wiki.ecohub.game.entity.ai.goal.EntityGoalRandomSwimming
import wiki.ecohub.game.entity.ai.goal.EntityGoalRangedAttack
import wiki.ecohub.game.entity.ai.goal.EntityGoalRangedBowAttack
import wiki.ecohub.game.entity.ai.goal.EntityGoalRangedCrossbowAttack
import wiki.ecohub.game.entity.ai.goal.EntityGoalRestrictSun
import wiki.ecohub.game.entity.ai.goal.EntityGoalStrollThroughVillage
import wiki.ecohub.game.entity.ai.goal.EntityGoalTempt
import wiki.ecohub.game.entity.ai.goal.EntityGoalTryFindWater
import wiki.ecohub.game.entity.ai.goal.EntityGoalUseItem
import wiki.ecohub.game.entity.ai.goal.EntityGoalWaterAvoidingRandomFlying
import wiki.ecohub.game.entity.ai.goal.EntityGoalWaterAvoidingRandomStroll
import wiki.ecohub.game.entity.ai.goal.EntityGoalWolfBeg

/**
 * Class to manage entity goals.
 */
object EntityGoals {
    /**
     * All registered deserializers.
     */
    private val BY_KEY: MutableMap<NamespacedKey, KeyedDeserializer<out EntityGoal<*>>> =
        Maps.synchronizedBiMap(HashBiMap.create<NamespacedKey, KeyedDeserializer<out EntityGoal<*>>>())

    init {
        register(EntityGoalAvoidEntity.DESERIALIZER)
        register(EntityGoalBreakDoors.DESERIALIZER)
        register(EntityGoalBreatheAir.DESERIALIZER)
        register(EntityGoalEatGrass.DESERIALIZER)
        register(EntityGoalFleeSun.DESERIALIZER)
        register(EntityGoalFloat.DESERIALIZER)
        register(EntityGoalFollowBoats.DESERIALIZER)
        register(EntityGoalFollowMobs.DESERIALIZER)
        register(EntityGoalInteract.DESERIALIZER)
        register(EntityGoalLeapAtTarget.DESERIALIZER)
        register(EntityGoalLookAtPlayer.DESERIALIZER)
        register(EntityGoalMeleeAttack.DESERIALIZER)
        register(EntityGoalMoveBackToVillage.DESERIALIZER)
        register(EntityGoalMoveThroughVillage.DESERIALIZER)
        register(EntityGoalMoveTowardsRestriction.DESERIALIZER)
        register(EntityGoalMoveTowardsTarget.DESERIALIZER)
        register(EntityGoalOcelotAttack.DESERIALIZER)
        register(EntityGoalOpenDoors.DESERIALIZER)
        register(EntityGoalPanic.DESERIALIZER)
        register(EntityGoalRandomLookAround.DESERIALIZER)
        register(EntityGoalRandomStroll.DESERIALIZER)
        register(EntityGoalRandomSwimming.DESERIALIZER)
        register(EntityGoalRangedAttack.DESERIALIZER)
        register(EntityGoalRangedBowAttack.DESERIALIZER)
        register(EntityGoalRangedCrossbowAttack.DESERIALIZER)
        register(EntityGoalRestrictSun.DESERIALIZER)
        register(EntityGoalStrollThroughVillage.DESERIALIZER)
        register(EntityGoalTempt.DESERIALIZER)
        register(EntityGoalTryFindWater.DESERIALIZER)
        register(EntityGoalUseItem.DESERIALIZER)
        register(EntityGoalWaterAvoidingRandomFlying.DESERIALIZER)
        register(EntityGoalWaterAvoidingRandomStroll.DESERIALIZER)
        register(EntityGoalWolfBeg.DESERIALIZER)
        register(EntityGoalBreed.DESERIALIZER)
        register(EntityGoalCatSitOnBed.DESERIALIZER)
        register(EntityGoalCatLieOnBed.DESERIALIZER)
        register(EntityGoalIllusionerBlindnessSpell.DESERIALIZER)
        register(EntityGoalIllusionerMirrorSpell.DESERIALIZER)
    }

    /**
     * Get deserializer by key.
     *
     * @param key The key.
     * @return The deserializer, or null if not found.
     */
    @JvmStatic
    fun getByKey(key: NamespacedKey): KeyedDeserializer<out EntityGoal<out Mob>>? = BY_KEY[key]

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
    ): KeyedDeserializer<EntityGoal<T>>? = BY_KEY[key] as KeyedDeserializer<EntityGoal<T>>?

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
     * Register a deserializer for an entity goal.
     *
     * @param T          The type of deserializer.
     * @param toRegister The deserializer to register.
     * @return The registered deserializer.
     */
    @JvmStatic
    fun <T : KeyedDeserializer<out EntityGoal<*>>> register(toRegister: T): T {
        BY_KEY[toRegister.key] = toRegister
        return toRegister
    }
}
