@file:Suppress("DEPRECATION")

package wiki.ecohub.rules.filter

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ConfigWarning
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.AliasedRegistry
import wiki.ecohub.core.stdlib.deprecationMessage
import wiki.ecohub.rules.DisabledComponents

/**
 * The registry of filters, which also compiles `filters` sections.
 */
object Filters : AliasedRegistry<Filter<*, *>>() {
    /**
     * Register a new filter. If a filter of another plugin has the same ID, both are kept, and both
     * have to pass.
     *
     * @param element The filter to register.
     * @return The filter that was passed in.
     */
    override fun register(element: Filter<*, *>): Filter<*, *> {
        val current = values().firstOrNull { it.id == element.id }
        super.register(if (current == null) element else SharedFilter.combine(current = current, added = element))
        return element
    }

    /**
     * Compile a [config] into a FilterList a given [context].
     */
    fun compile(config: Config, context: ViolationContext): FilterList =
        FilterList(config.getKeys(false).mapNotNull { compileBlock(it, config, context) })

    private fun compileBlock(key: String, config: Config, context: ViolationContext): FilterBlock<*, *>? {
        val id = key.removePrefix("not_")

        val filter = get(id)

        if (filter == null) {
            context.log(
                ConfigViolation(
                    param = key,
                    message = DisabledComponents.message("Filter", id) ?: "Invalid filter ID specified: $id!"
                )
            )
            return null
        }

        return makeBlock(filter, config, key, context)
    }

    /**
     * Compile [filter] with its value at [configKey], which starts with `not_` if it is inverted.
     *
     * @param T The compile data type.
     * @param V The type of the value read from config.
     * @param filter The filter.
     * @param config The `filters` section.
     * @param configKey The key in the section.
     * @param context The context to log violations for.
     * @return The compiled filter, or null if its config is invalid.
     */
    internal fun <T, V> makeBlock(
        filter: Filter<T, V>,
        config: Config,
        configKey: String,
        context: ViolationContext
    ): FilterBlock<T, V>? {
        if (filter.deprecationMessage != null) {
            context.log(
                ConfigWarning(
                    param = filter.id,
                    message = "Filter ${filter.id} is deprecated: ${filter.deprecationMessage.orEmpty()}. It will be removed in the future."
                )
            )
        }

        if (!filter.checkConfig(config, context)) {
            return null
        }

        val compileData = filter.makeCompileData(config, context, filter.getValue(config, null, configKey))
        return FilterBlock(
            filter,
            config,
            compileData,
            isInverted = configKey.startsWith("not_"),
            key = configKey.removePrefix("not_")
        )
    }
}
