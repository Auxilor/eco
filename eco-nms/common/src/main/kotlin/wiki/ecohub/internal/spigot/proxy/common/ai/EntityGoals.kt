package wiki.ecohub.internal.spigot.proxy.common.ai

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import wiki.ecohub.game.entity.ai.CustomGoal
import wiki.ecohub.game.entity.ai.EntityGoal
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
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.AvoidEntityGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.BreakDoorsGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.BreatheAirGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.BreedGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.CatLieOnBedGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.CatSitOnBedGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.EatGrassGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.FleeSunGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.FloatGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.FollowBoatsGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.FollowMobsGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.IllusionerBlindnessSpellGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.IllusionerMirrorSpellGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.InteractGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.LeapAtTargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.LookAtPlayerGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.MeleeAttackGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.MoveBackToVillageGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.MoveThroughVillageGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.MoveTowardsRestrictionGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.MoveTowardsTargetGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.OcelotAttackGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.OpenDoorsGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.PanicGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.RandomLookAroundGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.RandomStrollGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.RandomSwimmingGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.RangedAttackGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.RangedBowAttackGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.RangedCrossbowAttackGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.RestrictSunGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.StrollThroughVillageGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.TemptGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.TryFindWaterGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.UseItemGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.WaterAvoidingRandomFlyingGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.WaterAvoidingRandomStrollGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.ai.entity.WolfBegGoalFactory
import wiki.ecohub.internal.spigot.proxy.common.getVersionedEntityGoalFactory

/**
 * Get the factory that creates the NMS goal for this entity goal.
 *
 * Version-specific factories take priority over the common ones.
 *
 * @return The factory, or null if the goal is not supported.
 */
fun <T : EntityGoal<*>> T.getGoalFactory(): EntityGoalFactory<T>? {
    val versionSpecific = this.getVersionedEntityGoalFactory()
    if (versionSpecific != null) {
        return versionSpecific
    }

    @Suppress("UNCHECKED_CAST")
    return (travelGoalFactory(this)
        ?: reactionGoalFactory(this)
        ?: attackGoalFactory(this)
        ?: animalGoalFactory(this)
        ?: behaviourGoalFactory(this)) as? EntityGoalFactory<T>
}

private fun travelGoalFactory(goal: EntityGoal<*>): EntityGoalFactory<*>? = when (goal) {
    is EntityGoalMoveBackToVillage -> MoveBackToVillageGoalFactory
    is EntityGoalMoveThroughVillage -> MoveThroughVillageGoalFactory
    is EntityGoalMoveTowardsRestriction -> MoveTowardsRestrictionGoalFactory
    is EntityGoalRandomStroll -> RandomStrollGoalFactory
    is EntityGoalRandomSwimming -> RandomSwimmingGoalFactory
    is EntityGoalStrollThroughVillage -> StrollThroughVillageGoalFactory
    is EntityGoalWaterAvoidingRandomFlying -> WaterAvoidingRandomFlyingGoalFactory
    is EntityGoalWaterAvoidingRandomStroll -> WaterAvoidingRandomStrollGoalFactory
    else -> null
}

private fun reactionGoalFactory(goal: EntityGoal<*>): EntityGoalFactory<*>? = when (goal) {
    is EntityGoalAvoidEntity -> AvoidEntityGoalFactory
    is EntityGoalBreatheAir -> BreatheAirGoalFactory
    is EntityGoalFleeSun -> FleeSunGoalFactory
    is EntityGoalFloat -> FloatGoalFactory
    is EntityGoalFollowBoats -> FollowBoatsGoalFactory
    is EntityGoalFollowMobs -> FollowMobsGoalFactory
    is EntityGoalPanic -> PanicGoalFactory
    is EntityGoalRestrictSun -> RestrictSunGoalFactory
    is EntityGoalTryFindWater -> TryFindWaterGoalFactory
    else -> null
}

private fun attackGoalFactory(goal: EntityGoal<*>): EntityGoalFactory<*>? = when (goal) {
    is EntityGoalLeapAtTarget -> LeapAtTargetGoalFactory
    is EntityGoalMeleeAttack -> MeleeAttackGoalFactory
    is EntityGoalMoveTowardsTarget -> MoveTowardsTargetGoalFactory
    is EntityGoalOcelotAttack -> OcelotAttackGoalFactory
    is EntityGoalRangedAttack -> RangedAttackGoalFactory
    is EntityGoalRangedBowAttack -> RangedBowAttackGoalFactory
    is EntityGoalRangedCrossbowAttack -> RangedCrossbowAttackGoalFactory
    is EntityGoalIllusionerBlindnessSpell -> IllusionerBlindnessSpellGoalFactory
    is EntityGoalIllusionerMirrorSpell -> IllusionerMirrorSpellGoalFactory
    else -> null
}

private fun animalGoalFactory(goal: EntityGoal<*>): EntityGoalFactory<*>? = when (goal) {
    is EntityGoalEatGrass -> EatGrassGoalFactory
    is EntityGoalTempt -> TemptGoalFactory
    is EntityGoalWolfBeg -> WolfBegGoalFactory
    is EntityGoalBreed -> BreedGoalFactory
    is EntityGoalCatSitOnBed -> CatSitOnBedGoalFactory
    is EntityGoalCatLieOnBed -> CatLieOnBedGoalFactory
    else -> null
}

private fun behaviourGoalFactory(goal: EntityGoal<*>): EntityGoalFactory<*>? = when (goal) {
    is EntityGoalBreakDoors -> BreakDoorsGoalFactory
    is EntityGoalInteract -> InteractGoalFactory
    is EntityGoalLookAtPlayer -> LookAtPlayerGoalFactory
    is EntityGoalOpenDoors -> OpenDoorsGoalFactory
    is EntityGoalRandomLookAround -> RandomLookAroundGoalFactory
    is EntityGoalUseItem -> UseItemGoalFactory
    is CustomGoal<*> -> CustomGoalFactory
    else -> null
}

/**
 * Creates NMS goals from eco entity goals.
 *
 * @param T The entity goal type.
 */
interface EntityGoalFactory<T : EntityGoal<*>> {
    /**
     * Create the NMS goal.
     *
     * @param apiGoal The eco goal.
     * @param entity The entity the goal is for.
     * @return The NMS goal, or null if it cannot be created for this entity.
     */
    fun create(apiGoal: T, entity: PathfinderMob): Goal?
    /**
     * Check if an NMS goal is of the type this factory creates.
     *
     * @param goal The NMS goal.
     * @return If the goal is of this factory's type.
     */
    fun isGoalOfType(goal: Goal): Boolean
}
