package wiki.ecohub.core.nms.item

import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.skullTexture

/**
 * Where [ItemStack.skullTexture] reads and writes skull textures.
 *
 * Skull textures live in version-specific server internals, so the plugin that loads the
 * proxies installs one here on startup. Until then, skulls report no texture and setting one
 * does nothing.
 */
object SkullTextures {
    /**
     * The proxy used for skull textures, or null if none is installed yet.
     */
    @Volatile
    var proxy: SkullProxy? = null
}
