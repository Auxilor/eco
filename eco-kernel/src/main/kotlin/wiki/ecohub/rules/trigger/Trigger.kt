package wiki.ecohub.rules.trigger

import org.bukkit.Bukkit
import org.bukkit.entity.Entity
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.Listener
import wiki.ecohub.core.dispatchedTriggerFactory
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.startup.FoliaSupport
import wiki.ecohub.core.registry.Aliased
import wiki.ecohub.core.runWhenEnabled
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.game.world.runOwned
import wiki.ecohub.rules.counter.BoundCounters
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderStates
import wiki.ecohub.rules.holder.ProvidedEffectBlock
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.generatePlaceholders
import wiki.ecohub.rules.holder.holders
import wiki.ecohub.rules.holder.metBlocks
import wiki.ecohub.rules.holder.providedActiveEffects

/**
 * A trigger: an event that runs the effect blocks listing it, and any counters bound to it.
 *
 * Triggers are event listeners once enabled.
 *
 * @property id The trigger ID.
 */
abstract class Trigger(
    override val id: String
) : Listener, Aliased {
    /**
     * The TriggerData parameters that are sent.
     */
    abstract val parameters: Set<TriggerParameter>

    /**
     * Human-readable description of when this trigger fires, shown on the wiki.
     */
    open val description: String = ""

    /**
     * Category tags for grouping and filtering on the wiki, e.g. "combat", "movement".
     */
    open val categories: Set<String> = emptySet()

    /**
     * Additional notes, warnings, or constraints shown on the wiki.
     */
    open val additionalInfo: List<String> = emptyList()

    /**
     * Per-parameter descriptions giving context specific to this trigger.
     * Describes what each TriggerParameter value represents when this trigger fires,
     * e.g. what VICTIM or VALUE actually contains for this specific event.
     */
    open val parameterDescriptions: Map<TriggerParameter, String> = emptyMap()

    /**
     * Alternative IDs that resolve to this trigger, such as IDs it was previously known by.
     */
    override val aliases: Set<String> = emptySet()

    /**
     * The config option that must be enabled for this trigger to be used, or null if it is
     * always available.
     */
    open val option: TriggerOption? = null

    /**
     * Whether this trigger is enabled.
     */
    @Volatile
    open var isEnabled: Boolean = false
        protected set

    /**
     * If the listener is registered.
     */
    @Volatile
    private var isListenerRegistered = false

    /**
     * If another trigger with the same ID has taken over from this one, so it can no longer be
     * enabled. Both listeners are equal, so enabling this one would unregister the other.
     */
    @Volatile
    internal var isReplaced = false
        private set

    /**
     * The cached hashcode.
     */
    private val hashCode by lazy {
        id.hashCode()
    }

    /**
     * Enable the trigger, unless another trigger with the same ID has replaced it.
     */
    fun enable() {
        if (isReplaced) {
            return
        }

        isEnabled = true

        if (!this.isListenerRegistered) {
            this.isListenerRegistered = true
            runWhenEnabled {
                if (isEnabled) {
                    plugin.eventManager.unregisterListener(this)
                    plugin.eventManager.registerListener(this)
                    postRegister()
                }
            }
        }
    }

    /**
     * Stop listening for good, as another trigger with the same ID takes over.
     */
    internal fun replace() {
        isReplaced = true
        isEnabled = false

        if (isListenerRegistered) {
            isListenerRegistered = false
            plugin.eventManager.unregisterListener(this)
        }
    }

    /**
     * Allow this trigger to be enabled again, as it is now the one registered for its ID.
     */
    internal fun restore() {
        isReplaced = false
    }


    /**
     * Dispatch the trigger.
     */
    fun dispatch(
        dispatcher: Dispatcher<*>,
        data: TriggerData,
        forceHolders: Collection<ProvidedHolder>? = null,
        allowDuplicates: Boolean = false
    ) {
        if (option?.isEnabled == false) {
            return
        }

        if (!dispatcher.isReachable() && data.event != null) {
            FoliaSupport.isUnsupported("Triggers editing an event for a dispatcher in another region")
        }

        dispatcher.runOwned {
            dispatchOnEffects(
                dispatcher,
                data,
                forceHolders?.let { getProvidedActiveEffects(it, dispatcher) } ?: activeEffectsOf(dispatcher),
                allowDuplicates
            )
        }
    }

    /** Locations and other things that are not entities have no stored effects, so theirs are looked up. */
    private fun activeEffectsOf(dispatcher: Dispatcher<*>): List<ProvidedEffectBlock> {
        val isStored = dispatcher.dispatcher is Entity || HolderStates.stateOf(dispatcher.uuid) != null

        return if (isStored) {
            dispatcher.providedActiveEffects
        } else {
            getProvidedActiveEffects(dispatcher.holders, dispatcher)
        }
    }

    /**
     * Dispatch the trigger on a collection of [ProvidedEffectBlock]s.
     *
     * Implementation notes:
     * - `val dispatch = dispatchedTriggerFactory.create(dispatcher, this, data,...`: Do this first to filter disabled triggers
     * - `if (triggerableEffects.isEmpty() && !BoundCounters.anyCanBeTriggeredBy...`: Prevent dispatching useless triggers
     * - `dispatch.generatePlaceholders()`: Only dispatch placeholders after we know we're going to dispatch
     * - `val holderDispatches = mutableMapOf<ProvidedHolder, DispatchedTrigger>...`: Only calculate placeholders once per holder
     * - `if (isStoppedBy(data.event))`: Fixes cancel_event not working
     *   alt_click triggers are special and should be allowed to trigger even if the event is cancelled
     *   Otherwise, clicking the air will not trigger the alt_click trigger
     */
    private fun dispatchOnEffects(
        dispatcher: Dispatcher<*>,
        data: TriggerData,
        effects: List<ProvidedEffectBlock>,
        allowDuplicates: Boolean = false
    ) {
        val dispatch = dispatchedTriggerFactory.create(dispatcher, this, data, allowDuplicates) ?: return

        val triggerableEffects = effects.filter { it.effect.canBeTriggeredBy(this) }

        if (triggerableEffects.isEmpty() && !BoundCounters.anyCanBeTriggeredBy(this)) {
            return
        }

        dispatch.generatePlaceholders()

        val dispatchEvent = TriggerDispatchEvent(dispatcher, dispatch)
        Bukkit.getPluginManager().callEvent(dispatchEvent)

        if (dispatchEvent.isCancelled) {
            return
        }

        val holderDispatches = mutableMapOf<ProvidedHolder, DispatchedTrigger>()

        for ((_, holder) in triggerableEffects) {
            val withHolder = dispatch.data.copy().apply {
                this.holder = holder
            }

            val dispatchWithHolder = DispatchedTrigger(dispatcher, this, withHolder).inheritPlaceholders(dispatch)

            dispatchWithHolder.addPlaceholders(holder.generatePlaceholders(dispatcher))

            holderDispatches[holder] = dispatchWithHolder
        }

        for ((block, holder) in triggerableEffects) {
            if (isStoppedBy(data.event)) {
                break
            }

            holderDispatches[holder]?.let { block.tryTrigger(it) }
        }

        for (binding in BoundCounters.bindingsFor(this)) {
            binding.accept(dispatch)
        }
    }

    private fun isStoppedBy(event: Event?): Boolean =
        event is Cancellable && event.isCancelled && this !is TriggerAltClick

    /**
     * Called after the trigger is first enabled and registered as a listener.
     */
    open fun postRegister() {
    }

    override fun getID() = id

    override fun equals(other: Any?): Boolean = other is Trigger && other.id == this.id

    override fun hashCode(): Int = hashCode

    /**
     * Get active effects for [dispatcher] from [holders], mapped to the holder that has provided them.
     */
    private fun getProvidedActiveEffects(
        holders: Collection<ProvidedHolder>,
        dispatcher: Dispatcher<*>
    ): List<ProvidedEffectBlock> {
        val blocks = mutableListOf<ProvidedEffectBlock>()

        for (holder in holders) {
            val met = holder.metBlocks(dispatcher)

            holder.holder.effects.forEachIndexed { blockIndex, block ->
                if (met[blockIndex] && block.effects.any { !HolderStates.isUnloaded(it.effect) }) {
                    blocks += ProvidedEffectBlock(block, holder)
                }
            }
        }

        return blocks.sorted()
    }
}
