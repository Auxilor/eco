package wiki.ecohub.rules.effect

import wiki.ecohub.rules.argument.EffectArgumentList
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.filter.FilterList
import wiki.ecohub.rules.mutator.MutatorList

/**
 * EffectContext exists in order to abstract out some compile logic between
 * element compilation and rich chain compilation.
 */
@ConsistentCopyVisibility
data class EffectContext internal constructor(
    /**
     * The arguments.
     */
    val arguments: EffectArgumentList,
    /**
     * The conditions.
     */
    val conditions: ConditionList,
    /**
     * The mutators.
     */
    val mutators: MutatorList,
    /**
     * The filters.
     */
    val filters: FilterList
)
