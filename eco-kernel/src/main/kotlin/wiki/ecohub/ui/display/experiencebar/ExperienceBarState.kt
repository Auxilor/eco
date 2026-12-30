package wiki.ecohub.ui.display.experiencebar

/**
 * What a player's experience bar is overridden with, written on the player's thread and read from
 * netty threads.
 */
class ExperienceBarState {
    /**
     * The display shown in place of real experience, or null to show real experience.
     */
    @Volatile
    var display: ExperienceBarDisplay? = null

    /**
     * If the player sees their real experience whatever bars are active.
     */
    @Volatile
    var isSuspended = false
}
