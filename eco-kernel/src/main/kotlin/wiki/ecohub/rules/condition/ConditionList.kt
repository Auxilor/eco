package wiki.ecohub.rules.condition

import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.applyHolder
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.ui.text.formatEco

/**
 * A list of conditions.
 */
class ConditionList(
    conditions: List<ConditionBlock<*>>
) : List<ConditionBlock<*>> by conditions {
    /**
     * Get if all conditions are met.
     */
    fun areMet(dispatcher: Dispatcher<*>, holder: ProvidedHolder): Boolean =
        this.all { it.isMet(dispatcher, holder) }

    /**
     * Get if all conditions are met, triggering effects if not.
     */
    fun areMetAndTrigger(trigger: DispatchedTrigger): Boolean =
        filterNot { it.isMet(trigger.dispatcher, trigger.data.holder) }
            .let { notMet ->
                if (notMet.isEmpty()) {
                    return true
                }

                notMet.forEach { it.notMetEffects?.trigger(trigger) }
                return false
            }

    /**
     * Get if any conditions are not met and should be shown.
     */
    fun isShowingAnyNotMet(dispatcher: Dispatcher<*>, holder: ProvidedHolder): Boolean =
        this.any { it.showNotMet && !it.isMet(dispatcher, holder) }

    /**
     * Get all not met lines.
     */
    fun getNotMetLines(dispatcher: Dispatcher<*>, holder: ProvidedHolder): List<String> {
        val lines = mutableListOf<String>()

        for (block in this) {
            if (block.notMetLines.isEmpty() || block.isMet(dispatcher, holder)) {
                continue
            }

            val conditionLines = block.notMetLines
            val context = block.config.applyHolder(holder, dispatcher).toPlaceholderContext()

            lines += conditionLines.map {
                it.formatEco(context)
            }
        }

        return lines
    }
}

/**
 * Create an empty [ConditionList].
 */
fun emptyConditionList() = ConditionList(emptyList())
