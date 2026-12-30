package wiki.ecohub.rules.argument

import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.rules.trigger.DispatchedTrigger

/**
 * A list of arguments.
 */
class EffectArgumentList(
    arguments: List<EffectArgumentBlock<*>>
) : List<EffectArgumentBlock<*>> by (arguments.sortedBy { it.argument.runOrder.weight }) {
    /**
     * Check every argument against a trigger.
     *
     * Arguments run in their run order. This only checks; it does not run the met or not-met
     * behaviour.
     *
     * @param element The element.
     * @param trigger The trigger.
     * @return Which arguments were met and which were not.
     */
    fun checkMet(element: ConfigurableElement, trigger: DispatchedTrigger): EffectArgumentResponse {
        if (isEmpty()) {
            return EffectArgumentResponse(true, emptyList(), emptyList())
        }

        val met = mutableListOf<EffectArgumentBlock<*>>()
        val notMet = mutableListOf<EffectArgumentBlock<*>>()

        for (argument in this) {
            val isMet = argument.isMet(element, trigger)

            if (isMet) {
                met += argument
            } else {
                notMet += argument
            }
        }

        return EffectArgumentResponse(
            notMet.isEmpty(),
            met,
            notMet
        )
    }
}
