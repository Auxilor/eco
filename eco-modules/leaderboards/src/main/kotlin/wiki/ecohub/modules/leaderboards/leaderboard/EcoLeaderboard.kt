package wiki.ecohub.modules.leaderboards.leaderboard

import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.CompletableFuture
import wiki.ecohub.modules.leaderboards.playerbase.PlayerbaseValues
import wiki.ecohub.modules.leaderboards.value.KeyLeaderboardValueProvider
import wiki.ecohub.modules.leaderboards.value.LeaderboardValueProvider

/**
 * The [LeaderboardService]-managed implementation of [Leaderboard].
 *
 * Holds the latest sorted snapshot, swapped in whole on the refresh executor so main-thread readers always see a complete ranking.
 *
 * @param id The qualified leaderboard ID.
 * @param owner The plugin that registered the leaderboard.
 * @param provider Supplies the values to rank.
 * @param service The service that sorts and refreshes this leaderboard.
 */
class EcoLeaderboard(
    private val id: String,
    private val owner: EcoPlugin,
    private val provider: LeaderboardValueProvider,
    private val service: LeaderboardService
) : Leaderboard {
    // Written on the refresh executor, read from the main thread (placeholders, GUI lore), so
    // publication of the new snapshot has to be guaranteed. The snapshot itself is immutable,
    // so a volatile reference swap is all the synchronisation a reader needs.
    @Volatile
    private var snapshot: LeaderboardSnapshot = LeaderboardSnapshot.EMPTY

    override fun getId() = id

    override fun getPlugin() = owner

    override fun getSnapshot() = snapshot

    /**
     * Implementation notes:
     * - `val snapshot = this.snapshot`: Read the volatile field once: a refresh landing between two reads would otherwise mix a
     *   rank from one snapshot generation with a tracked-player count from the next, producing
     *   a percentile that can exceed 100% or be wrongly flattering.
     */
    override fun getRank(uuid: UUID): LeaderboardRank {
        val snapshot = this.snapshot

        return LeaderboardRank.from(
            rank = snapshot.getRank(uuid),
            trackedPlayers = snapshot.trackedPlayers,
            exactCutoff = service.exactRankCutoff,
            decimalPlaces = service.percentDecimalPlaces
        )
    }

    override fun refresh(): CompletableFuture<Unit> = service.refresh(this)

    /**
     * The key-backed provider, or null if this leaderboard ranks by a custom provider.
     *
     * A key-backed leaderboard can have its values read in one batched query alongside every other
     * key-backed leaderboard on the server, instead of issuing a read of its own. A custom
     * provider is opaque, so there is nothing to batch and it keeps reading for itself.
     */
    internal val keyProvider: KeyLeaderboardValueProvider?
        get() = provider as? KeyLeaderboardValueProvider

    /**
     * The cached values this leaderboard sorts, or null if it ranks by a custom provider.
     *
     * A custom provider is opaque, so there is nothing to update incrementally and nothing worth
     * caching: those leaderboards are rebuilt by the reconcile sweep only, exactly as every
     * leaderboard used to be.
     */
    internal val values: PlayerbaseValues? =
        if (provider is KeyLeaderboardValueProvider) PlayerbaseValues() else null

    /** The cached value for a player, or null if they are unranked. */
    internal fun cachedValue(uuid: UUID): Double? = values?.run { snapshot()[uuid] }

    /**
     * Re-sort from the cached values and publish.
     *
     * Called only from the refresh executor.
     *
     * Implementation notes:
     * - `values.clearDirty()`: Cleared *before* the values are read, not after. A write landing mid-sort then re-sets
     *   the flag and is published by the next tick; clearing afterwards would wipe that flag and
     *   strand the write until something else happened to change the same leaderboard. The cost
     *   is an occasional redundant sort, which is the right way round to be wrong.
     */
    internal fun sortCached(maxEntries: Int) {
        val values = this.values ?: return

        values.clearDirty()

        rebuildFrom(values.snapshot(), maxEntries)
    }

    /** Build a new snapshot. Called only from the refresh executor. */
    internal fun rebuild(uuids: Set<UUID>, maxEntries: Int) =
        rebuildFrom(provider.readValues(uuids), maxEntries)

    /**
     * Build a new snapshot from values that have already been read.
     *
     * With `leaderboards.shared-tie-ranks` on, tied players share a rank and the next one skips
     * past them: 1, 2, 2, 4. Without, every player gets their own: 1, 2, 3, 4.
     *
     * Called only from the refresh executor.
     *
     * Implementation notes:
     * - `val sorted = values.entries`: The UUID tiebreak is deliberate: without it, two players on equal values are ordered
     *   by whatever the sort happened to do that time, and visibly swap places on every
     *   refresh.
     * - `val ranks = HashMap<UUID, Int>(sorted.size)`: Ranks are never capped, so a player outside the retained top-N can still find their
     *   own position.
     * - `val capped = if (maxEntries < 0) sorted else sorted.take(maxEntries)`: A negative max means uncapped.
     */
    internal fun rebuildFrom(values: Map<UUID, Double>, maxEntries: Int) {
        val sorted = values.entries
            .sortedWith(compareByDescending<Map.Entry<UUID, Double>> { it.value }.thenBy { it.key })
            .map { it.key to it.value }

        val ranks = HashMap<UUID, Int>(sorted.size)
        val sharedTieRanks = service.sharedTieRanks
        var rank = 0
        for ((index, pair) in sorted.withIndex()) {
            if (!sharedTieRanks || index == 0 || pair.second != sorted[index - 1].second) {
                rank = index + 1
            }
            ranks[pair.first] = rank
        }

        val capped = if (maxEntries < 0) sorted else sorted.take(maxEntries)
        val entries = capped.map { (uuid, value) ->
            LeaderboardEntry(ranks.getValue(uuid), uuid, value)
        }

        snapshot = LeaderboardSnapshot(entries, ranks, sorted.size, System.currentTimeMillis())
    }

    /** Drops the snapshot and the cached values. */
    internal fun clear() {
        snapshot = LeaderboardSnapshot.EMPTY
        values?.clear()
    }
}
