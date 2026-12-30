package wiki.ecohub.provider

import org.bukkit.entity.Player

/**
 * Queries [PlaceholderProvider]s.
 */
object ExternalPlaceholderService : ExternalProviderService<PlaceholderProvider>() {
    /**
     * Hook every provider into its placeholder plugin.
     */
    fun registerIntegrations() {
        providers.forEachSafely { it.registerIntegration() }
    }

    /**
     * Translate text through every provider in turn.
     *
     * @param text   The text.
     * @param player The player, or null for none.
     * @return The translated text.
     */
    fun translate(text: String, player: Player?): String {
        var result = text
        providers.forEachSafely { result = it.translate(result, player) }
        return result
    }

    /**
     * Find the placeholders that any provider recognises in text.
     *
     * @param text The text.
     * @return The placeholders, without duplicates.
     */
    fun findPlaceholdersIn(text: String): List<String> {
        val found = HashSet<String>()
        providers.forEachSafely { found.addAll(it.findPlaceholdersIn(text)) }
        return ArrayList(found)
    }
}
