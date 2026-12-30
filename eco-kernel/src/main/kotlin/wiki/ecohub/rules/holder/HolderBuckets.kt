package wiki.ecohub.rules.holder

import java.util.Collections
import java.util.UUID

/**
 * Spreads the periodic visits of states over ticks, so each tick visits one bucket of them.
 */
internal class HolderBuckets {
    private val playerBuckets = Array(PLAYER_BUCKETS) { Collections.synchronizedSet(LinkedHashSet<HolderState>()) }

    private var entityBuckets = Array(1) { Collections.synchronizedSet(LinkedHashSet<HolderState>()) }

    // Reused each flush, as a visit may change its bucket.
    private val visiting: MutableList<HolderState> = Collections.synchronizedList(ArrayList())

    /** The ticks between visits of an entity. */
    val entityInterval: Int
        get() = entityBuckets.size

    /** Spreads the entities among [states] over [interval] ticks. */
    fun resizeEntities(interval: Int, states: Collection<HolderState>) {
        entityBuckets = Array(interval) { Collections.synchronizedSet(LinkedHashSet()) }
        for (state in states) {
            if (state.kind == StateKind.ENTITY) {
                addEntity(state)
            }
        }
    }

    /** Adds the state of a player, or of the global dispatcher. */
    fun addPlayer(state: HolderState) {
        playerBuckets[bucketOf(state.uuid, PLAYER_BUCKETS)].add(state)
    }

    /** Adds the state of an entity that is not a player. */
    fun addEntity(state: HolderState) {
        entityBuckets[bucketOf(state.uuid, entityBuckets.size)].add(state)
    }

    /** Removes [state], whichever kind it is. */
    fun remove(state: HolderState) {
        playerBuckets[bucketOf(state.uuid, PLAYER_BUCKETS)].remove(state)
        entityBuckets[bucketOf(state.uuid, entityBuckets.size)].remove(state)
    }

    /** The player states to visit on [tick]. Valid until the next call. */
    fun playersAt(tick: Int): List<HolderState> = snapshotOf(playerBuckets[tick % PLAYER_BUCKETS])

    /** The entity states to visit on [tick]. Valid until the next call. */
    fun entitiesAt(tick: Int): List<HolderState> = snapshotOf(entityBuckets[tick % entityBuckets.size])

    private fun snapshotOf(bucket: Set<HolderState>): List<HolderState> {
        visiting.clear()
        bucket.forEach { visiting += it }
        return visiting
    }

    private fun bucketOf(uuid: UUID, buckets: Int): Int =
        (uuid.leastSignificantBits.toInt() and Int.MAX_VALUE) % buckets

    private companion object {
        private const val PLAYER_BUCKETS = 20
    }
}
