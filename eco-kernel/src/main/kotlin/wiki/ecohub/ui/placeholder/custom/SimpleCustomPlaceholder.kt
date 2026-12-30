package wiki.ecohub.ui.placeholder.custom

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.placeholder.type.SimplePlaceholder

/**
 * A custom placeholder with a single value.
 *
 * @param id The placeholder ID.
 * @property expression The value, evaluated as math if it is a number expression.
 * @param plugin The plugin.
 */
class SimpleCustomPlaceholder(
    id: String,
    val expression: String,
    plugin: EcoPlugin
) : CustomPlaceholder(id) {
    override val placeholder: RegistrablePlaceholder = object : SimplePlaceholder(plugin, id) {
        override fun getValue(args: String, ctx: PlaceholderContext): String = parseValue(expression, ctx)
    }
}
