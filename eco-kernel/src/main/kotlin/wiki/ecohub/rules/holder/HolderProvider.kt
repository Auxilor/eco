package wiki.ecohub.rules.holder

import org.bukkit.Location
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectBlock
import wiki.ecohub.rules.holder.slot.ItemHolderFinder
import java.util.Collections
import java.util.IdentityHashMap
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Provides the holders that are held by a player.
 */
interface HolderProvider {
    /**
     * Provide the holders.
     *
     * Holders must be returned in a stable order across calls: duplicates of one holder id are
     * identified by their position among the holders with that id, so a provider that iterates an
     * unordered collection can make an unchanged holder look moved.
     */
    fun provide(dispatcher: Dispatcher<*>): Collection<ProvidedHolder>

    /**
     * Stable id, unique among registered providers (duplicates are suffixed with `#<n>`).
     */
    val id: String
        get() = this::class.java.name

    /**
     * The maximum number of ticks between re-asks for a [dispatcher] without invalidation,
     * or null to only re-ask when invalidated.
     */
    fun maxAge(dispatcher: Dispatcher<*>): Int? = HolderPolling.defaultMaxAge(dispatcher)

    /**
     * The change signals that invalidate this provider.
     */
    val invalidatedBy: Set<HolderChange>
        get() = HolderChange.BUILT_IN
}

/**
 * A signal that the holders of a dispatcher may have changed.
 */
sealed interface HolderChange {
    /**
     * Any inventory, equipment, held item, pickup, drop or use change.
     */
    data object Items : HolderChange

    /**
     * The player respawned.
     */
    data object Respawn : HolderChange

    /**
     * The player changed world.
     */
    data object WorldChange : HolderChange

    /**
     * Any Bukkit event. [dispatcherOf] names the one dispatcher to refresh; null ignores the event.
     * [scopeOf] narrows what the event touched; null, or a null scope, touches everything.
     */
    class Custom<E : Event> @JvmOverloads constructor(
        /**
         * The event class listened for.
         */
        val event: Class<E>,
        /**
         * Gives the dispatcher to refresh for an event, or null to ignore it.
         */
        val dispatcherOf: (E) -> Dispatcher<*>?,
        /**
         * Gives what an event touched, or null to touch everything.
         */
        val scopeOf: ((E) -> SignalScope?)? = null
    ) : HolderChange

    /**
     * Built-in signals and [Custom] factories.
     */
    companion object {
        /**
         * The signals wired by eco.
         */
        val BUILT_IN: Set<HolderChange> = setOf(Items, Respawn, WorldChange)

        /**
         * Create a [Custom] signal for an event type.
         */
        inline fun <reified E : Event> custom(noinline dispatcherOf: (E) -> Dispatcher<*>?) =
            Custom(E::class.java, dispatcherOf)

        /**
         * Create a [Custom] signal for an event type, narrowed by [scopeOf].
         */
        inline fun <reified E : Event> custom(
            noinline dispatcherOf: (E) -> Dispatcher<*>?,
            noinline scopeOf: (E) -> SignalScope?
        ) = Custom(E::class.java, dispatcherOf, scopeOf)
    }
}

/**
 * A typed holder provider.
 */
interface TypedHolderProvider<T : Holder> : HolderProvider {
    override fun provide(dispatcher: Dispatcher<*>): Collection<TypedProvidedHolder<T>>
}

/**
 * Called when the holders of a dispatcher change.
 *
 * @property dispatcher The dispatcher.
 * @property holders Every holder the dispatcher now has.
 */
