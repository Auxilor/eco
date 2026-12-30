package wiki.ecohub.rules.filter

import wiki.ecohub.rules.trigger.TriggerData

/**
 * A list of filters.
 */
class FilterList(
    filters: List<FilterBlock<*, *>>
) : List<FilterBlock<*, *>> by (filters.sortedBy { it.filter.runOrder.weight }) {
    /**
     * Check if every filter passes for trigger data.
     *
     * @param data The trigger data.
     * @return If all pass.
     */
    fun isMet(data: TriggerData) =
        this.all { it.isMet(data) }
}
