package wiki.ecohub.rules.effect

import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * A list of effect groups.
 */
class EffectList(
    effects: List<EffectBlock>
) : List<EffectBlock> by (effects.sortedBy { it.weight }) {
    /**
     * Trigger every block that can be triggered by the trigger.
     *
     * @param trigger The trigger.
     */
    fun trigger(trigger: DispatchedTrigger) {
        this.forEach { it.trigger(trigger) }
    }
}

/**
 * Create an empty [EffectList].
 */
fun emptyEffectList() = EffectList(emptyList())
