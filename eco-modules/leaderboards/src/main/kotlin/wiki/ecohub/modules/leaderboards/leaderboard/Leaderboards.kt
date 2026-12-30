package wiki.ecohub.modules.leaderboards.leaderboard

import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards.register
import wiki.ecohub.modules.leaderboards.playerbase.PlayerbaseTally
import wiki.ecohub.modules.leaderboards.playerbase.TallyProvider
import wiki.ecohub.modules.leaderboards.value.KeyLeaderboardValueProvider
import wiki.ecohub.modules.leaderboards.value.LeaderboardValueProvider

/**
 * Class to manage leaderboards.
 */
object Leaderboards {
    /**
     * The lang key holding the universal "no records" message.
     */
    private const val NO_RECORDS_KEY = "no-leaderboard-records"

    /**
     * The service ranking every registered leaderboard, run by eco.
     */
    internal val service by lazy { LeaderboardService(Eco.get().getEcoPlugin()) }

    /**
     * Register a leaderboard with a custom value provider.
     *
     * The leaderboard is registered under `plugin:id`, so registering the same ID for the
     * same plugin again replaces the existing leaderboard rather than adding a second one.
     *
     * @param plugin   The plugin that owns the leaderboard.
     * @param id       The ID of the leaderboard, unique within the plugin.
     * @param provider The provider of the values to rank by.
     * @return The leaderboard.
     */
    @JvmStatic
    fun register(
        plugin: EcoPlugin,
        id: String,
        provider: LeaderboardValueProvider
    ): Leaderboard = service.register(plugin, id, provider)

    /**
     * Register a leaderboard ranking players by a numeric [PersistentDataKey].
     *
     * This is the common case. A player is ranked only if their stored value is strictly greater
     * than the key's default -- players with no stored value, and players sitting on the default,
     * have made no progress and are left unranked. They are excluded from the tracked-player count
     * too, so percentiles are computed over the progressed population rather than over everyone
     * who has ever joined the server.
     *
     * The default is the threshold rather than zero because defaults are not uniformly zero: a
     * skill starts at its start level, a job at 1 when unlocked by default, and a currency at
     * whatever the server configured.
     *
     * The key must be of a numeric type (`INT`, `DOUBLE` or `BIG_DECIMAL`).
     * A key of any other type is rejected here rather than registering a leaderboard that would
     * query the database on every refresh and rank nobody; rank by something else with
     * [register] instead.
     *
     * @param plugin The plugin that owns the leaderboard.
     * @param id     The ID of the leaderboard, unique within the plugin.
     * @param key    The key to rank by.
     * @return The leaderboard.
     * @throws IllegalArgumentException If the key is of a type that can never yield a number.
     */
    @JvmStatic
    fun ofKey(
        plugin: EcoPlugin,
        id: String,
        key: PersistentDataKey<*>
    ): Leaderboard = service.register(plugin, id, KeyLeaderboardValueProvider(key))

    /**
     * Get a leaderboard by its ID.
     *
     * @param id The fully qualified ID, as `plugin:id`.
     * @return The leaderboard, or null if none is registered under that ID.
     */
    @JvmStatic
    fun get(id: String): Leaderboard? = service.get(id)

    /**
     * Get every registered leaderboard.
     *
     * @return The leaderboards.
     */
    @JvmStatic
    fun values(): Collection<Leaderboard> = service.values()

    /**
     * Register a playerbase tally with a custom provider.
     *
     * The tally is registered under `plugin:id`, so registering the same ID for the same
     * plugin again replaces the existing tally rather than adding a second one.
     *
     * Tallies are refreshed on the same cycle as leaderboards, sharing the same single
     * enumeration of the playerbase, so registering one costs nothing extra beyond the provider's
     * own work.
     *
     * @param plugin   The plugin that owns the tally.
     * @param id       The ID of the tally, unique within the plugin.
     * @param provider The provider of the bucket counts.
     * @return The tally.
     */
    @JvmStatic
    fun registerTally(
        plugin: EcoPlugin,
        id: String,
        provider: TallyProvider
    ): PlayerbaseTally = service.registerTally(plugin, id, provider)

    /**
     * Get a playerbase tally by its ID.
     *
     * @param id The fully qualified ID, as `plugin:id`.
     * @return The tally, or null if none is registered under that ID.
     */
    @JvmStatic
    fun getTally(id: String): PlayerbaseTally? = service.getTally(id)

    /**
     * Get every registered playerbase tally.
     *
     * @return The tallies.
     */
    @JvmStatic
    fun tallies(): Collection<PlayerbaseTally> = service.tallies()

    /**
     * Unregister every leaderboard owned by a plugin.
     *
     * Call this at the top of your reload handler, before re-registering. Registration is keyed
     * `plugin:id`, so re-registering the same ID replaces rather than appends, but a
     * leaderboard whose config element was renamed or deleted has no replacement coming and
     * would otherwise be left behind, still holding its snapshot and still being refreshed, for
     * the rest of the server's uptime. Without this, every reload leaves one dead leaderboard
     * per removed config element.
     *
     * This clears playerbase tallies owned by the plugin too, so it is the only call a reload
     * handler needs.
     *
     * @param plugin The plugin.
     */
    @JvmStatic
    fun unregisterAll(plugin: EcoPlugin) {
        service.unregisterAll(plugin)
    }

    /**
     * Get the message to show in place of a leaderboard's entries when it has no records.
     *
     * The message comes from eco's own lang.yml, so every plugin shows the same wording without
     * each of them having to carry a key for it. A plugin that sets `no-leaderboard-records`
     * in its own lang.yml overrides it for that plugin.
     *
     * The message is returned unformatted, colour codes and all, so that a caller can put it
     * through `formatEco` alongside the rest of the message it is building.
     *
     * @param plugin The plugin showing the message, whose lang.yml may override it.
     * @return The message.
     */
    @JvmStatic
    fun getNoRecordsMessage(plugin: EcoPlugin?): String {
        if (plugin != null && plugin.langYml.has(NO_RECORDS_KEY)) {
            return plugin.langYml.getString(NO_RECORDS_KEY)
        }

        return Eco.get().getEcoPlugin().langYml.getString(NO_RECORDS_KEY)
    }
}
