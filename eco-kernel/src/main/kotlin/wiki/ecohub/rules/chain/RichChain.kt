package wiki.ecohub.rules.chain

import wiki.ecohub.config.Config
import wiki.ecohub.rules.argument.EffectArgumentList
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.mutator.MutatorList
import wiki.ecohub.rules.trigger.DispatchedTrigger
import java.util.Objects
import java.util.UUID

/**
 * A rich chain, used in nested chains.
 */
class RichChain internal constructor(
    override val uuid: UUID,
    override val config: Config,
    /**
     * The chain to run.
     */
    val effects: Chain,
    override val arguments: EffectArgumentList,
    override val conditions: ConditionList,
    override val mutators: MutatorList,
    override val filters: FilterList
) : ElementLike() {
    override val shouldDelegateExecution = false

    override val supportsDelay = effects.all { it.supportsDelay }

    override fun doTrigger(trigger: DispatchedTrigger) =
        effects.trigger(trigger)

    override fun equals(other: Any?): Boolean {
        if (other !is RichChain) {
            return false
        }

        return this.uuid == other.uuid
    }

    override fun hashCode(): Int = Objects.hashCode(this.uuid)
}
