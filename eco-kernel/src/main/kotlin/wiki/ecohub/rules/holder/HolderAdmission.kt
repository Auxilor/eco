package wiki.ecohub.rules.holder

import org.bukkit.entity.LivingEntity
import wiki.ecohub.game.entity.removeEcoAttributeModifiers
import java.util.Collections
import java.util.LinkedList

/**
 * Admits new non-player states a few at a time, once their entity is in the world.
 *
 * @param marks Runs the callbacks on the flush thread.
 * @param admitted Called on the flush thread with each state admitted.
 * @param rejected Called on the flush thread with each state given up on.
 */
internal class HolderAdmission(
    private val marks: HolderMarks,
    private val admitted: (HolderState) -> Unit,
    private val rejected: (HolderState) -> Unit
) {
    private val waiting: MutableList<HolderState> = Collections.synchronizedList(LinkedList())

    /** How many states are waiting. */
    val size: Int
        get() = waiting.size

    /** Adds [state] to the end of the queue. */
    fun add(state: HolderState) {
        waiting += state
    }

    /** The next state in the queue, or null if it is empty. */
    fun next(): HolderState? = waiting.removeFirstOrNull()

    /** Empties the queue. */
    fun clear() {
        waiting.clear()
    }

    /**
     * Admit [state] if its entity is in the world. Returns if it was admitted.
     *
     * Implementation notes:
     * - `if (!entity.isValid)`: Not in the world yet; removals are caught by events. Given up on if it never arrives.
     */
    fun admit(state: HolderState): Boolean {
        val entity = checkNotNull(state.dispatcher.dispatcher) as LivingEntity
        if (entity.isDead) {
            marks.onFlushThread { rejected(state) }
            return false
        }

        if (!entity.isValid) {
            val attempts = ++state.admissionAttempts
            marks.onFlushThread {
                if (attempts < MAX_ADMISSION_ATTEMPTS) add(state) else rejected(state)
            }
            return false
        }

        if (state.needsCleanup) {
            state.needsCleanup = false
            entity.removeEcoAttributeModifiers()
        }

        marks.onFlushThread { admitted(state) }
        return true
    }

    private companion object {
        private const val MAX_ADMISSION_ATTEMPTS = 200
    }
}
