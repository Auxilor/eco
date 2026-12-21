package com.willfp.eco.internal.spigot.experience

import com.willfp.eco.core.experience.ExperienceBarDisplay

/**
 * What a player's experience bar is overridden with, written on the player's thread and read from
 * netty threads.
 */
class ExperienceBarState {
    @Volatile
    var display: ExperienceBarDisplay? = null

    @Volatile
    var suspended = false
}
