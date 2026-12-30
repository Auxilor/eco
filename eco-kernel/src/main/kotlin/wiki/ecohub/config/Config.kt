package wiki.ecohub.config

import wiki.ecohub.config.section.BuildableConfig
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderInjectable

/**
 * All configs implement this interface.
 *
 * Contains all methods that must exist for every [ConfigType], i.e. yaml, json, and toml.
 */
@Suppress("unused")
interface Config :
    Cloneable,
    PlaceholderInjectable,
    ConfigSections,
    ConfigSwitches,
    ConfigStringLists,
    ConfigExpressions {
    /**
     * Clone the config.
     *
     * @return The clone.
     */
    public override fun clone(): Config

    override fun addInjectablePlaceholder(placeholders: Iterable<@JvmSuppressWildcards InjectablePlaceholder>) {
    }

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> = emptyList()

    override fun clearInjectedPlaceholders() {
    }

    /**
     * Static members of [Config].
     */
    companion object {
        /**
         * Create a new config builder.
         *
         * @return The builder.
         */
        @JvmStatic
        fun builder(): BuildableConfig = BuildableConfig()
    }
}
