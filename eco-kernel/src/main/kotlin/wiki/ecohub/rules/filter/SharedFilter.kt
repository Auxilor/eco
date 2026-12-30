package wiki.ecohub.rules.filter

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Filters of different plugins with the same ID, such as `skill` of EcoSkills and mcMMO.
 *
 * It passes when all of them pass. A filter passes on events that are not its own, so each one
 * decides about the events of its own plugin. The value read from config is the config key.
 *
 * @property filters The filters, in the order they were registered.
 */
internal class SharedFilter(
    val filters: List<Filter<*, *>>
) : Filter<List<FilterBlock<*, *>>, String>(filters.first().id) {
    override val aliases: Set<String> = filters.flatMap { it.aliases }.toSet()

    override val valueType: ArgType = filters.first().valueType

    override fun getValue(config: Config, data: TriggerData?, key: String): String = key

    override fun makeCompileData(config: Config, context: ViolationContext, values: String): List<FilterBlock<*, *>> =
        filters.mapNotNull { Filters.makeBlock(it, config, values, context) }

    override fun isMet(data: TriggerData, value: String, compileData: List<FilterBlock<*, *>>): Boolean =
        compileData.all { it.isMet(data) != it.isInverted }

    /**
     * Static members of [SharedFilter].
     */
    companion object {
        /**
         * Get what to register for [added] when [current] has its ID: both if they come from different
         * plugins, otherwise only [added].
         *
         * @param current The filter that is registered.
         * @param added The new filter.
         * @return The filter to register.
         */
        fun combine(current: Filter<*, *>, added: Filter<*, *>): Filter<*, *> {
            val registered = if (current is SharedFilter) current.filters else listOf(current)
            val others = registered.filter { it.javaClass.classLoader !== added.javaClass.classLoader }

            return if (others.isEmpty()) added else SharedFilter(others + added)
        }
    }
}
