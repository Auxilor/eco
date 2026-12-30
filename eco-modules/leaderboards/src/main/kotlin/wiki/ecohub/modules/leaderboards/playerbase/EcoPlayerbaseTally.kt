package wiki.ecohub.modules.leaderboards.playerbase

import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.CompletableFuture
import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardService

/**
 * The [LeaderboardService]-managed implementation of [PlayerbaseTally].
 *
 * Holds the latest bucket counts, swapped in whole on the refresh executor so main-thread readers always see a complete set.
 *
 * @param id The qualified tally ID.
 * @param owner The plugin that registered the tally.
 * @param provider Counts players into buckets.
 * @param service The service that refreshes this tally.
 */
class EcoPlayerbaseTally(
    private val id: String,
    private val owner: EcoPlugin,
    private val provider: TallyProvider,
    private val service: LeaderboardService
) : PlayerbaseTally {
    // Written on the refresh executor, read from the main thread (placeholders, GUI lore), so
    // publication of the new counts has to be guaranteed. The counts themselves are immutable,
    // so a volatile reference swap is all the synchronisation a reader needs.
    @Volatile
    private var counts: TallyCounts = TallyCounts.EMPTY

    override fun getId() = id

    override fun getPlugin() = owner

    override fun getCounts() = counts

    override fun refresh(): CompletableFuture<Unit> = service.refresh(this)

    /** Recount the playerbase. Called only from the refresh executor. */
    internal fun rebuild(uuids: Set<UUID>) {
        counts = TallyCounts.from(provider.countBuckets(uuids))
    }

    /** Drops the counts. */
    internal fun clear() {
        counts = TallyCounts.EMPTY
    }
}
