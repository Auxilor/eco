package wiki.ecohub.game.world

import org.bukkit.Bukkit
import org.bukkit.Chunk
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Run [action] for every loaded chunk in every world, such as to index blocks that were loaded
 * before a plugin enabled and so never fire a chunk load event.
 *
 * Each chunk is handled on the thread that owns it: inline off Folia, on its region on Folia.
 * A chunk that unloads before its turn is skipped rather than loaded again.
 *
 * @param plugin The plugin running the tasks.
 * @param action Run for each chunk.
 */
fun forEachLoadedChunk(plugin: EcoPlugin, action: (Chunk) -> Unit) {
    for (world in Bukkit.getServer().worlds) {
        for (chunk in world.loadedChunks) {
            world.runOwnedAt(chunkX = chunk.x, chunkZ = chunk.z, plugin = plugin) {
                if (chunk.isLoaded) {
                    action(chunk)
                }
            }
        }
    }
}
