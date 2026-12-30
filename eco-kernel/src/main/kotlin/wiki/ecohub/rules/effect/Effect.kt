package wiki.ecohub.rules.effect

import org.bukkit.event.Listener
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.inCurrentScope
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.Compilable
import wiki.ecohub.core.runWhenEnabled
import wiki.ecohub.rules.chain.ChainElement
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.applyHolder
import wiki.ecohub.rules.mutator.MutatorList
import wiki.ecohub.rules.mutator.emptyMutatorList
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.rules.trigger.Triggers
import java.util.UUID
import java.util.logging.Level

/**
 * What a permanent effect's applied state depends on.
 */
enum class ProviderBinding {
    /**
     * Keyed only by [Identifiers]; unaffected by the slot or the item.
     */
    NONE,

    /**
     * Depends on the slot the holder is provided from.
     */
    SLOT,

    /**
     * Acts on the item that provides the holder.
     */
    ITEM
}

/**
 * An effect: either permanent, applied while its holder is active, or triggered, run each time
 * one of its block's triggers fires.
 *
 * Effects are event listeners once registered.
 *
 * @param T The compile data type.
 * @property id The effect ID.
 */
open class Effect<T> protected constructor(
    final override val id: String
) : Compilable<T>(), Listener {
    // Seeded from the original ID so renamed effects keep the identifiers they already gave out.
    private val identifierFactory by lazy {
        IdentifierFactory(UUID.nameUUIDFromBytes((aliases.firstOrNull() ?: id).toByteArray()))
    }

    /**
     * If the effect should be reloaded.
     */
    open val shouldReload = true

    /**
     * What this effect's applied state depends on, deciding what happens when the holder moves slot
     * or its item changes.
     */
    open val providerBinding: ProviderBinding
        get() = ProviderBinding.SLOT

    /**
     * The run order.
     */
    open val runOrder = RunOrder.NORMAL

    /**
     * If the effect can be delayed.
     */
    open val supportsDelay = true

    /**
     * The required trigger parameters.
     */
    protected open val parameters: Set<TriggerParameter> = emptySet()

    /**
     * If the effect is permanent.
     */
    open val isPermanent: Boolean
        get() = parameters.isEmpty()

    /**
     * If the effect supports a certain [trigger].
     */
    fun supportsTrigger(trigger: Trigger) =
        Triggers.withParameters(parameters)(trigger, emptyMutatorList())

    /**
     * If the effect supports a certain [trigger] after [mutators] are applied to it.
     */
    fun supportsTrigger(trigger: Trigger, mutators: MutatorList) =
        Triggers.withParameters(parameters)(trigger, mutators)

    private fun discriminator(holder: ProvidedHolder, blockIndex: Int, elementIndex: Int, occurrence: Int): String = "${holder.holder.id}|$blockIndex|$elementIndex|$occurrence"

    /**
     * Enable a permanent effect for a [dispatcher].
     */
    @Deprecated(
        "Permanent effects are enabled and disabled by eco's holder tracking. Calling this bypasses it with different identifiers, so a disable can miss what eco enabled.",
        level = DeprecationLevel.ERROR
    )
    fun enable(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        config: ChainElement<T>,
        blockIndex: Int = 0,
        elementIndex: Int = 0,
        occurrence: Int = 0,
        isReload: Boolean = false
    ) {
        if (isReload && !shouldReload) {
            return
        }

        val withHolder = config.config.applyHolder(holder, dispatcher)

        val identifiers = identifierFactory.makeIdentifiers(discriminator(holder, blockIndex, elementIndex, occurrence))

        onEnable(dispatcher, withHolder, identifiers, holder, config.compileData)
    }

    /**
     * Handle the enabling of this permanent effect.
     */
    protected open fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: T
    ) {
    }

    /**
     * Handle a reload of this permanent effect from the [previous] provided holder to the [current] one.
     *
     * Only called when [shouldReload] is true. Defaults to disabling and re-enabling.
     */
    protected open fun onReload(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        previous: ProvidedHolder,
        current: ProvidedHolder,
        compileData: T
    ) {
        onDisable(dispatcher, identifiers, previous)
        onEnable(dispatcher, config, identifiers, current, compileData)
    }

    /**
     * If the applied state of this permanent effect is still present, or null if it can't tell.
     *
     * Runs on every repair pass for every active effect, so it must be cheap. An effect reporting
     * false is re-applied; one returning null is only re-applied every `refresh.reload-interval`.
     */
    open fun isApplied(
        dispatcher: Dispatcher<*>,
        identifiers: Identifiers,
        holder: ProvidedHolder
    ): Boolean? = null

    /** The identifiers for one enabled element, unique to [discriminator]. */
    internal fun makeIdentifiers(discriminator: String): Identifiers =
        identifierFactory.makeIdentifiers(discriminator)

    /** Enables [element] with [identifiers], its config filled in for [holder]. */
    internal fun enableWith(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        element: ChainElement<T>,
        identifiers: Identifiers
    ) {
        onEnable(dispatcher, element.config.applyHolder(holder, dispatcher), identifiers, holder, element.compileData)
    }

    /** Disables the effect enabled with [identifiers]. */
    internal fun disableWith(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        identifiers: Identifiers
    ) {
        onDisable(dispatcher, identifiers, holder)
    }

    /**
     * Returns false if skipped because the effect must not be reloaded.
     */
    internal fun reloadWith(
        dispatcher: Dispatcher<*>,
        previous: ProvidedHolder,
        current: ProvidedHolder,
        element: ChainElement<T>,
        identifiers: Identifiers
    ): Boolean {
        if (!shouldReload) {
            return false
        }

        onReload(
            dispatcher,
            element.config.applyHolder(current, dispatcher),
            identifiers,
            previous,
            current,
            element.compileData
        )

        return true
    }

    /**
     * Apply again an effect whose applied state is gone, even if it must not be reloaded.
     */
    internal fun reapplyWith(
        dispatcher: Dispatcher<*>,
        previous: ProvidedHolder,
        current: ProvidedHolder,
        element: ChainElement<T>,
        identifiers: Identifiers
    ) {
        onDisable(dispatcher, identifiers, previous)
        enableWith(dispatcher, current, element, identifiers)
    }

    /**
     * Disable a permanent effect for a [dispatcher].
     */
    @Deprecated(
        "Permanent effects are enabled and disabled by eco's holder tracking. Calling this bypasses it with different identifiers, so a disable can miss what eco enabled.",
        level = DeprecationLevel.ERROR
    )
    fun disable(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        blockIndex: Int = 0,
        elementIndex: Int = 0,
        occurrence: Int = 0,
        isReload: Boolean = false
    ) {
        if (isReload && !shouldReload) {
            return
        }

        val identifiers = identifierFactory.makeIdentifiers(discriminator(holder, blockIndex, elementIndex, occurrence))

        onDisable(dispatcher, identifiers, holder)
    }

    /**
     * Handle the disabling of this permanent effect.
     */
    protected open fun onDisable(
        dispatcher: Dispatcher<*>,
        identifiers: Identifiers,
        holder: ProvidedHolder
    ) {
    }

    /**
     * Trigger the effect.
     *
     * Returns if the execution was successful. A [LinkageError] counts as a failure, as another version of
     * the plugin that the effect calls may have a different API.
     *
     * @param trigger The trigger.
     * @param config The config.
     */
    fun trigger(
        trigger: DispatchedTrigger,
        config: ChainElement<T>
    ): Boolean = try {
        onTrigger(
            config.config.inCurrentScope(),
            trigger.data.copy().apply { this.inheritedTriggerPlaceholders = trigger.rawPlaceholders },
            config.compileData
        )
    } catch (e: LinkageError) {
        plugin.logger.log(Level.WARNING, "Failed to trigger effect $id", e)
        false
    }

    /**
     * Handle triggering.
     *
     * Returns if the execution was successful.
     *
     * @param config The config of the effect being triggered.
     * @param data The trigger data.
     * @param compileData The compile data.
     */
    protected open fun onTrigger(
        config: Config,
        data: TriggerData,
        compileData: T
    ): Boolean = false

    /**
     * If the effect should trigger.
     */
    fun shouldTrigger(
        trigger: DispatchedTrigger,
        config: ChainElement<T>
    ): Boolean = shouldTrigger(config.config.inCurrentScope(), trigger.data, config.compileData)

    /**
     * If the effect should trigger, ran before effect arguments in order
     * to prevent unnecessary calculations.
     */
    protected open fun shouldTrigger(
        config: Config,
        data: TriggerData,
        compileData: T
    ): Boolean = true

    private var isListenerRegistered = false

    final override fun onRegister() {
        if (isListenerRegistered) return
        isListenerRegistered = true

        runWhenEnabled {
            plugin.eventManager.unregisterListener(this)
            plugin.eventManager.registerListener(this)
            postRegister()
        }
    }

    /**
     * Called after the effect is registered as a listener.
     */
    open fun postRegister() {
    }
}
