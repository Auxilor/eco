package wiki.ecohub.provider.discord

/**
 * Represents a single field inside a Discord embed (name/value pair).
 *
 * @property name   Field name/title.
 * @property value  Field value/content.
 * @property inline Optional inline flag.
 */
class DiscordEmbedField(
    /** Field name (title). */
    @JvmField val name: String,

    /** Field value (content). */
    @JvmField val value: String,

    /** Whether this field should be displayed inline. */
    @JvmField val inline: Boolean?
)
