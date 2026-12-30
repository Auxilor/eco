package wiki.ecohub.ui.placeholder

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.type.SimpleInjectablePlaceholder
import java.util.regex.Pattern

private val globalPlaceholders = setOf<Placeholder>(
    object : SimpleInjectablePlaceholder("player") {
        override fun getValue(args: String, context: PlaceholderContext): String? = context.player?.name
    },
)

/**
 * A lookup of the placeholder that matches some arguments, used as a cache key.
 *
 * @property args The placeholder arguments, without percent signs.
 * @property plugin The plugin to look in first, or null for none.
 * @param injections The injected placeholders to look in, or null for none.
 */
data class PlaceholderLookup(
    val args: String,
    val plugin: EcoPlugin?,
    private val injections: Collection<InjectablePlaceholder>?
) {
    /**
     * Find the placeholder that matches the arguments.
     *
     * Looks in the plugin's registered placeholders, then the injections, then the global placeholders such as `player`.
     *
     * @return The placeholder, or null if none matches.
     */
    fun findMatchingPlaceholder(): Placeholder? {
        if (plugin != null) {
            val direct = PlaceholderManager.getRegisteredPlaceholder(plugin, args)
            if (direct != null) {
                return direct
            }
        }

        if (injections != null) {
            for (placeholder in injections) {
                if (placeholder.matches(args)) {
                    return placeholder
                }
            }
        }

        for (placeholder in globalPlaceholders) {
            if (placeholder.matches(args)) {
                return placeholder
            }
        }

        return null
    }

    /**
     * Static members of [PlaceholderLookup].
     */
    companion object {
        private fun Placeholder.matches(args: String): Boolean {
            val pattern = this.getPattern()
            val patternFlags = pattern.flags()
            val isLiteral = Pattern.LITERAL and patternFlags != 0

            return if (isLiteral) args == pattern.pattern() else pattern.matcher(args).matches()
        }
    }
}
