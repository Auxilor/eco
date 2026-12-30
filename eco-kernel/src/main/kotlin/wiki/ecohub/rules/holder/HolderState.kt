package wiki.ecohub.rules.holder

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.file.DynamicConfigs
import wiki.ecohub.core.plugin
import wiki.ecohub.core.stdlib.mapToPlaceholders
import wiki.ecohub.rules.chain.ChainElement
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.condition.ConditionBlock
import wiki.ecohub.rules.effect.EffectBlock
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.effect.ProviderBinding
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.util.attempt
import java.util.Collections
import java.util.IdentityHashMap
import java.util.Objects
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level

/**
 * Identity of a provided holder: the provider, the holder id, and the index among that provider's
 * holders with the same id, in [HolderProvider.provide] order. The slot is not part of the key, so
 * an item moved between slots keeps its key.
 */
internal data class HolderKey(
    /** The ID of the provider that gave the holder. */
    val providerId: String,
    /** The ID of the holder. */
    val holderId: NamespacedKey,
    /** The index among the provider's holders with the same ID, from 0. */
    val occurrence: Int
) {
    private val hash = Objects.hash(providerId, holderId, occurrence)

    override fun hashCode(): Int = hash

    override fun equals(other: Any?): Boolean =
        this === other || other is HolderKey && hash == other.hash && occurrence == other.occurrence
                && holderId == other.holderId && providerId == other.providerId
}

/**
 * Identity of one enabled effect element.
 */
internal data class EffectKey(
    /** The provided holder the effect is from. */
    val holder: HolderKey,
    /** The index of the effect block in the holder. */
    val blockIndex: Int,
    /** The index of the effect element in its block. */
    val elementIndex: Int
) {
    /**
     * The identifier discriminator on [dispatcher]. Includes the dispatcher, so effects that key
     * shared state by their identifiers never collide between dispatchers with the same holder.
     */
    fun discriminator(dispatcher: UUID): String =
        "$dispatcher|${holder.providerId}|${holder.holderId}|$blockIndex|$elementIndex|${holder.occurrence}"
}

/**
 * An enabled effect element. Keeps the compiled element alive after its plugin reloads, and the
 * exact provided holder it was last applied with, which every disable uses.
 */
internal class ActiveEffect(
    /** The identity of the effect element. */
    val key: EffectKey,
    /** The effect block the element was enabled from. */
    val block: EffectBlock,
    /** The compiled element, kept after its plugin reloads. */
    val element: ChainElement<*>,
    /** The identifiers it was enabled with, which every disable uses. */
    val identifiers: Identifiers,
    /** The provided holder it was last applied with. */
    var enabledWith: ProvidedHolder
) {
    /** If the effect block is permanent rather than triggered. */
    val isPermanent: Boolean
        get() = block.isPermanent
}

/**
 * A provider that is re-asked by scanning, with [HolderProvider.provide] served from state.
 */
internal interface ScanningHolderProvider {
    /** Scans [dispatcher] for its holders, as [HolderProvider.provide] would give them. */
    fun scan(dispatcher: Dispatcher<*>): Collection<ProvidedHolder>
}

/** Asks the provider for [dispatcher]'s holders, scanning when it is a [ScanningHolderProvider]. */
internal fun HolderProvider.ask(dispatcher: Dispatcher<*>): Collection<ProvidedHolder> =
    (this as? ScanningHolderProvider)?.scan(dispatcher) ?: this.provide(dispatcher)

/**
 * Per-holder data for one dispatcher: the generated placeholders, and what is derived from them.
 */
