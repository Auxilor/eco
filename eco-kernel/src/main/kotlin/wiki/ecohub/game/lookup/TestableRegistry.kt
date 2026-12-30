package wiki.ecohub.game.lookup

import org.bukkit.NamespacedKey
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.plugin
import wiki.ecohub.util.attemptExternal
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentSkipListMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Function
import java.util.function.Predicate
import java.util.function.Supplier
import java.util.logging.Level

/**
 * The registry behind a lookup system, such as blocks, items or entities: custom testables,
 * providers, arg parsers and tags, and the lookup strings that resolve against them.
 *
 * @param S The thing tested, such as a block.
 * @param T The testable.
 * @param G The tag type.
 * @param P The arg parser type, used to parse lookup string modifiers.
 * @param emptyTest If a testable is the empty failsafe.
 * @param failsafe The empty failsafe, which never passes [emptyTest]'s validation.
 * @param group    Join testables into one that matches any of them.
 */
abstract class TestableRegistry<S : Any, T : Testable<S>, G : LookupTag<T>, P : Any>(
    private val emptyTest: Predicate<T>,
    private val failsafe: Supplier<T>,
    group: Function<Collection<T>, T>
) {
    /**
     * All registered custom testables, keyed by their [NamespacedKey].
     */
    protected val customs: MutableMap<NamespacedKey, T> = ConcurrentHashMap()

    /**
     * All registered arg parsers, in registration order.
     */
    protected val argParsers: MutableList<P> = CopyOnWriteArrayList()

    /**
     * The keys of registered testables that came from a [LookupProvider]. A registered
     * testable can be built on top of one of these, so they're only used when nothing more
     * specific matches.
     */
    protected val providedKeys: MutableSet<NamespacedKey> = ConcurrentHashMap.newKeySet()

    /**
     * All providers, keyed by their namespace, sorted so that reverse lookups are deterministic.
     */
    private val providers: MutableMap<String, LookupProvider<T>> = ConcurrentSkipListMap()

    /**
     * The namespaces of providers whose failure was already logged since they were registered.
     */
    private val failedProviders: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /**
     * All tags, keyed by their identifier.
     */
    private val tags: MutableMap<String, G> = ConcurrentHashMap()

    /**
     * The lookup handler.
     */
    private val lookupHandler = TestableLookupHandler(::parse, emptyTest, failsafe, group)

    /**
     * Parse one segment of a lookup string, already split into tokens.
     *
     * @param args The tokens.
     * @return The testable, or the failsafe if not found.
     */
    protected abstract fun parse(args: Array<String>): T

    /**
     * Look up a testable from a lookup string.
     *
     * @param key The lookup string.
     * @return The testable, or the failsafe if not found.
     */
    open fun lookup(key: String): T = lookupHandler.parseKey(key)

    /**
     * Register a new custom testable.
     *
     * @param key      The key.
     * @param testable The testable.
     */
    fun registerCustom(
        key: NamespacedKey,
        testable: T
    ) {
        customs[key] = testable

        if (providedKeys.remove(key)) {
            onProvidedReplaced()
        }
    }

    /**
     * Called when a testable from a provider is replaced by one registered directly, or provided again.
     */
    protected open fun onProvidedReplaced() {
    }

    /**
     * Remove a custom testable.
     *
     * @param key The key.
     */
    fun removeCustom(key: NamespacedKey) {
        customs.remove(key)
        providedKeys.remove(key)
    }

    /**
     * Register a new provider.
     *
     * Testables already looked up from a provider with the same namespace are provided again,
     * so registering a provider after its plugin reloads picks up changed and removed testables.
     *
     * @param provider The provider.
     */
    fun registerProvider(provider: LookupProvider<T>) {
        providers[provider.getNamespace()] = provider
        failedProviders.remove(provider.getNamespace())
        refreshProvided(provider)
    }

    private fun refreshProvided(provider: LookupProvider<T>) {
        for (key in providedKeys) {
            if (key.namespace != provider.getNamespace()) {
                continue
            }

            val provided = provide(provider, key.key)

            if (provided == null || emptyTest.test(provided)) {
                removeCustom(key)
            } else {
                customs[key] = provided
            }
        }

        onProvidedReplaced()
    }

    /**
     * All providers, sorted by namespace.
     */
    protected fun getProviders(): Collection<LookupProvider<T>> = providers.values

    private fun provide(provider: LookupProvider<T>, id: String): T? =
        askProvider(provider) { provider.provideForKey(id.replace(oldValue = "__", newValue = ":")) }

    /**
     * Run [block], which asks [provider] for something.
     *
     * A provider calls another plugin, so its failure is logged once and does not reach the caller.
     *
     * @return What the provider answered, or null if it failed.
     */
    protected fun <R> askProvider(provider: LookupProvider<T>, block: () -> R?): R? =
        attemptExternal(block).onFailure { failure ->
            if (failedProviders.add(provider.getNamespace())) {
                plugin.logger.log(Level.WARNING, "The ${provider.getNamespace()} lookup provider failed", failure)
            }
        }.getOrNull()

    /**
     * Register a new arg parser.
     *
     * @param parser The parser.
     */
    fun registerArgParser(parser: P) {
        argParsers.add(parser)
    }

    /**
     * Register a new tag.
     *
     * @param tag The tag.
     */
    fun registerTag(tag: G) {
        tags[tag.getIdentifier()] = tag
    }

    /**
     * Get all tags.
     *
     * @return All tags.
     */
    fun getTags(): Collection<G> = tags.values

    /**
     * Get if a subject matches any of the testables.
     *
     * @param subject   The subject.
     * @param testables The testables.
     * @return If matches any.
     */
    fun matchesAny(
        subject: S?,
        testables: Collection<T>
    ): Boolean = testables.any { it.matches(subject) }

    /**
     * Get if any subject matches any of the testables.
     *
     * @param subjects  The subjects.
     * @param testables The testables.
     * @return If matches any.
     */
    fun matchesAny(
        subjects: Collection<S>,
        testables: Collection<T>
    ): Boolean = subjects.any { matchesAny(it, testables) }

    /**
     * The tag registered as [identifier], as a testable, or null if there is none.
     */
    protected fun tagged(identifier: String): T? = tags[identifier]?.toTestable()

    /**
     * The key [namespace]:[id], or null if it has characters that keys cannot have.
     */
    protected fun keyOrNull(namespace: String, id: String): NamespacedKey? =
        runCatching { NamespacedKeyUtils.create(namespace, id) }.getOrNull()

    /**
     * The custom testable registered as [namespace]:[id].
     *
     * If none is registered, the provider for [namespace] is asked for it (with `__` read as `:`),
     * and what it provides is registered. If that provider has nothing, this is the failsafe.
     *
     * @return The testable, the failsafe, or null if nothing is registered and there is no provider,
     * or if the key has characters that keys cannot have.
     */
    protected fun custom(namespace: String, id: String): T? {
        val key = keyOrNull(namespace, id) ?: return null

        return customs[key] ?: providers[namespace]?.let { provider -> provideCustom(provider, key, id) }
    }

    private fun provideCustom(provider: LookupProvider<T>, key: NamespacedKey, id: String): T {
        val provided = provide(provider, id)

        if (provided == null || emptyTest.test(provided)) {
            return failsafe.get()
        }

        registerCustom(key, provided)
        providedKeys.add(key)
        return provided
    }
}
