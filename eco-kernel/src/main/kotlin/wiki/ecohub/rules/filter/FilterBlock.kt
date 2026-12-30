package wiki.ecohub.rules.filter

import wiki.ecohub.config.Config
import wiki.ecohub.config.file.DynamicConfigs
import wiki.ecohub.core.registry.Compiled
import wiki.ecohub.rules.trigger.TriggerData

/**
 * A single filter config block.
 */
class FilterBlock<T, V> internal constructor(
    /**
     * The filter.
     */
    val filter: Filter<T, V>,
    override val config: Config,
    override val compileData: T,
    /**
     * If the result is inverted, from a `not_` key.
     */
    val isInverted: Boolean,
    /**
     * The filter key, without any `not_` prefix.
     */
    val key: String
) : Compiled<T> {
    private val configKey: String
        get() = if (isInverted) "not_$key" else key

    private class Constant<V>(val value: V)

    // Read once if it cannot change between triggers: no placeholders and no random.
    private val constant: Constant<V>? by lazy(LazyThreadSafetyMode.PUBLICATION) {
        if (filter.isValueCacheable && !DynamicConfigs.isDynamicValue(config[configKey])) {
            Constant(filter.getValue(config, null, configKey))
        } else {
            null
        }
    }

    /**
     * The config value for a trigger, cached when it is constant.
     */
    internal fun valueFor(data: TriggerData): V {
        val cached = constant
        return if (cached != null) cached.value else filter.getValue(config, data, configKey)
    }

    /**
     * Check if the filter passes for trigger data.
     *
     * @param data The trigger data.
     * @return If it passes.
     */
    fun isMet(data: TriggerData) =
        filter.isMet(data, this)
}
