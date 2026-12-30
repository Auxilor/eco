package wiki.ecohub.internal.spigot.proxy.v1_21_11.common.ai.entity

import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.monster.illager.Illusioner
import wiki.ecohub.game.entity.ai.goal.EntityGoalIllusionerBlindnessSpell
import wiki.ecohub.internal.spigot.proxy.common.ai.EntityGoalFactory

/**
 * Creates the NMS goal for [EntityGoalIllusionerBlindnessSpell].
 */
object IllusionerBlindnessSpellGoalFactory : EntityGoalFactory<EntityGoalIllusionerBlindnessSpell> {
    /**
     * Implementation notes:
     * - `return Illusioner::class.java.declaredClasses[1]`: Have to use reflection for it to work
     */
    override fun create(apiGoal: EntityGoalIllusionerBlindnessSpell, entity: PathfinderMob): Goal? {
        if (entity !is Illusioner) return null

        return Illusioner::class.java.declaredClasses[1]
            .getDeclaredConstructor(Illusioner::class.java)
            .apply { isAccessible = true }
            .newInstance(entity) as Goal
    }

    override fun isGoalOfType(goal: Goal): Boolean = Illusioner::class.java.declaredClasses[1].isInstance(goal)
}
