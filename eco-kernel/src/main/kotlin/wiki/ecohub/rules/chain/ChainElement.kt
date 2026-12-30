package wiki.ecohub.rules.chain

import org.bukkit.Bukkit
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.Compiled
import wiki.ecohub.math.weight.Weighted
import wiki.ecohub.rules.argument.EffectArgumentList
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.EffectDisableEvent
import wiki.ecohub.rules.effect.EffectEnableEvent
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.InjectionScope
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.mutator.MutatorList
import wiki.ecohub.rules.trigger.DispatchedTrigger
import java.util.UUID

/**
 * A single effect config block.
 */
class ChainElement<T> internal constructor(
    /**
     * The effect.
     */
    val effect: Effect<T>,
    override val config: Config,
    private val elementConfig: Config,
    override val compileData: T,
    override val arguments: EffectArgumentList,
    override val conditions: ConditionList,
    override val mutators: MutatorList,
    override val filters: FilterList,
    override val weight: Double,
    forceRunOrder: RunOrder?
) : ElementLike(), Compiled<T>, Weighted {
    override val uuid: UUID = UUID.randomUUID()
    override val supportsDelay = effect.supportsDelay

    /**
     * The run order, from config if forced, otherwise the effect's own.
     */
    val runOrder = forceRunOrder ?: effect.runOrder

    /**
     * Get the weight for random chains.
     *
     * Reads `weight` as an expression with the trigger's placeholders, falling back to the compiled
     * weight if it is absent or fails to evaluate.
     *
     * @param trigger The trigger.
     * @return The weight.
     */
    fun getWeight(trigger: DispatchedTrigger): Double {
        if (!elementConfig.has("weight")) {
            return weight
        }

        return InjectionScope.open {
            elementConfig.addInjectablePlaceholder(trigger.placeholders)

            runCatching {
                elementConfig.getDoubleFromExpression("weight", trigger.data)
            }.getOrDefault(weight)
        }
    }

    /**
     * Enable the permanent effect and call an [EffectEnableEvent] unless reloading.
     *
     * @param dispatcher The dispatcher.
     * @param holder The holder.
     * @param blockIndex The block index.
     * @param elementIndex The element index.
     * @param occurrence The occurrence.
     * @param isReload If this is part of a reload.
     */
    @Deprecated(
        "Permanent effects are enabled and disabled by eco's holder tracking. Calling this bypasses it with different identifiers, so a disable can miss what eco enabled.",
        level = DeprecationLevel.ERROR
    )
    @Suppress("DEPRECATION_ERROR")
    fun enable(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        blockIndex: Int = 0,
        elementIndex: Int = 0,
        occurrence: Int = 0,
        isReload: Boolean = false
    ) {
        if (!isReload) {
            Bukkit.getPluginManager().callEvent(EffectEnableEvent(dispatcher, effect, holder))
        }

        effect.enable(dispatcher, holder, this, blockIndex, elementIndex, occurrence, isReload = isReload)
    }

    /**
     * Disable the permanent effect and call an [EffectDisableEvent] unless reloading.
     *
     * @param dispatcher The dispatcher.
     * @param holder The holder.
     * @param blockIndex The block index.
     * @param elementIndex The element index.
     * @param occurrence The occurrence.
     * @param isReload If this is part of a reload.
     */
    @Deprecated(
        "Permanent effects are enabled and disabled by eco's holder tracking. Calling this bypasses it with different identifiers, so a disable can miss what eco enabled.",
        level = DeprecationLevel.ERROR
    )
    @Suppress("DEPRECATION_ERROR")
    fun disable(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        blockIndex: Int = 0,
        elementIndex: Int = 0,
        occurrence: Int = 0,
        isReload: Boolean = false
    ) {
        if (!isReload) {
            Bukkit.getPluginManager().callEvent(EffectDisableEvent(dispatcher, effect, holder))
        }

        effect.disable(dispatcher, holder, blockIndex, elementIndex, occurrence, isReload = isReload)
    }

    /** Enables the permanent effect with [identifiers] and calls an [EffectEnableEvent]. */
    internal fun enableActive(dispatcher: Dispatcher<*>, holder: ProvidedHolder, identifiers: Identifiers) {
        Bukkit.getPluginManager().callEvent(EffectEnableEvent(dispatcher, effect, holder))
        effect.enableWith(dispatcher, holder, this, identifiers)
    }

    /** Disables the permanent effect with [identifiers] and calls an [EffectDisableEvent]. */
    internal fun disableActive(dispatcher: Dispatcher<*>, holder: ProvidedHolder, identifiers: Identifiers) {
        Bukkit.getPluginManager().callEvent(EffectDisableEvent(dispatcher, effect, holder))
        effect.disableWith(dispatcher, holder, identifiers)
    }

    /**
     * Reloads the permanent effect from [previous] to [current].
     *
     * @return False if skipped because the effect must not be reloaded.
     */
    internal fun reloadActive(
        dispatcher: Dispatcher<*>,
        previous: ProvidedHolder,
        current: ProvidedHolder,
        identifiers: Identifiers
    ): Boolean = effect.reloadWith(dispatcher, previous, current, this, identifiers)

    /** Applies the permanent effect again when its applied state is gone, even if it must not be reloaded. */
    internal fun reapplyActive(
        dispatcher: Dispatcher<*>,
        previous: ProvidedHolder,
        current: ProvidedHolder,
        identifiers: Identifiers
    ) = effect.reapplyWith(dispatcher, previous, current, this, identifiers)

    override fun doTrigger(trigger: DispatchedTrigger) =
        effect.trigger(trigger, this)

    override fun shouldTrigger(trigger: DispatchedTrigger): Boolean =
        effect.shouldTrigger(trigger, this)
}
