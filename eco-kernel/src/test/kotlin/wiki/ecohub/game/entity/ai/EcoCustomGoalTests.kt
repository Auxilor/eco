package wiki.ecohub.game.entity.ai

import org.bukkit.entity.Zombie
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EcoCustomGoalTests {
    private class Goal : EcoCustomGoal<Zombie>() {
        override val key: String = "core:goal"

        override fun initialize(mob: Zombie) = Unit

        override fun canUse(): Boolean = true
    }

    @Test
    fun `goals start out simple`() {
        val goal = Goal()
        goal.start()
        goal.tick()
        goal.stop()

        assertTrue(goal.canContinueToUse())
        assertTrue(goal.isInterruptable())
        assertTrue(goal.getFlags().isEmpty())
    }

    @Test
    fun `flags are replaced`() {
        val goal = Goal()
        goal.setFlags(GoalFlag.MOVE, GoalFlag.LOOK)
        goal.setFlags(GoalFlag.JUMP)

        assertEquals(setOf(GoalFlag.JUMP), goal.getFlags())
    }
}
