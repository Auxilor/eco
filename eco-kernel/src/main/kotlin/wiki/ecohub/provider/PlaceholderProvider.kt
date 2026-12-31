package wiki.ecohub.provider

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.BaseEcoPlugin

/**
 * Wrapper interface for placeholder providers.
 *
 * Implemented for placeholder providers such as PlaceholderAPI, so that eco can expose its own
 * placeholders to them and translate theirs in eco's config values.
 *
 * @see PlaceholderManager
 */
interface PlaceholderProvider : ServicedProvider<PlaceholderProvider> {
    /**
     * Register the integration with the specified plugin.
     * Not to be confused with internal registration in [ExternalPlaceholderService.registerProvider].
     */
    fun registerIntegration()

    /**
     * Translate all the placeholders in a string with respect to a player.
     *
     * @param text   The text to translate.
     * @param player The player to translate with respect to.
     * @return The string, translated.
     */
    fun translate(
        text: String,
        player: Player?
    ): String

    /**
     * Translate the placeholders in a string without a player, keeping the ones with an empty value.
     *
     * Placeholders that need a player are often empty without one, so they are kept for when the player is known.
     *
     * Translates every placeholder unless overridden.
     *
     * @param text The text to translate.
     * @return The string, translated.
     */
    fun translateKeepingEmpty(text: String): String = translate(text, null)

    /**
     * Find all placeholders in a given text.
     *
     * Returns an empty list unless overridden.
     *
     * @param text The text.
     * @return The placeholders, including their surrounding delimiters.
     */
    fun findPlaceholdersIn(text: String): List<String> = ArrayList()

    override val service get() = ExternalPlaceholderService

    override fun onLoad(plugin: BaseEcoPlugin) {
        this.registerIntegration()
        super.onLoad(plugin)
    }
}
