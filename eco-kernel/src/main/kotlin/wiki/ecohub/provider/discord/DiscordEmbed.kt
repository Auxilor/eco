package wiki.ecohub.provider.discord

/**
 * Represents a Discord embed object used in webhook messages. This is a lightweight
 * DTO matching the fields accepted by Discord's webhook execute endpoint.
 *
 * @property title       The embed title.
 * @property description The embed description.
 * @property url         The URL the title links to.
 * @property timestamp   ISO8601 timestamp string.
 * @property color       RGB color integer.
 * @property footer      Footer block.
 * @property image       Image block.
 * @property thumbnail   Thumbnail block.
 * @property author      Author block.
 * @property fields      Fields to display in the embed.
 */
class DiscordEmbed(
    /** The embed title (max 256 characters). */
    @JvmField val title: String?,

    /** The main embed description (max 4096 characters). */
    @JvmField val description: String?,

    /** URL the title will link to, if set. */
    @JvmField val url: String?,

    /** ISO8601 timestamp for the embed footer. */
    @JvmField val timestamp: String?,

    /** Integer RGB color code for the embed sidebar. */
    @JvmField val color: Int?,

    /** Footer block (text and optional icon). */
    @JvmField val footer: DiscordEmbedFooter?,

    /** Image block (displayed large in the embed). */
    @JvmField val image: DiscordEmbedMedia?,

    /** Thumbnail block (small image in the top-right). */
    @JvmField val thumbnail: DiscordEmbedMedia?,

    /** Author block (name, url and optional icon). */
    @JvmField val author: DiscordEmbedAuthor?,

    /** List of embed fields (name/value pairs). */
    @JvmField val fields: List<DiscordEmbedField>?
)
