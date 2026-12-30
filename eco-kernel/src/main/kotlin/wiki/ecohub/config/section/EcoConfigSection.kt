package wiki.ecohub.config.section

import wiki.ecohub.config.ConfigType
import wiki.ecohub.ui.placeholder.InjectablePlaceholder

/**
 * A config section held in memory, built from a map of values.
 *
 * @param type The config type.
 * @param values The values.
 * @param injections The placeholders to inject.
 */
class EcoConfigSection(
    type: ConfigType,
    values: Map<String, Any?> = emptyMap(),
    injections: Map<String, InjectablePlaceholder> = emptyMap()
) : EcoConfig(type) {
    init {
        this.init(values, injections)
    }
}
