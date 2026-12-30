package wiki.ecohub.modules.leaderboards.leaderboard

import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import wiki.ecohub.data.PersistentDataKey
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.logging.Level
import wiki.ecohub.modules.leaderboards.playerbase.EcoPlayerbaseTally
import wiki.ecohub.modules.leaderboards.playerbase.TallyProvider
import wiki.ecohub.modules.leaderboards.value.LeaderboardValueProvider
import wiki.ecohub.util.attempt

private const val SHUTDOWN_SECONDS = 5L

/**
 * The registry of every leaderboard on the server, and the executor that rebuilds them.
 */
class LeaderboardService(
    private val plugin: EcoPlugin
) {
    private val leaderboards = ConcurrentHashMap<String, EcoLeaderboard>()

    // Tallies are kept separately from leaderboards because they answer a different question --
    // how many players are in each bucket, with no ordering -- but they share this service's
    // executor, schedule and playerbase enumeration.
    private val tallies = ConcurrentHashMap<String, EcoPlayerbaseTally>()

    // Ranked keys, mapped to the leaderboards that rank them. Built at registration so that the
    // write hook -- which runs inside the profile writer's per-tick drain -- does a single map
    // lookup rather than scanning every leaderboard on the server on every value change.
    private val byKey = ConcurrentHashMap<PersistentDataKey<*>, MutableSet<EcoLeaderboard>>()

    // Single-threaded on purpose. A refresh is a full-playerbase scan, and running two of them
    // at once would double peak memory and database load for no freshness benefit -- the second
    // scan reads the same data the first one just read. Daemon so a stuck refresh can never hold
    // the JVM open past shutdown.
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "eco-leaderboards").apply { isDaemon = true }
    }

    // The recurring reconcile task, or null when the service is stopped, disabled, or running
    // with reconciliation turned off.
    @Volatile
    private var task: EcoTask? = null

    // The recurring sort task, or null when the service is stopped or disabled.
    @Volatile
    private var sortTask: EcoTask? = null

    // The one-shot startup load, retained so a reload can cancel it rather than leaving a queued
    // sweep that nothing can stop.
    @Volatile
    private var startupTask: EcoTask? = null

    // Guards refreshAll() against overlapping cycles. Set on the caller's thread rather than
    // inside the executor, so that a cycle which overruns its interval is skipped outright
    // rather than queued behind the one still running.
    private val refreshing = AtomicBoolean(false)

    // Set once the startup load has run. A leaderboard registered after that, by a plugin
    // reload, starts empty and would otherwise rank nobody until the next reconcile.
    private val startupLoaded = AtomicBoolean(false)

    // Coalesces the refreshes asked for by registrations, so a reload registering every skill
    // or job reads the database once rather than once per leaderboard. A sweep already running
    // may have listed the leaderboards before the registration, so the refresh waits for it
    // rather than letting the overlap guard drop it.
    private val registrationRefreshQueued = AtomicBoolean(false)

    /**
     * Whether ranking is on hold, set while profiles are still being carried out of data.yml.
     *
     * A playerbase half-way through a migration would rank the profiles that happen to have moved
     * already above everyone else, so nothing is ranked until every profile is where it belongs.
     */
    @Volatile
    var isPaused: () -> Boolean = { false }

    // Every config value is read on access rather than cached, so that /ecocore reload takes
    // effect without having to tear the service down and build a new one.
    /**
     * If leaderboards are enabled. Reads `leaderboards.enabled`.
     */
    val enabled: Boolean
        get() = plugin.configYml.getBool("leaderboards.enabled")

    /** How often to re-sort leaderboards whose values changed. CPU only, no database reads. */
    val sortInterval: Long
        get() = plugin.configYml.getInt("leaderboards.sort-interval").toLong().coerceAtLeast(1)

    /** How often to re-read every value from the database, or 0 to never. */
    val refreshInterval: Long
        get() = plugin.configYml.getInt("leaderboards.refresh-interval").toLong().coerceAtLeast(0)

    /**
     * The most players that can be written during a reconcile before its results are discarded. Reads `leaderboards.max-reconcile-overlay`.
     */
    val maxOverlay: Int
        get() = plugin.configYml.getInt("leaderboards.max-reconcile-overlay")

    /**
     * The delay before the first sort and startup load, never negative. Reads `leaderboards.initial-delay`.
     */
    val initialDelay: Long
        get() = plugin.configYml.getInt("leaderboards.initial-delay").toLong().coerceAtLeast(0)

    /**
     * The highest rank reported exactly, or zero to always report exactly; lower ranks are shown as a percentile. Reads `leaderboards.exact-rank-cutoff`.
     */
    val exactRankCutoff: Int
        get() = plugin.configYml.getInt("leaderboards.exact-rank-cutoff")

    /**
     * The most entries kept in each leaderboard snapshot. Reads `leaderboards.max-entries`.
     */
    val maxEntries: Int
        get() = plugin.configYml.getInt("leaderboards.max-entries")

    /**
     * If players with equal values share a rank. Reads `leaderboards.shared-tie-ranks`.
     */
    val sharedTieRanks: Boolean
        get() = plugin.configYml.getBool("leaderboards.shared-tie-ranks")

    /**
     * The number of decimal places shown on percentile ranks. Reads `leaderboards.percent-decimal-places`.
     */
    val percentDecimalPlaces: Int
        get() = plugin.configYml.getInt("leaderboards.percent-decimal-places")

    /**
     * Register a leaderboard, replacing any existing leaderboard with the same qualified ID.
     *
     * Implementation notes:
     * - `leaderboards.put(qualified, leaderboard)?.let { unindex(it) }`: Replacing an existing registration must drop the old leaderboard's index entry too,
     *   otherwise a reload leaves it being fed by the write hook forever.
     */
    fun register(
        owner: EcoPlugin,
        id: String,
        provider: LeaderboardValueProvider
    ): EcoLeaderboard {
        val qualified = qualify(owner, id)
        val leaderboard = EcoLeaderboard(qualified, owner, provider, this)

        leaderboards.put(qualified, leaderboard)?.let { unindex(it) }

        leaderboard.keyProvider?.let {
            byKey.computeIfAbsent(it.rankedKey) { ConcurrentHashMap.newKeySet() }.add(leaderboard)
        }

        if (startupLoaded.get()) {
            queueRegistrationRefresh()
        }

        return leaderboard
    }

    private fun queueRegistrationRefresh(requeue: Boolean = false) {
        if (!enabled || !requeue && !registrationRefreshQueued.compareAndSet(false, true)) {
            return
        }

        plugin.scheduler.async().runLater(Runnable {
            if (refreshing.get()) {
                queueRegistrationRefresh(requeue = true)
            } else {
                registrationRefreshQueued.set(false)
                refreshAll().exceptionally { error ->
                    plugin.logger.log(Level.WARNING, "Failed to refresh leaderboards after a reload", error)
                    null
                }
            }
        }, 1, TimeUnit.SECONDS)
    }

    private fun unindex(leaderboard: EcoLeaderboard) {
        val key = leaderboard.keyProvider?.rankedKey ?: return

        byKey[key]?.let { value ->
            value.remove(leaderboard)

            if (value.isEmpty()) {
                byKey.remove(key, value)
            }
        }
    }

    /**
     * Record a value change against every leaderboard that ranks the written key.
     *
     * Called from the profile writer's per-tick drain on the main thread, so this must stay a map
     * lookup and a put: no I/O, no sorting, no scanning. A key that nothing ranks resolves to a
     * null lookup and returns immediately, which is the overwhelmingly common case.
     *
     * Implementation notes:
     * - `val ranked = provider.convert(mapOf(uuid to value))[uuid]`: Filtered through the provider so that a single write is subject to exactly the same
     *   no-progress rule as a full read. A player dropping back to the key's default leaves
     *   the leaderboard rather than being stranded at their last ranked value.
     */
    fun onValueWritten(uuid: UUID, key: PersistentDataKey<*>, value: Any) {
        if (!enabled) {
            return
        }

        val boards = byKey[key] ?: return

        boards.forEach { applyWrite(it, uuid, value) }
    }

    private fun applyWrite(board: EcoLeaderboard, uuid: UUID, value: Any) {
        val provider = board.keyProvider ?: return
        val values = board.values ?: return

        val ranked = provider.convert(mapOf(uuid to value))[uuid]

        if (ranked == null) {
            values.remove(uuid)
        } else {
            values.put(uuid, ranked)
        }
    }

    /**
     * Register a playerbase tally, replacing any existing tally with the same qualified ID.
     */
    fun registerTally(
        owner: EcoPlugin,
        id: String,
        provider: TallyProvider
    ): EcoPlayerbaseTally {
        val qualified = qualify(owner, id)
        val tally = EcoPlayerbaseTally(qualified, owner, provider, this)

        tallies[qualified] = tally

        return tally
    }

    /**
     * Get a leaderboard by qualified ID.
     *
     * @param id The qualified ID.
     * @return The leaderboard, or null if none is registered.
     */
    fun get(id: String): EcoLeaderboard? =
        leaderboards[id]

    /**
     * Get every registered leaderboard.
     *
     * @return A copy of the registered leaderboards.
     */
    fun values(): Collection<EcoLeaderboard> =
        leaderboards.values.toList()

    /**
     * Get a playerbase tally by qualified ID.
     *
     * @param id The qualified ID.
     * @return The tally, or null if none is registered.
     */
    fun getTally(id: String): EcoPlayerbaseTally? =
        tallies[id]

    /**
     * Get every registered playerbase tally.
     *
     * @return A copy of the registered tallies.
     */
    fun tallies(): Collection<EcoPlayerbaseTally> =
        tallies.values.toList()

    /**
     * Implementation notes:
     * - `leaderboard.clear()`: Drop the retained snapshot too, otherwise an unregistered leaderboard that
     *   something still holds a reference to keeps its entries alive.
     * - `tally.clear()`: Same reasoning as above: drop the retained counts before removing the tally.
     */
    fun unregisterAll(owner: EcoPlugin) {
        val iterator = leaderboards.entries.iterator()

        while (iterator.hasNext()) {
            val leaderboard = iterator.next().value

            if (leaderboard.getPlugin().getID() == owner.getID()) {
                leaderboard.clear()
                unindex(leaderboard)
                iterator.remove()
            }
        }

        val tallyIterator = tallies.entries.iterator()

        while (tallyIterator.hasNext()) {
            val tally = tallyIterator.next().value

            if (tally.getPlugin().getID() == owner.getID()) {
                tally.clear()
                tallyIterator.remove()
            }
        }
    }

    /**
     * Start, or restart, the scheduled refresh.
     *
     * Safe to call again at any point: the existing task is always cancelled first, so a
     * reload that changed the interval takes effect immediately.
     *
     * Implementation notes:
     * - `if (!enabled)`: No task at all when disabled, so nothing can reach the data handler.
     * - `startupTask = plugin.scheduler.async().runLater`: The startup load, and on a server with reconciliation turned off the only database read
     *   there will ever be. Without it nothing would populate the caches and every leaderboard
     *   would rank nobody for the lifetime of the server.
     * - `if (refreshInterval > 0)`: Zero means the in-memory values are authoritative: nothing else writes to this database,
     *   so after the startup load there is nothing to reconcile against.
     * - `delay = initialDelay + refreshInterval,`: Offset by one interval so the startup load above is not immediately repeated.
     */
    fun start() {
        stop()

        if (!enabled) {
            return
        }

        sortTask = plugin.scheduler.async().runTimer(
            runnable = Runnable { sortDirty() },
            delay = initialDelay,
            period = sortInterval,
            unit = TimeUnit.SECONDS
        )

        startupTask = plugin.scheduler.async().runLater(
            Runnable {
                startupLoaded.set(true)
                refreshAll()
            },
            initialDelay,
            TimeUnit.SECONDS
        )

        if (refreshInterval > 0) {
            task = plugin.scheduler.async().runTimer(
                runnable = Runnable { refreshAll() },
                delay = initialDelay + refreshInterval,
                period = refreshInterval,
                unit = TimeUnit.SECONDS
            )
        }
    }

    /**
     * Cancel the scheduled tasks, if there are any.
     *
     * Implementation notes:
     * - `registrationRefreshQueued.set(false)`: An eco reload cancels every scheduled task, the queued registration refresh
     *   included. The flag has to go with it, otherwise no later registration could queue a refresh again.
     */
    fun stop() {
        sortTask?.cancel()
        sortTask = null
        startupTask?.cancel()
        startupTask = null
        task?.cancel()
        task = null
        registrationRefreshQueued.set(false)
    }

    /**
     * Re-sort and republish every leaderboard whose values changed since the last tick.
     *
     * Dirty decides whether a leaderboard is sorted; the schedule decides when. Sorting on every
     * write would sort every leaderboard on the server on every tick, which is strictly worse than
     * the fixed-interval rebuild this replaces.
     */
    fun sortDirty() {
        if (!enabled) {
            return
        }

        leaderboards.values
            .filter { it.values?.isDirty == true }
            .forEach { leaderboard -> rebuild(leaderboard) { it.sortCached(maxEntries) } }
    }

    /**
     * Refresh a single leaderboard off the main thread.
     *
     * Deliberately not covered by the overlap guard: this is one leaderboard, not a full
     * sweep, and a manual refresh should not be silently dropped because a scheduled sweep
     * happens to be running.
     *
     * Implementation notes:
     * - `rebuild(leaderboard, Eco.get().getSavedProfileUUIDs())`: A custom provider reads for itself and has no cache to keep in step.
     * - `rebuild(leaderboard)`: Routed through the cache rather than sorted directly, otherwise the snapshot
     *   would advance while the cache stayed behind, and the next incremental write
     *   would republish the stale values and undo this refresh.
     * - `values.abortReconcile()`: Logged already. Keep whatever is in memory rather than emptying the
     *   leaderboard because one read failed.
     */
    fun refresh(leaderboard: EcoLeaderboard): CompletableFuture<Unit> {
        if (!enabled || isPaused()) {
            return CompletableFuture.completedFuture(Unit)
        }

        return submit {
            val provider = leaderboard.keyProvider
            val values = leaderboard.values

            if (provider == null || values == null) {
                rebuild(leaderboard, Eco.get().getSavedProfileUUIDs())
            } else {
                rebuild(leaderboard) { element ->
                    values.beginReconcile()

                    val uuids = Eco.get().getSavedProfileUUIDs()
                    val raw = readBatched(listOf(provider.rankedKey), uuids)

                    if (raw == null) {
                        values.abortReconcile()
                    } else {
                        values.installReconciled(
                            provider.convert(raw[provider.rankedKey].orEmpty()),
                            maxOverlay
                        )

                        element.sortCached(maxEntries)
                    }
                }
            }
        } ?: CompletableFuture.completedFuture(Unit)
    }

    /**
     * Refresh a single tally off the main thread.
     *
     * Deliberately not covered by the overlap guard, for the same reason as
     * [refresh]: a manual refresh of one tally should not be dropped because a scheduled sweep
     * happens to be running.
     */
    fun refresh(tally: EcoPlayerbaseTally): CompletableFuture<Unit> {
        if (!enabled || isPaused()) {
            return CompletableFuture.completedFuture(Unit)
        }

        return submit {
            rebuild(tally, Eco.get().getSavedProfileUUIDs())
        } ?: CompletableFuture.completedFuture(Unit)
    }

    /**
     * Refresh every registered leaderboard and tally off the main thread.
     *
     * Implementation notes:
     * - `if (!refreshing.compareAndSet(false, true))`: A sweep slower than the refresh interval degrades to less-fresh numbers, never to
     *   two concurrent full-playerbase scans.
     * - `val uuids = Eco.get().getSavedProfileUUIDs()`: Enumerated once and shared. Enumerating per leaderboard would multiply an
     *   already-expensive query by the number of skills, jobs and currencies registered
     *   on the server.
     * - `if (keyed.isNotEmpty())`: Every key-backed leaderboard on the server is read in one batched query per
     *   storage type, rather than one query set each. Reading them separately makes as
     *   many passes over the same table as there are skills, jobs and currencies.
     * - `keyed.forEach { it.values?.beginReconcile() }`: Begun before the playerbase is listed, so that a player
     *   first saved after the listing is not dropped, and any write landing while the read is in flight
     *   is recorded and can be re-applied on top of it. A write that lands between
     *   the read and the install is newer than what the read returned, and a
     *   wholesale replace would silently revert it.
     * - `for (leaderboard in keyed)`: The read failed and was logged. Abandon every reconcile rather than
     *   installing nothing over everything, and leave the leaderboards on the
     *   values they already had until the next sweep.
     * - `sortDirty()`: Published immediately rather than waiting for the next sort tick, so the
     *   startup load and a manual refresh both take effect at once.
     * - `for (leaderboard in custom)`: A custom provider is opaque, so it reads for itself exactly as it always has.
     * - `for (tally in tallies.values)`: Tallies are rebuilt inside the same sweep, from the same uuid set. A tally
     *   must never trigger a second enumeration -- sharing this one is the entire
     *   reason they live on this service rather than on a schedule of their own.
     * - `plugin.logger.log(Level.WARNING, "Failed to enumerate the playerbase f...`: Enumerating the playerbase is the one failure that takes every leaderboard down
     *   at once, and the scheduled task discards the future this runs in, so without
     *   this catch a failed enumeration would freeze every leaderboard on stale data
     *   with nothing logged anywhere.
     * - `refreshing.set(false)`: The executor refused the task, so the body -- and its finally -- never runs, and
     *   nothing else would ever clear the flag.
     */
    fun refreshAll(): CompletableFuture<Unit> {
        if (!enabled || isPaused()) {
            return CompletableFuture.completedFuture(Unit)
        }

        if (!refreshing.compareAndSet(false, true)) {
            return CompletableFuture.completedFuture(Unit)
        }

        val future = submit {
            val (keyed, custom) = leaderboards.values.partition { it.keyProvider != null }

            attempt {
                keyed.forEach { it.values?.beginReconcile() }

                val uuids = Eco.get().getSavedProfileUUIDs()

                if (keyed.isNotEmpty()) {
                    reconcileKeyed(keyed, uuids)
                }

                for (leaderboard in custom) {
                    rebuild(leaderboard, uuids)
                }

                for (tally in tallies.values) {
                    rebuild(tally, uuids)
                }
            }.onFailure { e ->
                keyed.forEach { it.values?.abortReconcile() }
                plugin.logger.log(Level.WARNING, "Failed to enumerate the playerbase for the leaderboard refresh", e)
            }
            refreshing.set(false)
        }

        if (future == null) {
            refreshing.set(false)
            return CompletableFuture.completedFuture(Unit)
        }

        return future
    }

    private fun reconcileKeyed(keyed: List<EcoLeaderboard>, uuids: Set<UUID>) {
        val keys = keyed.mapNotNull { it.keyProvider?.rankedKey }.distinct()
        val raw = readBatched(keys, uuids)

        if (raw == null) {
            keyed.forEach { it.values?.abortReconcile() }
            return
        }

        val maxOverlay = this.maxOverlay

        for (leaderboard in keyed) {
            val provider = leaderboard.keyProvider ?: continue

            leaderboard.values?.installReconciled(provider.convert(raw[provider.rankedKey].orEmpty()), maxOverlay)
        }

        sortDirty()
    }

    /**
     * Submit work to the refresh executor, or null if the executor is shutting down.
     *
     * Implementation notes:
     * - `null`: Shutting down, or already shut down. Nothing to refresh into.
     */
    private fun submit(action: () -> Unit): CompletableFuture<Unit>? =
        runCatching { CompletableFuture.supplyAsync(action, executor) }
            .getOrElse { e -> if (e is RejectedExecutionException) null else throw e }

    /**
     * Read every ranked key at once, or an empty map if the read fails.
     *
     * A failed batched read would otherwise take every key-backed leaderboard down together, so
     * the failure is reported to the caller, which abandons the reconcile and leaves every
     * leaderboard on the values it already had.
     *
     * Implementation notes:
     * - `null`: Null rather than an empty map: an empty map is indistinguishable from "nobody has a
     *   stored value", and installing it would wipe every key-backed leaderboard on the
     *   server because one database read happened to fail.
     *
     * @return The values, or null if the read failed.
     */
    private fun readBatched(
        keys: List<PersistentDataKey<*>>,
        uuids: Set<UUID>
    ): Map<PersistentDataKey<*>, Map<UUID, Any>>? =
        attempt {
            Eco.get().readAllProfileValuesForKeys(uuids, keys)
        }.getOrElse { e ->
            plugin.logger.log(Level.WARNING, "Failed to read leaderboard values", e)

            null
        }

    private fun rebuild(leaderboard: EcoLeaderboard, uuids: Set<UUID>) =
        rebuild(leaderboard) { it.rebuild(uuids, maxEntries) }

    // Implementation notes:
    // - `plugin.logger.log(Level.WARNING, "Failed to refresh leaderboard ${lead...`: One plugin shipping a broken value provider must not stop every other leaderboard
    //   on the server from refreshing, so the failure is logged and the previous snapshot
    //   is kept rather than being replaced with an empty one.
    private fun rebuild(leaderboard: EcoLeaderboard, action: (EcoLeaderboard) -> Unit) {
        attempt {
            action(leaderboard)
        }.onFailure { e ->
            plugin.logger.log(Level.WARNING, "Failed to refresh leaderboard ${leaderboard.getId()}", e)
        }
    }

    // Implementation notes:
    // - `plugin.logger.log(Level.WARNING, "Failed to refresh tally ${tally.getI...`: As with leaderboards: one broken provider must not stop everything else on the
    //   server from refreshing, so the failure is logged and the previous counts are kept
    //   rather than being replaced with empty ones.
    private fun rebuild(tally: EcoPlayerbaseTally, uuids: Set<UUID>) {
        attempt {
            tally.rebuild(uuids)
        }.onFailure { e ->
            plugin.logger.log(Level.WARNING, "Failed to refresh tally ${tally.getId()}", e)
        }
    }

    /**
     * Stop the scheduled tasks and shut down the refresh executor.
     *
     * Waits up to 5 seconds for running work before forcing it to stop.
     */
    fun shutdown() {
        stop()

        executor.shutdown()

        try {
            if (!executor.awaitTermination(SHUTDOWN_SECONDS, TimeUnit.SECONDS)) {
                executor.shutdownNow()
            }
        } catch (e: InterruptedException) {
            executor.shutdownNow()
            Thread.currentThread().interrupt()
        }
    }

    private fun qualify(owner: EcoPlugin, id: String) =
        "${owner.getID()}:$id"
}
