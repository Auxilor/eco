package wiki.ecohub.internal.spigot.proxy.common.packet.display

import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import net.minecraft.network.HashedStack
import java.time.Duration
import java.util.UUID

/**
 * Cache of the original cursor items behind displayed cursor items, so clicks can be reverted.
 *
 * Keyed by player and displayed hash. Holds at most 10,000 entries for 5 minutes each.
 */
object CursorOriginals {
    private val originals: Cache<Pair<UUID, Int>, HashedStack> = Caffeine.newBuilder()
        .maximumSize(10_000)
        .expireAfterWrite(Duration.ofMinutes(5))
        .build()

    /**
     * Store the original item behind a displayed cursor item.
     *
     * @param player The player's UUID.
     * @param displayedHash The hash of the displayed item.
     * @param original The original item.
     */
    fun put(player: UUID, displayedHash: Int, original: HashedStack) {
        originals.put(player to displayedHash, original)
    }

    /**
     * Get the original item behind a displayed cursor item.
     *
     * @param player The player's UUID.
     * @param displayedHash The hash of the displayed item.
     * @return The original item, or null if it is not cached.
     */
    fun get(player: UUID, displayedHash: Int): HashedStack? =
        originals.getIfPresent(player to displayedHash)
}
