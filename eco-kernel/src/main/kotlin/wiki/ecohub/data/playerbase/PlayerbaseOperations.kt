@file:JvmName("PlayerbaseOperations")

package wiki.ecohub.data.playerbase

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.profile.Profile
import wiki.ecohub.game.entity.player.runOwnedIfOnline
import wiki.ecohub.util.attempt
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor
import java.util.logging.Level

/**
 * Run an action over every profile the server has saved data for, off the main thread.
 *
 * Intended for admin "all players" commands - resets, migrations, recounts. Three things make
 * this preferable to iterating `Bukkit.getOfflinePlayers()`:
 *
 * - The uuids come from the configured data handler, not from `usercache.json`, so the set is
 *   the players who actually have data rather than everyone the server has ever seen.
 * - It runs off the main thread, so a large playerbase does not freeze the server.
 * - It does not load a [Profile] per uuid. `PlayerProfile.load` inserts into the profile
 *   handler's cache, which is only cleared when a player quits, so iterating a whole
 *   playerbase through `profile` retains one profile object per uuid for the lifetime of the
 *   server.
 *
 * The action runs off the main thread, so it must not call the Bukkit API. Profile writes are
 * safe; anything touching an entity, world, or inventory is not - hop back with the scheduler
 * for that.
 *
 * The work runs on the plugin's own async scheduler rather than on the common ForkJoinPool.
 * The pool is sized to `availableProcessors - 1` and is shared with every other library on the
 * server, so parking one of its threads on blocking database I/O for the length of a whole
 * playerbase scan would starve everything else using it.
 *
 * Implementation notes:
 * - `plugin.logger.log(Level.WARNING, "Failed processing profile $uuid", e)`: One bad profile must not abort the whole run, but it must not vanish either.
 *
 * @param plugin     The plugin, used for its async scheduler and its logger.
 * @param batchSize  How many profiles to process before yielding. 500 is a sane default.
 * @param onProgress Called with (processed, total) after each batch, off the main thread.
 * @param action     The action to run per uuid.
 * @return A future completing when every profile has been processed.
 */
@JvmOverloads
fun forEachSavedProfile(
    plugin: EcoPlugin,
    batchSize: Int = 500,
    onProgress: (Int, Int) -> Unit = { _, _ -> },
    action: (UUID) -> Unit
): CompletableFuture<Unit> = CompletableFuture.supplyAsync({
    val uuids = Eco.get().getSavedProfileUUIDs().toList()

    for ((index, uuid) in uuids.withIndex()) {
        attempt {
            action(uuid)
        }.onFailure { e ->
            plugin.logger.log(Level.WARNING, "Failed processing profile $uuid", e)
        }

        if (batchSize > 0 && (index + 1) % batchSize == 0) {
            onProgress(index + 1, uuids.size)
            Thread.yield()
        }
    }

    onProgress(uuids.size, uuids.size)
}, Executor { plugin.scheduler.async().run(it) })

/**
 * Run an action for every player the server has saved data for, off the main thread, without
 * keeping their profiles in memory afterwards.
 *
 * Works like [forEachSavedProfile], but hands the action the player, so APIs that take an
 * [OfflinePlayer] can be used. Reading or writing `player.profile` inside the action loads the
 * profile; once the action returns it is released again for a player who is offline, after its
 * writes are saved. Online players keep their profile.
 *
 * @param plugin     The plugin, used for its async scheduler and its logger.
 * @param batchSize  How many players to process before yielding. 500 is a sane default.
 * @param onProgress Called with (processed, total) after each batch, off the main thread.
 * @param action     The action to run per player.
 * @return A future completing when every player has been processed.
 */
@JvmOverloads
fun forEachSavedPlayer(
    plugin: EcoPlugin,
    batchSize: Int = 500,
    onProgress: (Int, Int) -> Unit = { _, _ -> },
    action: (OfflinePlayer) -> Unit
): CompletableFuture<Unit> = forEachSavedProfile(plugin, batchSize, onProgress) { uuid ->
    Eco.get().runWithTransientProfile(uuid) {
        action(Bukkit.getServer().getOfflinePlayer(uuid))
    }
}

/**
 * Run [action] for every player the server has saved data for, on the region owning each one
 * who is online, then run [then] on the global region. For admin "all players" commands that
 * change player data and reply when done.
 *
 * @param plugin         The plugin, used for its schedulers and its logger.
 * @param failureMessage Logged if the run as a whole fails.
 * @param then           Run on the global region once every player has been processed.
 * @param action         The action to run per player.
 */
fun forEachSavedPlayerOwned(
    plugin: EcoPlugin,
    failureMessage: String,
    then: () -> Unit = {},
    action: (OfflinePlayer) -> Unit
) {
    forEachSavedProfile(plugin) { uuid ->
        val player = Bukkit.getServer().getOfflinePlayer(uuid)
        player.runOwnedIfOnline(plugin) { action(player) }
    }.thenRun {
        Bukkit.getServer().runGlobal(plugin) { then() }
    }.exceptionally { error ->
        plugin.logger.log(Level.SEVERE, failureMessage, error)
        null
    }
}
