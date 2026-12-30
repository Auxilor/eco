package wiki.ecohub.rules.trigger

import java.util.concurrent.CopyOnWriteArrayList

/**
 * Every [TriggerOption], reloaded together with eco's config.yml.
 */
object TriggerOptions {
    private val options = CopyOnWriteArrayList<TriggerOption>()

    /**
     * Create a [TriggerOption] for the boolean at [path] in eco's config.yml.
     */
    fun create(path: String): TriggerOption {
        val option = TriggerOption(path)
        option.reload()
        options += option
        return option
    }

    /**
     * Read every option from config.yml again.
     */
    fun reload() {
        for (option in options) {
            option.reload()
        }
    }
}
