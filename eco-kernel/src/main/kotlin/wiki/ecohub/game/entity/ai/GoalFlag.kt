package wiki.ecohub.game.entity.ai

/**
 * Flags for AI goals, denoting which controls of the mob a goal occupies while running.
 */
enum class GoalFlag {
    /**
     * Move.
     */
    MOVE,

    /**
     * Look around.
     */
    LOOK,

    /**
     * Jump.
     */
    JUMP,

    /**
     * Target.
     */
    TARGET
}