@Deprecated(
    "HolderProvideEvent now only fires when the holder set changes, not on every refresh. " +
    "Use HolderEnableEvent and HolderDisableEvent to react to holder additions and removals. " +
    "This event will be removed in a future version.",
    level = DeprecationLevel.WARNING
)
class HolderProvideEvent(
    val dispatcher: Dispatcher<*>,
    val holders: Collection<ProvidedHolder>
) : Event() {
    override fun getHandlers() = handlerList

    /**
     * The handler list holder.
     */
    companion object {
        private val handlerList = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

/**
 * Called for each holder a dispatcher gains.
 *
 * @property dispatcher The dispatcher.
 * @property holder The holder gained.
 * @property newHolders Every holder the dispatcher now has.
 */
class HolderEnableEvent(
    val dispatcher: Dispatcher<*>,
    val holder: ProvidedHolder,
    val newHolders: Collection<ProvidedHolder>
) : Event() {
    override fun getHandlers() = handlerList

    /**
     * The handler list holder.
     */
    companion object {
        private val handlerList = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

/**
 * Called for each holder a dispatcher loses.
 *
 * @property dispatcher The dispatcher.
 * @property holder The holder lost.
 * @property previousHolders Every holder the dispatcher had before the change.
 */
class HolderDisableEvent(
    val dispatcher: Dispatcher<*>,
    val holder: ProvidedHolder,
    val previousHolders: Collection<ProvidedHolder>
) : Event() {
    override fun getHandlers() = handlerList

    /**
     * The handler list holder.
     */
    companion object {
        private val handlerList = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}

/**
 * Effect blocks provided by a holder. No longer used.
 *
 * @property holder The holder.
 * @property effects The effect blocks.
 */
@Deprecated(
    "Use ProvidedEffectBlock instead, this is no longer used and will be removed in a future version.",
    ReplaceWith("ProvidedEffectBlock"),
    DeprecationLevel.ERROR
)
data class ProvidedEffectBlocks(
    val holder: ProvidedHolder,
    val effects: Set<EffectBlock>
)

/**
 * EffectBlock provided by a holder.
 */
data class ProvidedEffectBlock(
    /**
     * The effect block.
     */
    val effect: EffectBlock,
    /**
     * The holder that provides it.
     */
    val holder: ProvidedHolder
) : Comparable<ProvidedEffectBlock> {
    override fun compareTo(other: ProvidedEffectBlock): Int = this.effect.weight - other.effect.weight
}

private val providers = CopyOnWriteArrayList<HolderProvider>()

private val providerIds: MutableMap<HolderProvider, String> = Collections.synchronizedMap(IdentityHashMap())

private val providerIdCounts: MutableMap<String, Int> = Collections.synchronizedMap(mutableMapOf())

private val providerRegistrationLock = Any()

/**
 * The registered providers, in registration order.
 */
internal val registeredHolderProviders: List<HolderProvider>
    get() = providers

/**
 * The unique id of a registered [provider].
 */
internal fun registeredProviderId(provider: HolderProvider): String =
    providerIds[provider] ?: provider.id

/**
 * Register a new holder provider.
 */
fun registerHolderProvider(provider: HolderProvider): Boolean {
    synchronized(providerRegistrationLock) {
        if (providerIds.containsKey(provider)) {
            return false
        }

        val baseId = provider.id
        val count = providerIdCounts.getOrDefault(baseId, 0)
        providerIdCounts[baseId] = count + 1
        providerIds[provider] = if (count == 0) baseId else "$baseId#$count"

        providers.add(provider)
    }

    HolderSignals.registerProvider(provider)
    HolderStates.markProviderEverywhere(provider)
    return true
}

/**
 * Remove holder providers, used when the plugin that registered them is disabled.
 */
internal fun unregisterHolderProviders(filter: (HolderProvider) -> Boolean): List<HolderProvider> {
    synchronized(providerRegistrationLock) {
        val removed = providers.filter(filter)
        providers.removeAll(removed)
        removed.forEach { providerIds.remove(it) }
        return removed
    }
}

/** A [HolderProvider] built from a function, as [registerGenericHolderProvider] makes. */
internal class GenericHolderProvider(
    /** Gives a dispatcher's holders. */
    val function: (Dispatcher<*>) -> Collection<ProvidedHolder>,
    private val explicitId: String?,
    private val maxAgeFunction: ((Dispatcher<*>) -> Int?)?,
    override val invalidatedBy: Set<HolderChange>
) : HolderProvider {
    // Lambdas compile to hidden classes named `Owner$$Lambda/0x...`, whose suffix changes every run;
    // several from one owner are told apart by registration order.
    override val id: String
        get() = explicitId ?: function.javaClass.name.substringBefore("\$\$Lambda")

    override fun maxAge(dispatcher: Dispatcher<*>): Int? =
        if (maxAgeFunction != null) maxAgeFunction(dispatcher) else super.maxAge(dispatcher)

    override fun provide(dispatcher: Dispatcher<*>) = function(dispatcher)
}

/**
 * Register a new holder provider for all possible dispatchers.
 */
fun registerGenericHolderProvider(provider: (Dispatcher<*>) -> Collection<ProvidedHolder>) =
    registerGenericHolderProvider(id = null, provider = provider)

/**
 * Register a new holder provider for all possible dispatchers, with an [id], a [maxAge] (see
 * [HolderProvider.maxAge], null to use the default) and the signals it is [invalidatedBy].
 */
fun registerGenericHolderProvider(
    id: String? = null,
    maxAge: ((Dispatcher<*>) -> Int?)? = null,
    invalidatedBy: Set<HolderChange> = HolderChange.BUILT_IN,
    provider: (Dispatcher<*>) -> Collection<ProvidedHolder>
) = registerHolderProvider(GenericHolderProvider(provider, id, maxAge, invalidatedBy))

/**
 * Register a new holder provider for a specific type of dispatcher.
 */
inline fun <reified T> registerSpecificHolderProvider(crossinline provider: (T) -> Collection<ProvidedHolder>) =
    registerSpecificHolderProvider<T>(id = null, provider = provider)

/**
 * Register a new holder provider for a specific type of dispatcher, with an [id], a [maxAge] (see
 * [HolderProvider.maxAge], null to use the default) and the signals it is [invalidatedBy].
 */
inline fun <reified T> registerSpecificHolderProvider(
    id: String? = null,
    noinline maxAge: ((Dispatcher<*>) -> Int?)? = null,
    invalidatedBy: Set<HolderChange> = HolderChange.BUILT_IN,
    crossinline provider: (T) -> Collection<ProvidedHolder>
): Boolean {
    val explicitId = id
    val maxAgeFunction = maxAge
    val signals = invalidatedBy

    return registerHolderProvider(object : HolderProvider {
        override val id: String
            get() = explicitId ?: this::class.java.name

        override val invalidatedBy: Set<HolderChange>
            get() = signals

        override fun maxAge(dispatcher: Dispatcher<*>): Int? =
            if (maxAgeFunction != null) maxAgeFunction(dispatcher) else super.maxAge(dispatcher)

        override fun provide(dispatcher: Dispatcher<*>): Collection<ProvidedHolder> {
            return if (dispatcher.isType<T>()) {
                provider(checkNotNull(dispatcher.get<T>()))
            } else {
                emptyList()
            }
        }
    })
}

/**
 * Register an item holder finder as a holder provider.
 *
 * @param finder The finder.
 * @return If it was registered.
 */
fun registerSlotHolderFinder(finder: ItemHolderFinder<*>) =
    registerHolderProvider(finder.toHolderProvider())

private val refreshFunctions = CopyOnWriteArrayList<(Dispatcher<*>) -> Unit>()

/**
 * Register a function to be called before a dispatcher's providers are re-asked.
 */
fun registerRefreshFunction(function: (Dispatcher<*>) -> Unit) {
    refreshFunctions += function
}

/**
 * Register a function to be called before a dispatcher's providers are re-asked, for a specific dispatcher.
 */
inline fun <reified T> registerTypedRefreshFunction(crossinline function: (T) -> Unit) {
    registerRefreshFunction { element ->
        element.get<T>()?.let { t ->
            function(t)
        }
    }
}

/** Calls every registered refresh function for [dispatcher]. */
internal fun runRefreshFunctions(dispatcher: Dispatcher<*>) {
    refreshFunctions.forEach { it(dispatcher) }
}

/**
 * Remove the refresh functions and placeholder providers whose code was loaded by [classLoader].
 */
internal fun unregisterHolderFunctions(classLoader: ClassLoader) {
    refreshFunctions.removeAll { it.javaClass.classLoader === classLoader }
    holderPlaceholderProviders.removeAll { it.javaClass.classLoader === classLoader }
}

/**
 * Invalidate one [provider] on this dispatcher, for changes with no event. Callable from any thread.
 */
fun Dispatcher<*>.invalidate(provider: HolderProvider) {
    HolderStates.markProvider(this, provider)
}

/**
 * Invalidate this provider on the dispatchers a radius [holder] can reach or currently has: those
 * within [radius] of [location], its [owner], and every dispatcher it is provided to.
 */
fun HolderProvider.invalidateNear(holder: Holder, owner: UUID, location: Location?, radius: Double) {
    HolderStates.markProviderNear(this, holder, owner, location, radius)
}

private val holderPlaceholderProviders = CopyOnWriteArrayList<(ProvidedHolder, Dispatcher<*>) -> Collection<NamedValue>>()

/**
 * Register a function to generate placeholders for a holder.
 */
fun registerPlaceholderProvider(provider: (ProvidedHolder, Dispatcher<*>) -> Collection<NamedValue>) {
    holderPlaceholderProviders += provider
}

/**
 * Register a function to generate placeholders for a holder for any dispatcher.
 */
inline fun <reified T : Holder> registerHolderPlaceholders(crossinline provider: (T, Dispatcher<*>) -> Collection<NamedValue>) {
    registerPlaceholderProvider { provided, dispatcher ->
        val holder = provided.holder
        if (holder is T) {
            provider(holder, dispatcher)
        } else {
            emptyList()
        }
    }
}

/**
 * Register a function to generate placeholders for a holder for a specific dispatcher.
 */
inline fun <reified T : Holder, reified R> registerHolderPlaceholdersFor(crossinline provider: (T, R) -> Collection<NamedValue>) {
    registerPlaceholderProvider { provided, dispatcher ->
        val holder = provided.holder
        if (holder is T && dispatcher.isType<R>()) {
            provider(holder, checkNotNull(dispatcher.get<R>()))
        } else {
            emptyList()
        }
    }
}

/**
 * Generate placeholders for a holder.
 */
fun ProvidedHolder.generatePlaceholders(dispatcher: Dispatcher<*>): List<NamedValue> {
    return buildList {
        for (provider in holderPlaceholderProviders) {
            addAll(provider(this@generatePlaceholders, dispatcher))
        }
    }
}

/**
 * The holders.
 */
val Dispatcher<*>.holders: Collection<ProvidedHolder>
    get() = HolderReads.holders(this)

/**
 * Which of the holder's effect blocks are met. Effect-level conditions are skipped when the
 * holder's own conditions fail.
 *
 * A triggered block with `not-met-effects` always counts as met, as its conditions are checked again
 * when it is triggered, which runs those effects.
 */
internal fun ProvidedHolder.metBlocks(dispatcher: Dispatcher<*>): BooleanArray {
    val met = BooleanArray(holder.effects.size)

    if (!holder.conditions.areMetIfLoaded(dispatcher, this)) {
        return met
    }

    holder.effects.forEachIndexed { blockIndex, block ->
        met[blockIndex] = block.conditions.areMetIfLoaded(dispatcher, this) || block.hasNotMetEffects
    }

    return met
}

private val EffectBlock.hasNotMetEffects: Boolean
    get() = !isPermanent && conditions.any { it.notMetEffects != null }

// Conditions from a plugin disabled at runtime can no longer run.
private fun ConditionList.areMetIfLoaded(dispatcher: Dispatcher<*>, holder: ProvidedHolder): Boolean =
    this.none { HolderStates.isUnloaded(it.condition) } && this.areMet(dispatcher, holder)

/**
 * Recalculate active effects.
 */
@Deprecated(
    "Active effects are tracked by eco; recalculating them ignores that state.",
    ReplaceWith("this.providedActiveEffects"),
    DeprecationLevel.WARNING
)

/**
 * The active effects mapped to the holder that provided them.
 */
val Dispatcher<*>.providedActiveEffects: List<ProvidedEffectBlock>
    get() = HolderReads.providedActiveEffects(this)

/**
 * Re-evaluate the conditions of every holder; applied in the next tick. Callable from any thread.
 */
fun Dispatcher<*>.updateEffects() {
    HolderStates.markConditionsAll(this)
}
