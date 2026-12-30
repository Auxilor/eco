package wiki.ecohub.modules.effectssystem.external.luckperms

import wiki.ecohub.core.plugin
import net.luckperms.api.LuckPerms
import net.luckperms.api.LuckPermsProvider
import net.luckperms.api.cacheddata.CachedMetaData
import net.luckperms.api.context.ImmutableContextSet
import net.luckperms.api.context.MutableContextSet
import net.luckperms.api.model.data.NodeMap
import net.luckperms.api.model.user.User
import net.luckperms.api.platform.PlayerAdapter
import net.luckperms.api.query.QueryOptions
import net.luckperms.api.track.Track
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.rules.trigger.TriggerData
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.logging.Level

/**
 * The LuckPerms user for a player, read from the platform cache.
 *
 * This is safe to call on the main thread, unlike loading a user from storage.
 */
internal val Player.lpUser: User?
    get() = LuckPermsManager.playerAdapter?.getUser(this)

/**
 * The cached meta data (prefix, suffix, weight, meta) for a player.
 */
internal val Player.lpMetaData: CachedMetaData?
    get() = LuckPermsManager.playerAdapter?.getMetaData(this)

/**
 * The query options (contexts and flags) currently active for a player.
 */
internal val Player.lpQueryOptions: QueryOptions
    get() = LuckPermsManager.playerAdapter?.getQueryOptions(this) ?: QueryOptions.nonContextual()

/**
 * Get a track by name, if it is loaded.
 */
internal fun getTrack(name: String): Track? =
    LuckPermsManager.luckPerms?.run { trackManager.getTrack(name) }

/**
 * Read a context set from a list of `key=value` strings.
 */
internal fun Config.getContexts(key: String): ImmutableContextSet {
    val strings = this.getStringsOrNull(key) ?: return ImmutableContextSet.empty()

    if (strings.isEmpty()) {
        return ImmutableContextSet.empty()
    }

    val contexts = MutableContextSet.create()

    for (string in strings) {
        val split = string.split("=", limit = 2)

        if (split.size != 2) {
            continue
        }

        contexts.add(split[0].trim(), split[1].trim())
    }

    return contexts.immutableCopy()
}

/**
 * Read the node expiry from the `duration` argument, in seconds.
 *
 * Returns null for a permanent node.
 */
internal fun Config.getNodeExpiry(data: TriggerData?): Duration? {
    if (!this.has("duration")) {
        return null
    }

    val seconds = this.getIntFromExpression("duration", data)

    return if (seconds <= 0) null else Duration.ofSeconds(seconds.toLong())
}

/**
 * Get the node map to write to, honouring the `transient` argument.
 */
internal fun User.dataFor(config: Config): NodeMap =
    if (config.getBool("transient")) this.transientData() else this.data()

/**
 * The last change of each player that LuckPerms has not saved yet.
 */
private val pendingChanges = ConcurrentHashMap<UUID, CompletableFuture<Void>>()

/**
 * Modify a player's LuckPerms user asynchronously, saving the result.
 *
 * LuckPerms loads the user from storage for every change, so a change made while another one is being saved
 * would undo it. Changes to the same player therefore run one after another.
 */
internal fun modifyUser(player: Player, block: (User) -> Unit): Boolean {
    val userManager = LuckPermsManager.luckPerms?.userManager ?: return false
    val uuid = player.uniqueId

    val change = pendingChanges.compute(uuid) { _, previous ->
        (previous ?: CompletableFuture.completedFuture(null))
            .thenCompose { userManager.modifyUser(uuid, block) }
            .exceptionally { e ->
                plugin.logger.log(Level.WARNING, "Failed to modify the LuckPerms user of ${player.name}", e)
                null
            }
    }

    change?.whenComplete { _, _ -> pendingChanges.remove(uuid, change) }

    return true
}

/**
 * Holds the LuckPerms API instance and the player adapter, which are only
 * available once LuckPerms has enabled.
 */
internal object LuckPermsManager {
    private var api: LuckPerms? = null
    private var adapter: PlayerAdapter<Player>? = null

    /**
     * The LuckPerms API, cached after the first successful lookup.
     *
     * Null if LuckPerms is not loaded.
     */
    val luckPerms: LuckPerms?
        get() = api ?: runCatching { LuckPermsProvider.get() }.getOrNull()?.also { api = it }

    /**
     * The LuckPerms adapter for Bukkit players, cached after the first successful lookup.
     *
     * Null if LuckPerms is not loaded.
     */
    val playerAdapter: PlayerAdapter<Player>?
        get() = adapter ?: luckPerms?.run { getPlayerAdapter(Player::class.java).also { adapter = it } }
}
