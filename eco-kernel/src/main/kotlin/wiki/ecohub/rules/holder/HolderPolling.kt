package wiki.ecohub.rules.holder

import org.bukkit.entity.LivingEntity
import wiki.ecohub.game.entity.isRealPlayer

/**
 * Default polling intervals per kind of dispatcher.
 */
object HolderPolling {
    /**
     * The default maximum age of a provider's answer for players and the global dispatcher, in ticks.
     */
    const val PLAYER_MAX_AGE = 80

    /**
     * The default maximum age of a provider's answer for mobs and NPCs, in ticks. Mobs are visited
     * every `refresh.entities.interval`, so they are re-asked on the first visit after this age.
     */
    const val ENTITY_MAX_AGE = 81

    /**
     * How often players' and the global dispatcher's conditions are polled, in ticks.
     */
    const val PLAYER_CONDITION_MAX_AGE = 20

    /**
     * `refresh.entities.interval`, updated on reload.
     */
    @Volatile
    var entityInterval = 60

    /**
     * The default maximum age of a provider's answer for a [dispatcher], in ticks.
     */
    fun defaultMaxAge(dispatcher: Dispatcher<*>): Int =
        if (dispatcher.isPolledAsEntity) ENTITY_MAX_AGE else PLAYER_MAX_AGE

    /**
     * How often the conditions of a [dispatcher] are polled, in ticks.
     */
    fun conditionMaxAge(dispatcher: Dispatcher<*>): Int =
        if (dispatcher.isPolledAsEntity) entityInterval else PLAYER_CONDITION_MAX_AGE
}

/**
 * If the dispatcher is polled at entity intervals: true for living entities that are not real
 * players.
 */
val Dispatcher<*>.isPolledAsEntity: Boolean
    get() {
        val entity = this.dispatcher as? LivingEntity ?: return false
        return !entity.isRealPlayer
    }
