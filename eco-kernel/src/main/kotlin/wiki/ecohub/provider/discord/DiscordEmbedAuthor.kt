package wiki.ecohub.provider.discord

/**
 * Represents the author block of a Discord embed (name, optional url and icon).
 *
 * @property name     The display name of the author.
 * @property url      Optional URL for the author name.
 * @property iconUrl Optional icon URL.
 */
class DiscordEmbedAuthor(
    /** The author name shown in the embed. */
    @JvmField val name: String?,

    /** Optional URL to link the author name to. */
    @JvmField val url: String?,

    /** Optional icon URL for the author. */
    @JvmField val iconUrl: String?
)
