package wiki.ecohub.rules.trigger.placeholder

import wiki.ecohub.core.registry.Registry

/**
 * The registry of trigger placeholders.
 */
object TriggerPlaceholders : Registry<TriggerPlaceholder>() {
    init {
        register(TriggerPlaceholderAltValue)
        register(TriggerPlaceholderValue)
    }
}
