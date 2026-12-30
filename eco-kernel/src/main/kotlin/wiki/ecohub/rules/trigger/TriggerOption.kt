package wiki.ecohub.rules.trigger

import wiki.ecohub.core.plugin

/**
 * A boolean in eco's config.yml that must be enabled for the triggers using it to
 * be listened to. Created with [TriggerOptions.create].
 *
 * The value is cached on reload, so checking [isEnabled] never reads the config.
 */
class TriggerOption internal constructor(
    /**
     * The path of the boolean in config.yml.
     */
    val path: String
) {
    /**
     * If the option is enabled.
     */
    @Volatile
    var isEnabled: Boolean = false
        private set

    /**
     * Read the option from config.yml again.
     */
    fun reload() {
        isEnabled = plugin.configYml.getBool(path)
    }
}
