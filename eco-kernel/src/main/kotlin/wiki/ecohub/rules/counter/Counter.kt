package wiki.ecohub.rules.counter

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.rules.argument.EffectArgumentList
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.trigger.PotentiallyTriggerable
import wiki.ecohub.rules.trigger.Trigger
import java.util.Objects
import java.util.UUID

/**
 * A trigger-driven counter that feeds values into a bound [Accumulator].
 *
 * Built by [Counters.compile].
 *
 * @property trigger The trigger that counts.
 * @property conditions The conditions that must be met.
 * @property filters The filters that must pass.
 * @property config The config of the counter.
 * @property arguments The arguments that must be met.
 * @property multiplierExpression The `multiplier` expression applied to the trigger value, or null.
 * @property valueExpression The `value` expression used instead of the trigger value, or null.
 */
class Counter internal constructor(
    val trigger: Trigger,
    val conditions: ConditionList,
    val filters: FilterList,
    override val config: Config,
    val arguments: EffectArgumentList,
    val multiplierExpression: String?,
    val valueExpression: String?
) : ConfigurableElement, PotentiallyTriggerable, Cloneable {
    override val uuid: UUID = UUID.randomUUID()

    /**
     * Bind this counter to an [accumulator].
     */
    fun bind(accumulator: Accumulator) {
        BoundCounters.bind(this, accumulator)
    }

    /**
     * Unbind this counter from all accumulators.
     */
    fun unbind() {
        BoundCounters.unbind(this)
    }

    override fun canBeTriggeredBy(trigger: Trigger) =
        this.trigger == trigger

    public override fun clone(): Counter {
        return Counter(
            trigger,
            conditions,
            filters,
            config.clone(),
            arguments,
            multiplierExpression,
            valueExpression
        )
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Counter) {
            return false
        }

        return other.uuid == this.uuid
    }

    override fun hashCode(): Int = Objects.hash(uuid)
}
