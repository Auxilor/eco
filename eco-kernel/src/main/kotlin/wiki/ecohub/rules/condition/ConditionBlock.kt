package wiki.ecohub.rules.condition

import wiki.ecohub.config.Config
import wiki.ecohub.config.file.DynamicConfigs
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.Compiled
import wiki.ecohub.game.world.isOwned
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderReads
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.applyHolder

/**
 * A single condition config block.
 */
class ConditionBlock<T> internal constructor(
    /**
     * The condition.
     */
    val condition: Condition<T>,
    override val config: Config,
    override val compileData: T,
    /**
     * The effects from `not-met-effects`, run when the condition is not met, or null if none.
     */
    val notMetEffects: Chain?,
    /**
     * The lines from `not-met-lines`, shown when the condition is not met.
     */
    val notMetLines: List<String>,
    forceShowNotMet: Boolean,
    /**
     * If the result is inverted, from `inverse`.
     */
    val isInverted: Boolean
) : Compiled<T> {
    /**
     * If the condition should show anything if not met.
     */
    val showNotMet = forceShowNotMet || notMetLines.isNotEmpty()

    // Holder placeholders only matter to a config that references a placeholder.
    private val usesPlaceholders = DynamicConfigs.hasPlaceholder(config)

    /**
     * Check if the condition is met for a [dispatcher].
     *
     * Implementation notes:
     * - `if (!dispatcher.isOwned())`: Conditions are not thread-safe, so we must run them on the thread that owns the
     *   dispatcher (the main thread, off Folia). However, conditions being met or not needs to
     *   work on packet processing threads, so the synchronous result for tracked dispatchers is
     *   kept and returned if we are not on that thread. The condition is then checked again on
     *   that thread, which sends the player their items again if the result was old.
     */
    fun isMet(dispatcher: Dispatcher<*>, holder: ProvidedHolder): Boolean {
        if (!dispatcher.isOwned()) {
            val lastResult = HolderReads.conditionResult(dispatcher, this)
                ?: plugin.configYml.getBool("conditions.default-state-off-main-thread")
            ConditionRefreshes.request(dispatcher, block = this, holder, wasMet = lastResult)
            return lastResult
        }

        val withHolder = if (usesPlaceholders) config.applyHolder(holder, dispatcher) else config

        val dispatcherMet = condition.isMet(dispatcher, withHolder, holder, compileData)

        val isMet = dispatcherMet xor isInverted

        HolderReads.recordConditionResult(dispatcher, this, isMet)

        return isMet
    }
}