internal class HolderData(
    providedHolder: ProvidedHolder,
    dispatcher: Dispatcher<*>
) {
    /** The placeholders the holder generates for the dispatcher. */
    val placeholders: List<InjectablePlaceholder>

    private val placeholderNames: Set<String>

    init {
        val values = providedHolder.generatePlaceholders(dispatcher)
        placeholders = values.mapToPlaceholders()
        placeholderNames = values.flatMapTo(mutableSetOf()) { it.identifiers }
    }

    // Per effect block, which elements are dynamic; null for blocks that are not permanent.
    private val dynamicElements: Array<BooleanArray?> = providedHolder.holder.effects.map { block ->
        if (block.isPermanent) {
            BooleanArray(block.effects.size) { DynamicConfigs.isDynamic(block.effects[it].config, placeholderNames) }
        } else {
            null
        }
    }.toTypedArray()

    private val hasDynamicEffect = dynamicElements.any { flags -> flags != null && flags.any { it } }

    private val polledConditions = IdentityHashMap<ConditionBlock<*>, Boolean>()

    private var conditionTypes: Set<Condition<*>>? = null

    private var isPolled: Boolean? = null

    /**
     * If the effect element at [blockIndex] and [elementIndex] of a permanent block must be reloaded
     * on every condition pass for this holder.
     */
    fun isDynamic(blockIndex: Int, elementIndex: Int): Boolean =
        dynamicElements.getOrNull(blockIndex)?.getOrNull(elementIndex) == true

    /**
     * As [isDynamic] by index, for an [element] that may be from an earlier compile of the holder.
     */
    fun isDynamic(key: EffectKey, element: ChainElement<*>, holder: Holder): Boolean {
        val block = holder.effects.getOrNull(key.blockIndex)
        if (block != null && block.effects.getOrNull(key.elementIndex) === element) {
            return isDynamic(blockIndex = key.blockIndex, elementIndex = key.elementIndex)
        }

        return DynamicConfigs.isDynamic(element.config, placeholderNames)
    }

    private fun isPolled(block: ConditionBlock<*>): Boolean =
        polledConditions.getOrPut(block) {
            block.condition.invalidatedBy == null || DynamicConfigs.isDynamic(block.config, placeholderNames)
        }

    /**
     * If [holder] has a polled condition or a dynamic effect, so must be re-evaluated periodically.
     */
    fun isPolled(holder: Holder): Boolean {
        isPolled?.let { return it }

        val hasPolledCondition = holder.conditions.any { isPolled(it) }
                || holder.effects.any { block -> block.conditions.any { isPolled(it) } }

        return (hasPolledCondition || hasDynamicEffect).also { isPolled = it }
    }

    /**
     * If [holder] uses any of [conditions], at holder or effect level.
     */
    fun usesAny(holder: ProvidedHolder, conditions: Set<Condition<*>>, scope: SignalScope?): Boolean {
        val types = conditionTypes ?: buildSet {
            holder.holder.conditions.forEach { add(it.condition) }
            holder.holder.effects.forEach { block -> block.conditions.forEach { add(it.condition) } }
        }.also { conditionTypes = it }

        return types.any { it in conditions && (scope == null || it.isInvalidatedBy(scope, holder)) }
    }
}

/**
 * The keys of the re-asked providers, classified against what was applied.
 */
internal class HolderDiff(
    /** If any holder came, went or changed. */
    val holdersChanged: Boolean
) : KeyChanges<HolderKey, ProvidedHolder>()

/**
 * Which effect blocks of a provided holder are met.
 */
internal class Evaluation(
    /** The identity of the provided holder. */
    val key: HolderKey,
    /** The provided holder. */
    val holder: ProvidedHolder,
    /** Per effect block, by index, if its conditions are met. */
    val met: BooleanArray
)

/**
 * An active effect to reload with the [current] provided holder.
 */
internal class Reload(
    /** The active effect to reload. */
    val activeEffect: ActiveEffect,
    /** The provided holder to reload it with. */
    val current: ProvidedHolder
)

/**
 * The effects one update disables, enables and reloads.
 */
internal class EffectDelta {
    // Accessed only on the thread that owns the dispatcher, per HolderState's contract.
    /** The effects to disable. */
    val disables: MutableList<ActiveEffect> = Collections.synchronizedList(ArrayList())
    // Accessed only on the thread that owns the dispatcher, per HolderState's contract.
    /** The effects to enable. */
    val enables: MutableList<ActiveEffect> = Collections.synchronizedList(ArrayList())
    // Accessed only on the thread that owns the dispatcher, per HolderState's contract.
    /** The effects to reload, by key. */
    val reloads: MutableMap<EffectKey, Reload> = Collections.synchronizedMap(LinkedHashMap())
}

