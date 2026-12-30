package wiki.ecohub.rules.holder

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.game.world.isOwned
import wiki.ecohub.rules.condition.ConditionBlock
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import java.util.UUID

/**
 * Answers what is currently provided to and active for a dispatcher, from any thread.
 */
object HolderReads {
    /** What was last published for each dispatcher, for reads from threads that do not own it. */
    internal val published = PublishedHolders()

    /**
     * The holders of a [dispatcher]: the state's immutable snapshot, off-thread the published one,
     * and asked on demand, storing nothing, for untracked dispatchers.
     */
    fun holders(dispatcher: Dispatcher<*>): List<ProvidedHolder> {
        if (!dispatcher.isOwned()) {
            return published.holdersOf(dispatcher.uuid) ?: askOnDemand(dispatcher)
        }

        val state = HolderStates.stateOf(dispatcher.uuid) ?: return askOnDemand(dispatcher)
        state.ensureAsked(HolderStates.tick)
        return state.holderSnapshot
    }

    private fun askOnDemand(dispatcher: Dispatcher<*>): List<ProvidedHolder> {
        val entity = dispatcher.dispatcher
        if (entity is LivingEntity && entity !is Player && !HolderStates.settings.entitiesEnabled) {
            return emptyList()
        }

        return registeredHolderProviders.toList().flatMap { it.ask(dispatcher) }
    }

    /**
     * The stored answer of [provider] for a tracked [dispatcher], or null if it must be scanned.
     */
    fun storedAnswer(dispatcher: Dispatcher<*>, provider: HolderProvider): Collection<ProvidedHolder>? {
        if (!dispatcher.isOwned()) {
            return published.answerOf(dispatcher.uuid, provider)
        }

        if (provider !in registeredHolderProviders) {
            return null
        }

        val state = HolderStates.stateOf(dispatcher.uuid) ?: return null
        return state.answerOf(provider, HolderStates.tick)
    }

    /**
     * Get the active effect blocks of a dispatcher, with the holders that provide them.
     *
     * Off the owning thread, returns the last published list.
     *
     * @param dispatcher The dispatcher.
     * @return The blocks, or empty if the dispatcher is not tracked.
     */
    fun providedActiveEffects(dispatcher: Dispatcher<*>): List<ProvidedEffectBlock> {
        if (!dispatcher.isOwned()) {
            return published.activeEffectsOf(dispatcher.uuid)
        }

        return HolderStates.stateOf(dispatcher.uuid)?.providedActiveEffects.orEmpty()
    }

    /**
     * The cached placeholders of [holder] on a tracked [dispatcher], or null to generate them.
     */
    fun cachedPlaceholders(dispatcher: Dispatcher<*>, holder: Holder): List<InjectablePlaceholder>? {
        if (!dispatcher.isOwned()) {
            return null
        }

        return HolderStates.stateOf(dispatcher.uuid)?.placeholdersFor(holder)
    }

    /**
     * Get the last result of a condition for a tracked dispatcher, for reads from other threads.
     *
     * @param dispatcher The dispatcher.
     * @param block The condition block.
     * @return The result, or null if none is kept.
     */
    fun conditionResult(dispatcher: Dispatcher<*>, block: ConditionBlock<*>): Boolean? =
        published.conditionResult(dispatcher.uuid, block)

    /**
     * Keep a condition result for reads from other threads. Only tracked dispatchers are stored.
     */
    fun recordConditionResult(dispatcher: Dispatcher<*>, block: ConditionBlock<*>, isMet: Boolean) {
        val uuid = dispatcher.uuid
        published.recordConditionResult(uuid, block, isMet) { HolderStates.stateOf(uuid) != null }
    }

    /**
     * Drop every kept condition result for a dispatcher.
     *
     * @param uuid The dispatcher UUID.
     */
    fun clearConditionResults(uuid: UUID) {
        published.clearConditionResults(uuid)
    }
}
