package wiki.ecohub.rules.holder

import wiki.ecohub.rules.condition.ConditionBlock
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * What was last published for each dispatcher, for reads from threads that do not own it.
 */
internal class PublishedHolders {
    private class Answers(
        val all: List<ProvidedHolder>,
        val byProvider: Map<HolderProvider, List<ProvidedHolder>>
    )

    private val answers = ConcurrentHashMap<UUID, Answers>()

    private val activeEffects = ConcurrentHashMap<UUID, List<ProvidedEffectBlock>>()

    private val conditionResults = ConcurrentHashMap<UUID, ConcurrentHashMap<ConditionBlock<*>, Boolean>>()

    /** The provided holders of [uuid], or null if none were published. */
    fun holdersOf(uuid: UUID): List<ProvidedHolder>? = answers[uuid]?.all

    /** The answer [provider] gave for [uuid], or null if none was published. */
    fun answerOf(uuid: UUID, provider: HolderProvider): List<ProvidedHolder>? =
        answers[uuid]?.run { byProvider[provider] }

    /** The active effect blocks of [uuid]. */
    fun activeEffectsOf(uuid: UUID): List<ProvidedEffectBlock> = activeEffects[uuid].orEmpty()

    /** The last result of [block] for [uuid], or null if none is kept. */
    fun conditionResult(uuid: UUID, block: ConditionBlock<*>): Boolean? = conditionResults[uuid]?.get(block)

    /** Publishes the applied holders and provider answers of [state]. */
    fun publishHolders(state: HolderState) {
        answers[state.uuid] = Answers(state.holderSnapshot, state.answersByProvider())
    }

    /** Publishes the active effect blocks of [state]. */
    fun publishActiveEffects(state: HolderState) {
        activeEffects[state.uuid] = state.providedActiveEffects
    }

    /**
     * Keep the result of [block] for [uuid], unless nothing is kept for it and [isTracked] is false.
     *
     * Implementation notes:
     * - `val current = results[block]`: Reads take no lock; a write only when the result changed.
     */
    inline fun recordConditionResult(uuid: UUID, block: ConditionBlock<*>, isMet: Boolean, isTracked: () -> Boolean) {
        val results = conditionResults[uuid]
            ?: if (isTracked()) conditionResults.computeIfAbsent(uuid) { ConcurrentHashMap() } else return

        val current = results[block]
        if (current == null || current != isMet) {
            results[block] = isMet
        }
    }

    /** Drops every kept condition result of [uuid]. */
    fun clearConditionResults(uuid: UUID) {
        conditionResults.remove(uuid)
    }

    /** Drops everything published for [uuid]. */
    fun remove(uuid: UUID) {
        answers.remove(uuid)
        activeEffects.remove(uuid)
        conditionResults.remove(uuid)
    }

    /** Drops everything. */
    fun clear() {
        answers.clear()
        activeEffects.clear()
        conditionResults.clear()
    }
}
