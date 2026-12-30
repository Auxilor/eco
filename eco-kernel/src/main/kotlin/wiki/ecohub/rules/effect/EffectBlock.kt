package wiki.ecohub.rules.effect

import wiki.ecohub.config.Config
import wiki.ecohub.rules.argument.EffectArgumentList
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.chain.ElementLike
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.mutator.MutatorList
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.PotentiallyTriggerable
import wiki.ecohub.rules.trigger.Trigger
import java.util.Objects
import java.util.UUID

/**
 * A compiled group of effects.
 */
class EffectBlock internal constructor(
    override val uuid: UUID,
    override val config: Config,
    /**
     * The effects in the block.
     */
    val effects: Chain,
    /**
     * The triggers that run the block; empty for permanent effects.
     */
    val triggers: Set<Trigger>,
    override val arguments: EffectArgumentList,
    override val conditions: ConditionList,
    override val mutators: MutatorList,
    override val filters: FilterList,
    override val shouldDelegateExecution: Boolean
) : ElementLike(), PotentiallyTriggerable {
    override val supportsDelay = effects.all { it.supportsDelay }

    /**
     * The total run order weight of the block's effects.
     */
    val weight = effects.weight

    /**
     * If this block holds permanent effects, i.e. it has no triggers.
     */
    internal val isPermanent: Boolean
        get() = triggers.isEmpty()

    /**
     * Enable the effects.
     */
    @Deprecated(
        "Permanent effects are enabled and disabled by eco's holder tracking. Calling this bypasses it with different identifiers, so a disable can miss what eco enabled.",
        level = DeprecationLevel.ERROR
    )
    @Suppress("DEPRECATION_ERROR")
    fun enable(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        occurrence: Int = 0,
        isReload: Boolean = false
    ) {
        val blockIndex = holder.holder.effects.indexOf(this)
        effects.forEachIndexed { elementIndex, element ->
            element.enable(dispatcher, holder, blockIndex, elementIndex, occurrence, isReload = isReload)
        }
    }

    /**
     * Disable the effects.
     */
    @Deprecated(
        "Permanent effects are enabled and disabled by eco's holder tracking. Calling this bypasses it with different identifiers, so a disable can miss what eco enabled.",
        level = DeprecationLevel.ERROR
    )
    @Suppress("DEPRECATION_ERROR")
    fun disable(
        dispatcher: Dispatcher<*>,
        holder: ProvidedHolder,
        occurrence: Int = 0,
        isReload: Boolean = false
    ) {
        val blockIndex = holder.holder.effects.indexOf(this)
        effects.forEachIndexed { elementIndex, element ->
            element.disable(dispatcher, holder, blockIndex, elementIndex, occurrence, isReload = isReload)
        }
    }

    /**
     * Trigger the block if it can be triggered by the trigger.
     *
     * @param trigger The trigger.
     */
    fun tryTrigger(trigger: DispatchedTrigger) {
        if (canBeTriggeredBy(trigger.trigger)) {
            trigger(trigger)
        }
    }

    override fun canBeTriggeredBy(trigger: Trigger) =
        trigger in triggers

    override fun doTrigger(trigger: DispatchedTrigger) =
        effects.trigger(trigger)

    override fun equals(other: Any?): Boolean {
        if (other !is EffectBlock) {
            return false
        }

        return this.uuid == other.uuid
    }

    override fun hashCode(): Int = Objects.hashCode(this.uuid)
}
