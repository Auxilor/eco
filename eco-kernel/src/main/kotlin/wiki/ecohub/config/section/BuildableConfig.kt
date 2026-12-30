package wiki.ecohub.config.section

/**
 * Builder for configs to create them programmatically.
 *
 * Create a new empty config builder.
 */
open class BuildableConfig : GenericConfig() {
    /**
     * Add to the config builder.
     *
     * @param path The path.
     * @param obj  The object.
     * @return The builder.
     */
    open fun add(
        path: String,
        obj: Any?
    ): BuildableConfig {
        set(path, obj)
        return this
    }
}
