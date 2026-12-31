package wiki.ecohub.config.lang

import wiki.ecohub.config.file.BaseConfig
import wiki.ecohub.config.lang.LangYml.Companion.KEY_MESSAGES
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.ExternalPlaceholderService
import wiki.ecohub.ui.text.StringUtils

/** Messages are sent as they are, so placeholders that were kept because their value is empty are removed. */
private fun String.withoutEmptyPlaceholders(): String = ExternalPlaceholderService.translate(this, null)

/**
 * Default plugin lang.yml.
 *
 * Create a new lang.yml.
 *
 * Loads lang/&lt;language&gt;.yml, where the language is set in eco's config.yml, falling back
 * to english if the plugin doesn't have it. Unused keys are never removed on update, so custom
 * messages are preserved.
 *
 * @param plugin The plugin.
 */
open class LangYml(plugin: EcoPlugin) : BaseConfig(Eco.get().createLangConfig(plugin)) {
    /**
     * lang.yml requires certain keys to be present.
     *
     * If the lang.yml does not contain these keys, it is considered to be
     * invalid and thus will show a warning in console.
     *
     * @return If valid.
     */
    open fun isValid(): Boolean {
        for (key in listOf(KEY_MESSAGES, KEY_PREFIX, KEY_NO_PERMISSION, KEY_NOT_PLAYER)) {
            if (!this.has(key)) {
                return false
            }
        }

        return true
    }

    /**
     * Get the prefix for messages in chat.
     *
     * @return The prefix.
     */
    open fun getPrefix(): String = getFormattedString(KEY_PREFIX).withoutEmptyPlaceholders()

    /**
     * Get the no permission message.
     *
     * @return The message, with the prefix prepended.
     */
    open fun getNoPermission(): String = getPrefix() + getFormattedString(KEY_NO_PERMISSION).withoutEmptyPlaceholders()

    /**
     * Get a chat message, relative to [KEY_MESSAGES].
     *
     * @param message The key of the message.
     * @return The message, with the prefix prepended.
     */
    open fun getMessage(message: String): String = getMessage(message, StringUtils.FormatOption.WITH_PLACEHOLDERS)

    /**
     * Get a chat message, relative to [KEY_MESSAGES].
     *
     * @param message The key of the message.
     * @param option  The format option.
     * @return The message, with the prefix prepended.
     */
    open fun getMessage(
        message: String,
        option: StringUtils.FormatOption
    ): String = getPrefix() + if (option == StringUtils.FormatOption.WITH_PLACEHOLDERS) {
        getFormattedString("$KEY_MESSAGES.$message").withoutEmptyPlaceholders()
    } else {
        this.getFormattedString("$KEY_MESSAGES.$message", option)
    }

    /**
     * Static members of [LangYml].
     */
    companion object {
        /**
         * The messages key.
         */
        const val KEY_MESSAGES = "messages"

        /**
         * The prefix key.
         */
        const val KEY_PREFIX = "messages.prefix"

        /**
         * The no permission key.
         */
        const val KEY_NO_PERMISSION = "messages.no-permission"

        /**
         * The not player key.
         */
        const val KEY_NOT_PLAYER = "messages.not-player"
    }
}
