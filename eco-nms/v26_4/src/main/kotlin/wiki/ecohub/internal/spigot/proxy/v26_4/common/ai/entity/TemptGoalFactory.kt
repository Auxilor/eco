package wiki.ecohub.internal.spigot.proxy.v26_4.common.ai.entity

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.goal.TemptGoal
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import wiki.ecohub.game.entity.ai.goal.EntityGoalTempt
import wiki.ecohub.game.item.lookup.GroupedTestableItems
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.internal.spigot.proxy.v26_3.common.ai.EntityGoalFactory
import wiki.ecohub.internal.spigot.proxy.v26_3.common.ai.targetSelector
import wiki.ecohub.internal.spigot.proxy.v26_3.common.asBukkitStack
import java.util.EnumSet
import kotlin.math.abs

private const val CALM_DOWN_TICKS = 100
private const val HEAD_TURN_MARGIN = 20
private const val STOP_DISTANCE_SQUARED = 6.25
private const val SEARCH_RANGE = 10.0
private const val SCARE_DISTANCE_SQUARED = 36.0
private const val MOVED_DISTANCE_SQUARED = 0.010000000000000002
private const val TURNED_DEGREES = 5.0

/**
 * Same as the common implementation, except 26.4 has LookControl as an interface, so it is compiled again.
 */
object TemptGoalFactory : EntityGoalFactory<EntityGoalTempt> {
    override fun create(apiGoal: EntityGoalTempt, entity: PathfinderMob): Goal {
        return EnhancedTemptGoal(
            entity,
            apiGoal.speed,
            GroupedTestableItems(apiGoal.items),
            apiGoal.canBeScared
        )
    }

    override fun isGoalOfType(goal: Goal) = goal is TemptGoal || goal is EnhancedTemptGoal
}

/**
 * Tempt goal that follows players holding any item matching a [TestableItem].
 *
 * Looks for the nearest player within 10 blocks and waits 100 ticks after stopping before it can start again.
 *
 * @param mob The mob being tempted.
 * @param speedModifier The speed multiplier while following.
 * @param item The item the player must hold in either hand.
 * @param canScare If sudden player movement nearby stops the goal.
 */
@Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
class EnhancedTemptGoal(
    private val mob: PathfinderMob,
    private val speedModifier: Double,
    private val item: TestableItem,
    private val canScare: Boolean
) : Goal() {
    private val targetingConditions: TargetingConditions
    private var px = 0.0
    private var py = 0.0
    private var pz = 0.0
    private var pRotX = 0.0
    private var pRotY = 0.0
    private var player: LivingEntity? = null
    private var calmDown = 0
    private var isRunning = false

    init {
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK))
        targetingConditions = TEMP_TARGETING.copy().selector(targetSelector { shouldFollow(it) })
    }

    override fun canUse(): Boolean {
        return if (calmDown > 0) {
            --calmDown
            false
        } else {
            player = (mob.level() as ServerLevel).getNearestPlayer(targetingConditions, mob)
            player != null
        }
    }

    private fun shouldFollow(entity: LivingEntity): Boolean = item.matches(entity.mainHandItem.copy().asBukkitStack()) || item.matches(entity.offhandItem.copy().asBukkitStack())

    override fun canContinueToUse(): Boolean {
        if (canScare()) {
            val p = player ?: return false

            if (mob.distanceToSqr(p) < SCARE_DISTANCE_SQUARED) {
                if (p.distanceToSqr(px, py, pz) > MOVED_DISTANCE_SQUARED) {
                    return false
                }
                if (abs(p.xRot.toDouble() - pRotX) > TURNED_DEGREES || abs(
                        p.yRot.toDouble() - pRotY
                    ) > TURNED_DEGREES
                ) {
                    return false
                }
            } else {
                px = p.x
                py = p.y
                pz = p.z
            }
            pRotX = p.xRot.toDouble()
            pRotY = p.yRot.toDouble()
        }
        return canUse()
    }

    private fun canScare(): Boolean = canScare

    override fun start() {
        val p = player ?: return

        px = p.x
        py = p.y
        pz = p.z
        isRunning = true
    }

    override fun stop() {
        player = null
        mob.navigation.stop()
        calmDown = CALM_DOWN_TICKS
        isRunning = false
    }

    override fun tick() {
        player ?: return

        val target: Entity = checkNotNull(player)
        mob.lookControl.setLookAt(target, (mob.maxHeadYRot + HEAD_TURN_MARGIN).toFloat(), mob.maxHeadXRot.toFloat())
        if (mob.distanceToSqr(target) < STOP_DISTANCE_SQUARED) {
            mob.navigation.stop()
        } else {
            mob.navigation.moveTo(target, speedModifier)
        }
    }

    /**
     * Shared targeting conditions.
     */
    companion object {
        private val TEMP_TARGETING = TargetingConditions.forNonCombat().range(SEARCH_RANGE).ignoreLineOfSight()
    }
}
