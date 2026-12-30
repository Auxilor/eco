package wiki.ecohub.rules.chain

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.config.file.DynamicConfigs
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin
import wiki.ecohub.core.stdlib.DynamicNumericValue
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.runOwned
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.argument.EffectArgumentList
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.holder.InjectionScope
import wiki.ecohub.rules.mutator.MutatorList
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.placeholder.InjectablePlaceholder

/**
 * Things that are like a chain element (e.g. Blocks, Elements).
 */
abstract class ElementLike : ConfigurableElement {
    /**
     * The arguments.
     */
    abstract val arguments: EffectArgumentList
    /**
     * The conditions.
     */
    abstract val conditions: ConditionList
    /**
     * The mutators.
     */
    abstract val mutators: MutatorList
    /**
     * The filters.
     */
    abstract val filters: FilterList

    /**
     * If `delay` is supported; if not, delays are treated as 0.
     */
    abstract val supportsDelay: Boolean

    /**
     * If the element is its own chain, (e.g. has an ID specified directly at the top level).
     */
    open val shouldDelegateExecution: Boolean = false

    // Only configs that reference a placeholder need trigger placeholders injected.
    private val mutatorConfigsToInject: List<Config> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        mutators.map { it.config }.filter { DynamicConfigs.hasPlaceholder(it) }
    }

    private val configsToInject: List<Config> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        (arguments.map { it.config } + conditions.map { it.config } + mutators.map { it.config }
                + filters.map { it.config } + config).filter { DynamicConfigs.hasPlaceholder(it) }
    }

    // Inject placeholders into all config blocks.
    private fun injectPlaceholders(placeholders: List<InjectablePlaceholder>) {
        for (config in configsToInject) {
            config.addInjectablePlaceholder(placeholders)
        }
    }

    /*
    The replacement for the old ConfiguredEffect#invoke method.

    The idea was originally everything would be clean and tidy here,
    but then while re-adding features and compatibility, it ended
    up not really being that. Whatever, I think it's good enough - it's
    definitely at least a lot better.
     */

    /**
     * Mutate, filter, and then trigger.
     *
     * Implementation notes:
     * - `if (shouldDelegateExecution)`: If own chain, defer all to elements.
     */
    fun trigger(trigger: DispatchedTrigger): Boolean {
        if (shouldDelegateExecution) {
            return doTrigger(trigger)
        }

        if (!trigger.dispatcher.isReachable()) {
            trigger.dispatcher.runOwned { trigger(trigger) }
            return true
        }

        return InjectionScope.open { triggerInScope(trigger) }
    }

    /**
     * Trigger [mutated], on the region of its dispatcher if a mutator moved it from [original] to one
     * this thread doesn't own, carrying this call's placeholders there.
     */
    private fun doTriggerOwned(original: DispatchedTrigger, mutated: DispatchedTrigger): Boolean {
        val target = mutated.data.dispatcher

        if (target.dispatcher === original.data.dispatcher.dispatcher || target.isReachable()) {
            return doTrigger(mutated)
        }

        val scope = InjectionScope.current()
        target.runOwned {
            if (scope != null) {
                InjectionScope.enter(scope) { doTrigger(mutated) }
            } else {
                doTrigger(mutated)
            }
        }

        return true
    }

    // Implementation notes:
    // - `config.addInjectablePlaceholder(trigger.placeholders)`: Extra initial injection, otherwise it's not possible to use injections
    //   in the repeat configs.
    // - `if (!isInjuryAllowed(data))`: Antigrief check here - not very clean, but it works.
    // - `trigger.generatePlaceholders(data)`: Inject placeholders everywhere after mutation
    // - `if (argumentsMet)`: Only execute not met effects if the arguments were met.
    // - `val repeatData = mutators.mutate(trigger.data)`: Mutate again here for each repeat, as mutator args can
    //   depend on %repeat_count% (e.g. spin_velocity in shoot_extra_arrows).
    // - `trigger.addPlaceholder(DynamicNumericValue("repeat_count", repeatCount...`: Re-inject new placeholder with different hash
    // - `val didTrigger = if (delay == 0L)`: Can't delay initial execution for things that modify events.
    // - `if (didTrigger)`: Only run met conditions if the trigger was actually successful.
    private fun triggerInScope(trigger: DispatchedTrigger): Boolean {
        val repeats = readRepeats(trigger)
        val delay = readDelay(trigger)

        for (config in mutatorConfigsToInject) {
            config.addInjectablePlaceholder(trigger.placeholders)
        }

        val data = mutators.mutate(trigger.data)

        if (!isInjuryAllowed(data)) {
            return false
        }

        trigger.generatePlaceholders(data)
        injectPlaceholders(trigger.placeholders)

        if (!areFiltersMet(trigger, data) || !shouldTrigger(trigger.copy(data = data))) {
            return false
        }

        val (argumentsMet, met, notMet) = arguments.checkMet(this, trigger)

        if (!argumentsMet) {
            notMet.forEach { it.ifNotMet(this, trigger) }
            return false
        }

        if (!conditions.areMetAndTrigger(trigger)) {
            return false
        }

        val didTrigger = if (delay == 0L) {
            (1..repeats.times).count { runRepeat(trigger, repeats) } > 0
        } else {
            scheduleRepeats(trigger, data, repeats, delay)
            true
        }

        if (didTrigger) {
            met.forEach { it.ifMet(this, trigger) }
        }

        return didTrigger
    }

    private class Repeats(
        val times: Int,
        val increment: Double,
        val recheckFilters: Boolean,
        @Volatile var count: Double
    )

    private fun readRepeats(trigger: DispatchedTrigger): Repeats {
        if (!config.has("repeat")) {
            return Repeats(times = 1, increment = 0.0, recheckFilters = false, count = 0.0)
        }

        config.addInjectablePlaceholder(trigger.placeholders)

        val start = config.getDoubleFromExpression("repeat.start", trigger.data)
        val repeats = Repeats(
            times = config.getIntFromExpression("repeat.times", trigger.data).coerceAtLeast(1),
            increment = config.getDoubleFromExpression("repeat.increment", trigger.data),
            recheckFilters = config.getBool("repeat.recheck_filters"),
            count = start
        )

        trigger.addPlaceholder(NamedValue("repeat_times", repeats.times))
        trigger.addPlaceholder(NamedValue("repeat_start", start))
        trigger.addPlaceholder(NamedValue("repeat_increment", repeats.increment))
        trigger.addPlaceholder(DynamicNumericValue("repeat_count", repeats.count))

        return repeats
    }

    private fun readDelay(trigger: DispatchedTrigger): Long {
        if (!supportsDelay || !config.has("delay")) {
            return 0L
        }

        return config.getIntFromExpression("delay", trigger.data).coerceAtLeast(0).toLong()
    }

    private fun isInjuryAllowed(data: TriggerData): Boolean {
        val player = data.player ?: return true
        val victim = data.victim ?: return true

        return victim == player ||
            config.getBool("disable_antigrief_check") ||
            ExternalAntigriefService.canInjure(player, victim)
    }

    private fun areFiltersMet(trigger: DispatchedTrigger, mutated: TriggerData): Boolean =
        filters.isMet(if (config.getBool("filters_before_mutation")) trigger.data else mutated)

    private fun runRepeat(trigger: DispatchedTrigger, repeats: Repeats): Boolean {
        val repeatData = mutators.mutate(trigger.data)

        val didTrigger = (!repeats.recheckFilters || areFiltersMet(trigger, repeatData)) &&
            doTriggerOwned(original = trigger, mutated = trigger.copy(data = repeatData))

        repeats.count += repeats.increment

        if (config.has("repeat")) {
            trigger.addPlaceholder(DynamicNumericValue("repeat_count", repeats.count))
            injectPlaceholders(DynamicNumericValue("repeat_count", repeats.count).placeholders)
        }

        return didTrigger
    }

    private fun scheduleRepeats(trigger: DispatchedTrigger, data: TriggerData, repeats: Repeats, delay: Long) {
        val scope = checkNotNull(InjectionScope.current())
        var runs = 0
        val context = data.player?.let { plugin.scheduler.onEntity(it) }
            ?: data.location?.let { plugin.scheduler.atLocation(it) }
            ?: plugin.scheduler.global()

        context.runTimer({ task ->
            runs++
            InjectionScope.enter(scope) { runRepeat(trigger, repeats) }

            if (runs >= repeats.times) {
                task.cancel()
            }
        }, delay, delay)
    }

    /**
     * Run the element after mutators, filters, arguments and conditions have passed.
     *
     * @param trigger The trigger, with mutated data.
     * @return If it triggered.
     */
    protected abstract fun doTrigger(trigger: DispatchedTrigger): Boolean

    /**
     * Check if the element should trigger, after filters and before arguments.
     *
     * @param trigger The trigger, with mutated data.
     * @return If it should trigger.
     */
    protected open fun shouldTrigger(trigger: DispatchedTrigger): Boolean = true
}
