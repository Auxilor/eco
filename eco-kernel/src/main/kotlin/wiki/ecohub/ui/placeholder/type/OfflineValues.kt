package wiki.ecohub.ui.placeholder.type

import org.bukkit.OfflinePlayer
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.cache.EcoCache
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Function

private val EXPIRY = Duration.ofSeconds(30)

private val REFRESH_NANOS = Duration.ofSeconds(5).toNanos()

/**
 * Placeholder values of offline players, kept for a short time.
 *
 * Profiles are only loaded for the length of a read. A profile left in memory would go stale when
 * another server changes the player's data, and a later write here would then undo that change.
 *
 * A value is dropped as soon as this server saves a change to the player's data. A change made by
 * another server shows once the value is read again.
 */
internal object OfflineValues {
    private val values = EcoCache.builder<UUID, EcoCache<ValueKey, OfflineValue>>()
        .expireAfterAccess(EXPIRY)
        .build()

    /** The profile of each player who does not use their own. */
    private val sharedProfiles = ConcurrentHashMap<UUID, UUID>()

    init {
        Eco.get().addProfileWriteListener { uuid, _, _ ->
            values.invalidate(uuid)
            sharedProfiles[uuid]?.let { values.invalidate(it) }
        }
    }

    /**
     * Get the value of [function] for [player], reading it now only if there is no recent one.
     *
     * Implementation notes:
     * - `val playerValues`: Taken before the read, so a value that a write made outdated in the meantime lands in a map that is
     *   no longer in the cache.
     */
    fun get(plugin: EcoPlugin, player: OfflinePlayer, function: Function<OfflinePlayer, String?>): String? {
        val profile = Eco.get().getPlayerProfileResolver().resolve(player)

        if (profile != player.uniqueId) {
            sharedProfiles[player.uniqueId] = profile
        }

        val playerValues = values.get(profile) { EcoCache.builder<ValueKey, OfflineValue>().expireAfterWrite(EXPIRY).build() }
        val key = ValueKey(player.uniqueId, function)
        val known = playerValues[key]

        if (known == null) {
            return read(profile, player, function).also { playerValues.put(key, OfflineValue(it)) }
        }

        if (known.shouldRefresh()) {
            plugin.scheduler.async().run {
                playerValues.put(key, OfflineValue(read(profile, player, function)))
            }
        }

        return known.text
    }

    private fun read(profile: UUID, player: OfflinePlayer, function: Function<OfflinePlayer, String?>): String? {
        var text: String? = null
        val readText = Runnable { text = function.apply(player) }

        if (profile == player.uniqueId) {
            Eco.get().runWithTransientProfile(profile, readText)
        } else {
            Eco.get().runWithTransientProfile(profile) {
                Eco.get().runWithTransientProfile(player.uniqueId, readText)
            }
        }

        return text
    }
}

/** Identifies a value. Players can share a profile, so the player is part of it. */
private data class ValueKey(val player: UUID, val function: Function<OfflinePlayer, String?>)

/** A value and when it was read. [shouldRefresh] is true once, when the value is old enough to read again. */
private class OfflineValue(val text: String?) {
    private val readAt = System.nanoTime()

    private val isRefreshing = AtomicBoolean()

    fun shouldRefresh(): Boolean =
        System.nanoTime() - readAt >= REFRESH_NANOS && isRefreshing.compareAndSet(false, true)
}
