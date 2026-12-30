package wiki.ecohub.rules.holder

import org.bukkit.NamespacedKey
import wiki.ecohub.rules.holder.slot.SlotItemProvidedHolder
import java.util.Collections
import java.util.IdentityHashMap

/**
 * What each holder provider last answered for one dispatcher, and which providers must be asked
 * again. Accessed only on the thread that owns the dispatcher.
 */
internal class ProviderAnswers(private val dispatcher: Dispatcher<*>) {
    // Each provider's last answer, keyed. A provider with no entry has never been asked.
    private val answers = IdentityHashMap<HolderProvider, LinkedHashMap<HolderKey, ProvidedHolder>>()

    // Each scoped provider's last answer as returned, so an answer handed back unchanged skips keying.
    private val rawAnswers = IdentityHashMap<HolderProvider, Collection<ProvidedHolder>>()

    private val checkedAt = IdentityHashMap<HolderProvider, Int>()

    private val dirtyProviders: MutableSet<HolderProvider> = Collections.newSetFromMap(IdentityHashMap())

    // Dirty providers marked only by scoped signals, with those scopes. Absent means full.
    private val providerScopes = IdentityHashMap<HolderProvider, ArrayList<SignalScope>>()

    private val providerMemory = IdentityHashMap<HolderProvider, ProviderMemory>()

    private val pendingProviders: MutableSet<HolderProvider> = Collections.newSetFromMap(IdentityHashMap())

    /** The providers answered but not yet applied, e.g. asked by a read before the first flush. */
    val pending: Set<HolderProvider>
        get() = pendingProviders

    /** If any provider is marked to be asked again. */
    val hasDirty: Boolean
        get() = dirtyProviders.isNotEmpty()

    /** The last answer of [provider] by key, or null if it was never asked. */
    fun keyedAnswerOf(provider: HolderProvider): LinkedHashMap<HolderKey, ProvidedHolder>? = answers[provider]

    /** The last answer of [provider], or nothing if it was never asked. */
    fun answerOf(provider: HolderProvider): Collection<ProvidedHolder> =
        Collections.unmodifiableCollection(answers[provider].orEmpty().values)

    /** If the last answer of [provider] contains [holder]. */
    fun provides(provider: HolderProvider, holder: Holder): Boolean =
        answers[provider].orEmpty().values.any { it.holder === holder }

    /** Each provider's last answer, by provider. */
    fun byProvider(): Map<HolderProvider, List<ProvidedHolder>> {
        val map = IdentityHashMap<HolderProvider, List<ProvidedHolder>>()
        for ((provider, keyed) in answers) {
            map[provider] = keyed.values.toList()
        }
        return map
    }

    /** Asks those of [providers] that have never been asked. Returns if any was. */
    fun askMissing(providers: List<HolderProvider>, tick: Int): Boolean {
        var asked = false
        val pass = ProvidePass()

        for (provider in providers) {
            if (!answers.containsKey(provider)) {
                ask(provider, tick, pass)
                dirtyProviders.remove(provider)
                asked = true
            }
        }

        return asked
    }

    /** Asks every marked provider again. Returns if any answer changed. */
    fun askDirty(tick: Int): Boolean {
        var changed = false
        val pass = ProvidePass()

        for (provider in registeredHolderProviders) {
            if (provider in dirtyProviders && ask(provider, tick, pass)) {
                changed = true
            }
        }

        dirtyProviders.clear()
        providerScopes.clear()
        return changed
    }

    /**
     * Ask [provider] again. Returns true if its answer changed, so it must be applied.
     *
     * Implementation notes:
     * - `if (scopes == null || provider !is ScopedHolderProvider)`: A scoped ask only re-checks part of the provider, so only a full ask resets its polling age.
     */
    private fun ask(provider: HolderProvider, tick: Int, pass: ProvidePass): Boolean {
        val scopes = providerScopes.remove(provider)

        if (scopes == null || provider !is ScopedHolderProvider) {
            checkedAt[provider] = tick
        }

        if (provider !is ScopedHolderProvider) {
            return applyAnswer(provider, provider.ask(dispatcher))
        }

        val answer = provider.provide(
            ProvideContext(
                dispatcher,
                if (scopes == null) SignalScopes.FULL else SignalScopes(scopes),
                providerMemory.getOrPut(provider) { ProviderMemory() },
                pass
            )
        )

        if (answer === rawAnswers[provider] && answers.containsKey(provider)) {
            return false
        }

        rawAnswers[provider] = answer
        return applyAnswer(provider, answer)
    }

    /**
     * Key and store [answer] as the answer of [provider]. Returns true if it changed.
     */
    private fun applyAnswer(provider: HolderProvider, answer: Collection<ProvidedHolder>): Boolean {
        val providerId = registeredProviderId(provider)
        val occurrences = HashMap<NamespacedKey, Int>()
        val keyed = LinkedHashMap<HolderKey, ProvidedHolder>()

        for (ph in answer) {
            val holderId = ph.holder.id
            val occurrence = occurrences.getOrDefault(holderId, 0)
            occurrences[holderId] = occurrence + 1
            keyed[HolderKey(providerId, holderId, occurrence)] = ph
        }

        val previous = answers[provider]
        if (previous != null && isSameAnswer(old = previous, new = keyed) { it.slotType }) {
            return false
        }

        answers[provider] = keyed
        pendingProviders += provider
        return true
    }

    /** Marks every provider whose answer is older than its polling age to be asked again. */
    fun markExpired(tick: Int) {
        for (provider in registeredHolderProviders) {
            if (isExpired(provider, tick)) {
                mark(provider)
            }
        }
    }

    private fun isExpired(provider: HolderProvider, tick: Int): Boolean {
        val askedAt = checkedAt[provider] ?: return false
        val maxAge = provider.maxAge(dispatcher) ?: return false

        return tick - askedAt >= maxAge
    }

    /**
     * Mark [provider] to be re-asked for everything.
     */
    fun mark(provider: HolderProvider) {
        dirtyProviders += provider
        providerScopes.remove(provider)
    }

    /**
     * Mark [provider] to be re-asked for [scope], or for everything if null. A provider already
     * marked for everything stays so.
     */
    fun mark(provider: HolderProvider, scope: SignalScope?) {
        if (scope == null) {
            mark(provider)
            return
        }

        if (dirtyProviders.add(provider)) {
            providerScopes[provider] = arrayListOf(scope)
            return
        }

        val scopes = providerScopes[provider] ?: return
        if (scopes.size >= MAX_PENDING_SCOPES) {
            providerScopes.remove(provider)
        } else {
            scopes += scope
        }
    }

    /** Forgets that any answer is waiting to be applied. */
    fun clearPending() {
        pendingProviders.clear()
    }

    /** Forgets every answer, so every provider counts as never asked. */
    fun clear() {
        answers.clear()
        rawAnswers.clear()
        pendingProviders.clear()
        checkedAt.clear()
        providerMemory.clear()
    }

    /** Forgets everything about [provider]. */
    fun forget(provider: HolderProvider) {
        answers.remove(provider)
        rawAnswers.remove(provider)
        checkedAt.remove(provider)
        providerMemory.remove(provider)
        providerScopes.remove(provider)
        dirtyProviders.remove(provider)
        pendingProviders.remove(provider)
    }
}

/** Beyond this, pending scopes collapse to a full re-ask, which is cheaper than matching them all. */
internal const val MAX_PENDING_SCOPES = 32

/** The slot the holder is in, or null if it is not from a slot. */
internal val ProvidedHolder.slotType
    get() = (this as? SlotItemProvidedHolder<*>)?.slotType
