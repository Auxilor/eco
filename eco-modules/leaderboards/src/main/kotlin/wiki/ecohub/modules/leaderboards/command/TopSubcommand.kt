package wiki.ecohub.modules.leaderboards.command

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardEntry
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.formatEco

private const val PAGE_SIZE = 10

private val pageCompletions = listOf("1", "2", "3", "4", "5")

/**
 * A leaderboard shown by a [topSubcommand], and what its messages say about it.
 *
 * @property leaderboard The leaderboard, or null if it is not tracked, which shows no records.
 * @property replacements Placeholders in `top.format`, without percent signs, to their values.
 * @property line Placeholders in `top-line-format` for an entry, beyond `%rank%` and `%player%`.
 */
class TopListing(
    val leaderboard: Leaderboard?,
    val replacements: Map<String, String> = emptyMap(),
    val line: (LeaderboardEntry) -> Map<String, String>
)

/**
 * Add a `top [id] [page]` subcommand, sending a page of a leaderboard with the lang.yml messages
 * `top.format`, whose `%lines%` line is replaced by one `top-line-format` per entry.
 *
 * Entries can be read from the profiles of offline players, so the page is built and sent off
 * the main thread.
 *
 * @param permission The permission.
 * @param invalidKey The lang.yml key sent for an unknown ID, its `%id%` filled in, or when
 * [enabled] is false.
 * @param ids The IDs to complete.
 * @param listing The listing for an ID, or null if there is none.
 * @param defaultListing The listing when no ID is given, or null if one is required.
 * @param invalidPageKey The lang.yml key sent when the page is not a number.
 * @param enabled If the leaderboards can be shown.
 */
fun CommandBuilder<CommandSender>.topSubcommand(
    permission: String,
    invalidKey: String,
    ids: () -> Collection<String>,
    listing: (String) -> TopListing?,
    defaultListing: (() -> TopListing)? = null,
    invalidPageKey: String = invalidKey,
    enabled: () -> Boolean = { true }
) {
    subcommand(name = "top", permission = permission) {
        executes {
            if (!enabled()) {
                fail(invalidKey)
            }

            val (chosen, pageIndex) = listingAndPageIndex(listing, defaultListing)
                ?: reject { replyWithoutPlaceholders(invalidKey, "id" to args.getOrNull(0).orEmpty()) }
            val page = args.getOrNull(pageIndex)?.let { it.toIntOrNull() ?: fail(invalidPageKey) } ?: 1

            plugin.scheduler.async().run { sendTop(chosen, page) }
        }

        completes {
            when {
                !enabled() -> emptyList()
                args.size == 1 && defaultListing != null -> ids() + pageCompletions
                args.size == 1 -> ids()
                args.size == 2 && listing(args[0]) != null -> pageCompletions
                else -> emptyList()
            }
        }
    }
}

private fun CommandContext<CommandSender>.listingAndPageIndex(
    listing: (String) -> TopListing?,
    defaultListing: (() -> TopListing)?
): Pair<TopListing, Int>? {
    val first = args.getOrNull(0)

    if (first != null && first.toIntOrNull() == null) {
        return listing(first)?.let { it to 1 }
    }

    return defaultListing?.let { it() to 0 }
}

private fun CommandContext<CommandSender>.sendTop(listing: TopListing, page: Int) {
    val offset = (page.coerceAtLeast(1) - 1) * PAGE_SIZE
    val entries = (offset + 1..offset + PAGE_SIZE).mapNotNull { listing.leaderboard?.getTop(it) }

    val lines = entries.map { lineFor(it, listing) }
        .ifEmpty { listOf(Leaderboards.getNoRecordsMessage(plugin)) }

    val context = placeholderContext(player = sender as? Player)

    plugin.langYml.getStrings("top.format")
        .flatMap { if (it == "%lines%") lines else listOf(it.replacing(listing.replacements)) }
        .forEach { sender.sendMessage(it.formatEco(context)) }
}

private fun CommandContext<CommandSender>.lineFor(entry: LeaderboardEntry, listing: TopListing): String {
    val placeholders = mapOf(
        "rank" to entry.position.toString(),
        "player" to PlayerUtils.getSavedDisplayName(entry.player)
    ) + listing.line(entry)

    return plugin.langYml.getString("top-line-format").replacing(placeholders)
}

private fun String.replacing(placeholders: Map<String, String>): String =
    placeholders.entries.fold(this) { text, (placeholder, value) ->
        text.replace(oldValue = "%$placeholder%", newValue = value)
    }
