package wiki.ecohub.modules.progression.item

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.toNumeral
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import java.util.regex.Pattern

/**
 * Base for `%item_<category>_<type>%` placeholders that read a value from the item in the context.
 *
 * Adding `_numeral` to the end shows the value as a roman numeral, and an endless value is shown as the lang.yml `infinity` string.
 *
 * @param plugin The plugin that owns the placeholder.
 * @param category The category word in the placeholder.
 */
abstract class ItemPointPlaceholder(
    private val plugin: EcoPlugin,
    category: String
) : RegistrablePlaceholder {
    private val pattern = Regex("item_${category}_[a-zA-Z0-9_-]+").toPattern()
    private val prefix = "item_${category}_"

    override fun getValue(args: String, context: PlaceholderContext): String? {
        val isNumeral = args.endsWith("_numeral")
        val pointName = args.removePrefix(prefix).removeSuffix("_numeral")

        return getValue(context, pointName)?.let { value ->
            if (value is Double && value.isInfinite()) {
                return plugin.langYml.getString("infinity")
            }

            if (isNumeral) {
                value.toNiceString().toIntOrNull()?.toNumeral()
            } else {
                value.toNiceString()
            }
        }
    }

    override fun getPattern(): Pattern = pattern

    override fun getPlugin(): EcoPlugin = plugin

    /**
     * Get the value for a type.
     *
     * @param context The placeholder context, holding the item.
     * @param type The type, the part of the placeholder after the category.
     * @return The value, or null if there is none.
     */
    abstract fun getValue(context: PlaceholderContext, type: String): Any?
}