/** What kind of dispatcher a [HolderState] tracks. */
internal enum class StateKind {
    /** An online player. */
    PLAYER,

    /** The server-wide global dispatcher. */
    GLOBAL,

    /** A living entity that is not a player. */
    ENTITY,

    /** Any other dispatcher. */
    CUSTOM
}

/**
 * Everything eco tracks for one dispatcher. Accessed only on the thread that owns the
 * dispatcher (the main thread off Folia); [admitted] and [isRemoved] are also read by the engine.
 */
internal class HolderState(
    /** The dispatcher tracked. */
    val dispatcher: Dispatcher<*>,
    /** What kind of dispatcher it is. */
    val kind: StateKind
) {
    /** The dispatcher's UUID. */
    val uuid: UUID = dispatcher.uuid

    private val answers = ProviderAnswers(dispatcher)

    private val events = HolderEvents(dispatcher)

    private val runner = ActiveEffectRunner(dispatcher)

    private val applied = IdentityHashMap<HolderProvider, LinkedHashMap<HolderKey, ProvidedHolder>>()

    private var appliedByKey = emptyMap<HolderKey, ProvidedHolder>()

    private var appliedOrder = emptyList<Pair<HolderKey, ProvidedHolder>>()

    private var appliedSnapshot = emptyList<ProvidedHolder>()

    /** The tick polled conditions were last marked to be checked. */
    var conditionsCheckedAt = 0

    /** The tick permanent effects were last repaired. */
    var repairedAt = 0

    /** The tick permanent effects were last reloaded blind. */
    var reloadedAt = 0

    /** When, in milliseconds, the dirty providers were last asked again; 0 before the first time. */
    var lastHolderUpdateAt = 0L

    /** When, in milliseconds, an inventory click was last applied; 0 before the first time. */
    var lastClickRefreshAt = 0L

    /** The provided holders whose conditions are checked again in the next update. */
    val conditionDirtyHolders: MutableSet<HolderKey> = ConcurrentHashMap.newKeySet()

    /** If every condition is checked again in the next update. */
    var conditionDirtyAll = false

    /** If the next update repairs permanent effects whose applied state is gone. */
    var repairDue = false

    /** If the next update also reloads the permanent effects that cannot tell their applied state is gone. */
    var reloadDue = false

    /** If the next update reloads every permanent effect, as after a respawn or world change. */
    var reloadAll = false

    /** If the next update disables everything and starts again from scratch. */
    var resetPending = false

    /** If an inventory click is waiting to be applied. */
    var clickPending = false
        private set

    // Scopes of the pending clicks, which don't matter if any click touched everything.
    private val clickScopes: MutableList<SignalScope> = Collections.synchronizedList(ArrayList())

    private var hasUnscopedClick = false

    // Set when the state is dropped, possibly by a handler in the middle of its own update.
    /** If the state was dropped. */
    @Volatile
    var isRemoved = false

    /** How many times the entity was not yet in the world when the state was to be admitted. */
    var admissionAttempts = 0

    /** If the next re-ask of dirty providers skips `refresh.cooldown`. */
    var bypassCooldown = false

    // Non-player states wait for the new-state budget before their first flush.
    /** If the state passed admission and may be flushed. */
    @Volatile
    var admitted = false

    /** If the entity's leftover eco attribute modifiers are removed when the state is admitted. */
    var needsCleanup = false

    private val active: MutableMap<EffectKey, ActiveEffect> = Collections.synchronizedMap(LinkedHashMap())

    /** The effect blocks active for the dispatcher, sorted. */
    var providedActiveEffects: List<ProvidedEffectBlock> = emptyList()
        private set

    /** The provided holders applied to the dispatcher, in provider order. */
    var holderSnapshot: List<ProvidedHolder> = emptyList()
        private set

    private val holderData = IdentityHashMap<Holder, HolderData>()

    private val presentHolders: MutableSet<Holder> = Collections.newSetFromMap(IdentityHashMap())

    /** If anything is marked for the next update. */
    val hasWork: Boolean
        get() = answers.hasDirty || answers.pending.isNotEmpty() || conditionDirtyAll
                || conditionDirtyHolders.isNotEmpty() || repairDue || reloadDue || reloadAll || resetPending || clickPending

    /**
     * If this state holds nothing and has nothing to do, so dropping it changes nothing.
     */
    val isIdle: Boolean
        get() = active.isEmpty() && appliedOrder.isEmpty() && !hasWork

    /**
     * The cached placeholders for [holder], or null if no provided holder in this state has it.
     */
    fun placeholdersFor(holder: Holder): List<InjectablePlaceholder>? {
        if (holder !in presentHolders) {
            return null
        }

        holderData[holder]?.let { return it.placeholders }

        val data = HolderData(findProvided(holder) ?: return null, dispatcher)
        holderData[holder] = data

        return data.placeholders
    }

    private fun findProvided(holder: Holder): ProvidedHolder? {
        for ((_, ph) in appliedOrder) {
            if (ph.holder === holder) {
                return ph
            }
        }

        return holderSnapshot.firstOrNull { it.holder === holder }
    }

    private fun dataFor(ph: ProvidedHolder): HolderData =
        holderData.getOrPut(ph.holder) { HolderData(ph, dispatcher) }

    /**
     * The stored answer of [provider], asking it now if it has never been asked.
     */
    fun answerOf(provider: HolderProvider, tick: Int): Collection<ProvidedHolder> {
        askUnasked(listOf(provider), tick)
        return answers.answerOf(provider)
    }

    /**
     * Ask every provider that has never been asked, as reads must see the right holders.
     */
    fun ensureAsked(tick: Int) =
        askUnasked(registeredHolderProviders, tick)

    private fun askUnasked(providers: List<HolderProvider>, tick: Int) {
        if (answers.askMissing(providers, tick)) {
            rebuildSnapshot()
            HolderStates.markDirty(this)
        }
    }

    /**
     * If the last answer of [provider] contains [holder].
     */
    fun provides(provider: HolderProvider, holder: Holder): Boolean =
        answers.provides(provider, holder)

    /** Each provider's last answer, by provider. */
    fun answersByProvider(): Map<HolderProvider, List<ProvidedHolder>> = answers.byProvider()

    private fun rebuildSnapshot() {
        val list = ArrayList<ProvidedHolder>()

        for (provider in registeredHolderProviders) {
            list.addAll(answers.answerOf(provider))
        }

        holderSnapshot = Collections.unmodifiableList(list)
        rebuildPresentHolders()
        HolderStates.publishHolders(this)
    }

    private fun rebuildApplied() {
        val order = ArrayList<Pair<HolderKey, ProvidedHolder>>()
        val byKey = HashMap<HolderKey, ProvidedHolder>()

        for (provider in registeredHolderProviders) {
            val keyed = applied[provider] ?: continue
            for ((key, ph) in keyed) {
                order += key to ph
                byKey[key] = ph
            }
        }

        appliedOrder = order
        appliedByKey = byKey
        appliedSnapshot = Collections.unmodifiableList(order.map { it.second })
        rebuildPresentHolders()
    }

    private fun rebuildPresentHolders() {
        presentHolders.clear()
        holderSnapshot.forEach { presentHolders += it.holder }
        appliedOrder.forEach { presentHolders += it.second.holder }
        holderData.keys.retainAll(presentHolders)
    }

    /**
     * Visit this state from its bucket: mark what has aged.
     */
    fun visit(tick: Int, settings: HolderSettings) {
        answers.markExpired(tick)

        if (tick - conditionsCheckedAt >= HolderPolling.conditionMaxAge(dispatcher)) {
            conditionsCheckedAt = tick
            for ((key, ph) in appliedOrder) {
                if (dataFor(ph).isPolled(ph.holder)) {
                    conditionDirtyHolders += key
                }
            }
        }

        if (tick - repairedAt >= settings.repairInterval) {
            repairDue = true
        }

        if (tick - reloadedAt >= settings.reloadInterval) {
            reloadDue = true
        }
    }

    /**
     * Mark [provider] to be re-asked for everything.
     */
    fun markProvider(provider: HolderProvider) {
        answers.mark(provider)
    }

    /** Marks each of [providers] to be re-asked for everything. */
    fun markProviders(providers: Collection<HolderProvider>) =
        providers.forEach { markProvider(it) }

    /**
     * Mark [provider] to be re-asked for [scope], or for everything if null. A provider already
     * marked for everything stays so.
     */
    fun markProvider(provider: HolderProvider, scope: SignalScope?) {
        answers.mark(provider, scope)
    }

    /**
     * Mark the providers and conditions that a built-in [change] invalidates, touching [scope].
     */
    fun applySignal(change: HolderChange, scope: SignalScope? = null) {
        for (provider in HolderSignals.providersFor(change)) {
            markProvider(provider, scope)
        }

        markConditionHolders(HolderSignals.conditionsFor(change), scope)
    }

    /** Marks the applied holders using any of [conditions] to be checked again, touching [scope], or everything if null. */
    fun markConditionHolders(conditions: Set<Condition<*>>, scope: SignalScope? = null) {
        if (conditions.isEmpty()) {
            return
        }

        for ((key, ph) in appliedOrder) {
            if (dataFor(ph).usesAny(ph, conditions, scope)) {
                conditionDirtyHolders += key
            }
        }
    }

    /**
     * Queue an inventory click touching [scope], or everything if null.
     */
    fun addPendingClick(scope: SignalScope?) {
        clickPending = true

        if (scope == null || clickScopes.size >= MAX_PENDING_SCOPES) {
            hasUnscopedClick = true
        } else {
            clickScopes += scope
        }
    }

    /**
     * Apply everything marked. Returns true if some work was held back by rate limiting.
     *
     * Implementation notes:
     * - `if (isRemoved)`: A handler may have removed this state (e.g. kicked the player); its effects are already disabled.
     * - `if (fullConditionPass)`: Only a full pass stamps; periodic marks are stamped when made (visit), so a frequent partial
     *   signal never starves the periodic check.
     */
    fun update(tick: Int, now: Long, settings: HolderSettings): Boolean {
        if (resetPending) {
            reset()
        }

        val clickHeldBack = applyPendingClick(now, settings)
        val askHeldBack = reaskDirtyProviders(tick, now, settings)

        val diff = classifyPendingProviders()
        events.fire(appliedSnapshot, holdersChanged = diff.holdersChanged, isFullyAsked = !answers.hasDirty)

        val fullConditionPass = conditionDirtyAll
        val toEvaluate = takeHoldersToEvaluate(diff)

        if (isRemoved) {
            return false
        }

        val delta = effectDelta(diff, evaluateAll(toEvaluate))

        if (!applyDelta(delta)) {
            return false
        }

        if (delta.disables.isNotEmpty() || delta.enables.isNotEmpty() || diff.holdersChanged) {
            rebuildProvidedActiveEffects()
        }

        runSlowPasses(tick)

        if (fullConditionPass) {
            conditionsCheckedAt = tick
        }

        return clickHeldBack || askHeldBack
    }

    /**
     * Turn a pending inventory click into an item signal, unless rate limited. Returns true if held back.
     */
    private fun applyPendingClick(now: Long, settings: HolderSettings): Boolean {
        if (!clickPending) {
            return false
        }

        if (lastClickRefreshAt != 0L && now - lastClickRefreshAt < settings.inventoryClickTimeout) {
            return true
        }

        clickPending = false
        lastClickRefreshAt = now

        val scopes = clickScopes.toList()
        val touchesEverything = hasUnscopedClick
        clickScopes.clear()
        hasUnscopedClick = false

        if (touchesEverything) {
            applySignal(HolderChange.Items)
        } else {
            scopes.forEach { applySignal(HolderChange.Items, it) }
        }

        return false
    }

    /**
     * Re-ask the dirty providers, unless delayed by `refresh.cooldown`. Returns true if held back.
     */
    private fun reaskDirtyProviders(tick: Int, now: Long, settings: HolderSettings): Boolean {
        if (!answers.hasDirty) {
            return false
        }

        if (!bypassCooldown && lastHolderUpdateAt != 0L && now - lastHolderUpdateAt < settings.cooldown) {
            return true
        }

        bypassCooldown = false
        runRefreshFunctions(dispatcher)

        val changed = answers.askDirty(tick)
        lastHolderUpdateAt = now

        if (changed) {
            rebuildSnapshot()
        }

        return false
    }

    /**
     * Apply the answers of the re-asked providers, classifying each key against what was applied.
     */
    private fun classifyPendingProviders(): HolderDiff {
        val diff = HolderDiff(answers.pending.isNotEmpty())

        if (!diff.holdersChanged) {
            return diff
        }

        for (provider in answers.pending) {
            val old = applied[provider].orEmpty()
            val new = answers.keyedAnswerOf(provider) ?: LinkedHashMap()

            diff.classify(old, new, holderOf = { it.holder }, slotOf = { it.slotType })

            if (new.isEmpty()) {
                applied.remove(provider)
            } else {
                applied[provider] = new
            }
        }

        answers.clearPending()
        rebuildApplied()
        return diff
    }

    /**
     * The holders whose conditions must be evaluated: new, moved, and condition-dirty ones.
     */
    private fun takeHoldersToEvaluate(diff: HolderDiff): Map<HolderKey, ProvidedHolder> {
        val toEvaluate = LinkedHashMap<HolderKey, ProvidedHolder>()

        for ((key, ph) in diff.added) {
            toEvaluate[key] = ph
        }

        for (key in diff.moved) {
            appliedByKey[key]?.let { toEvaluate[key] = it }
        }

        if (conditionDirtyAll) {
            for ((key, ph) in appliedOrder) {
                toEvaluate[key] = ph
            }
        } else {
            for (key in conditionDirtyHolders) {
                appliedByKey[key]?.let { toEvaluate[key] = it }
            }
        }

        conditionDirtyAll = false
        conditionDirtyHolders.clear()
        return toEvaluate
    }

    /**
     * Evaluate everything before changing anything, so a throwing condition leaves the holder as it was.
     */
    private fun evaluateAll(toEvaluate: Map<HolderKey, ProvidedHolder>): List<Evaluation> {
        val evaluations = ArrayList<Evaluation>(toEvaluate.size)

        for ((key, ph) in toEvaluate) {
            val met = attempt {
                ph.metBlocks(dispatcher)
            }.getOrElse { e ->
                plugin.logger.log(Level.WARNING, "Failed to evaluate conditions of ${ph.holder.id} for $uuid", e)
                continue
            }

            evaluations += Evaluation(key, ph, met)
        }

        return evaluations
    }

    /**
     * Work out which effects to disable, enable and reload, removing the disabled ones from active.
     *
     * Implementation notes:
     * - `delta.enables += ActiveEffect`: Added to active only once enabled, so a removal mid-update never disables it unenabled.
     */
    private fun effectDelta(diff: HolderDiff, evaluations: List<Evaluation>): EffectDelta {
        val delta = EffectDelta()

        if (diff.removed.isNotEmpty()) {
            addRemovedHolders(delta, diff)
        }

        for (evaluation in evaluations) {
            val data = dataFor(evaluation.holder)

            for ((blockIndex, block) in evaluation.holder.holder.effects.withIndex()) {
                for (elementIndex in block.effects.indices) {
                    addElement(delta, diff, evaluation, data, EffectKey(evaluation.key, blockIndex, elementIndex))
                }
            }
        }

        if (diff.holdersChanged) {
            addItemRebinds(delta)
        }

        return delta
    }

    private fun addRemovedHolders(delta: EffectDelta, diff: HolderDiff) {
        val removedKeys = diff.removed.mapTo(HashSet()) { it.first }
        val iterator = active.values.iterator()

        while (iterator.hasNext()) {
            val activeEffect = iterator.next()
            if (activeEffect.key.holder in removedKeys) {
                delta.disables += activeEffect
                iterator.remove()
            }
        }
    }

    private fun addElement(delta: EffectDelta, diff: HolderDiff, evaluation: Evaluation, data: HolderData, effectKey: EffectKey) {
        val holder = evaluation.holder
        val block = holder.holder.effects[effectKey.blockIndex]
        val element = block.effects[effectKey.elementIndex]
        val current = active[effectKey]
        val isMet = evaluation.met[effectKey.blockIndex] && !HolderStates.isUnloaded(element.effect)

        if (isMet && current == null) {
            val identifiers = element.effect.makeIdentifiers(effectKey.discriminator(uuid))
            delta.enables += ActiveEffect(effectKey, block, element, identifiers, holder)
        } else if (!isMet && current != null) {
            active.remove(effectKey)
            delta.disables += current
        } else if (current != null && block.isPermanent) {
            val isRebound = evaluation.key in diff.moved && element.effect.providerBinding != ProviderBinding.NONE

            if (isRebound || data.isDynamic(blockIndex = effectKey.blockIndex, elementIndex = effectKey.elementIndex)) {
                delta.reloads[effectKey] = Reload(current, holder)
            }
        }
    }

    /**
     * Reload effects acting on the item of unchanged holders whose item changed.
     */
    private fun addItemRebinds(delta: EffectDelta) {
        for (activeEffect in active.values) {
            val current = appliedByKey[activeEffect.key.holder]

            if (current != null && activeEffect.key !in delta.reloads && isRebound(activeEffect, current)) {
                delta.reloads[activeEffect.key] = Reload(activeEffect, current)
            }
        }
    }

    private fun isRebound(activeEffect: ActiveEffect, current: ProvidedHolder): Boolean =
        activeEffect.isPermanent &&
            activeEffect.element.effect.providerBinding == ProviderBinding.ITEM &&
            current.getProvider<ItemStack>() != activeEffect.enabledWith.getProvider<ItemStack>()

    /**
     * Disable, then enable, then reload. Returns false if the state was removed meanwhile.
     *
     * Implementation notes:
     * - `for (activeEffect in delta.disables.sortedBy { it.block.weight })`: Disables always run, even if the state is removed meanwhile: these are no longer in active.
     * - `if (isRemoved)`: Removed by a handler inside the enable: disableAll has already run without it.
     */
    private fun applyDelta(delta: EffectDelta): Boolean {
        for (activeEffect in delta.disables.sortedBy { it.block.weight }) {
            runner.disable(activeEffect)
        }

        for (activeEffect in delta.enables.sortedBy { it.block.weight }) {
            if (isRemoved) {
                return false
            }

            runner.enable(activeEffect)

            if (isRemoved) {
                runner.disable(activeEffect)
                return false
            }

            active[activeEffect.key] = activeEffect
        }

        for (pending in delta.reloads.values.sortedBy { it.activeEffect.block.weight }) {
            if (isRemoved) {
                return false
            }

            runner.reload(pending.activeEffect, pending.current)
        }

        return !isRemoved
    }

    private fun runSlowPasses(tick: Int) {
        if (reloadAll) {
            reloadAll = false
            repairDue = false
            reloadDue = false
            repairedAt = tick
            reloadedAt = tick
            reloadAllPermanent()
        } else if (repairDue || reloadDue) {
            val blind = reloadDue
            repairDue = false
            reloadDue = false
            repairedAt = tick

            if (blind) {
                reloadedAt = tick
            }

            repair(blind)
        }
    }

    /**
     * Re-apply static permanent effects whose applied state is gone, and if [blind], reload those
     * that can't tell. Dynamic ones are already reloaded on every condition pass.
     */
    private fun repair(blind: Boolean) {
        val missing = ArrayList<ActiveEffect>()
        val unknown = ArrayList<ActiveEffect>()

        for (activeEffect in active.values) {
            val applied = if (isRepairable(activeEffect)) runner.isApplied(activeEffect) else true

            if (applied == false) {
                missing += activeEffect
            } else if (applied == null && blind) {
                unknown += activeEffect
            }
        }

        for (activeEffect in missing.sortedBy { it.block.weight }) {
            appliedByKey[activeEffect.key.holder]?.let { runner.reapply(activeEffect, it) }
        }

        for (activeEffect in unknown.sortedBy { it.block.weight }) {
            appliedByKey[activeEffect.key.holder]?.let { runner.reload(activeEffect, it) }
        }
    }

    private fun isRepairable(activeEffect: ActiveEffect): Boolean {
        if (!activeEffect.isPermanent || HolderStates.isUnloaded(activeEffect.element.effect)) {
            return false
        }

        val current = appliedByKey[activeEffect.key.holder] ?: return false

        return !dataFor(current).isDynamic(activeEffect.key, activeEffect.element, current.holder)
    }

    /**
     * Reload every permanent effect.
     */
    private fun reloadAllPermanent() {
        for (activeEffect in permanentEffectsByWeight()) {
            val current = appliedByKey[activeEffect.key.holder] ?: continue
            runner.reload(activeEffect, current)
        }
    }

    private fun permanentEffectsByWeight(): List<ActiveEffect> =
        active.values.filter { it.isPermanent }.sortedBy { it.block.weight }

    private fun rebuildProvidedActiveEffects() {
        val blocksByHolder = HashMap<HolderKey, MutableMap<Int, EffectBlock>>()

        for (activeEffect in active.values) {
            blocksByHolder.getOrPut(activeEffect.key.holder) { sortedMapOf() }[activeEffect.key.blockIndex] =
                activeEffect.block
        }

        val blocks = ArrayList<ProvidedEffectBlock>()

        for ((key, ph) in appliedOrder) {
            val holderBlocks = blocksByHolder[key] ?: continue
            for (block in holderBlocks.values) {
                blocks += ProvidedEffectBlock(block, ph)
            }
        }

        providedActiveEffects = Collections.unmodifiableList(blocks.sorted())
        HolderStates.publishActiveEffects(this)
    }

    /**
     * Disable every active effect with its old compiled element, and forget every holder so the
     * next update re-asks every provider and enables what is met from scratch.
     */
    private fun reset() {
        resetPending = false
        events.startReset()
        disableAll()

        answers.clear()
        applied.clear()
        holderData.clear()
        rebuildApplied()
        rebuildSnapshot()

        conditionDirtyAll = false
        conditionDirtyHolders.clear()
        markProviders(registeredHolderProviders)
        bypassCooldown = true
        HolderReads.clearConditionResults(uuid)
    }

    /**
     * Disable every active effect with the provided holder it was enabled with.
     */
    fun disableAll() {
        val toDisable = active.values.sortedBy { it.block.weight }
        active.clear()

        for (activeEffect in toDisable) {
            runner.disable(activeEffect)
        }

        rebuildProvidedActiveEffects()
    }

    /**
     * Disable every active effect whose effect class was loaded by [classLoader] or whose holder
     * came from one of [removedProviders], and forget those providers.
     */
    fun disableOwnedBy(classLoader: ClassLoader, removedProviders: Collection<HolderProvider>) {
        val removedKeys = HashSet<HolderKey>()
        for (provider in removedProviders) {
            removedKeys.addAll(applied[provider].orEmpty().keys)
        }

        val toDisable = active.values.filter {
            it.element.effect.javaClass.classLoader === classLoader || it.key.holder in removedKeys
        }.sortedBy { it.block.weight }

        for (activeEffect in toDisable) {
            active.remove(activeEffect.key)
            runner.disable(activeEffect)
        }

        for (provider in removedProviders) {
            answers.forget(provider)
            applied.remove(provider)
        }

        rebuildApplied()
        rebuildSnapshot()
        rebuildProvidedActiveEffects()
    }

}
